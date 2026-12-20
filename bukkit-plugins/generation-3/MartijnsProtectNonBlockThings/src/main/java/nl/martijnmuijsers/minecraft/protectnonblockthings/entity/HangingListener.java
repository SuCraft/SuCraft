package nl.martijnmuijsers.minecraft.protectnonblockthings.entity;

import java.util.Optional;

import org.bukkit.Chunk;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Hanging;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.LeashHitch;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Painting;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.hanging.HangingBreakByEntityEvent;
import org.bukkit.event.hanging.HangingBreakEvent;
import org.bukkit.event.hanging.HangingPlaceEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.jetbrains.annotations.Nullable;

import nl.martijnmuijsers.minecraft.protectnonblockthings.data.StoredInformationManager;
import nl.martijnmuijsers.minecraft.protectnonblockthings.locale.Locale;
import nl.martijnmuijsers.minecraft.protectnonblockthings.main.MartijnsProtectNonBlockThingsPlugin;
import nl.martijnmuijsers.minecraft.protectnonblockthings.player.permission.MartijnsProtectNonBlockThingsPermission;
import nl.martijnmuijsers.minecraft.trust.trust.PlayerTrustPeopleList;
import nl.martijnmuijsers.minecraft.trust.trust.TrustListsManager;
import nl.martijnmuijsers.minecraft.trust.trust.TrustOptionKey;
import nl.martijnmuijsers.util.minecraft.entity.EntityUtils;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public class HangingListener implements Listener {
	
	private static HangingListener instance;
	public static HangingListener instance() {
		if (instance == null) {
			instance = new HangingListener();
		}
		return instance;
	}
	
	public static final int relativeChunkDistanceToCheckLeashHitchLeashedEntity = 3;
	
	public static Logger logger;
	
	private HangingListener() {
		logger = new Logger(MartijnsProtectNonBlockThingsPlugin.instance(), "Hanging listener");
		logger.info(Logger.initializingText);
		logger.info(Logger.registeringEventsText);
		MartijnsProtectNonBlockThingsPlugin.instance().registerEvents(this);
	}
	
	@EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
	public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
		Entity damaged = event.getEntity();
		if (damaged instanceof Hanging) {
			boolean cancel = true;
			Entity damager = event.getDamager();
			if (damager instanceof Player) {
				Player player = (Player) damager;
				Optional<PlayerIdentifier> owner = StoredInformationManager.instance().getHangingOwner((Hanging) damaged);
				if (!owner.isPresent()) {
					logger.info(player.getName() + " damaged the ownerless hanging " + EntityUtils.getPrintableEntityDescription(damaged));
					Locale.sendDamageEntityWithoutOwner(player, damaged);
					cancel = false;
				} else if (isOwnerOrTrustedToDamage(player, (Hanging) damaged)) {
					if (owner.get().represents(player)) {
						logger.info(player.getName() + " damaged their own hanging " + EntityUtils.getPrintableEntityDescription(damaged));
					} else {
						logger.info(player.getName() + " used their trust from " + owner.get().getNameOrUUIDString(false) + " to damage the hanging " + EntityUtils.getPrintableEntityDescription(damaged));
					}
					Locale.sendDamageOwnEntity(player, damaged);
					cancel = false;
				} else if (damaged instanceof Painting && MartijnsProtectNonBlockThingsPermission.CHANGE_OTHER_PLAYER_PAINTINGS.has(player)) {
					logger.info(player.getName() + " used permission " + MartijnsProtectNonBlockThingsPermission.CHANGE_OTHER_PLAYER_PAINTINGS + " to damage the painting " + EntityUtils.getPrintableEntityDescription(damaged));
					Locale.sendDamageEntityOfOtherPlayer(player, damaged, owner.get());
					cancel = false;
				} else if (damaged instanceof ItemFrame && MartijnsProtectNonBlockThingsPermission.CHANGE_OTHER_PLAYER_ITEM_FRAMES.has(player)) {
					logger.info(player.getName() + " used permission " + MartijnsProtectNonBlockThingsPermission.CHANGE_OTHER_PLAYER_ITEM_FRAMES + " to damage the item frame " + EntityUtils.getPrintableEntityDescription(damaged));
					Locale.sendDamageEntityOfOtherPlayer(player, damaged, owner.get());
					cancel = false;
				} else if (damaged instanceof LeashHitch && MartijnsProtectNonBlockThingsPermission.CHANGE_OTHER_PLAYER_LEASH_HITCHES.has(player)) {
					logger.info(player.getName() + " used permission " + MartijnsProtectNonBlockThingsPermission.CHANGE_OTHER_PLAYER_LEASH_HITCHES + " to damage the leash hitch " + EntityUtils.getPrintableEntityDescription(damaged));
					Locale.sendDamageEntityOfOtherPlayer(player, damaged, owner.get());
					cancel = false;
				} else {
					logger.info(player.getName() + " attempted to damage the hanging " + EntityUtils.getPrintableEntityDescription(damaged) + " they do not have the rights to");
					Locale.sendAttemptDamageEntityOfOtherPlayer(player, damaged, owner.get());
				}
			}
			event.setCancelled(cancel);
		}
	}
	
	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
		Entity entity = event.getRightClicked();
		if (entity instanceof Hanging) {
			boolean cancel = true;
			Player player = event.getPlayer();
			Optional<PlayerIdentifier> owner = StoredInformationManager.instance().getHangingOwner((Hanging) entity);
			if (!owner.isPresent()) {
				logger.info(player.getName() + " interacted with the ownerless hanging " + EntityUtils.getPrintableEntityDescription(entity));
				Locale.sendInteractEntityWithoutOwner(player, entity);
				cancel = false;
			} else if (isOwnerOrTrustedToInteractArbitrarily(player, (Hanging) entity)) {
				if (owner.get().represents(player)) {
					logger.info(player.getName() + " interacted with their own hanging " + EntityUtils.getPrintableEntityDescription(entity));
				} else {
					logger.info(player.getName() + " used their trust from " + owner.get().getNameOrUUIDString(false) + " to interact with the hanging " + EntityUtils.getPrintableEntityDescription(entity));
				}
				Locale.sendInteractOwnEntity(player, entity);
				cancel = false;
			} else if (entity instanceof Painting && MartijnsProtectNonBlockThingsPermission.CHANGE_OTHER_PLAYER_PAINTINGS.has(player)) {
				logger.info(player.getName() + " used permission " + MartijnsProtectNonBlockThingsPermission.CHANGE_OTHER_PLAYER_PAINTINGS + " to interact with the painting " + EntityUtils.getPrintableEntityDescription(entity));
				Locale.sendInteractEntityOfOtherPlayer(player, entity, owner.get());
				cancel = false;
			} else if (entity instanceof ItemFrame && MartijnsProtectNonBlockThingsPermission.CHANGE_OTHER_PLAYER_ITEM_FRAMES.has(player)) {
				logger.info(player.getName() + " used permission " + MartijnsProtectNonBlockThingsPermission.CHANGE_OTHER_PLAYER_ITEM_FRAMES + " to interact with the item frame " + EntityUtils.getPrintableEntityDescription(entity));
				Locale.sendInteractEntityOfOtherPlayer(player, entity, owner.get());
				cancel = false;
			} else if (entity instanceof LeashHitch && MartijnsProtectNonBlockThingsPermission.CHANGE_OTHER_PLAYER_LEASH_HITCHES.has(player)) {
				logger.info(player.getName() + " used permission " + MartijnsProtectNonBlockThingsPermission.CHANGE_OTHER_PLAYER_LEASH_HITCHES + " to interact with the leash hitch " + EntityUtils.getPrintableEntityDescription(entity));
				Locale.sendInteractEntityOfOtherPlayer(player, entity, owner.get());
				cancel = false;
			} else {
				logger.info(player.getName() + " attempted to interact with the hanging " + EntityUtils.getPrintableEntityDescription(entity) + " they do not have the rights to");
				Locale.sendAttemptInteractEntityOfOtherPlayer(player, entity, owner.get());
			}
			event.setCancelled(cancel);
		}
	}
	
	@EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
	public void onHangingBreak(HangingBreakEvent event) {
		boolean cancel = true;
		if (event instanceof HangingBreakByEntityEvent) {
			HangingBreakByEntityEvent byEntityEvent = (HangingBreakByEntityEvent) event;
			Entity remover = byEntityEvent.getRemover();
			if (remover instanceof Player) {
				Player player = (Player) remover;
				Hanging hanging = event.getEntity();
				Optional<PlayerIdentifier> owner = StoredInformationManager.instance().getHangingOwner(hanging);
				if (!owner.isPresent()) {
					logger.info(player.getName() + " broke the ownerless hanging " + EntityUtils.getPrintableEntityDescription(hanging));
					Locale.sendBreakEntityWithoutOwner(player, hanging);
					cancel = false;
				} else if (isOwnerOrTrustedToDamage(player, hanging)) {
					if (owner.get().represents(player)) {
						logger.info(player.getName() + " broke their own hanging " + EntityUtils.getPrintableEntityDescription(hanging));
					} else {
						logger.info(player.getName() + " used their trust from " + owner.get().getNameOrUUIDString(false) + " to break the hanging " + EntityUtils.getPrintableEntityDescription(hanging));
					}
					Locale.sendBreakOwnEntity(player, hanging);
					cancel = false;
				} else if (hanging instanceof Painting && MartijnsProtectNonBlockThingsPermission.BREAK_OTHER_PLAYER_PAINTINGS.has(player)) {
					logger.info(player.getName() + " used permission " + MartijnsProtectNonBlockThingsPermission.BREAK_OTHER_PLAYER_PAINTINGS + " to break the painting " + EntityUtils.getPrintableEntityDescription(hanging));
					Locale.sendBreakEntityOfOtherPlayer(player, hanging, owner.get());
					cancel = false;
				} else if (hanging instanceof ItemFrame && MartijnsProtectNonBlockThingsPermission.BREAK_OTHER_PLAYER_ITEM_FRAMES.has(player)) {
					logger.info(player.getName() + " used permission " + MartijnsProtectNonBlockThingsPermission.BREAK_OTHER_PLAYER_ITEM_FRAMES + " to break the item frame " + EntityUtils.getPrintableEntityDescription(hanging));
					Locale.sendBreakEntityOfOtherPlayer(player, hanging, owner.get());
					cancel = false;
				} else if (hanging instanceof LeashHitch && MartijnsProtectNonBlockThingsPermission.BREAK_OTHER_PLAYER_LEASH_HITCHES.has(player)) {
					logger.info(player.getName() + " used permission " + MartijnsProtectNonBlockThingsPermission.BREAK_OTHER_PLAYER_LEASH_HITCHES + " to break the leash hitch " + EntityUtils.getPrintableEntityDescription(hanging));
					Locale.sendBreakEntityOfOtherPlayer(player, hanging, owner.get());
					cancel = false;
				} else {
					logger.info(player.getName() + " attempted to break the hanging " + EntityUtils.getPrintableEntityDescription(hanging) + " they do not have the rights to");
					Locale.sendAttemptBreakEntityOfOtherPlayer(player, hanging, owner.get());
				}
			}
		}
		event.setCancelled(cancel);
	}
	
	/**
	 * @return False if this hanging has no owner!
	 */
	public boolean isOwnerOrTrustedToInteractArbitrarily(Player player, Hanging hanging) {
		Optional<PlayerIdentifier> owner = StoredInformationManager.instance().getHangingOwner(hanging);
		if (!owner.isPresent()) {
			return false;
		}
		if (owner.get().represents(player)) {
			return true;
		}
		PlayerTrustPeopleList trustList = TrustListsManager.instance().getPeopleList(owner.get());
		if (hanging instanceof Painting) {
			return trustList.getTrustOptionOrDefault(PlayerIdentifier.getByPlayer(player), TrustOptionKey.INTERACT_WITH_PAINTINGS).canArbitrarilyInteract();
		} else if (hanging instanceof ItemFrame) {
			return trustList.getTrustOptionOrDefault(PlayerIdentifier.getByPlayer(player), TrustOptionKey.INTERACT_WITH_ITEM_FRAMES).canArbitrarilyInteract();
		} else if (hanging instanceof LeashHitch) {
			if (!trustList.getTrustOptionOrDefault(PlayerIdentifier.getByPlayer(player), TrustOptionKey.INTERACT_WITH_LEASH_HITCHES).canArbitrarilyInteract()) {
				return false;
			}
			LeashHitch leashHitch = (LeashHitch) hanging;
			@Nullable Entity leashedEntity = null;
			forRelativeChunkX: for (int relativeChunkX = -relativeChunkDistanceToCheckLeashHitchLeashedEntity; relativeChunkX <= relativeChunkDistanceToCheckLeashHitchLeashedEntity; relativeChunkX++) {
				for (int relativeChunkZ = -relativeChunkDistanceToCheckLeashHitchLeashedEntity; relativeChunkZ <= relativeChunkDistanceToCheckLeashHitchLeashedEntity; relativeChunkZ++) {
					int chunkX = leashHitch.getChunk().getX() + relativeChunkX;
					int chunkZ = leashHitch.getChunk().getZ() + relativeChunkZ;
					if (leashHitch.getWorld().isChunkLoaded(chunkX, chunkZ)) {
						Chunk chunk = leashHitch.getWorld().getChunkAt(chunkX, chunkZ);
						if (chunk.isLoaded()) {
							for (Entity entity : chunk.getEntities()) {
								if (entity instanceof LivingEntity) {
									LivingEntity livingEntity = (LivingEntity) entity;
									if (livingEntity.isLeashed()) {
										Entity entityLeashHolder = livingEntity.getLeashHolder();
										if (entityLeashHolder.getUniqueId().equals(leashHitch.getUniqueId())) {
											leashedEntity = entity;
											break forRelativeChunkX;
										}
									}
								}
							}
						}
					}
				}
			}
			if (leashedEntity == null || !StoredInformationManager.instance().isOwnedOwnableAnimal(leashedEntity)) {
				return true;
			}
			return OwnableAnimalListener.instance().canUnleashHoldingLeashHitch(player, leashedEntity);
		}
		return false;
	}
	
	/**
	 * @return False if this hanging has no owner!
	 */
	public boolean isOwnerOrTrustedToDamage(Player player, Hanging hanging) {
		Optional<PlayerIdentifier> owner = StoredInformationManager.instance().getHangingOwner(hanging);
		if (!owner.isPresent()) {
			return false;
		}
		if (owner.get().represents(player)) {
			return true;
		}
		PlayerTrustPeopleList trustList = TrustListsManager.instance().getPeopleList(owner.get());
		if (hanging instanceof Painting) {
			return trustList.getTrustOptionOrDefault(PlayerIdentifier.getByPlayer(player), TrustOptionKey.INTERACT_WITH_PAINTINGS).canDamage();
		} else if (hanging instanceof ItemFrame) {
			return trustList.getTrustOptionOrDefault(PlayerIdentifier.getByPlayer(player), TrustOptionKey.INTERACT_WITH_ITEM_FRAMES).canDamage();
		} else if (hanging instanceof LeashHitch) {
			return trustList.getTrustOptionOrDefault(PlayerIdentifier.getByPlayer(player), TrustOptionKey.INTERACT_WITH_LEASH_HITCHES).canDamage();
		}
		return false;
	}
	
	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void onHangingPlace(HangingPlaceEvent event) {
		Hanging hanging = event.getEntity();
		Player player = event.getPlayer();
		StoredInformationManager.instance().setHangingOwner(hanging, PlayerIdentifier.getByPlayer(player));
		logger.info("A " + Locale.getEntityDescription(hanging) + " at " + hanging.getLocation() + " has been protected for " + player.getName());
		Locale.sendPlaceEntity(player, hanging);
	}
	
}
