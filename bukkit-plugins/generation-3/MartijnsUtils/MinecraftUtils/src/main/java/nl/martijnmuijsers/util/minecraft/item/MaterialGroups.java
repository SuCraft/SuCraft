package nl.martijnmuijsers.util.minecraft.item;

import org.bukkit.Material;
import org.sucraft.common.itemstack.material.MaterialCategoryExtensionsKt;

import lombok.experimental.UtilityClass;

// TODO MUST POTENTIALLY BE UPDATED EVERY VERSION
/**
 * @deprecated Replaced by SuCraft-Core
 */
@Deprecated
@UtilityClass
public class MaterialGroups {

	public boolean isWoodenTool(Material type) {
		switch (type) {
		case WOODEN_AXE:
		case WOODEN_HOE:
		case WOODEN_PICKAXE:
		case WOODEN_SHOVEL:
		case WOODEN_SWORD:
			return true;
		default:
			return false;
		}
	}

	public boolean isStoneTool(Material type) {
		switch (type) {
		case STONE_AXE:
		case STONE_HOE:
		case STONE_PICKAXE:
		case STONE_SHOVEL:
		case STONE_SWORD:
			return true;
		default:
			return false;
		}
	}

	public boolean isGoldenTool(Material type) {
		switch (type) {
		case GOLDEN_AXE:
		case GOLDEN_HOE:
		case GOLDEN_PICKAXE:
		case GOLDEN_SHOVEL:
		case GOLDEN_SWORD:
			return true;
		default:
			return false;
		}
	}

	public boolean isIronTool(Material type) {
		switch (type) {
		case IRON_AXE:
		case IRON_HOE:
		case IRON_PICKAXE:
		case IRON_SHOVEL:
		case IRON_SWORD:
			return true;
		default:
			return false;
		}
	}

	public boolean isLeatherArmor(Material type) {
		switch (type) {
		case LEATHER_BOOTS:
		case LEATHER_CHESTPLATE:
		case LEATHER_HELMET:
		case LEATHER_LEGGINGS:
			return true;
		default:
			return false;
		}
	}

	public boolean isGoldenArmor(Material type) {
		switch (type) {
		case GOLDEN_BOOTS:
		case GOLDEN_CHESTPLATE:
		case GOLDEN_HELMET:
		case GOLDEN_LEGGINGS:
			return true;
		default:
			return false;
		}
	}

	public boolean isChainmailArmor(Material type) {
		switch (type) {
		case CHAINMAIL_BOOTS:
		case CHAINMAIL_CHESTPLATE:
		case CHAINMAIL_HELMET:
		case CHAINMAIL_LEGGINGS:
			return true;
		default:
			return false;
		}
	}

	public boolean isIronArmor(Material type) {
		switch (type) {
		case IRON_BOOTS:
		case IRON_CHESTPLATE:
		case IRON_HELMET:
		case IRON_LEGGINGS:
			return true;
		default:
			return false;
		}
	}

	public boolean isGoldenApple_before_1_19(Material type) {
		switch (type) {
		case ENCHANTED_GOLDEN_APPLE:
		case GOLDEN_APPLE:
			return true;
		default:
			return false;
		}
	}

	public boolean isFallingBlock_before_1_19(Material type) {
		if (isAnvil(type)) {
			return true;
		}
		if (MaterialCategoryExtensionsKt.isConcretePowderFullBlock(type)) {
			return true;
		}
		if (isSand_before_1_19(type)) {
			return true;
		}
		return type == Material.GRAVEL;
	}

	public boolean isSand_before_1_19(Material type) {
		switch (type) {
		case RED_SAND:
		case SAND:
			return true;
		default:
			return false;
		}
	}

	public boolean isExplosiveBlock_before_1_19(Material type) {
		if (MaterialCategoryExtensionsKt.isBed(type)) {
			return true;
		}
		switch (type) {
		case RESPAWN_ANCHOR:
		case TNT:
			return true;
		default:
			return false;
		}
	}

	public boolean isTrappedOrUntrappedChest_before_1_19(Material type) {
		switch (type) {
		case CHEST:
		case TRAPPED_CHEST:
			return true;
		default:
			return false;
		}
	}

	public boolean isDamageDealingBlock_before_1_19(Material type) {
		if (isFallingBlock_before_1_19(type)) {
			return true;
		}
		switch (type) {
		case CACTUS:
		case FIRE:
		case POINTED_DRIPSTONE:
		case LAVA:
		case LAVA_CAULDRON:
		case MAGMA_BLOCK:
		case POWDER_SNOW:
		case POWDER_SNOW_BUCKET:
		case SOUL_FIRE:
		case SWEET_BERRY_BUSH:
		case WITHER_ROSE:
			return true;
		default:
			return false;
		}
	}

	public boolean isRightClickPlaceableEntity_before_1_19(Material type) {
		if (isBoat(type)) {
			return true;
		}
		if (isMinecart_before_1_19(type)) {
			return true;
		}
		if (isItemFrame_before_1_19(type)) {
			return true;
		}
		switch (type) {
		case ARMOR_STAND:
		case END_CRYSTAL:
		case LEAD:
		case PAINTING:
			return true;
		default:
			return false;
		}
	}

	public boolean isItemFrame_before_1_19(Material type) {
		switch (type) {
		case GLOW_ITEM_FRAME:
		case ITEM_FRAME:
			return true;
		default:
			return false;
		}
	}

	public boolean isMinecart_before_1_19(Material type) {
		switch (type) {
		case CHEST_MINECART:
		case COMMAND_BLOCK_MINECART:
		case FURNACE_MINECART:
		case HOPPER_MINECART:
		case MINECART:
		case TNT_MINECART:
			return true;
		default:
			return false;
		}
	}

	public boolean isPotion_before_1_19(Material type) {
		return isThrowablePotion_before_1_19(type) || type == Material.POTION;
	}

	public boolean isThrowablePotion_before_1_19(Material type) {
		switch (type) {
		case LINGERING_POTION:
		case SPLASH_POTION:
			return true;
		default:
			return false;
		}
	}

	public boolean isThrowableDamagingProjectile_before_1_19(Material type) {
		if (isThrowablePotion_before_1_19(type)) {
			return true;
		}
		switch (type) {
		case EGG:
		case SNOWBALL:
		case TRIDENT:
			return true;
		default:
			return false;
		}
	}

	public boolean isBowFireableDamagingProjectile_before_1_19(Material type) {
		return isBowFireableArrow_before_1_19(type) || type == Material.FIREWORK_ROCKET;
	}

	public boolean isBowFireableArrow_before_1_19(Material type) {
		switch (type) {
		case ARROW:
		case SPECTRAL_ARROW:
		case TIPPED_ARROW:
			return true;
		default:
			return false;
		}
	}

	public boolean isNonRawUncutCopperBlock(Material type) {
		switch (type) {
		case COPPER_BLOCK:
		case EXPOSED_COPPER:
		case OXIDIZED_COPPER:
		case WAXED_COPPER_BLOCK:
		case WAXED_EXPOSED_COPPER:
		case WAXED_OXIDIZED_COPPER:
		case WAXED_WEATHERED_COPPER:
		case WEATHERED_COPPER:
			return true;
		default:
			return false;
		}
	}

	public boolean isNonRawCutCopperBlock(Material type) {
		switch (type) {
		case CUT_COPPER:
		case EXPOSED_CUT_COPPER:
		case OXIDIZED_CUT_COPPER:
		case WAXED_CUT_COPPER:
		case WAXED_EXPOSED_CUT_COPPER:
		case WAXED_OXIDIZED_CUT_COPPER:
		case WAXED_WEATHERED_CUT_COPPER:
		case WEATHERED_CUT_COPPER:
			return true;
		default:
			return false;
		}
	}

	public boolean isNonRawCopperBlock(Material type) {
		return isNonRawUncutCopperBlock(type) || isNonRawCutCopperBlock(type);
	}

	@SuppressWarnings("deprecation")
	public boolean isQuartzBlock(Material type) {
		switch (type) {
		case CHISELED_QUARTZ_BLOCK:
		case LEGACY_QUARTZ_BLOCK:
		case SMOOTH_QUARTZ:
		case QUARTZ_BLOCK:
		case QUARTZ_PILLAR:
			return true;
		default:
			return false;
		}
	}

	public boolean isRawMetal_before_1_19(Material type) {
		switch (type) {
		case RAW_COPPER:
		case RAW_GOLD:
		case RAW_IRON:
			return true;
		default:
			return false;
		}
	}

	public boolean isRawMetalBlock_before_1_19(Material type) {
		switch (type) {
		case RAW_COPPER_BLOCK:
		case RAW_GOLD_BLOCK:
		case RAW_IRON_BLOCK:
			return true;
		default:
			return false;
		}
	}

//	public boolean isMetalOrMineralBlock(Material type) {
//		if (isNonRawCopperBlock(type)) {
//			return true;
//		}
//		if (isQuartzBlock(type)) {
//			return true;
//		}
//		if (isRawMetalBlock(type)) {
//			return true;
//		}
//		if (isAmethystBlock(type)) {
//			return true;
//		}
//		switch (type) {
//		case COAL_BLOCK:
//		case DIAMOND_BLOCK:
//		case EMERALD_BLOCK:
//		case GOLD_BLOCK:
//		case IRON_BLOCK:
//		case LAPIS_BLOCK:
//		case NETHERITE_BLOCK:
//		case REDSTONE_BLOCK:
//			return true;
//		default:
//			return false;
//		}
//	}

	public boolean isStoneOre_before_1_19(Material type) {
		switch (type) {
		case COAL_ORE:
		case COPPER_ORE:
		case DIAMOND_ORE:
		case EMERALD_ORE:
		case GOLD_ORE:
		case IRON_ORE:
		case LAPIS_ORE:
		case REDSTONE_ORE:
			return true;
		default:
			return false;
		}
	}

	public boolean isDeepslateOre_before_1_19(Material type) {
		switch (type) {
		case DEEPSLATE_COAL_ORE:
		case DEEPSLATE_COPPER_ORE:
		case DEEPSLATE_DIAMOND_ORE:
		case DEEPSLATE_EMERALD_ORE:
		case DEEPSLATE_GOLD_ORE:
		case DEEPSLATE_IRON_ORE:
		case DEEPSLATE_LAPIS_ORE:
		case DEEPSLATE_REDSTONE_ORE:
			return true;
		default:
			return false;
		}
	}

	public boolean isNetherrackOre_before_1_19(Material type) {
		switch (type) {
		case NETHER_GOLD_ORE:
		case NETHER_QUARTZ_ORE:
			return true;
		default:
			return false;
		}
	}

	public boolean isNetherOre_before_1_19(Material type) {
		return isNetherrackOre_before_1_19(type) || type == Material.ANCIENT_DEBRIS;
	}

	public boolean isOverworldOre_before_1_19(Material type) {
		return isStoneOre_before_1_19(type) || isDeepslateOre_before_1_19(type);
	}

	public boolean isOre_before_1_19(Material type) {
		return isNetherOre_before_1_19(type) || isOverworldOre_before_1_19(type);
	}

	public boolean isSpawnEgg_before_1_19(Material type) {
		switch (type) {
		case AXOLOTL_SPAWN_EGG:
		case BAT_SPAWN_EGG:
		case BEE_SPAWN_EGG:
		case BLAZE_SPAWN_EGG:
		case CAT_SPAWN_EGG:
		case CAVE_SPIDER_SPAWN_EGG:
		case CHICKEN_SPAWN_EGG:
		case COD_SPAWN_EGG:
		case COW_SPAWN_EGG:
		case CREEPER_SPAWN_EGG:
		case DOLPHIN_SPAWN_EGG:
		case DONKEY_SPAWN_EGG:
		case DRAGON_EGG:
		case DROWNED_SPAWN_EGG:
		case ELDER_GUARDIAN_SPAWN_EGG:
		case ENDERMAN_SPAWN_EGG:
		case ENDERMITE_SPAWN_EGG:
		case EVOKER_SPAWN_EGG:
		case FOX_SPAWN_EGG:
		case GHAST_SPAWN_EGG:
		case GLOW_SQUID_SPAWN_EGG:
		case GOAT_SPAWN_EGG:
		case GUARDIAN_SPAWN_EGG:
		case HOGLIN_SPAWN_EGG:
		case HORSE_SPAWN_EGG:
		case HUSK_SPAWN_EGG:
		case LLAMA_SPAWN_EGG:
		case MAGMA_CUBE_SPAWN_EGG:
		case MOOSHROOM_SPAWN_EGG:
		case MULE_SPAWN_EGG:
		case OCELOT_SPAWN_EGG:
		case PANDA_SPAWN_EGG:
		case PARROT_SPAWN_EGG:
		case PHANTOM_SPAWN_EGG:
		case PIGLIN_BRUTE_SPAWN_EGG:
		case PIGLIN_SPAWN_EGG:
		case PILLAGER_SPAWN_EGG:
		case POLAR_BEAR_SPAWN_EGG:
		case PUFFERFISH_SPAWN_EGG:
		case RABBIT_SPAWN_EGG:
		case RAVAGER_SPAWN_EGG:
		case SALMON_SPAWN_EGG:
		case SHEEP_SPAWN_EGG:
		case SHULKER_SPAWN_EGG:
		case SILVERFISH_SPAWN_EGG:
		case SKELETON_HORSE_SPAWN_EGG:
		case SKELETON_SPAWN_EGG:
		case SLIME_SPAWN_EGG:
		case SPIDER_SPAWN_EGG:
		case SQUID_SPAWN_EGG:
		case STRAY_SPAWN_EGG:
		case STRIDER_SPAWN_EGG:
		case TRADER_LLAMA_SPAWN_EGG:
		case TROPICAL_FISH_SPAWN_EGG:
		case TURTLE_SPAWN_EGG:
		case VEX_SPAWN_EGG:
		case VILLAGER_SPAWN_EGG:
		case VINDICATOR_SPAWN_EGG:
		case WANDERING_TRADER_SPAWN_EGG:
		case WITCH_SPAWN_EGG:
		case WITHER_SKELETON_SPAWN_EGG:
		case WOLF_SPAWN_EGG:
		case ZOGLIN_SPAWN_EGG:
		case ZOMBIE_HORSE_SPAWN_EGG:
		case ZOMBIE_VILLAGER_SPAWN_EGG:
		case ZOMBIFIED_PIGLIN_SPAWN_EGG:
			return true;
		default:
			return false;
		}
	}

	public boolean isMossyCobblestone(Material type) {
		switch (type) {
		case MOSSY_COBBLESTONE:
		case MOSSY_COBBLESTONE_SLAB:
		case MOSSY_COBBLESTONE_STAIRS:
		case MOSSY_COBBLESTONE_WALL:
			return true;
		default:
			return false;
		}
	}

//	public boolean isInfestedBlock(Material type) {
//		switch (type) {
//		case INFESTED_CHISELED_STONE_BRICKS:
//		case INFESTED_COBBLESTONE:
//		case INFESTED_CRACKED_STONE_BRICKS:
//		case INFESTED_DEEPSLATE:
//		case INFESTED_MOSSY_STONE_BRICKS:
//		case INFESTED_STONE:
//		case INFESTED_STONE_BRICKS:
//			return true;
//		default:
//			return false;
//		}
//	}

	public boolean isMossyStoneBricks(Material type) {
		switch (type) {
		case INFESTED_MOSSY_STONE_BRICKS:
		case MOSSY_STONE_BRICK_SLAB:
		case MOSSY_STONE_BRICK_STAIRS:
		case MOSSY_STONE_BRICK_WALL:
		case MOSSY_STONE_BRICKS:
			return true;
		default:
			return false;
		}
	}

	public boolean hasMossySides(Material type) {
		return isMossyCobblestone(type) || isMossyStoneBricks(type);
	}

	public boolean isVine(Material type) {
		switch (type) {
		case CAVE_VINES:
		case CAVE_VINES_PLANT:
		case TWISTING_VINES:
		case VINE:
		case WEEPING_VINES:
			return true;
		default:
			return false;
		}
	}

	public boolean isNonEmptyBucket(Material type) {
		if (MaterialCategoryExtensionsKt.isBucketOfAquaticMob(type)) {
			return true;
		}
		switch (type) {
		case LAVA_BUCKET:
		case POWDER_SNOW_BUCKET:
		case WATER_BUCKET:
			return true;
		default:
			return false;
		}
	}

	public boolean isBucket(Material type) {
		return isNonEmptyBucket(type) || type == Material.BUCKET;
	}

	public boolean isDoubleFlower(Material type) {
		switch (type) {
		case LILAC:
		case PEONY:
		case ROSE_BUSH:
		case SUNFLOWER:
			return true;
		default:
			return false;
		}
	}

//	public boolean isUnstrippedOverworldLog(Material type) {
//		switch (type) {
//		case ACACIA_LOG:
//		case BIRCH_LOG:
//		case DARK_OAK_LOG:
//		case JUNGLE_LOG:
//		case OAK_LOG:
//		case SPRUCE_LOG:
//			return true;
//		default:
//			return false;
//		}
//	}

//	public boolean isStrippedOverworldLog(Material type) {
//		switch (type) {
//		case STRIPPED_ACACIA_LOG:
//		case STRIPPED_BIRCH_LOG:
//		case STRIPPED_DARK_OAK_LOG:
//		case STRIPPED_JUNGLE_LOG:
//		case STRIPPED_OAK_LOG:
//		case STRIPPED_SPRUCE_LOG:
//			return true;
//		default:
//			return false;
//		}
//	}

//	public boolean isUnstrippedOverworldWood(Material type) {
//		switch (type) {
//		case ACACIA_WOOD:
//		case BIRCH_WOOD:
//		case DARK_OAK_WOOD:
//		case JUNGLE_WOOD:
//		case OAK_WOOD:
//		case SPRUCE_WOOD:
//			return true;
//		default:
//			return false;
//		}
//	}

//	public boolean isStrippedOverworldWood(Material type) {
//		switch (type) {
//		case STRIPPED_ACACIA_WOOD:
//		case STRIPPED_BIRCH_WOOD:
//		case STRIPPED_DARK_OAK_WOOD:
//		case STRIPPED_JUNGLE_WOOD:
//		case STRIPPED_OAK_WOOD:
//		case STRIPPED_SPRUCE_WOOD:
//			return true;
//		default:
//			return false;
//		}
//	}

//	public boolean isUnstrippedNetherStem(Material type) {
//		switch (type) {
//		case CRIMSON_STEM:
//		case WARPED_STEM:
//			return true;
//		default:
//			return false;
//		}
//	}

//	public boolean isStrippedNetherStem(Material type) {
//		switch (type) {
//		case STRIPPED_CRIMSON_STEM:
//		case STRIPPED_WARPED_STEM:
//			return true;
//		default:
//			return false;
//		}
//	}

//	public boolean isUnstrippedNetherHyphae(Material type) {
//		switch (type) {
//		case CRIMSON_HYPHAE:
//		case WARPED_HYPHAE:
//			return true;
//		default:
//			return false;
//		}
//	}

//	public boolean isStrippedNetherHyphae(Material type) {
//		switch (type) {
//		case STRIPPED_CRIMSON_HYPHAE:
//		case STRIPPED_WARPED_HYPHAE:
//			return true;
//		default:
//			return false;
//		}
//	}

//	public boolean isStrippedOrUnstrippedOverworldLog(Material type) {
//		return isStrippedOverworldLog(type) || isUnstrippedOverworldLog(type);
//	}

//	public boolean isStrippedOrUnstrippedOverworldWood(Material type) {
//		return isStrippedOverworldWood(type) || isUnstrippedOverworldWood(type);
//	}

//	public boolean isStrippedOrUnstrippedNetherStem(Material type) {
//		return isStrippedNetherStem(type) || isUnstrippedNetherStem(type);
//	}

//	public boolean isStrippedOrUnstrippedNetherHyphae(Material type) {
//		return isStrippedNetherHyphae(type) || isUnstrippedNetherHyphae(type);
//	}

//	public boolean isStrippedOrUnstrippedLogOrStem(Material type) {
//		return isStrippedOrUnstrippedOverworldLog(type) || isStrippedOrUnstrippedNetherStem(type);
//	}

//	public boolean isStrippedOrUnstrippedWoodOrHyphae(Material type) {
//		return isStrippedOrUnstrippedOverworldLog(type) || isStrippedOrUnstrippedNetherStem(type);
//	}

//	public boolean isStrippedOrUnstrippedLogOrWoodOrStemOrHyphae(Material type) {
//		return isStrippedOrUnstrippedLogOrStem(type) || isStrippedOrUnstrippedWoodOrHyphae(type);
//	}

	public boolean isOverworldSapling_before_1_19(Material type) {
		switch (type) {
		case ACACIA_SAPLING:
		case BIRCH_SAPLING:
		case DARK_OAK_SAPLING:
		case JUNGLE_SAPLING:
		case OAK_SAPLING:
		case SPRUCE_SAPLING:
			return true;
		default:
			return false;
		}
	}

	public boolean isBoat(Material type) {
		switch (type) {
		case ACACIA_BOAT:
		case BIRCH_BOAT:
		case DARK_OAK_BOAT:
		case JUNGLE_BOAT:
		case MANGROVE_BOAT:
		case OAK_BOAT:
		case SPRUCE_BOAT:
			return true;
		default:
			return false;
		}
	}

	public boolean isLeaves_before_1_19(Material type) {
		switch (type) {
		case ACACIA_LEAVES:
		case AZALEA_LEAVES:
		case BIRCH_LEAVES:
		case DARK_OAK_LEAVES:
		case FLOWERING_AZALEA_LEAVES:
		case JUNGLE_LEAVES:
		case OAK_LEAVES:
		case SPRUCE_LEAVES:
			return true;
		default:
			return false;
		}
	}

	public boolean isPlanks_before_1_19(Material type) {
		switch (type) {
		case ACACIA_PLANKS:
		case BIRCH_PLANKS:
		case CRIMSON_PLANKS:
		case DARK_OAK_PLANKS:
		case JUNGLE_PLANKS:
		case MANGROVE_PLANKS:
		case OAK_PLANKS:
		case SPRUCE_PLANKS:
		case WARPED_PLANKS:
			return true;
		default:
			return false;
		}
	}

	public boolean isWoodenPlankSlab_before_1_19(Material type) {
		switch (type) {
		case ACACIA_SLAB:
		case BIRCH_SLAB:
		case CRIMSON_SLAB:
		case DARK_OAK_SLAB:
		case JUNGLE_SLAB:
		case MANGROVE_SLAB:
		case OAK_SLAB:
		case PETRIFIED_OAK_SLAB:
		case SPRUCE_SLAB:
		case WARPED_SLAB:
			return true;
		default:
			return false;
		}
	}

	public boolean isBlackstoneSlab_before_1_19(Material type) {
		switch (type) {
		case BLACKSTONE_SLAB:
		case POLISHED_BLACKSTONE_BRICK_SLAB:
		case POLISHED_BLACKSTONE_SLAB:
			return true;
		default:
			return false;
		}
	}

	public boolean isSandstoneSlab_before_1_19(Material type) {
		switch (type) {
		case CUT_RED_SANDSTONE_SLAB:
		case CUT_SANDSTONE_SLAB:
		case RED_SANDSTONE_SLAB:
		case SANDSTONE_SLAB:
		case SMOOTH_RED_SANDSTONE_SLAB:
		case SMOOTH_SANDSTONE_SLAB:
			return true;
		default:
			return false;
		}
	}

	public boolean isQuartzSlab_before_1_19(Material type) {
		switch (type) {
		case SMOOTH_QUARTZ_SLAB:
		case QUARTZ_SLAB:
			return true;
		default:
			return false;
		}
	}

	public boolean isStoneBrickSlab(Material type) {
		switch (type) {
		case MOSSY_STONE_BRICK_SLAB:
		case STONE_BRICK_SLAB:
		// case SUCRAFT_SNOWY_STONE_BRICK_SLAB:
		// case SUCRAFT_DIRTY_STONE_BRICK_SLAB:
		// case SUCRAFT_CRACKED_STONE_BRICK_SLAB:
			return true;
		default:
			return false;
		}
	}

	public boolean isCobblestoneSlab_before_1_19(Material type) {
		switch (type) {
		case COBBLESTONE_SLAB:
		case MOSSY_COBBLESTONE_SLAB:
			return true;
		default:
			return false;
		}
	}

	public boolean isPrismarineSlab_before_1_19(Material type) {
		switch (type) {
		case DARK_PRISMARINE_SLAB:
		case PRISMARINE_BRICK_SLAB:
		case PRISMARINE_SLAB:
			return true;
		default:
			return false;
		}
	}

	public boolean isNetherBrickSlab_before_1_19(Material type) {
		switch (type) {
		case NETHER_BRICK_SLAB:
		case RED_NETHER_BRICK_SLAB:
			return true;
		default:
			return false;
		}
	}

	public boolean isDeepslateSlab_before_1_19(Material type) {
		switch (type) {
		case COBBLED_DEEPSLATE_SLAB:
		case DEEPSLATE_BRICK_SLAB:
		case DEEPSLATE_TILE_SLAB:
		case POLISHED_DEEPSLATE_SLAB:
			return true;
		default:
			return false;
		}
	}

	public boolean isCopperSlab(Material type) {
		switch (type) {
		case CUT_COPPER_SLAB:
		case EXPOSED_CUT_COPPER_SLAB:
		case OXIDIZED_CUT_COPPER_SLAB:
		case WAXED_CUT_COPPER_SLAB:
		case WAXED_EXPOSED_CUT_COPPER_SLAB:
		case WAXED_OXIDIZED_CUT_COPPER_SLAB:
		case WAXED_WEATHERED_CUT_COPPER_SLAB:
		case WEATHERED_CUT_COPPER_SLAB:
			return true;
		default:
			return false;
		}
	}

	public boolean isNonWoodenSlab_before_1_19(Material type) {
		if (isBlackstoneSlab_before_1_19(type)) {
			return true;
		}
		if (isSandstoneSlab_before_1_19(type)) {
			return true;
		}
		if (isQuartzSlab_before_1_19(type)) {
			return true;
		}
		if (isStoneBrickSlab(type)) {
			return true;
		}
		if (isCobblestoneSlab_before_1_19(type)) {
			return true;
		}
		if (isPrismarineSlab_before_1_19(type)) {
			return true;
		}
		if (isNetherBrickSlab_before_1_19(type)) {
			return true;
		}
		if (isDeepslateSlab_before_1_19(type)) {
			return true;
		}
		if (isCopperSlab(type)) {
			return true;
		}
		switch (type) {
		case ANDESITE_SLAB:
		case BRICK_SLAB:
		case DIORITE_SLAB:
		case END_STONE_BRICK_SLAB:
		case GRANITE_SLAB:
		case POLISHED_ANDESITE_SLAB:
		case POLISHED_DIORITE_SLAB:
		case POLISHED_GRANITE_SLAB:
		case PURPUR_SLAB:
		case SMOOTH_STONE_SLAB:
		case STONE_SLAB:
			return true;
		default:
			return false;
		}
	}

	public boolean isSlab_before_1_19(Material type) {
		return isWoodenPlankSlab_before_1_19(type) || isNonWoodenSlab_before_1_19(type);
	}

	public boolean isHorseArmor(Material type) {
		switch (type) {
		case DIAMOND_HORSE_ARMOR:
		case GOLDEN_HORSE_ARMOR:
		case IRON_HORSE_ARMOR:
		case LEATHER_HORSE_ARMOR:
			return true;
		default:
			return false;
		}
	}

	public boolean isWoodenPlankStairs_before_1_19(Material type) {
		switch (type) {
		case ACACIA_STAIRS:
		case BIRCH_STAIRS:
		case CRIMSON_STAIRS:
		case DARK_OAK_STAIRS:
		case JUNGLE_STAIRS:
		case MANGROVE_STAIRS:
		case OAK_STAIRS:
		case SPRUCE_STAIRS:
		case WARPED_STAIRS:
			return true;
		default:
			return false;
		}
	}

	public boolean isBlackstoneStairs_before_1_19(Material type) {
		switch (type) {
		case BLACKSTONE_STAIRS:
		case POLISHED_BLACKSTONE_BRICK_STAIRS:
		case POLISHED_BLACKSTONE_STAIRS:
			return true;
		default:
			return false;
		}
	}

	@SuppressWarnings("deprecation")
	public boolean isSandstoneStairs_before_1_19(Material type) {
		switch (type) {
		case LEGACY_RED_SANDSTONE_STAIRS:
		case LEGACY_SANDSTONE_STAIRS:
		case SANDSTONE_STAIRS:
		case SMOOTH_RED_SANDSTONE_STAIRS:
		case SMOOTH_SANDSTONE_STAIRS:
		case RED_SANDSTONE_STAIRS:
			return true;
		default:
			return false;
		}
	}

	@SuppressWarnings("deprecation")
	public boolean isQuartzStairs_before_1_19(Material type) {
		switch (type) {
		case LEGACY_QUARTZ_STAIRS:
		case SMOOTH_QUARTZ_STAIRS:
		case QUARTZ_STAIRS:
			return true;
		default:
			return false;
		}
	}

	public boolean isStoneBrickStairs(Material type) {
		switch (type) {
		case MOSSY_STONE_BRICK_STAIRS:
		case STONE_BRICK_STAIRS:
		// case SUCRAFT_SNOWY_STONE_BRICK_STAIRS:
		// case SUCRAFT_DIRTY_STONE_BRICK_STAIRS:
		// case SUCRAFT_CRACKED_STONE_BRICK_STAIRS:
			return true;
		default:
			return false;
		}
	}

	@SuppressWarnings("deprecation")
	public boolean isCobblestoneStairs_before_1_19(Material type) {
		switch (type) {
		case COBBLESTONE_STAIRS:
		case LEGACY_COBBLESTONE_STAIRS:
		case MOSSY_COBBLESTONE_STAIRS:
			return true;
		default:
			return false;
		}
	}

	public boolean isPrismarineStairs_before_1_19(Material type) {
		switch (type) {
		case DARK_PRISMARINE_STAIRS:
		case PRISMARINE_BRICK_STAIRS:
		case PRISMARINE_STAIRS:
			return true;
		default:
			return false;
		}
	}

	@SuppressWarnings("deprecation")
	public boolean isNetherBrickStairs_before_1_19(Material type) {
		switch (type) {
		case LEGACY_NETHER_BRICK_STAIRS:
		case NETHER_BRICK_STAIRS:
		case RED_NETHER_BRICK_STAIRS:
			return true;
		default:
			return false;
		}
	}

	public boolean isDeepslateStairs_before_1_19(Material type) {
		switch (type) {
		case COBBLED_DEEPSLATE_STAIRS:
		case DEEPSLATE_BRICK_STAIRS:
		case DEEPSLATE_TILE_STAIRS:
		case POLISHED_DEEPSLATE_STAIRS:
			return true;
		default:
			return false;
		}
	}

	public boolean isCopperStairs(Material type) {
		switch (type) {
		case CUT_COPPER_STAIRS:
		case EXPOSED_CUT_COPPER_STAIRS:
		case OXIDIZED_CUT_COPPER_STAIRS:
		case WAXED_CUT_COPPER_STAIRS:
		case WAXED_EXPOSED_CUT_COPPER_STAIRS:
		case WAXED_OXIDIZED_CUT_COPPER_STAIRS:
		case WAXED_WEATHERED_CUT_COPPER_STAIRS:
		case WEATHERED_CUT_COPPER_STAIRS:
			return true;
		default:
			return false;
		}
	}

	public boolean isNonWoodenStairs_before_1_19(Material type) {
		if (isBlackstoneStairs_before_1_19(type)) {
			return true;
		}
		if (isSandstoneStairs_before_1_19(type)) {
			return true;
		}
		if (isQuartzStairs_before_1_19(type)) {
			return true;
		}
		if (isStoneBrickStairs(type)) {
			return true;
		}
		if (isCobblestoneStairs_before_1_19(type)) {
			return true;
		}
		if (isPrismarineStairs_before_1_19(type)) {
			return true;
		}
		if (isNetherBrickStairs_before_1_19(type)) {
			return true;
		}
		if (isDeepslateStairs_before_1_19(type)) {
			return true;
		}
		if (isCopperStairs(type)) {
			return true;
		}
		switch (type) {
		case ANDESITE_STAIRS:
		case BRICK_STAIRS:
		case DIORITE_STAIRS:
		case END_STONE_BRICK_STAIRS:
		case GRANITE_STAIRS:
		case POLISHED_ANDESITE_STAIRS:
		case POLISHED_DIORITE_STAIRS:
		case POLISHED_GRANITE_STAIRS:
		case PURPUR_STAIRS:
		case STONE_STAIRS:
			return true;
		default:
			return false;
		}
	}

	public boolean isStairs_before_1_19(Material type) {
		return isWoodenPlankStairs_before_1_19(type) || isNonWoodenStairs_before_1_19(type);
	}

	public boolean isWoodenTrapdoor(Material type) {
		switch (type) {
		case ACACIA_TRAPDOOR:
		case BIRCH_TRAPDOOR:
		case CRIMSON_TRAPDOOR:
		case DARK_OAK_TRAPDOOR:
		case JUNGLE_TRAPDOOR:
		case MANGROVE_TRAPDOOR:
		case OAK_TRAPDOOR:
		case SPRUCE_TRAPDOOR:
		case WARPED_TRAPDOOR:
			return true;
		default:
			return false;
		}
	}

	public boolean isTrapdoor(Material type) {
		return isWoodenTrapdoor(type) || type == Material.IRON_TRAPDOOR;
	}

	public boolean isWoodenDoor(Material type) {
		switch (type) {
		case ACACIA_DOOR:
		case BIRCH_DOOR:
		case CRIMSON_DOOR:
		case DARK_OAK_DOOR:
		case JUNGLE_DOOR:
		case MANGROVE_DOOR:
		case OAK_DOOR:
		case SPRUCE_DOOR:
		case WARPED_DOOR:
			return true;
		default:
			return false;
		}
	}

	public boolean isDoor(Material type) {
		return isWoodenDoor(type) || type == Material.IRON_DOOR;
	}

	public boolean isWoodenButton(Material type) {
		switch (type) {
		case ACACIA_BUTTON:
		case BIRCH_BUTTON:
		case CRIMSON_BUTTON:
		case DARK_OAK_BUTTON:
		case JUNGLE_BUTTON:
		case MANGROVE_BUTTON:
		case OAK_BUTTON:
		case SPRUCE_BUTTON:
		case WARPED_BUTTON:
			return true;
		default:
			return false;
		}
	}

	public boolean isStoneButton(Material type) {
		switch (type) {
		case STONE_BUTTON:
		case POLISHED_BLACKSTONE_BUTTON:
			return true;
		default:
			return false;
		}
	}

	public boolean isButton(Material type) {
		return isWoodenButton(type) || isStoneButton(type);
	}

	public boolean isWoodenPressurePlate(Material type) {
		switch (type) {
		case ACACIA_PRESSURE_PLATE:
		case BIRCH_PRESSURE_PLATE:
		case CRIMSON_PRESSURE_PLATE:
		case DARK_OAK_PRESSURE_PLATE:
		case JUNGLE_PRESSURE_PLATE:
		case MANGROVE_PRESSURE_PLATE:
		case OAK_PRESSURE_PLATE:
		case SPRUCE_PRESSURE_PLATE:
		case WARPED_PRESSURE_PLATE:
			return true;
		default:
			return false;
		}
	}

	public boolean isStonePressurePlate(Material type) {
		switch (type) {
		case STONE_PRESSURE_PLATE:
		case POLISHED_BLACKSTONE_PRESSURE_PLATE:
			return true;
		default:
			return false;
		}
	}

	public boolean isWeightedPressurePlate(Material type) {
		switch (type) {
		case LIGHT_WEIGHTED_PRESSURE_PLATE:
		case HEAVY_WEIGHTED_PRESSURE_PLATE:
			return true;
		default:
			return false;
		}
	}

	public boolean isPressurePlate(Material type) {
		return isWoodenPressurePlate(type) || isStonePressurePlate(type) || isWeightedPressurePlate(type);
	}

	public boolean isFenceGate(Material type) {
		switch (type) {
		case ACACIA_FENCE_GATE:
		case BIRCH_FENCE_GATE:
		case CRIMSON_FENCE_GATE:
		case DARK_OAK_FENCE_GATE:
		case JUNGLE_FENCE_GATE:
		case MANGROVE_FENCE_GATE:
		case OAK_FENCE_GATE:
		case SPRUCE_FENCE_GATE:
		case WARPED_FENCE_GATE:
			return true;
		default:
			return false;
		}
	}

	public boolean isWoodenFence(Material type) {
		switch (type) {
		case ACACIA_FENCE:
		case BIRCH_FENCE:
		case CRIMSON_FENCE:
		case DARK_OAK_FENCE:
		case JUNGLE_FENCE:
		case MANGROVE_FENCE:
		case OAK_FENCE:
		case SPRUCE_FENCE:
		case WARPED_FENCE:
			return true;
		default:
			return false;
		}
	}

	public boolean isFence(Material type) {
		return isWoodenFence(type) || type == Material.NETHER_BRICK_FENCE;
	}

	public boolean isWallSign(Material type) {
		switch (type) {
		case ACACIA_WALL_SIGN:
		case BIRCH_WALL_SIGN:
		case CRIMSON_WALL_SIGN:
		case DARK_OAK_WALL_SIGN:
		case JUNGLE_WALL_SIGN:
		case MANGROVE_WALL_SIGN:
		case OAK_WALL_SIGN:
		case SPRUCE_WALL_SIGN:
		case WARPED_WALL_SIGN:
			return true;
		default:
			return false;
		}
	}

	public boolean isStandingSign(Material type) {
		switch (type) {
		case ACACIA_SIGN:
		case BIRCH_SIGN:
		case CRIMSON_SIGN:
		case DARK_OAK_SIGN:
		case JUNGLE_SIGN:
		case MANGROVE_SIGN:
		case OAK_SIGN:
		case SPRUCE_SIGN:
		case WARPED_SIGN:
			return true;
		default:
			return false;
		}
	}

	public boolean isStandingOrWallSign(Material type) {
		return isStandingSign(type) || isWallSign(type);
	}

	public boolean isAnvil(Material type) {
		switch (type) {
		case ANVIL:
		case CHIPPED_ANVIL:
		case DAMAGED_ANVIL:
			return true;
		default:
			return false;
		}
	}

	public boolean isAmethystBlock(Material type) {
		switch (type) {
		case AMETHYST_BLOCK:
		case BUDDING_AMETHYST:
			return true;
		default:
			return false;
		}
	}

	public boolean isWallBanner(Material type) {
		switch (type) {
		case BLACK_WALL_BANNER:
		case BLUE_WALL_BANNER:
		case BROWN_WALL_BANNER:
		case CYAN_WALL_BANNER:
		case GRAY_WALL_BANNER:
		case GREEN_WALL_BANNER:
		case LIGHT_BLUE_WALL_BANNER:
		case LIGHT_GRAY_WALL_BANNER:
		case LIME_WALL_BANNER:
		case MAGENTA_WALL_BANNER:
		case ORANGE_WALL_BANNER:
		case PINK_WALL_BANNER:
		case PURPLE_WALL_BANNER:
		case RED_WALL_BANNER:
		case WHITE_WALL_BANNER:
		case YELLOW_WALL_BANNER:
			return true;
		default:
			return false;
		}
	}

	public boolean isStandingBanner(Material type) {
		switch (type) {
		case BLACK_BANNER:
		case BLUE_BANNER:
		case BROWN_BANNER:
		case CYAN_BANNER:
		case GRAY_BANNER:
		case GREEN_BANNER:
		case LIGHT_BLUE_BANNER:
		case LIGHT_GRAY_BANNER:
		case LIME_BANNER:
		case MAGENTA_BANNER:
		case ORANGE_BANNER:
		case PINK_BANNER:
		case PURPLE_BANNER:
		case RED_BANNER:
		case WHITE_BANNER:
		case YELLOW_BANNER:
			return true;
		default:
			return false;
		}
	}

	public boolean isStainedGlass(Material type) {
		switch (type) {
		case BLACK_STAINED_GLASS:
		case BLUE_STAINED_GLASS:
		case BROWN_STAINED_GLASS:
		case CYAN_STAINED_GLASS:
		case GRAY_STAINED_GLASS:
		case GREEN_STAINED_GLASS:
		case LIGHT_BLUE_STAINED_GLASS:
		case LIGHT_GRAY_STAINED_GLASS:
		case LIME_STAINED_GLASS:
		case MAGENTA_STAINED_GLASS:
		case ORANGE_STAINED_GLASS:
		case PINK_STAINED_GLASS:
		case PURPLE_STAINED_GLASS:
		case RED_STAINED_GLASS:
		case WHITE_STAINED_GLASS:
		case YELLOW_STAINED_GLASS:
			return true;
		default:
			return false;
		}
	}

	public boolean isStainedOrRegularGlass(Material type) {
		return isStainedGlass(type) || type == Material.GLASS;
	}

	public boolean isStainedOrTintedOrRegularGlass(Material type) {
		return isStainedOrRegularGlass(type) || type == Material.TINTED_GLASS;
	}

	public boolean isStainedGlassPane(Material type) {
		switch (type) {
		case BLACK_STAINED_GLASS_PANE:
		case BLUE_STAINED_GLASS_PANE:
		case BROWN_STAINED_GLASS_PANE:
		case CYAN_STAINED_GLASS_PANE:
		case GRAY_STAINED_GLASS_PANE:
		case GREEN_STAINED_GLASS_PANE:
		case LIGHT_BLUE_STAINED_GLASS_PANE:
		case LIGHT_GRAY_STAINED_GLASS_PANE:
		case LIME_STAINED_GLASS_PANE:
		case MAGENTA_STAINED_GLASS_PANE:
		case ORANGE_STAINED_GLASS_PANE:
		case PINK_STAINED_GLASS_PANE:
		case PURPLE_STAINED_GLASS_PANE:
		case RED_STAINED_GLASS_PANE:
		case WHITE_STAINED_GLASS_PANE:
		case YELLOW_STAINED_GLASS_PANE:
			return true;
		default:
			return false;
		}
	}

	public boolean isStainedOrRegularGlassPane(Material type) {
		return isStainedGlassPane(type) || type == Material.GLASS_PANE;
	}

	public boolean isStandingOrWallBanner(Material type) {
		return isStandingBanner(type) || isWallBanner(type);
	}

	public boolean isMushroomBlock_before_1_19(Material type) {
		switch (type) {
		case BROWN_MUSHROOM_BLOCK:
		case RED_MUSHROOM_BLOCK:
			return true;
		default:
			return false;
		}
	}

	public boolean isMushroomBlockOrStem_before_1_19(Material type) {
		return isMushroomBlock_before_1_19(type) || type == Material.MUSHROOM_STEM;
	}

	public boolean isAliveCoral_before_1_19(Material type) {
		switch (type) {
		case BRAIN_CORAL:
		case BUBBLE_CORAL:
		case FIRE_CORAL:
		case HORN_CORAL:
		case TUBE_CORAL:
			return true;
		default:
			return false;
		}
	}

	public boolean isDeadCoral_before_1_19(Material type) {
		switch (type) {
		case DEAD_BRAIN_CORAL:
		case DEAD_BUBBLE_CORAL:
		case DEAD_FIRE_CORAL:
		case DEAD_HORN_CORAL:
		case DEAD_TUBE_CORAL:
			return true;
		default:
			return false;
		}
	}

	public boolean isAliveOrDeadCoral_before_1_19(Material type) {
		return isAliveCoral_before_1_19(type) || isDeadCoral_before_1_19(type);
	}

	public boolean isAliveCoralBlock_before_1_19(Material type) {
		switch (type) {
		case BRAIN_CORAL_BLOCK:
		case BUBBLE_CORAL_BLOCK:
		case FIRE_CORAL_BLOCK:
		case HORN_CORAL_BLOCK:
		case TUBE_CORAL_BLOCK:
			return true;
		default:
			return false;
		}
	}

	public boolean isDeadCoralBlock_before_1_19(Material type) {
		switch (type) {
		case DEAD_BRAIN_CORAL_BLOCK:
		case DEAD_BUBBLE_CORAL_BLOCK:
		case DEAD_FIRE_CORAL_BLOCK:
		case DEAD_HORN_CORAL_BLOCK:
		case DEAD_TUBE_CORAL_BLOCK:
			return true;
		default:
			return false;
		}
	}

	public boolean isAliveOrDeadCoralBlock_before_1_19(Material type) {
		return isAliveCoralBlock_before_1_19(type) || isDeadCoralBlock_before_1_19(type);
	}

	public boolean isAliveCoralNonWallFan_before_1_19(Material type) {
		switch (type) {
		case BRAIN_CORAL_FAN:
		case BUBBLE_CORAL_FAN:
		case FIRE_CORAL_FAN:
		case HORN_CORAL_FAN:
		case TUBE_CORAL_FAN:
			return true;
		default:
			return false;
		}
	}

	public boolean isDeadCoralNonWallFan_before_1_19(Material type) {
		switch (type) {
		case DEAD_BRAIN_CORAL_FAN:
		case DEAD_BUBBLE_CORAL_FAN:
		case DEAD_FIRE_CORAL_FAN:
		case DEAD_HORN_CORAL_FAN:
		case DEAD_TUBE_CORAL_FAN:
			return true;
		default:
			return false;
		}
	}

	public boolean isAliveOrDeadCoralNonWallFan_before_1_19(Material type) {
		return isAliveCoralNonWallFan_before_1_19(type) || isDeadCoralNonWallFan_before_1_19(type);
	}

	public boolean isAliveCoralWallFan_before_1_19(Material type) {
		switch (type) {
		case BRAIN_CORAL_WALL_FAN:
		case BUBBLE_CORAL_WALL_FAN:
		case FIRE_CORAL_WALL_FAN:
		case HORN_CORAL_WALL_FAN:
		case TUBE_CORAL_WALL_FAN:
			return true;
		default:
			return false;
		}
	}

	public boolean isDeadCoralWallFan_before_1_19(Material type) {
		switch (type) {
		case DEAD_BRAIN_CORAL_WALL_FAN:
		case DEAD_BUBBLE_CORAL_WALL_FAN:
		case DEAD_FIRE_CORAL_WALL_FAN:
		case DEAD_HORN_CORAL_WALL_FAN:
		case DEAD_TUBE_CORAL_WALL_FAN:
			return true;
		default:
			return false;
		}
	}

	public boolean isAliveOrDeadCoralWallFan_before_1_19(Material type) {
		return isAliveCoralWallFan_before_1_19(type) || isDeadCoralWallFan_before_1_19(type);
	}

	public boolean isCampfire(Material type) {
		switch (type) {
		case CAMPFIRE:
		case SOUL_CAMPFIRE:
			return true;
		default:
			return false;
		}
	}

	public boolean isWallTorch_before_1_19(Material type) {
		switch (type) {
		case REDSTONE_WALL_TORCH:
		case SOUL_WALL_TORCH:
		case WALL_TORCH:
			return true;
		default:
			return false;
		}
	}

	public boolean isStandingTorch_before_1_19(Material type) {
		switch (type) {
		case REDSTONE_TORCH:
		case SOUL_TORCH:
		case TORCH:
			return true;
		default:
			return false;
		}
	}

	public boolean isStandingOrWallTorch_before_1_19(Material type) {
		return isStandingTorch_before_1_19(type) || isWallTorch_before_1_19(type);
	}

	public boolean isLantern_before_1_19(Material type) {
		switch (type) {
		case LANTERN:
		case SOUL_LANTERN:
			return true;
		default:
			return false;
		}
	}

	public boolean isItemframe_before_1_19(Material type) {
		switch (type) {
		case GLOW_ITEM_FRAME:
		case ITEM_FRAME:
			return true;
		default:
			return false;
		}
	}

	public boolean isBlackstoneWall_before_1_19(Material type) {
		switch (type) {
		case BLACKSTONE_WALL:
		case POLISHED_BLACKSTONE_BRICK_WALL:
		case POLISHED_BLACKSTONE_WALL:
			return true;
		default:
			return false;
		}
	}

	public boolean isSandstoneWall_before_1_19(Material type) {
		switch (type) {
		case RED_SANDSTONE_WALL:
		case SANDSTONE_WALL:
			return true;
		default:
			return false;
		}
	}

	public boolean isStoneBrickWall_before_1_19(Material type) {
		switch (type) {
		case MOSSY_STONE_BRICK_WALL:
		case STONE_BRICK_WALL:
			return true;
		default:
			return false;
		}
	}

	public boolean isCobblestoneWall_before_1_19(Material type) {
		switch (type) {
		case COBBLESTONE_WALL:
		case MOSSY_COBBLESTONE_WALL:
			return true;
		default:
			return false;
		}
	}

	public boolean isNetherBrickWall_before_1_19(Material type) {
		switch (type) {
		case NETHER_BRICK_WALL:
		case RED_NETHER_BRICK_WALL:
			return true;
		default:
			return false;
		}
	}

	public boolean isDeepslateWall_before_1_19(Material type) {
		switch (type) {
		case COBBLED_DEEPSLATE_WALL:
		case DEEPSLATE_BRICK_WALL:
		case DEEPSLATE_TILE_WALL:
		case POLISHED_DEEPSLATE_WALL:
			return true;
		default:
			return false;
		}
	}

	public boolean isWall_before_1_19(Material type) {
		if (isBlackstoneWall_before_1_19(type)) {
			return true;
		}
		if (isSandstoneWall_before_1_19(type)) {
			return true;
		}
		if (isStoneBrickWall_before_1_19(type)) {
			return true;
		}
		if (isCobblestoneWall_before_1_19(type)) {
			return true;
		}
		if (isNetherBrickWall_before_1_19(type)) {
			return true;
		}
		if (isDeepslateWall_before_1_19(type)) {
			return true;
		}
		switch (type) {
		case ANDESITE_WALL:
		case BRICK_WALL:
		case DIORITE_WALL:
		case END_STONE_BRICK_WALL:
		case GRANITE_WALL:
		case PRISMARINE_WALL:
			return true;
		default:
			return false;
		}
	}

	public boolean isRail_before_1_19(Material type) {
		switch (type) {
		case ACTIVATOR_RAIL:
		case DETECTOR_RAIL:
		case POWERED_RAIL:
		case RAIL:
			return true;
		default:
			return false;
		}
	}

	/*
	public boolean isDirtWithCover(Material type) {
		switch (type) {
		case GRASS_BLOCK:
		case MYCELIUM:
		case PODZOL:
			return true;
		default:
			return false;
		}
	}
	*/

	public boolean isMusicDisc_before_1_19(Material type) {
		switch (type) {
		case MUSIC_DISC_11:
		case MUSIC_DISC_13:
		case MUSIC_DISC_BLOCKS:
		case MUSIC_DISC_CAT:
		case MUSIC_DISC_CHIRP:
		case MUSIC_DISC_FAR:
		case MUSIC_DISC_MALL:
		case MUSIC_DISC_MELLOHI:
		case MUSIC_DISC_PIGSTEP:
		case MUSIC_DISC_STAL:
		case MUSIC_DISC_STRAD:
		case MUSIC_DISC_WAIT:
		case MUSIC_DISC_WARD:
			return true;
		default:
			return false;
		}
	}

	public boolean isHelmet(Material type) {
		switch (type) {
		case LEATHER_HELMET:
		case IRON_HELMET:
		case CHAINMAIL_HELMET:
		case GOLDEN_HELMET:
		case DIAMOND_HELMET:
		case NETHERITE_HELMET:
		case TURTLE_HELMET:
			return true;
		default:
			return false;
		}
	}

	public boolean isNonElytraChestplate(Material type) {
		switch (type) {
		case LEATHER_CHESTPLATE:
		case IRON_CHESTPLATE:
		case CHAINMAIL_CHESTPLATE:
		case GOLDEN_CHESTPLATE:
		case DIAMOND_CHESTPLATE:
		case NETHERITE_CHESTPLATE:
			return true;
		default:
			return false;
		}
	}

	public boolean isChestplate(Material type) {
		return isNonElytraChestplate(type) || type == Material.ELYTRA;
	}

	public boolean isLeggings(Material type) {
		switch (type) {
		case LEATHER_LEGGINGS:
		case IRON_LEGGINGS:
		case CHAINMAIL_LEGGINGS:
		case GOLDEN_LEGGINGS:
		case DIAMOND_LEGGINGS:
		case NETHERITE_LEGGINGS:
			return true;
		default:
			return false;
		}
	}

	public boolean isBoots(Material type) {
		switch (type) {
		case LEATHER_BOOTS:
		case IRON_BOOTS:
		case CHAINMAIL_BOOTS:
		case GOLDEN_BOOTS:
		case DIAMOND_BOOTS:
		case NETHERITE_BOOTS:
			return true;
		default:
			return false;
		}
	}

	public boolean isArmor(Material type) {
		return isHelmet(type) || isChestplate(type) || isLeggings(type) || isBoots(type) || MaterialCategoryExtensionsKt.isGroundOrWallHead(type);
	}

	public boolean isSword(Material type) {
		switch (type) {
		case WOODEN_SWORD:
		case STONE_SWORD:
		case IRON_SWORD:
		case GOLDEN_SWORD:
		case DIAMOND_SWORD:
		case NETHERITE_SWORD:
			return true;
		default:
			return false;
		}
	}

	public boolean isHoe(Material type) {
		switch (type) {
		case WOODEN_HOE:
		case STONE_HOE:
		case IRON_HOE:
		case GOLDEN_HOE:
		case DIAMOND_HOE:
		case NETHERITE_HOE:
			return true;
		default:
			return false;
		}
	}

	public boolean isAxe(Material type) {
		switch (type) {
		case WOODEN_AXE:
		case STONE_AXE:
		case IRON_AXE:
		case GOLDEN_AXE:
		case DIAMOND_AXE:
		case NETHERITE_AXE:
			return true;
		default:
			return false;
		}
	}

	public boolean isPickaxe(Material type) {
		switch (type) {
		case WOODEN_PICKAXE:
		case STONE_PICKAXE:
		case IRON_PICKAXE:
		case GOLDEN_PICKAXE:
		case DIAMOND_PICKAXE:
		case NETHERITE_PICKAXE:
			return true;
		default:
			return false;
		}
	}

	public boolean isShovel(Material type) {
		switch (type) {
		case WOODEN_SHOVEL:
		case STONE_SHOVEL:
		case IRON_SHOVEL:
		case GOLDEN_SHOVEL:
		case DIAMOND_SHOVEL:
		case NETHERITE_SHOVEL:
			return true;
		default:
			return false;
		}
	}

	public boolean isBowOrCrossbow(Material type) {
		switch (type) {
		case BOW:
		case CROSSBOW:
			return true;
		default:
			return false;
		}
	}

	public boolean isMainHandWeapon(Material type) {
		return isSword(type) || isHoe(type) || isAxe(type) || isPickaxe(type) || isShovel(type) || isBowOrCrossbow(type) || type == Material.TRIDENT;
	}

	public boolean isOffHandCombatItem(Material type) {
		return type == Material.SHIELD || type == Material.TOTEM_OF_UNDYING;
	}

}
