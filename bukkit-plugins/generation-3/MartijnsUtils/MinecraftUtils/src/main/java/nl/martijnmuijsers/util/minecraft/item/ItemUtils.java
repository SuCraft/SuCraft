package nl.martijnmuijsers.util.minecraft.item;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionData;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.sucraft.common.itemstack.ItemStackNBTExtensionsKt;

import lombok.experimental.UtilityClass;

@UtilityClass
public final class ItemUtils {

// 	public @Nullable NBTTagCompound getNBTTagCompound(ItemStack itemStack) {
// 		/**
// 		 * Deferred to new code
// 		 */
// 		return ItemStackNBTExtensionsKt.getNbt(itemStack);
// //		try {
// //			Field field = net.minecraft.world.item.ItemStack.class.getDeclaredField("tag");
// //			field.setAccessible(true);
// //			return (@Nullable NBTTagCompound) field.get(((CraftItemStack) itemStack).handle);
// //		} catch (@SuppressWarnings("unused") Exception e) {}
// //		return null;
// 	}

// 	public @Nullable String getFullNBTString(ItemStack itemStack) {
// 		/**
// 		 * Deferred to new code
// 		 */
// 		return ItemStackNBTExtensionsKt.getNbtString(itemStack);
// //		return Optional.ofNullable(getNBTTagComound(itemStack)).map(NBTTagCompound::e_).orElse(null);
// 	}

	public @NotNull String getTypeAndFullNBTString(ItemStack itemStack) {
		/**
		 * Deferred to new code
		 */
		return ItemStackNBTExtensionsKt.getTypeAndNBT(itemStack);
//		return itemStack.getType().getKey().asString() + Optional.ofNullable(getFullNBTString(itemStack)).orElse("");
	}

	public @NotNull String getAmountAndTypeAndFullNBTString(ItemStack itemStack) {
		/**
		 * Deferred to new code
		 */
		return ItemStackNBTExtensionsKt.getAmountAndTypeAndNBT(itemStack);
//		return itemStack.getAmount() + " " + getTypeAndFullNBTString(itemStack);
	}


	/**
	 * @deprecated Replaced by SuCraft-Core
	 * The returned meta will already be set to the ItemStack
	 * @return null for air
	 */
	@Deprecated
	public @Nullable ItemMeta getGuaranteedItemMeta(ItemStack itemStack) {
		return getGuaranteedItemMeta(itemStack, true);
	}

	/**
	 * The returned meta will already be set to the ItemStack
	 * @return null for air
	 */
	public <M extends ItemMeta> @Nullable M getGuaranteedItemMeta(ItemStack itemStack, Class<M> type) {
		return getGuaranteedItemMeta(itemStack, type, true);
	}

	/**
	 * @deprecated Replaced by SuCraft-Core
	 * If setBeforeReturn, the returned meta will already be set to the ItemStack
	 * @return null for air
	 */
	@Deprecated
	public @Nullable ItemMeta getGuaranteedItemMeta(ItemStack itemStack, boolean setBeforeReturn) {
		if (itemStack.hasItemMeta()) {
			ItemMeta meta = itemStack.getItemMeta();
			if (meta != null) {
				return meta;
			}
		}
		ItemMeta meta = Bukkit.getItemFactory().getItemMeta(itemStack.getType());
		if (setBeforeReturn) {
			itemStack.setItemMeta(meta);
		}
		return meta;
	}

	/**
	 * If setBeforeReturn, the returned meta will already be set to the ItemStack
	 * @return null for air or when the given ItemMeta type is invalid for the given itemStack
	 */
	@SuppressWarnings("unchecked")
	public <M extends ItemMeta> @Nullable M getGuaranteedItemMeta(ItemStack itemStack, Class<M> type, boolean setBeforeReturn) {
		ItemMeta meta = getGuaranteedItemMeta(itemStack, setBeforeReturn);
		if (type.isInstance(meta)) {
			return (M) meta;
		}
		return null;
	}

	public boolean hasNonBasePotionEffect(PotionMeta meta) {
		if (!meta.getCustomEffects().isEmpty()) {
			return true;
		}
		if (isPotionEffectNonBase(meta.getBasePotionData().getType())) {
			return true;
		}
		return false;
	}

	public boolean isPotionEffectNonBase(PotionType type) {
		switch (type) {
		case WATER:
		case AWKWARD:
		case MUNDANE:
		case THICK:
			return false;
		default:
			return true;
		}
	}

	public void dropItemsAtPlayer(Player player, ItemDescription itemDescription, long amount) {
		dropItemsAtLocation(player.getLocation(), itemDescription, amount);
	}

	public void dropItemsAtLocation(Location location, ItemDescription itemDescription, long amount) {
		long amountTodo = amount;
		World world = location.getWorld();
		while (amountTodo > 0) {
			int amountToDrop = (int) Math.min(amountTodo, itemDescription.itemStack.getType().getMaxStackSize());
			ItemStack itemStack = itemDescription.itemStack.clone();
			itemStack.setAmount(amountToDrop);
			world.dropItem(location, itemStack);
			amountTodo -= amountToDrop;
		}
	}

	public YamlConfiguration itemStackToYamlConfiguration(ItemStack itemStack) {
		YamlConfiguration yamlConfiguration = new YamlConfiguration();
		yamlConfiguration.set("_", itemStack);
		return yamlConfiguration;
	}

	public ItemStack yamlConfigurationToItemStack(YamlConfiguration yamlConfiguration) {
		return yamlConfiguration.getItemStack("_");
	}

	/**
	 * @return A material that is an item and is equivalent to the given type (such as OAK_SIGN for OAK_WALL_SIGN), or the type itself if no item version is found
	 */
	public Material getMaterialItemVersion(Material type) {
		switch (type) {
		case ACACIA_WALL_SIGN: return Material.ACACIA_SIGN;
		case ATTACHED_MELON_STEM: return Material.MELON_SEEDS;
		case ATTACHED_PUMPKIN_STEM: return Material.PUMPKIN_SEEDS;
		case BEETROOTS: return Material.BEETROOT_SEEDS;
		case BIRCH_WALL_SIGN: return Material.BIRCH_SIGN;
		case BLACK_WALL_BANNER: return Material.BLACK_BANNER;
		case BLUE_WALL_BANNER: return Material.BLUE_BANNER;
		case BRAIN_CORAL_WALL_FAN: return Material.BRAIN_CORAL_FAN;
		case BROWN_WALL_BANNER: return Material.BROWN_BANNER;
		case BUBBLE_COLUMN: return Material.WATER_BUCKET;
		case BUBBLE_CORAL_WALL_FAN: return Material.BUBBLE_CORAL_FAN;
		case CARROTS: return Material.CARROT;
		case CAVE_AIR: return Material.AIR;
		case COCOA: return Material.COCOA_BEANS;
		case CREEPER_WALL_HEAD: return Material.CREEPER_HEAD;
		case CRIMSON_WALL_SIGN: return Material.CRIMSON_SIGN;
		case CYAN_WALL_BANNER: return Material.CYAN_BANNER;
		case DARK_OAK_WALL_SIGN: return Material.DARK_OAK_SIGN;
		case DEAD_BRAIN_CORAL_WALL_FAN: return Material.DEAD_BRAIN_CORAL_FAN;
		case DEAD_BUBBLE_CORAL_WALL_FAN: return Material.DEAD_BUBBLE_CORAL_FAN;
		case DEAD_FIRE_CORAL_WALL_FAN: return Material.DEAD_FIRE_CORAL_FAN;
		case DEAD_HORN_CORAL_WALL_FAN: return Material.DEAD_HORN_CORAL_FAN;
		case DEAD_TUBE_CORAL_WALL_FAN: return Material.DEAD_TUBE_CORAL_FAN;
		case DRAGON_WALL_HEAD: return Material.DRAGON_HEAD;
		case END_GATEWAY: return Material.ENDER_PEARL;
		case END_PORTAL: return Material.END_PORTAL_FRAME;
		case FIRE: return Material.FLINT_AND_STEEL;
		case FIRE_CORAL_WALL_FAN: return Material.FIRE_CORAL_FAN;
		case FROSTED_ICE: return Material.ICE;
		case GRAY_WALL_BANNER: return Material.GRAY_BANNER;
		case GREEN_WALL_BANNER: return Material.GREEN_BANNER;
		case HORN_CORAL_WALL_FAN: return Material.HORN_CORAL_FAN;
		case JUNGLE_WALL_SIGN: return Material.JUNGLE_SIGN;
		case KELP_PLANT: return Material.KELP;
		case LAVA: return Material.LAVA_BUCKET;
		case LIGHT_BLUE_WALL_BANNER: return Material.LIGHT_BLUE_BANNER;
		case LIGHT_GRAY_WALL_BANNER: return Material.LIGHT_GRAY_BANNER;
		case LIME_WALL_BANNER: return Material.LIME_BANNER;
		case MAGENTA_WALL_BANNER: return Material.MAGENTA_BANNER;
		case MELON_STEM: return Material.MELON_SEEDS;
		case MOVING_PISTON: return Material.PISTON;
		case NETHER_PORTAL: return Material.OBSIDIAN;
		case OAK_WALL_SIGN: return Material.OAK_SIGN;
		case ORANGE_WALL_BANNER: return Material.ORANGE_BANNER;
		case PINK_WALL_BANNER: return Material.PINK_BANNER;
		case PISTON_HEAD: return Material.PISTON;
		case PLAYER_WALL_HEAD: return Material.PLAYER_HEAD;
		case POTATOES: return Material.POTATO;
		case POTTED_ACACIA_SAPLING: return Material.ACACIA_SAPLING;
		case POTTED_ALLIUM: return Material.ALLIUM;
		case POTTED_AZURE_BLUET: return Material.AZURE_BLUET;
		case POTTED_BAMBOO: return Material.BAMBOO;
		case POTTED_BIRCH_SAPLING: return Material.BIRCH_SAPLING;
		case POTTED_BLUE_ORCHID: return Material.BLUE_ORCHID;
		case POTTED_BROWN_MUSHROOM: return Material.BROWN_MUSHROOM;
		case POTTED_CACTUS: return Material.CACTUS;
		case POTTED_CORNFLOWER: return Material.CORNFLOWER;
		case POTTED_CRIMSON_FUNGUS: return Material.CRIMSON_FUNGUS;
		case POTTED_CRIMSON_ROOTS: return Material.CRIMSON_ROOTS;
		case POTTED_DANDELION: return Material.DANDELION;
		case POTTED_DARK_OAK_SAPLING: return Material.DARK_OAK_SAPLING;
		case POTTED_DEAD_BUSH: return Material.DEAD_BUSH;
		case POTTED_FERN: return Material.FERN;
		case POTTED_JUNGLE_SAPLING: return Material.JUNGLE_SAPLING;
		case POTTED_LILY_OF_THE_VALLEY: return Material.LILY_OF_THE_VALLEY;
		case POTTED_OAK_SAPLING: return Material.OAK_SAPLING;
		case POTTED_ORANGE_TULIP: return Material.ORANGE_TULIP;
		case POTTED_OXEYE_DAISY: return Material.OXEYE_DAISY;
		case POTTED_PINK_TULIP: return Material.PINK_TULIP;
		case POTTED_POPPY: return Material.POPPY;
		case POTTED_RED_MUSHROOM: return Material.RED_MUSHROOM;
		case POTTED_RED_TULIP: return Material.RED_TULIP;
		case POTTED_SPRUCE_SAPLING: return Material.SPRUCE_SAPLING;
		case POTTED_WARPED_FUNGUS: return Material.WARPED_FUNGUS;
		case POTTED_WARPED_ROOTS: return Material.WARPED_ROOTS;
		case POTTED_WHITE_TULIP: return Material.WHITE_TULIP;
		case POTTED_WITHER_ROSE: return Material.WITHER_ROSE;
		case PUMPKIN_STEM: return Material.PUMPKIN_SEEDS;
		case PURPLE_WALL_BANNER: return Material.PURPLE_BANNER;
		case REDSTONE_WALL_TORCH: return Material.REDSTONE_TORCH;
		case REDSTONE_WIRE: return Material.REDSTONE;
		case RED_WALL_BANNER: return Material.RED_BANNER;
		case SKELETON_WALL_SKULL: return Material.SKELETON_SKULL;
		case SOUL_WALL_TORCH: return Material.SOUL_TORCH;
		case SPRUCE_WALL_SIGN: return Material.SPRUCE_SIGN;
		case SWEET_BERRY_BUSH: return Material.SWEET_BERRIES;
		case TALL_SEAGRASS: return Material.SEAGRASS;
		case TRIPWIRE: return Material.STRING;
		case TUBE_CORAL_WALL_FAN: return Material.TUBE_CORAL_FAN;
		case TWISTING_VINES_PLANT: return Material.TWISTING_VINES;
		case VOID_AIR: return Material.AIR;
		case WALL_TORCH: return Material.TORCH;
		case WARPED_WALL_SIGN: return Material.WARPED_SIGN;
		case WATER: return Material.WATER_BUCKET;
		case WEEPING_VINES_PLANT: return Material.WEEPING_VINES;
		case WHITE_WALL_BANNER: return Material.WHITE_BANNER;
		case WITHER_SKELETON_WALL_SKULL: return Material.WITHER_SKELETON_SKULL;
		case YELLOW_WALL_BANNER: return Material.YELLOW_BANNER;
		case ZOMBIE_WALL_HEAD: return Material.ZOMBIE_HEAD;
		default: return type;
		}
	}

	@NotNull
	public List<PotionEffect> getPotionEffects(@Nullable ItemStack itemStack) {
		return Optional.ofNullable(itemStack).map(ItemStack::getItemMeta).filter(itemMeta -> itemMeta instanceof PotionMeta).map(itemMeta -> ((PotionMeta) itemMeta).getCustomEffects()).orElse(Collections.emptyList());
	}

	@NotNull
	public Optional<PotionData> getBasePotionData(@Nullable ItemStack itemStack) {
		return Optional.ofNullable(itemStack).map(ItemStack::getItemMeta).filter(itemMeta -> itemMeta instanceof PotionMeta).map(itemMeta -> ((PotionMeta) itemMeta).getBasePotionData());
	}

	@NotNull
	public Optional<PotionType> getBasePotionType(@Nullable ItemStack itemStack) {
		return getBasePotionData(itemStack).map(PotionData::getType);
	}

	@NotNull
	public Optional<PotionEffectType> getBasePotionEffectType(@Nullable ItemStack itemStack) {
		return getBasePotionType(itemStack).flatMap(potionType -> Optional.ofNullable(potionType.getEffectType()));
	}

	@NotNull
	public Set<PotionEffectType> getPotionEffectTypes(@Nullable ItemStack itemStack) {
		Set<PotionEffectType> potionEffectTypes = new HashSet<>();
		getPotionEffects(itemStack).stream().map(PotionEffect::getType).forEach(potionEffectTypes::add);
		getBasePotionEffectType(itemStack).ifPresent(potionEffectTypes::add);
		return potionEffectTypes;
	}

	public @Nullable ItemStack getFirstNonEmpty(ItemStack... itemStacks) {
		// Retain first non-null non-air
		for (ItemStack itemStack : itemStacks) {
			if (itemStack != null && !itemStack.getType().isAir()) {
				return itemStack;
			}
		}
		// Return first non-null
		for (ItemStack itemStack : itemStacks) {
			if (itemStack != null) {
				return itemStack;
			}
		}
		// Return null
		return null;
	}

	/**
	 * @return 0 if this item is not a shulker box
	 * TODO unfinished, unused
	 */
	/*public int getNumberOfItemsInsideShulkerBox(@Nullable ItemStack itemStack) {
		if (itemStack == null) {
			return 0;
		}
		if (!MaterialGroups.isShulkerBox(itemStack.getType())) {
			return 0;
		}
		if (!itemStack.hasItemMeta()) {
			return 0;
		}
		ItemMeta itemMeta = itemStack.getItemMeta();
		if (!(itemMeta instanceof BlockStateMeta)) {

		}
	}*/

}
