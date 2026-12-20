package nl.martijnmuijsers.minecraft.trust.lwc;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.UUID;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.sucraft.common.itemstack.material.MaterialCategoryExtensionsKt;

import com.griefcraft.lwc.LWC;
import com.griefcraft.model.Protection;
import com.griefcraft.scripting.ModuleLoader;
import com.griefcraft.scripting.ModuleLoader.Event;
import com.griefcraft.scripting.event.LWCProtectionInteractEvent;

import nl.martijnmuijsers.minecraft.trust.main.MartijnsTrustPlugin;
import nl.martijnmuijsers.minecraft.trust.trust.PersonTrustSettings;
import nl.martijnmuijsers.minecraft.trust.trust.PlayerTrustPeopleList;
import nl.martijnmuijsers.minecraft.trust.trust.TrustListsManager;
import nl.martijnmuijsers.minecraft.trust.trust.TrustOptionKey;
import nl.martijnmuijsers.util.minecraft.item.MaterialGroups;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public class TrustedAccessLWCModule extends com.griefcraft.scripting.JavaModule {

	private static TrustedAccessLWCModule instance;
	public static TrustedAccessLWCModule instance() {
		if (instance == null) {
			instance = new TrustedAccessLWCModule();
		}
		return instance;
	}

	public static Logger logger;

	private TrustedAccessLWCModule() {
		super();
		logger = new Logger(MartijnsTrustPlugin.instance(), "Trusted access LWC hook");
		logger.info(Logger.initializingText);
		logger.info("Registering LWC module...");
		ModuleLoader moduleLoader = LWC.getInstance().getModuleLoader();
		moduleLoader.registerModule(MartijnsTrustPlugin.instance(), this);
		try {
			Field fastModuleCacheField = ModuleLoader.class.getDeclaredField("fastModuleCache");
			fastModuleCacheField.setAccessible(true);
			@SuppressWarnings("unchecked")
			Map<Event, List<com.griefcraft.scripting.Module>> fastModuleCache = (Map<Event, List<com.griefcraft.scripting.Module>>) fastModuleCacheField.get(moduleLoader);
			for (Entry<Event, List<com.griefcraft.scripting.Module>> entry : fastModuleCache.entrySet()) {
				List<com.griefcraft.scripting.Module> entryModules = entry.getValue();
				int thisI = -1;
				for (int i = 0; i < entryModules.size(); i++) {
					if (entryModules.get(i) == this) {
						thisI = i;
						return;
					}
				}
				if (thisI != -1) {
					if (thisI != 0) {
						entryModules.add(0, this);
						entryModules.remove(thisI + 1);
					}
				}
			}
		} catch (Exception | Error e) {
			logger.warning("Exception or error while changing LWC module loader order:");
			e.printStackTrace();
		}
	}

	@Override
	public void onProtectionInteract(LWCProtectionInteractEvent event) {
		try {
			Protection protection = event.getProtection();
			if (protection.getType() == Protection.Type.PASSWORD) {
				return;
			}
			String protectionOwnerString = protection.getOwner();
			PlayerIdentifier owner = null;
			try {
				UUID uuid = UUID.fromString(protectionOwnerString);
				owner = PlayerIdentifier.getByUUID(uuid, false).orElse(null);
			} catch (@SuppressWarnings("unused") IllegalArgumentException e) {}
			if (owner == null) {
				owner = PlayerIdentifier.getByCaseInsensitiveName(protectionOwnerString, false).orElse(null);
			}
			if (owner == null) {
				return;
			}
			Player requesterPlayer = event.getPlayer();
			if (owner.represents(requesterPlayer)) {
				return;
			}
			PlayerIdentifier requester = PlayerIdentifier.getByPlayer(requesterPlayer);
			PlayerTrustPeopleList ownerTrustPeopleList = TrustListsManager.instance().getPeopleList(owner);
			Optional<PersonTrustSettings> optionalPersonSettings = ownerTrustPeopleList.getSettingsForPersonIfPresent(requester);
			if (optionalPersonSettings.isEmpty()) {
				return;
			}
			Block block = protection.getBlock();
			@Nullable ItemStack itemUsed = event.getEvent().getItem();
			//System.out.println("Access request for " + block.getType() + " by " + requesterPlayer.getName() + " with owner " + owner.getNameOrUUIDString(false));
			//System.out.println(".. " + isPotentialBlockModification(requesterPlayer, block, itemUsed));
			//System.out.println("-> " + isUseInventoryToolBlock(requesterPlayer, block, itemUsed));
			PersonTrustSettings personSettings = optionalPersonSettings.get();
			if (getCanAccess(personSettings, requesterPlayer, block, itemUsed)) {
				event.setResult(Result.ALLOW);
			}
		} finally {
			super.onProtectionInteract(event);
			//System.out.println(event.getResult());
		}
    }

	public static boolean getCanAccess(PersonTrustSettings personSettings, Player requesterPlayer, Block block, ItemStack itemUsed) {
		if (isUnsharable(block)) {
			return false;
		}
		if (isOpenDoorEtc(requesterPlayer, block, itemUsed)) {
			return personSettings.getOptionOrDefault(TrustOptionKey.OPEN_DOORS_ETC).canAccess();
		} else if (isUseNonInventoryToolBlock(requesterPlayer, block, itemUsed)) {
			return personSettings.getOptionOrDefault(TrustOptionKey.USE_TOOL_BLOCKS).canAccess();
		} else if (isUseDeterioratingToolBlock(requesterPlayer, block, itemUsed)) {
			return personSettings.getOptionOrDefault(TrustOptionKey.USE_DETERIORATING_TOOL_BLOCKS).canAccess();
		} else if (isUseInventoryToolBlock(requesterPlayer, block, itemUsed)) {
			return personSettings.getOptionOrDefault(TrustOptionKey.USE_INVENTORY_TOOL_BLOCKS).canAccess();
		} else if (isOpenStorageContainer(requesterPlayer, block, itemUsed)) {
			return personSettings.getOptionOrDefault(TrustOptionKey.OPEN_CONTAINERS).canAccess();
		} else if (isUseButtonEtc(requesterPlayer, block, itemUsed)) {
			return personSettings.getOptionOrDefault(TrustOptionKey.USE_BUTTONS_ETC).canAccess();
		} else if (isModifyModifiableRedstoneComponent(requesterPlayer, block, itemUsed)) {
			return personSettings.getOptionOrDefault(TrustOptionKey.MODIFY_REDSTONE_COMPONENTS).canAccess();
		} else if (isGrowGrowablePlant(requesterPlayer, block, itemUsed)) {
			return personSettings.getOptionOrDefault(TrustOptionKey.GROW_PLANTS).canAccess();
		} else if (TrustedAccessLWCModule.isInformationBlock(block)) {
			return personSettings.getOptionOrDefault(TrustOptionKey.REMOVE_INFORMATION_PROTECTIONS).canRemove(true/* Not surely, but possibly */);
		}
		return personSettings.getOptionOrDefault(TrustOptionKey.REMOVE_NON_INFORMATION_PROTECTIONS).canRemove(true/* Not surely, but possibly */);
		//return false;
	}

	// TODO MUST POTENTIALLY BE UPDATED EVERY VERSION
	public static boolean isUnsharable(@Nullable Block block) {
		if (block == null) {
			return false;
		}
//		Material type = block.getType();
//		if (MaterialGroups.isIllegal(type)) {
//			return true;
//		}
		return false;
	}

	// TODO MUST POTENTIALLY BE UPDATED EVERY VERSION
	@SuppressWarnings("incomplete-switch")
	public static boolean isPotentialBlockModification(@NotNull Player player, @Nullable Block block, @Nullable ItemStack itemUsed) {
		if (block == null) {
			return false;
		}
		if (itemUsed == null) {
			return false;
		}
		Material blockType = block.getType();
		Material itemUsedType = itemUsed.getType();
		if (itemUsedType == Material.BONE_MEAL && blockType == Material.SWEET_BERRY_BUSH) {
			return true;
		}
		if (!player.isSneaking()) {
			return false;
		}
		if (MaterialCategoryExtensionsKt.isDye(itemUsedType)) {
			if (MaterialCategoryExtensionsKt.isFire(blockType)) {
				return true;
			}
		}
		if (MaterialGroups.isBucket(itemUsedType)) {
			switch (blockType) {
			case CAULDRON:
				return false;
			}
			return true;
		}
		switch (itemUsedType) {
		case FIRE_CHARGE:
		case FLINT_AND_STEEL:
		case BONE_MEAL:
			return true;
		}
		return false;
	}

	// TODO MUST POTENTIALLY BE UPDATED EVERY VERSION
	public static boolean isOpenDoorEtc(@NotNull Player player, @Nullable Block block, @Nullable ItemStack itemUsed) {
		if (block == null) {
			return false;
		}
		if (isPotentialBlockModification(player, block, itemUsed)) {
			return false;
		}
		return isDoorEtc(block);
	}

	// TODO MUST POTENTIALLY BE UPDATED EVERY VERSION
	public static boolean isDoorEtc(@Nullable Block block) {
		if (block == null) {
			return false;
		}
		Material type = block.getType();
		if (MaterialGroups.isDoor(type)) {
			return true;
		}
		if (MaterialGroups.isTrapdoor(type)) {
			return true;
		}
		if (MaterialGroups.isFenceGate(type)) {
			return true;
		}
		return false;
	}

	// TODO MUST POTENTIALLY BE UPDATED EVERY VERSION
	public static boolean isUseNonInventoryToolBlock(@NotNull Player player, @Nullable Block block, @Nullable ItemStack itemUsed) {
		if (block == null) {
			return false;
		}
		if (isPotentialBlockModification(player, block, itemUsed)) {
			return false;
		}
		return isNonInventoryToolBlock(block);
	}

	// TODO MUST POTENTIALLY BE UPDATED EVERY VERSION
	@SuppressWarnings("incomplete-switch")
	public static boolean isNonInventoryToolBlock(@Nullable Block block) {
		if (block == null) {
			return false;
		}
		Material type = block.getType();
		if (MaterialCategoryExtensionsKt.isBed(type)) {
			return true;
		}
		if (MaterialGroups.isDoubleFlower(type)) {
			return true;
		}
		switch (type) {
		case BELL:
		case CARTOGRAPHY_TABLE:
		case CRAFTING_TABLE:
		case ENCHANTING_TABLE:
		case ENDER_CHEST:
		case FLETCHING_TABLE:
		case GRINDSTONE:
		case LODESTONE:
		case LOOM:
		case NOTE_BLOCK:
		case RESPAWN_ANCHOR:
		case SMITHING_TABLE:
		case STONECUTTER:
			return true;
		}
		return false;
	}

	// TODO MUST POTENTIALLY BE UPDATED EVERY VERSION
	public static boolean isUseDeterioratingToolBlock(@NotNull Player player, @Nullable Block block, @Nullable ItemStack itemUsed) {
		if (block == null) {
			return false;
		}
		if (isPotentialBlockModification(player, block, itemUsed)) {
			return false;
		}
		return isDeterioratingToolBlock(block);
	}

	// TODO MUST POTENTIALLY BE UPDATED EVERY VERSION
	public static boolean isDeterioratingToolBlock(@Nullable Block block) {
		if (block == null) {
			return false;
		}
		Material type = block.getType();
		if (MaterialGroups.isAnvil(type)) {
			return true;
		}
		return false;
	}

	// TODO MUST POTENTIALLY BE UPDATED EVERY VERSION
	public static boolean isUseInventoryToolBlock(@NotNull Player player, @Nullable Block block, @Nullable ItemStack itemUsed) {
		if (block == null) {
			return false;
		}
		if (isPotentialBlockModification(player, block, itemUsed)) {
			return false;
		}
		return isInventoryToolBlock(block);
	}

	// TODO MUST POTENTIALLY BE UPDATED EVERY VERSION
	@SuppressWarnings("incomplete-switch")
	public static boolean isInventoryToolBlock(@Nullable Block block) {
		if (block == null) {
			return false;
		}
		Material type = block.getType();
		if (MaterialGroups.isCampfire(type)) {
			return true;
		}
		switch (type) {
		case BEACON:// Could be classified as something else
		case BEEHIVE:// Could be classified as something else
		case BEE_NEST:// Could be classified as something else
		case BLAST_FURNACE:
		case BREWING_STAND:
		case CAULDRON:
		case CAKE:// Could be classified as something else
		case COMPOSTER:
		case FURNACE:
		case JUKEBOX:
		case LECTERN:
		case SMOKER:
		case SWEET_BERRY_BUSH:// Could be classified as something else // Is also classified as growable plant
		case TURTLE_EGG:// Could be classified as something else
			return true;
		}
		return false;
	}

	// TODO MUST POTENTIALLY BE UPDATED EVERY VERSION
	public static boolean isOpenStorageContainer(@NotNull Player player, @Nullable Block block, @Nullable ItemStack itemUsed) {
		if (block == null) {
			return false;
		}
		if (isPotentialBlockModification(player, block, itemUsed)) {
			return false;
		}
		return isStorageContainer(block);
	}

	// TODO MUST POTENTIALLY BE UPDATED EVERY VERSION
	@SuppressWarnings("incomplete-switch")
	public static boolean isStorageContainer(@Nullable Block block) {
		if (block == null) {
			return false;
		}
		Material type = block.getType();
		if (MaterialCategoryExtensionsKt.isUncoloredOrColoredShulkerBox(type)) {
			return true;
		}
		switch (type) {
		case BARREL:
		case CHEST:
		case TRAPPED_CHEST:
		case DISPENSER:// Could be classified as something else
		case DROPPER:// Could be classified as something else
		case HOPPER:// Could be classified as something else
		case SPAWNER:// Could be classified as something else
			return true;
		}
		return false;
	}

	// TODO MUST POTENTIALLY BE UPDATED EVERY VERSION
	public static boolean isUseButtonEtc(@NotNull Player player, @Nullable Block block, @Nullable ItemStack itemUsed) {
		if (block == null) {
			return false;
		}
		if (isPotentialBlockModification(player, block, itemUsed)) {
			return false;
		}
		return isButtonEtc(block);
	}

	// TODO MUST POTENTIALLY BE UPDATED EVERY VERSION
	@SuppressWarnings("incomplete-switch")
	public static boolean isButtonEtc(@Nullable Block block) {
		if (block == null) {
			return false;
		}
		Material type = block.getType();
		if (MaterialGroups.isButton(type)) {
			return true;
		}
		if (MaterialGroups.isPressurePlate(type)) {
			return true;
		}
		switch (type) {
		case DEEPSLATE_REDSTONE_ORE:
		case REDSTONE_ORE:
		case LEVER:
			return true;
		}
		return false;
	}

	// TODO MUST POTENTIALLY BE UPDATED EVERY VERSION
	public static boolean isModifyModifiableRedstoneComponent(@NotNull Player player, @Nullable Block block, @Nullable ItemStack itemUsed) {
		if (block == null) {
			return false;
		}
		if (isPotentialBlockModification(player, block, itemUsed)) {
			return false;
		}
		return isModifiableRedstoneComponent(block);
	}

	// TODO MUST POTENTIALLY BE UPDATED EVERY VERSION
	@SuppressWarnings("incomplete-switch")
	public static boolean isModifiableRedstoneComponent(@Nullable Block block) {
		if (block == null) {
			return false;
		}
		Material type = block.getType();
		switch (type) {
		case COMPARATOR:
		case DAYLIGHT_DETECTOR:
		case REPEATER:
		case TRIPWIRE_HOOK:
			return true;
		}
		return false;
	}

	// TODO MUST POTENTIALLY BE UPDATED EVERY VERSION
	public static boolean isGrowGrowablePlant(@SuppressWarnings("unused") @NotNull Player player, @Nullable Block block, @Nullable ItemStack itemUsed) {
		if (block == null) {
			return false;
		}
		if (itemUsed == null) {
			return false;
		}
		if (itemUsed.getType() != Material.BONE_MEAL) {
			return false;
		}
		return isGrowablePlant(block);
	}

	// TODO MUST POTENTIALLY BE UPDATED EVERY VERSION
	@SuppressWarnings("incomplete-switch")
	public static boolean isGrowablePlant(@Nullable Block block) {
		if (block == null) {
			return false;
		}
		Material type = block.getType();
		switch (type) {
		case MELON_STEM:
		case ATTACHED_MELON_STEM:
		case PUMPKIN_STEM:
		case ATTACHED_PUMPKIN_STEM:
		case SWEET_BERRY_BUSH:
		case WHEAT:
		case BAMBOO:
		case BAMBOO_SAPLING:
		case BEETROOTS:
		case CACTUS:
		case CARROTS:
		case COCOA:
		case FERN:
		case SHORT_GRASS:
		case TALL_GRASS:
		case KELP:
		case KELP_PLANT:
		case LARGE_FERN:
		case POTATOES:
		case SEAGRASS:
		case TALL_SEAGRASS:
		case SEA_PICKLE:
		case SUGAR_CANE:
		case WEEPING_VINES:
		case TWISTING_VINES:
			return true;
		}
		return false;
	}

	// TODO MUST POTENTIALLY BE UPDATED EVERY VERSION
	@SuppressWarnings("incomplete-switch")
	public static boolean isInformationBlock(@Nullable Block block) {
		if (block == null) {
			return false;
		}
		Material type = block.getType();
		if (MaterialGroups.isStandingOrWallSign(type)) {
			return true;
		}
		if (MaterialGroups.isStandingOrWallBanner(type)) {
			return true;
		}
		switch (type) {
		case PLAYER_HEAD:
		case PLAYER_WALL_HEAD:
			return true;
		}
		return false;
	}

}
