package nl.martijnmuijsers.minecraft.protectnonblockthings.entity;

import java.util.Optional;
import java.util.UUID;

import org.bukkit.block.Block;
import org.bukkit.entity.ChestBoat;
import org.bukkit.entity.Entity;
import org.bukkit.entity.minecart.HopperMinecart;
import org.bukkit.entity.minecart.PoweredMinecart;
import org.bukkit.entity.minecart.StorageMinecart;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.inventory.BlockInventoryHolder;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import com.griefcraft.lwc.LWC;
import com.griefcraft.model.Protection;

import nl.martijnmuijsers.minecraft.protectnonblockthings.data.StoredInformationManager;
import nl.martijnmuijsers.minecraft.protectnonblockthings.main.MartijnsProtectNonBlockThingsPlugin;
import nl.martijnmuijsers.minecraft.trust.lwc.TrustedAccessLWCModule;
import nl.martijnmuijsers.minecraft.trust.trust.CanAccessOrRemoveTrustOptionKeyValue;
import nl.martijnmuijsers.minecraft.trust.trust.PlayerTrustPeopleList;
import nl.martijnmuijsers.minecraft.trust.trust.TrustListsManager;
import nl.martijnmuijsers.minecraft.trust.trust.TrustOptionKey;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

/**
 * This listener prevents items being pulled out of containers by a hopper minecart,
 * items being pulled out of hoppers by a container vehicle,
 * and items being pulled out of container vehicles by hoppers,
 * if the inventory being polled from is protected (i.e. a LWC protected block or an owned vehicle)
 * and the inventory being polled into's primary owner is either nonexistent
 * or does not have permission to the inventory being polled from.
 */
public class ContainerVehicleListener implements Listener {
	
	private static ContainerVehicleListener instance;
	public static ContainerVehicleListener instance() {
		if (instance == null) {
			instance = new ContainerVehicleListener();
		}
		return instance;
	}
	
	public static Logger logger;
	
	private ContainerVehicleListener() {
		logger = new Logger(MartijnsProtectNonBlockThingsPlugin.instance(), "Container vehicle listener");
		logger.info(Logger.initializingText);
		logger.info(Logger.registeringEventsText);
		MartijnsProtectNonBlockThingsPlugin.instance().registerEvents(this);
	}

	@EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
	public void onInventoryMoveItem(InventoryMoveItemEvent event) {
		/*
		 * This method only applies if at least one of the inventories is held by an entity.
		 * If both are blocks, LWC will manage it in the usual way.
		 */
		if (!(event.getSource().getHolder() instanceof Entity || event.getDestination().getHolder() instanceof Entity)) {
			return;
		}
		try {
			@NotNull Inventory source = event.getSource();
			@Nullable UUID sourceOwner = getInventoryPrimaryOwner(source, true); // If it is public, consider it to be ownerless: pulling items is always allowed
			if (sourceOwner == null) {
				// Allow because the source is not owned
				return;
			}
			@NotNull Inventory destination = event.getDestination();
			@Nullable UUID destinationOwner = getInventoryPrimaryOwner(destination, false); // We want the owner to know whether they have permission, regardless of the type of protection the destination has
			if (destinationOwner == null) {
				// Forbid because the destination is not owned
				event.setCancelled(true);
				return;
			}
			if (sourceOwner.equals(destinationOwner)) {
				// Allow because the destination owner also owns the source
				return;
			}
			@Nullable PlayerIdentifier sourceOwnerPlayerIdentifier = PlayerIdentifier.getByUUID(sourceOwner, true).orElse(null);
			if (sourceOwnerPlayerIdentifier == null) {
				// Forbid because the source owner appears to not be known at all
				event.setCancelled(true);
				return;
			}
			@Nullable PlayerIdentifier destinationOwnerPlayerIdentifier = PlayerIdentifier.getByUUID(destinationOwner, true).orElse(null);
			if (destinationOwnerPlayerIdentifier == null) {
				// Forbid because the destination owner appears to not be known at all
				event.setCancelled(true);
				return;
			}
			@NotNull PlayerTrustPeopleList trustList = TrustListsManager.instance().getPeopleList(sourceOwnerPlayerIdentifier);
			// We must determine the trust option to check, and check it
			@Nullable InventoryHolder sourceHolder = source.getHolder();
			if (sourceHolder == null) {
				// Cannot happen because null would have been returned from getInventoryPrimaryOwner, but forbid just in case
				event.setCancelled(true);
				return;
			}
			if (sourceHolder instanceof BlockInventoryHolder blockSourceHolder) {
				@NotNull TrustOptionKey<CanAccessOrRemoveTrustOptionKeyValue> trustOptionKey;
				@NotNull Block block = blockSourceHolder.getBlock();
				if (TrustedAccessLWCModule.isInventoryToolBlock(block)) {
					trustOptionKey = TrustOptionKey.USE_INVENTORY_TOOL_BLOCKS;
				} else {
					// Then we assume it must be this option
					trustOptionKey = TrustOptionKey.OPEN_CONTAINERS;
				}
				if (trustList.getTrustOptionOrDefault(destinationOwnerPlayerIdentifier, trustOptionKey).canAccess()) {
					// Allow because the destination owner has permission
					return;
				}
				// Forbid because the destination owner does not have permission
				event.setCancelled(true);
				return;
			}
			// Then we assume it is an entity
			if (trustList.getTrustOptionOrDefault(destinationOwnerPlayerIdentifier, TrustOptionKey.HANDLE_INVENTORY_MINECARTS).canDoEverything()) {
				// Allow because the destination owner has permission
				return;
			}
			// Forbid because the destination owner does not have permission
			event.setCancelled(true);
			return;
		} catch (Exception e) {
			logger.warning("Exception occurred in ContainerVehicleListener while deciding whether to cancel a InventoryMoveItemEvent:");
			e.printStackTrace();
			// Cancel just in case
			logger.warning("(^ The InventoryMoveItemEvent will be cancelled just in case)");
			event.setCancelled(true);
		}
	}
	
	/**
	 * @return The owner of the given {@code inventory}, or null if the inventory is not owned.
	 */
	public static @Nullable UUID getInventoryPrimaryOwner(@NotNull Inventory inventory, boolean returnNullIfHasPublicProtectionRegardlessOfOwner) {
		@Nullable InventoryHolder holder = inventory.getHolder();
		if (holder instanceof BlockInventoryHolder blockHolder) {
			@NotNull Block block = blockHolder.getBlock();
			try {
				@Nullable Protection protection = LWC.getInstance().findProtection(block);
				if (protection != null) {
					if (returnNullIfHasPublicProtectionRegardlessOfOwner && protection.getType() == Protection.Type.PUBLIC) {
						return null;
					}
					@Nullable String owner = protection.getOwner();
					if (owner != null) {
						try {
							return UUID.fromString(owner);
						} catch (@SuppressWarnings("unused") IllegalArgumentException e) {}
						@NotNull Optional<PlayerIdentifier> playerIdentifier = PlayerIdentifier.getByCaseInsensitiveName(owner, false);
						if (playerIdentifier.isPresent()) {
							return playerIdentifier.get().getUUID();
						}
					}
				}
			} catch (Exception e) {
				logger.warning("Exception occurred while finding protection for a block in ContainerVehicleListener.getInventoryPrimaryOwner:");
				e.printStackTrace();
				throw e;
			}
		} else if (holder instanceof Entity entityHolder) {
			if (holder instanceof StorageMinecart || holder instanceof PoweredMinecart || holder instanceof HopperMinecart || holder instanceof ChestBoat) {
				try {
					@NotNull Optional<PlayerIdentifier> playerIdentifier = StoredInformationManager.instance().getGeneralOwner(entityHolder);
					if (playerIdentifier.isPresent()) {
						return playerIdentifier.get().getUUID();
					}
				} catch (Exception e) {
					logger.warning("Exception occurred while finding protection for an entity in ContainerVehicleListener.getInventoryPrimaryOwner:");
					e.printStackTrace();
					throw e;
				}
			}
		}
		return null;
	}
	
}
