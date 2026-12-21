package nl.martijnmuijsers.minecraft.protectnonblockthings.entity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import io.papermc.paper.datacomponent.DataComponentTypes;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Banner;
import org.bukkit.block.BlockState;
import org.bukkit.block.Container;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.block.EntityBlockStorage;
import org.bukkit.block.Skull;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.event.entity.EntityCombustEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.entity.EntityDropItemEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.ItemDespawnEvent;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.event.inventory.InventoryPickupItemEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerItemBreakEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BannerMeta;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.inventory.meta.BundleMeta;
import org.bukkit.inventory.meta.CompassMeta;
import org.bukkit.inventory.meta.CrossbowMeta;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.FireworkEffectMeta;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.KnowledgeBookMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.MapMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.inventory.meta.SuspiciousStewMeta;
import org.bukkit.inventory.meta.TropicalFishBucketMeta;
import org.bukkit.potion.PotionData;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.sucraft.common.itemstack.ItemStackNBTExtensionsKt;
import org.sucraft.common.itemstack.material.MaterialCategoryExtensionsKt;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import nl.martijnmuijsers.minecraft.protectnonblockthings.main.MartijnsProtectNonBlockThingsPlugin;
import nl.martijnmuijsers.minecraft.protectnonblockthings.player.permission.MartijnsProtectNonBlockThingsPermission;
import nl.martijnmuijsers.util.minecraft.block.BlockCoordinates;
import nl.martijnmuijsers.util.minecraft.bukkit.SchedulerUtils;
import nl.martijnmuijsers.util.minecraft.entity.EntityUtils;
import nl.martijnmuijsers.util.minecraft.item.ItemUtils;
import nl.martijnmuijsers.util.minecraft.item.MaterialGroups;
import nl.martijnmuijsers.util.minecraft.item.unusable.UnusableItemManager;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.persistent_data.PersistentDataUtils;
import org.sucraft.sushi.gamecontent.block.SuCraftBlocks;

public class ItemListener implements Listener {

	private static ItemListener instance;
	public static ItemListener instance() {
		if (instance == null) {
			instance = new ItemListener();
		}
		return instance;
	}

	public static final long teleportAntiLoseItemsBackMillis = 1000L * 60; // 1 minute
	public static final int yDifferenceForItemToCountAsInVoid = 2;
	// Must be lower than 157 when assuming a maximum vertical speed of 0.4 blocks/tick and destroying of items at y = -64 (and falling starting at y = 0)
	// For 1.17 update: falling distance could be from y = -64, if assuming destroying of items still starts close to y = -64 then the difference may be very small, if we assume the difference is around 14 we need to have less buckets than 30, and if we count in that we only count from being 5 below the build limit, we only have a difference of 9, which would require less than 20 buckets
	public static final int antiLoseDroppedItemUUIDsBuckets = 15;

	public static Logger logger;

	public final NamespacedKey wasItemPickedUpPersistentDataNamespacedKey = MartijnsProtectNonBlockThingsPlugin.instance().getNamespacedKey("picked_up");

	public final NamespacedKey originalDropTimestampPersistentDataNamespacedKey = MartijnsProtectNonBlockThingsPlugin.instance().getNamespacedKey("original_drop_timestamp");

	private final @NotNull List<Set<@NotNull UUID>> antiLoseDroppedItemUUIDs;
	private final @NotNull Map<UUID, Integer> antiLoseDroppedItemUUIDsBucketIndexMap = new HashMap<>();
	private int antiLoseDroppedItemUUIDsCurrentBucketIndex = 0;

	private ItemListener() {
		logger = new Logger(MartijnsProtectNonBlockThingsPlugin.instance(), "Item listener");
		logger.info(Logger.initializingText);
		logger.info("Creating anti-lose dropped item buckets...");
		antiLoseDroppedItemUUIDs = new ArrayList<>(antiLoseDroppedItemUUIDsBuckets);
		for (int i = 0; i < antiLoseDroppedItemUUIDsBuckets; i++) {
			antiLoseDroppedItemUUIDs.add(new HashSet<>());
		}
		logger.info(Logger.registeringEventsText);
		MartijnsProtectNonBlockThingsPlugin.instance().registerEvents(this);
		logger.info(Logger.schedulingTasksText);
		Bukkit.getScheduler().runTaskTimer(MartijnsProtectNonBlockThingsPlugin.instance(), this::checkAntiLoseItems, 1L, 1L);
	}

	@RequiredArgsConstructor@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)@Getter@Accessors(fluent = true)
	public static enum ItemClass {

		ILLEGAL(true, false, false, true, true, true, true, true, false, false, false, false),
		NON_ILLEGAL_AIR(true, false, false, true, true, true, true, true, false, false, false, false),
		WITH_NON_EMPTY_INVENTORY(false, true, false/*(not applicable)*/, true, true, true, true, true, true, true, true, true), // Cannot be returned by getBasicByType
		WITH_NON_EMPTY_ENTITY_STORAGE(false, true, false/*(not applicable)*/, true, true, true, true, true, true, true, true, true), // Cannot be returned by getBasicByType
		WITH_NON_EMPTY_DATA(false, true, false/*(not applicable)*/, true, true, true, true, true, true, true, false, true), // Cannot be returned by getBasicByType
		NAMED(false, true, false/*(not applicable)*/, true, true, true, true, true, true, true, false, true), // Cannot be returned by getBasicByType
		ENCHANTED(false, true, false/*(not applicable)*/, true, true, true, true, true, true, false, false, true), // Cannot be returned by getBasicByType
		RARE(false, true, true, true, true, true, true, true, true, true, true, true),
		VERY_VALUABLE(false, true, true, true, true, true, true, true, true, true, true, true),
		QUITE_VALUABLE(false, true, false, false, false, false, false, true, false, false, false, false),
		GENERIC(false, false, false, false, false, false, false, false, false, false, false, false);

		boolean isNeverProtectedFromDamage;
		boolean isProtectedFromAllNonVoidDamage;
		boolean arePlayersNotifiedWhenDropped; // Only applicable to basic types // TODO Not implemented yet!
		boolean isLoggedToConsoleWhenDroppedByEntity;
		boolean isLoggedToConsoleWhenDroppedByBlock;
		boolean isLoggedToConsoleWhenPickedUpFromEntityDrop;
		boolean isLoggedToConsoleWhenPickedUpFromOtherSpawnCause;
		boolean isLoggedToConsoleWhenDestroyed;
		boolean doesPlayerGetBackFromPossiblyUnintendedDamageCauses;
		boolean doesPlayerGetBackFromDespawning;
		boolean neverDespawns;
		boolean canPlayerGetBackAfterDestroying; // TODO Not implemented yet!

        private static Set<Material> alsoQuiteValuable;
        private static Set<Material> getAlsoQuiteValuable() {
            if (alsoQuiteValuable == null) {
                alsoQuiteValuable = Stream.of(
                    SuCraftBlocks.CRYING_OBSIDIAN.stairs(),
                    SuCraftBlocks.CRYING_OBSIDIAN.slab(),
                    SuCraftBlocks.CRYING_OBSIDIAN.wall(),
                    SuCraftBlocks.OBSIDIAN.stairs(),
                    SuCraftBlocks.OBSIDIAN.slab(),
                    SuCraftBlocks.OBSIDIAN.wall(),
                    SuCraftBlocks.RAW_COPPER_BLOCK.stairs(),
                    SuCraftBlocks.RAW_COPPER_BLOCK.slab(),
                    SuCraftBlocks.RAW_COPPER_BLOCK.wall(),
                    SuCraftBlocks.RAW_GOLD_BLOCK.stairs(),
                    SuCraftBlocks.RAW_GOLD_BLOCK.slab(),
                    SuCraftBlocks.RAW_GOLD_BLOCK.wall(),
                    SuCraftBlocks.RAW_IRON_BLOCK.stairs(),
                    SuCraftBlocks.RAW_IRON_BLOCK.slab(),
                    SuCraftBlocks.RAW_IRON_BLOCK.wall()
                ).map(item -> Objects.requireNonNull(item.asMaterial())).collect(Collectors.toSet());
            }
            return alsoQuiteValuable;
        }

		// TODO MUST POTENTIALLY BE UPDATED EVERY VERSION
		public static @NotNull ItemClass getBasicByType(@NotNull Material type) {

			if (MaterialCategoryExtensionsKt.isNotMeantToBeOwnedByPlayers(type)) {
				return ILLEGAL;
			}

			if (type.isAir()) {
				return NON_ILLEGAL_AIR;
			}

			if (MaterialCategoryExtensionsKt.isSpawnEgg(type)) {
				return ItemClass.RARE;
			}
			switch (type) {
			case BEDROCK:
			case END_PORTAL_FRAME:
			case KNOWLEDGE_BOOK:
			case PETRIFIED_OAK_SLAB:
			case SPAWNER:
				return ItemClass.RARE;
			default:
				break;
			}

			if (MaterialCategoryExtensionsKt.isBannerPattern(type)) {
				return ItemClass.VERY_VALUABLE;
			}
			if (type.asItemType().hasDefaultData(DataComponentTypes.JUKEBOX_PLAYABLE)) {
				return ItemClass.VERY_VALUABLE;
			}
			if (MaterialCategoryExtensionsKt.isGroundOrWallHead(type)) {
				switch (type) {
				case PLAYER_HEAD:
				case PLAYER_WALL_HEAD:
					return ItemClass.QUITE_VALUABLE;
				default:
					return ItemClass.VERY_VALUABLE;
				}
			}
			if (MaterialCategoryExtensionsKt.isUncoloredOrColoredShulkerBox(type)) {
				return ItemClass.QUITE_VALUABLE;
			}
			if (MaterialCategoryExtensionsKt.isBucketOfAquaticMob(type)) {
				return ItemClass.QUITE_VALUABLE;
			}
			if (MaterialCategoryExtensionsKt.isUncoloredOrColoredCandle(type)) {
				return ItemClass.QUITE_VALUABLE;
			}
			if (MaterialCategoryExtensionsKt.isGrowingOrGrownAmethystCluster(type)) {
				return ItemClass.QUITE_VALUABLE;
			}
			if (MaterialCategoryExtensionsKt.isOre(type)) {
				if (type == Material.ANCIENT_DEBRIS) {
					return ItemClass.VERY_VALUABLE;
				}
				return ItemClass.QUITE_VALUABLE;
			}
			if (MaterialCategoryExtensionsKt.isNonRawMetalBlock(type)) {
				if (type == Material.DIAMOND_BLOCK || type == SuCraftBlocks.DIAMOND_BLOCK.stairs().asMaterial() || type == SuCraftBlocks.DIAMOND_BLOCK.slab().asMaterial() || type == SuCraftBlocks.DIAMOND_BLOCK.wall().asMaterial() || type == Material.NETHERITE_BLOCK || type == SuCraftBlocks.NETHERITE_BLOCK.stairs().asMaterial() || type == SuCraftBlocks.NETHERITE_BLOCK.slab().asMaterial() || type == SuCraftBlocks.NETHERITE_BLOCK.wall().asMaterial()) {
					return ItemClass.VERY_VALUABLE;
				}
				return ItemClass.QUITE_VALUABLE;
			}
			if (type == Material.REDSTONE_BLOCK || type == Material.LAPIS_BLOCK || type == SuCraftBlocks.LAPIS_BLOCK.stairs().asMaterial() || type == SuCraftBlocks.LAPIS_BLOCK.slab().asMaterial()) {
				return ItemClass.QUITE_VALUABLE;
			}
			if (type == SuCraftBlocks.FLINT_BLOCK.fullBlock().asMaterial() || type == SuCraftBlocks.FLINT_BLOCK.stairs().asMaterial() || type == SuCraftBlocks.FLINT_BLOCK.slab().asMaterial() || type == SuCraftBlocks.FLINT_PILLAR.fullBlock().asMaterial() || type == SuCraftBlocks.FLINT_PILLAR.stairs().asMaterial() || type == SuCraftBlocks.FLINT_PILLAR.slab().asMaterial() || type == SuCraftBlocks.FLINT_TILES.fullBlock().asMaterial() || type == SuCraftBlocks.FLINT_TILES.stairs().asMaterial() || type == SuCraftBlocks.FLINT_TILES.slab().asMaterial() || type == SuCraftBlocks.FLINT_TILES.wall().asMaterial()) {
				return ItemClass.QUITE_VALUABLE;
			}
			if (MaterialGroups.isCopperSlab(type) || MaterialGroups.isCopperStairs(type)) {
				return ItemClass.QUITE_VALUABLE;
			}
			if (MaterialGroups.isNonRawCopperBlock(type)) {
				return ItemClass.QUITE_VALUABLE;
			}
			if (MaterialGroups.isQuartzBlock(type)) {
				return ItemClass.QUITE_VALUABLE;
			}
			if (MaterialCategoryExtensionsKt.isRawMetalBlock(type)) {
				return ItemClass.QUITE_VALUABLE;
			}
			if (MaterialGroups.isAmethystBlock(type)) {
				return ItemClass.QUITE_VALUABLE;
			}
			if (MaterialCategoryExtensionsKt.isBookshelfOrShape(type)) {
				return ItemClass.QUITE_VALUABLE;
			}
			switch (type) {
			case BEACON:
			case CONDUIT:
			case DRAGON_EGG:
			case ELYTRA:
			case ENCHANTED_GOLDEN_APPLE:
			case HEART_OF_THE_SEA:
			case NETHERITE_AXE:
			case NETHERITE_BOOTS:
			case NETHERITE_CHESTPLATE:
			case NETHERITE_HELMET:
			case NETHERITE_HOE:
			case NETHERITE_INGOT:
			case NETHERITE_LEGGINGS:
			case NETHERITE_PICKAXE:
			case NETHERITE_SCRAP:
			case NETHERITE_SHOVEL:
			case NETHERITE_SWORD:
			case NETHER_STAR:
			case TOTEM_OF_UNDYING:
			case TRIDENT:
				return ItemClass.VERY_VALUABLE;
			case AMETHYST_SHARD:
			case ANVIL:
			case ARMOR_STAND:
			case BEEHIVE:
			case BEE_NEST:
			case BELL:
			case BLAST_FURNACE:
			case BLAZE_POWDER:
			//case BLAZE_ROD: // Can cause lag with blaze farm
			case BOOK:
			case BREWING_STAND:
			case BUNDLE:
			case CAKE:
			case CARROT_ON_A_STICK:
			case CARVED_PUMPKIN:
			case CAULDRON:
			case CHAINMAIL_BOOTS:
			case CHAINMAIL_CHESTPLATE:
			case CHAINMAIL_HELMET:
			case CHAINMAIL_LEGGINGS:
			case CHEST_MINECART:
			case CHIPPED_ANVIL:
			case COPPER_INGOT:
			case CRYING_OBSIDIAN:
			case DAMAGED_ANVIL:
			case DIAMOND:
			case DIAMOND_AXE:
			case DIAMOND_BOOTS:
			case DIAMOND_CHESTPLATE:
			case DIAMOND_HELMET:
			case DIAMOND_HOE:
			case DIAMOND_HORSE_ARMOR:
			case DIAMOND_LEGGINGS:
			case DIAMOND_PICKAXE:
			case DIAMOND_SHOVEL:
			case DIAMOND_SWORD:
			case DRAGON_BREATH:
			case EMERALD:
			case ENCHANTED_BOOK:
			case ENCHANTING_TABLE:
			case ENDER_CHEST:
			case ENDER_EYE:
			case END_CRYSTAL:
			case EXPERIENCE_BOTTLE:
			case FILLED_MAP:
			case FIREWORK_ROCKET:
			case FIREWORK_STAR:
			case GHAST_TEAR:
			case GILDED_BLACKSTONE:
			case GLOW_BERRIES:
			// Disabled because it gives a LOT of message in console from glow squid dying
			//case GLOW_INK_SAC:
			case GLOW_ITEM_FRAME:
			case GOLDEN_APPLE:
			case GOLDEN_AXE:
			case GOLDEN_BOOTS:
			case GOLDEN_CARROT:
			case GOLDEN_CHESTPLATE:
			case GOLDEN_HELMET:
			case GOLDEN_HOE:
			case GOLDEN_HORSE_ARMOR:
			case GOLDEN_LEGGINGS:
			case GOLDEN_PICKAXE:
			case GOLDEN_SHOVEL:
			//case GOLDEN_SWORD: // Happens a lot from zombified piglin farm
			//case GOLD_INGOT: // Happens a lot from zombified piglin farm
			//case GUNPOWDER: // Can cause lag with creeper farm
			case HOPPER:
			case HOPPER_MINECART:
			case HONEYCOMB_BLOCK:
			case HONEY_BLOCK:
			case IRON_AXE:
			case IRON_BARS:
			case IRON_BOOTS:
			case IRON_CHESTPLATE:
			case IRON_DOOR:
			case IRON_HELMET:
			case IRON_HOE:
			case IRON_HORSE_ARMOR:
			case IRON_INGOT:
			case IRON_LEGGINGS:
			case IRON_PICKAXE:
			case IRON_SHOVEL:
			case IRON_SWORD:
			case IRON_TRAPDOOR:
			case ITEM_FRAME:
			case JUKEBOX:
			case LAPIS_LAZULI:
			case LAVA_BUCKET:
			case LEAD:
			case LIGHTNING_ROD:
			case LINGERING_POTION:
			case LODESTONE:
			case NAME_TAG:
			case OBSIDIAN:
			case PHANTOM_MEMBRANE:
			case POTION:
			case POWDER_SNOW_BUCKET:
			case PRISMARINE_CRYSTALS:
			case RABBIT_FOOT:
			case RAW_COPPER:
			case RAW_GOLD:
			case RAW_IRON:
			case RESPAWN_ANCHOR:
			case SADDLE:
			case SCULK_SENSOR:
			case TURTLE_SCUTE:
			case SHULKER_SHELL:
			case SLIME_BLOCK:
			case SPLASH_POTION:
			case SPYGLASS:
			case STICKY_PISTON:
			case SPONGE:
			case SUSPICIOUS_STEW:
			case TIPPED_ARROW:
			case TNT_MINECART:
			case WET_SPONGE:
			case TURTLE_EGG:
			case TURTLE_HELMET:
			case WARPED_FUNGUS_ON_A_STICK:
			case WITHER_ROSE:
				return ItemClass.QUITE_VALUABLE;
			default:
				break;
			}

            if (getAlsoQuiteValuable().contains(type)) {
                return ItemClass.QUITE_VALUABLE;
            }

			return ItemClass.GENERIC;

		}

		// TODO MUST POTENTIALLY BE UPDATED EVERY VERSION
		public static @NotNull ItemClass getByItemStack(@NotNull ItemStack itemStack) {

			@NotNull Material type = itemStack.getType();

			ItemClass basicItemClass = getBasicByType(type);

			switch (basicItemClass) {
			case ILLEGAL:
			case NON_ILLEGAL_AIR:
				return basicItemClass;
			default:
				break;
			}

			@Nullable BannerMeta bannerMeta = ItemUtils.getGuaranteedItemMeta(itemStack, BannerMeta.class);
			if (bannerMeta != null) {
				if (bannerMeta.numberOfPatterns() > 0) {
					return WITH_NON_EMPTY_DATA;
				}
			}

			@Nullable BlockStateMeta blockStateMeta = ItemUtils.getGuaranteedItemMeta(itemStack, BlockStateMeta.class);
			if (blockStateMeta != null) {
				@NotNull BlockState blockState = blockStateMeta.getBlockState();
				if (blockState instanceof Banner) {
					if (((Banner) blockState).numberOfPatterns() > 0) {
						return WITH_NON_EMPTY_DATA;
					}
				} else if (blockState instanceof Container) {
					@NotNull Inventory inventory = ((Container) blockState).getInventory();
					if (!inventory.isEmpty()) {
						return WITH_NON_EMPTY_INVENTORY;
					}
				} else if (blockState instanceof CreatureSpawner) {
					return WITH_NON_EMPTY_DATA;
				} else if (blockState instanceof EntityBlockStorage<?>) {
					if (((EntityBlockStorage<?>) blockState).getEntityCount() > 0) {
						return WITH_NON_EMPTY_ENTITY_STORAGE;
					}
				} else if (blockState instanceof Skull) {
					if (((Skull) blockState).hasOwner()) {
						return WITH_NON_EMPTY_DATA;
					}
				}
			}

			@Nullable BookMeta bookMeta = ItemUtils.getGuaranteedItemMeta(itemStack, BookMeta.class);
			if (bookMeta != null) {
				if (bookMeta.hasTitle() || bookMeta.hasAuthor() || bookMeta.pages().size() > 1 || (bookMeta.hasPages() && !bookMeta.pages().isEmpty()/* && !bookMeta.getPage(0).isBlank()*/)) {
					return WITH_NON_EMPTY_DATA;
				}
			}

			@Nullable BundleMeta bundleMeta = ItemUtils.getGuaranteedItemMeta(itemStack, BundleMeta.class);
			if (bundleMeta != null) {
				if (bundleMeta.hasItems()) {
					return WITH_NON_EMPTY_INVENTORY;
				}
			}

			@Nullable CompassMeta compassMeta = ItemUtils.getGuaranteedItemMeta(itemStack, CompassMeta.class);
			if (compassMeta != null) {
				if (compassMeta.hasLodestone() || compassMeta.isLodestoneTracked()) {
					return WITH_NON_EMPTY_DATA;
				}
			}

			@Nullable CrossbowMeta crossbowMeta = ItemUtils.getGuaranteedItemMeta(itemStack, CrossbowMeta.class);
			if (crossbowMeta != null) {
				if (crossbowMeta.hasChargedProjectiles()) {
					return WITH_NON_EMPTY_INVENTORY;
				}
			}

			@Nullable EnchantmentStorageMeta enchantmentStorageMeta = ItemUtils.getGuaranteedItemMeta(itemStack, EnchantmentStorageMeta.class);
			if (enchantmentStorageMeta != null) {
				if (enchantmentStorageMeta.hasStoredEnchants()) {
					return ENCHANTED;
				}
			}

			@Nullable FireworkEffectMeta fireworkEffectMeta = ItemUtils.getGuaranteedItemMeta(itemStack, FireworkEffectMeta.class);
			if (fireworkEffectMeta != null) {
				if (fireworkEffectMeta.hasEffect()) {
					return WITH_NON_EMPTY_DATA;
				}
			}

			@Nullable FireworkMeta fireworkMeta = ItemUtils.getGuaranteedItemMeta(itemStack, FireworkMeta.class);
			if (fireworkMeta != null) {
				if (fireworkMeta.hasEffects()) {
					return WITH_NON_EMPTY_DATA;
				}
			}

			@Nullable KnowledgeBookMeta knowledgeBookMeta = ItemUtils.getGuaranteedItemMeta(itemStack, KnowledgeBookMeta.class);
			if (knowledgeBookMeta != null) {
				if (knowledgeBookMeta.hasRecipes()) {
					return WITH_NON_EMPTY_DATA;
				}
			}

			@Nullable LeatherArmorMeta leatherArmorMeta = ItemUtils.getGuaranteedItemMeta(itemStack, LeatherArmorMeta.class);
			if (leatherArmorMeta != null) {
				if (!leatherArmorMeta.getColor().equals(Bukkit.getItemFactory().getDefaultLeatherColor())) {
					return WITH_NON_EMPTY_DATA;
				}
			}

			@Nullable MapMeta mapMeta = ItemUtils.getGuaranteedItemMeta(itemStack, MapMeta.class);
			if (mapMeta != null) {
				return WITH_NON_EMPTY_DATA;
			}

			@Nullable PotionMeta potionMeta = ItemUtils.getGuaranteedItemMeta(itemStack, PotionMeta.class);
			if (potionMeta != null) {
				PotionData basePotionData = potionMeta.getBasePotionData();
				switch (basePotionData.getType()) {
				case WATER:
				case AWKWARD:
				case MUNDANE:
				case THICK:
					break;
				default:
					return WITH_NON_EMPTY_DATA;
				}
				if (potionMeta.hasCustomEffects()) {
					return WITH_NON_EMPTY_DATA;
				}
			}

			@Nullable SkullMeta skullMeta = ItemUtils.getGuaranteedItemMeta(itemStack, SkullMeta.class);
			if (skullMeta != null) {
				if (skullMeta.hasOwner()) {
					return WITH_NON_EMPTY_DATA;
				}
			}

			@Nullable SuspiciousStewMeta suspiciousStewMeta = ItemUtils.getGuaranteedItemMeta(itemStack, SuspiciousStewMeta.class);
			if (suspiciousStewMeta != null) {
				if (suspiciousStewMeta.hasCustomEffects()) {
					return WITH_NON_EMPTY_DATA;
				}
			}

			@Nullable TropicalFishBucketMeta tropicalFishBucketMeta = ItemUtils.getGuaranteedItemMeta(itemStack, TropicalFishBucketMeta.class);
			if (tropicalFishBucketMeta != null) {
				return WITH_NON_EMPTY_DATA;
			}

			@Nullable ItemMeta itemMeta = ItemUtils.getGuaranteedItemMeta(itemStack);
			if (itemMeta != null) {
				if (itemMeta.hasDisplayName()) {
					return NAMED;
				}
			}

			if (!itemStack.getEnchantments().isEmpty()) {
				return ENCHANTED;
			}

			return basicItemClass;

		}

	}

	public static boolean isItemProtectedFromCombustion(ItemStack itemStack) {
		return isItemProtectedFromDamageCause(itemStack, DamageCause.FIRE_TICK);
	}

	// TODO MUST POTENTIALLY BE UPDATED EVERY VERSION
	public static boolean isItemProtectedFromDamageCause(ItemStack itemStack, DamageCause cause) {

		if (cause == DamageCause.FIRE || cause ==  DamageCause.FIRE_TICK || cause == DamageCause.HOT_FLOOR || cause == DamageCause.LAVA || cause == DamageCause.LIGHTNING) {
			if (itemStack.getEnchantments().entrySet().stream().anyMatch(enchantmentAndLevel -> enchantmentAndLevel.getKey().equals(Enchantment.FIRE_PROTECTION) && enchantmentAndLevel.getValue() >= 1)) {
				return true;
			}
		}

		if (cause == DamageCause.BLOCK_EXPLOSION || cause ==  DamageCause.ENTITY_EXPLOSION || cause == DamageCause.DRAGON_BREATH) {
			if (itemStack.getEnchantments().entrySet().stream().anyMatch(enchantmentAndLevel -> enchantmentAndLevel.getKey().equals(Enchantment.BLAST_PROTECTION) && enchantmentAndLevel.getValue() >= 1)) {
				return true;
			}
		}

		if (cause == DamageCause.FALL || cause ==  DamageCause.FLY_INTO_WALL || cause == DamageCause.HOT_FLOOR) {
			if (itemStack.getEnchantments().entrySet().stream().anyMatch(enchantmentAndLevel -> enchantmentAndLevel.getKey().equals(Enchantment.FEATHER_FALLING) && enchantmentAndLevel.getValue() >= 1)) {
				return true;
			}
		}

		if (cause == DamageCause.FALLING_BLOCK || cause == DamageCause.PROJECTILE) {
			if (itemStack.getEnchantments().entrySet().stream().anyMatch(enchantmentAndLevel -> enchantmentAndLevel.getKey().equals(Enchantment.PROJECTILE_PROTECTION) && enchantmentAndLevel.getValue() >= 1)) {
				return true;
			}
		}

		ItemClass basicItemClass = ItemClass.getBasicByType(itemStack.getType());
		ItemClass itemClass = ItemClass.getByItemStack(itemStack);

		if (basicItemClass.isNeverProtectedFromDamage() || itemClass.isNeverProtectedFromDamage()) {
			return false;
		}

		if ((basicItemClass.isProtectedFromAllNonVoidDamage() || itemClass.isProtectedFromAllNonVoidDamage()) && cause != DamageCause.VOID) {
			return true;
		}

		switch (cause) {
		// Always protected from these damage causes
		case CRAMMING:
		case DRAGON_BREATH:
		case DROWNING:
		case DRYOUT:
		case ENTITY_ATTACK:
		case ENTITY_SWEEP_ATTACK:
		case FALL:
		case FALLING_BLOCK:
		case FLY_INTO_WALL:
		case FREEZE:
		case HOT_FLOOR:
		case LIGHTNING:
		case MAGIC:
		case MELTING:
		case POISON:
		case PROJECTILE:
		case SONIC_BOOM:
		case STARVATION:
		case SUFFOCATION:
		case SUICIDE:
		case THORNS:
		case WITHER:
			return true;
		// Sometimes protected from these damage causes
		case BLOCK_EXPLOSION:
		case ENTITY_EXPLOSION:
		case CONTACT:
		case CUSTOM:
			break;
		// Never protected from these damage causes
		case FIRE:
		case FIRE_TICK:
		case LAVA:
		case VOID:
			return false;
		}

		return false;

	}

	@EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
	public void onEntityDamage_cancelIfProtected(EntityDamageEvent event) {
		Entity damaged = event.getEntity();
		if (damaged instanceof Item) {
			Item item = (Item) damaged;
			if (isItemProtectedFromDamageCause(item.getItemStack(), event.getCause())) {
				event.setCancelled(true);
			}
		}
	}

	@EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
	public void onEntityCombust_cancelIfProtected(EntityCombustEvent event) {
		Entity damaged = event.getEntity();
		if (damaged instanceof Item) {
			Item item = (Item) damaged;
			if (isItemProtectedFromCombustion(item.getItemStack())) {
				event.setCancelled(true);
			}
		}
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerDropItem_logIfValuable(PlayerDropItemEvent event) {
		Item item = event.getItemDrop();
		Player player = event.getPlayer();
		ItemClass basicItemClass = ItemClass.getBasicByType(item.getItemStack().getType());
		ItemClass itemClass = ItemClass.getByItemStack(item.getItemStack());
		if (basicItemClass.isLoggedToConsoleWhenDroppedByEntity() || itemClass.isLoggedToConsoleWhenDroppedByEntity()) {
			logger.info("An item " + EntityUtils.getPrintableItemEntityDescription(item) + " was dropped by player " + player.getName());
		}
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerItemBreak_logIfValuable(PlayerItemBreakEvent event) {
		ItemStack itemStack = event.getBrokenItem();
		Player player = event.getPlayer();
		ItemClass basicItemClass = ItemClass.getBasicByType(itemStack.getType());
		ItemClass itemClass = ItemClass.getByItemStack(itemStack);
		if (basicItemClass.isLoggedToConsoleWhenDroppedByEntity() || itemClass.isLoggedToConsoleWhenDroppedByEntity()) {
			logger.info("An item " + ItemStackNBTExtensionsKt.getAmountAndTypeAndNBT(itemStack) + " was broken through use by player " + player.getName());
		}
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onEntityDropItem_logIfValuable(EntityDropItemEvent event) {
		Item item = event.getItemDrop();
		Entity entity = event.getEntity();
		ItemClass basicItemClass = ItemClass.getBasicByType(item.getItemStack().getType());
		ItemClass itemClass = ItemClass.getByItemStack(item.getItemStack());
		if (basicItemClass.isLoggedToConsoleWhenDroppedByEntity() || itemClass.isLoggedToConsoleWhenDroppedByEntity()) {
			logger.info("An item " + EntityUtils.getPrintableItemEntityDescription(item) + " was dropped by " + (entity instanceof Player ? "player " + ((Player) entity).getName() : "entity " + EntityUtils.getPrintableEntityDescription(entity, true)));
		}
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onBlockDropItem_logIfValuable(BlockDropItemEvent event) {
		for (Item item : event.getItems()) {
			ItemClass basicItemClass = ItemClass.getBasicByType(item.getItemStack().getType());
			ItemClass itemClass = ItemClass.getByItemStack(item.getItemStack());
			if (basicItemClass.isLoggedToConsoleWhenDroppedByBlock() || itemClass.isLoggedToConsoleWhenDroppedByBlock()) {
				logger.info("An item " + EntityUtils.getPrintableItemEntityDescription(item) + " was dropped by block of type " + event.getBlock().getType() + " at " + BlockCoordinates.getByBlock(event.getBlock()));
			}
		}
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onEntityPickupItem_logIfValuable(EntityPickupItemEvent event) {
		Item item = event.getItem();
		processPickupEvent_logIfValuable(item, event.getEntity(), null);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onInventoryPickupItem_logIfValuable(InventoryPickupItemEvent event) {
		Item item = event.getItem();
		processPickupEvent_logIfValuable(item, null, event.getInventory());
	}

	@SuppressWarnings("static-method")
	private void processPickupEvent_logIfValuable(@NotNull Item item, @Nullable LivingEntity entity, @Nullable Inventory inventory) {
		ItemClass basicItemClass = ItemClass.getBasicByType(item.getItemStack().getType());
		ItemClass itemClass = ItemClass.getByItemStack(item.getItemStack());
		boolean wasDroppedByEntity = item.getThrower() != null;
		if (((basicItemClass.isLoggedToConsoleWhenPickedUpFromEntityDrop() || itemClass.isLoggedToConsoleWhenPickedUpFromEntityDrop()) && wasDroppedByEntity) || ((basicItemClass.isLoggedToConsoleWhenPickedUpFromOtherSpawnCause() || itemClass.isLoggedToConsoleWhenPickedUpFromOtherSpawnCause()) && !wasDroppedByEntity)) {
			logger.info("An item " + EntityUtils.getPrintableItemEntityDescription(item) + " was picked up by " + (entity == null ? ("inventory of type " + inventory.getType() + " with holder " + inventory.getHolder()) : (entity instanceof Player ? ((Player) entity).getName() : EntityUtils.getPrintableEntityDescription(entity, true))));
		}
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onEntityDamage_logIfValuable(EntityDamageEvent event) {
		Entity entity = event.getEntity();
		if (entity instanceof Item) {
			Item item = (Item) entity;
			ItemClass basicItemClass = ItemClass.getBasicByType(item.getItemStack().getType());
			ItemClass itemClass = ItemClass.getByItemStack(item.getItemStack());
			if (basicItemClass.isLoggedToConsoleWhenDestroyed() || itemClass.isLoggedToConsoleWhenDestroyed()) {
				logger.info("An item " + EntityUtils.getPrintableItemEntityDescription(item) + " received damage of type " + event.getCause());
			}
		}
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onEntityCombust_logIfValuable(EntityCombustEvent event) {
		Entity entity = event.getEntity();
		if (entity instanceof Item) {
			Item item = (Item) entity;
			ItemClass basicItemClass = ItemClass.getBasicByType(item.getItemStack().getType());
			ItemClass itemClass = ItemClass.getByItemStack(item.getItemStack());
			if (basicItemClass.isLoggedToConsoleWhenDestroyed() || itemClass.isLoggedToConsoleWhenDestroyed()) {
				logger.info("An item " + EntityUtils.getPrintableItemEntityDescription(item) + " was ignited");
			}
		}
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onEntityPickupItem_markAsPickedUp(EntityPickupItemEvent event) {
		Item item = event.getItem();
		processPickupEvent_markAsPickedUp(item);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onInventoryPickupItem_markAsPickedUp(InventoryPickupItemEvent event) {
		Item item = event.getItem();
		processPickupEvent_markAsPickedUp(item);
	}

	// This marks the item as having been picked up: this is useful since despawning of an item also happens when it is picked up, and then we don't log it as despawning
	// This is NOT used to teleport the item back to the player if it despawns (a functionality that has been disabled entirely) because if anything were to go wrong (or the item goes somewhere else from item form than to an inventory) the item will be duplicated
	private void processPickupEvent_markAsPickedUp(@NotNull Item item) {
		PersistentDataUtils.setTag(item, wasItemPickedUpPersistentDataNamespacedKey);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onItemDespawn_logIfValuable(ItemDespawnEvent event) {
		Item item = event.getEntity();
		// Because despawning of an item also happens when it is picked up: only log if it was not picked up
		if (!PersistentDataUtils.getTag(item, wasItemPickedUpPersistentDataNamespacedKey)) {
			ItemClass basicItemClass = ItemClass.getBasicByType(item.getItemStack().getType());
			ItemClass itemClass = ItemClass.getByItemStack(item.getItemStack());
			if (basicItemClass.isLoggedToConsoleWhenDestroyed() || itemClass.isLoggedToConsoleWhenDestroyed()) {
				logger.info("An item " + EntityUtils.getPrintableItemEntityDescription(item) + " despawned");
			}
		}
	}

	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void onEntityDamage_teleportBackIfValuable(EntityDamageEvent event) {
		Entity entity = event.getEntity();
		if (entity instanceof Item) {
			Item item = (Item) entity;
			ItemClass basicItemClass = ItemClass.getBasicByType(item.getItemStack().getType());
			ItemClass itemClass = ItemClass.getByItemStack(item.getItemStack());
			if (basicItemClass.doesPlayerGetBackFromPossiblyUnintendedDamageCauses() || itemClass.doesPlayerGetBackFromPossiblyUnintendedDamageCauses()) {
				// Currently does not check for cause: players get item back for ANY damage cause
				processDamageEvent_teleportBackIfThrownByPlayer(event, item, "receiving damage of cause " + event.getCause());
			}
		}
	}

	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void onEntityCombust_teleportBackIfValuable(EntityCombustEvent event) {
		Entity entity = event.getEntity();
		if (entity instanceof Item) {
			Item item = (Item) entity;
			ItemClass basicItemClass = ItemClass.getBasicByType(item.getItemStack().getType());
			ItemClass itemClass = ItemClass.getByItemStack(item.getItemStack());
			if (basicItemClass.doesPlayerGetBackFromPossiblyUnintendedDamageCauses() || itemClass.doesPlayerGetBackFromPossiblyUnintendedDamageCauses()) {
				processDamageEvent_teleportBackIfThrownByPlayer(event, item, "being ignited");
			}
		}
	}

	// DISABLED BECAUSE DESPAWNING OF AN ITEM ALSO HAPPENS WHEN IT IS PICKED UP: SO CANCELLING THE DESPAWN DUPLICATES THE ITEM IN THAT CASE
	/*
	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void onItemDespawn_teleportBackIfValuable(ItemDespawnEvent event) {
		Item item = event.getEntity();
		ItemClass basicItemClass = ItemClass.getBasicByType(item.getItemStack().getType());
		ItemClass itemClass = ItemClass.getByItemStack(item.getItemStack());
		if (basicItemClass.doesPlayerGetBackFromDespawning() || itemClass.doesPlayerGetBackFromDespawning()) {
			processDamageEvent_teleportBackIfValuable(event, item, "despawning");
		}
	}
	*/

	// DISABLED BECAUSE DESPAWNING OF AN ITEM ALSO HAPPENS WHEN IT IS PICKED UP: SO CANCELLING THE DESPAWN DUPLICATES THE ITEM IN THAT CASE
	/*
	@EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
	public void onItemDespawn_cancelIfNeverDespawns(ItemDespawnEvent event) {
		Item item = event.getEntity();
		ItemClass basicItemClass = ItemClass.getBasicByType(item.getItemStack().getType());
		ItemClass itemClass = ItemClass.getByItemStack(item.getItemStack());
		if (basicItemClass.neverDespawns() || itemClass.neverDespawns()) {
			logger.info("An item " + EntityUtils.getPrintableItemEntityDescription(item) + " was prevented from despawning");
			event.setCancelled(true);
			EntityUtils.resetAge(item);
		}
	}
	*/

	private <E extends Event & Cancellable> void processDamageEvent_teleportBackIfThrownByPlayer(@Nullable E event, @NotNull Item item, @NotNull String causeString) {
		UUID thrower = item.getThrower();
		if (thrower != null) {
			Player throwerPlayer = Bukkit.getPlayer(thrower);
			if (throwerPlayer != null) {
				if (MartijnsProtectNonBlockThingsPermission.ITEM_GET_TELEPORTED_BACK.has(throwerPlayer)) {
					logger.info("An item " + EntityUtils.getPrintableItemEntityDescription(item) + " is being teleported back to the player that dropped it (" + throwerPlayer.getName() + " at " + throwerPlayer.getLocation() + ") due to " + causeString);
					item.teleport(throwerPlayer.getLocation());
					EntityUtils.resetAge(item);
					PersistentDataUtils.setLong(item, originalDropTimestampPersistentDataNamespacedKey, System.currentTimeMillis());
				}
				if (event != null) {
					event.setCancelled(true);
				}
			}
		}
	}

	public boolean isValuableForAntiLose(Item item) {
		return isValuableForAntiLose(item.getItemStack());
	}

	public boolean isValuableForAntiLose(ItemStack itemStack) {
		ItemClass basicItemClass = ItemClass.getBasicByType(itemStack.getType());
		ItemClass itemClass = ItemClass.getByItemStack(itemStack);
		if (basicItemClass.doesPlayerGetBackFromPossiblyUnintendedDamageCauses() || itemClass.doesPlayerGetBackFromPossiblyUnintendedDamageCauses() || basicItemClass.doesPlayerGetBackFromDespawning() || itemClass.doesPlayerGetBackFromDespawning() || basicItemClass.neverDespawns() || itemClass.neverDespawns() || basicItemClass.canPlayerGetBackAfterDestroying() || itemClass.canPlayerGetBackAfterDestroying()) {
			if (!alwaysIgnoreForAntiLose(itemStack)) {
				return true;
			}
		}
		return false;
	}

	@SuppressWarnings("deprecation")
	public boolean alwaysIgnoreForAntiLose(ItemStack itemStack) {
		Material type = itemStack.getType();
		return MaterialGroups.isStandingOrWallBanner(type) ||
				MaterialGroups.isWoodenTool(type) ||
				MaterialGroups.isStoneTool(type) ||
				MaterialGroups.isGoldenTool(type) ||
				MaterialGroups.isIronTool(type) ||
				MaterialGroups.isLeatherArmor(type) ||
				MaterialGroups.isGoldenArmor(type) ||
				MaterialGroups.isChainmailArmor(type) ||
				MaterialGroups.isIronArmor(type) ||
				(MaterialGroups.isBucket(type) && !MaterialCategoryExtensionsKt.isBucketOfAquaticMob(type)) ||
				type == Material.ENDER_PEARL;
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onChunkLoad_addAllItemsToAntiLoseDroppedItems(ChunkLoadEvent event) {
		SchedulerUtils.runLaterForChunkIfStillLoaded(MartijnsProtectNonBlockThingsPlugin.instance(), event.getChunk(), loadedChunk -> {
			for (Entity entity : loadedChunk.getEntities()) {
				if (entity instanceof Item) {
					Item item = (Item) entity;
					possiblyAddToAntiLoseDroppedItems(item);
				}
			}
		}, 20L); // 1 second
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onItemSpawn_addToAntiLoseDroppedItems(ItemSpawnEvent event) {
		Item item = event.getEntity();
		possiblyAddToAntiLoseDroppedItems(item);
	}

	private void possiblyAddToAntiLoseDroppedItems(Item item) {
		if (!isValuableForAntiLose(item)) {
			return;
		}
		if (UnusableItemManager.isUnusable(item.getItemStack())) {
			return;
		}
		UUID uuid = item.getUniqueId();
		if (antiLoseDroppedItemUUIDsBucketIndexMap.containsKey(uuid)) {
			return;
		}
		int bucketIndex = (int) (Math.random() * antiLoseDroppedItemUUIDsBuckets);
		antiLoseDroppedItemUUIDsBucketIndexMap.put(uuid, bucketIndex);
		antiLoseDroppedItemUUIDs.get(bucketIndex).add(uuid);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onItemDespawn_removeFromAntiLoseDroppedItems(ItemDespawnEvent event) {
		UUID uuid = event.getEntity().getUniqueId();
		Integer bucketIndex = antiLoseDroppedItemUUIDsBucketIndexMap.remove(uuid);
		if (bucketIndex != null) {
			antiLoseDroppedItemUUIDs.get(bucketIndex).remove(uuid);
		}
	}

	public void checkAntiLoseItems() {
		Set<UUID> antiLoseDroppedItemUUIDsBucket = antiLoseDroppedItemUUIDs.get(antiLoseDroppedItemUUIDsCurrentBucketIndex);
		antiLoseDroppedItemUUIDsCurrentBucketIndex++;
		if (antiLoseDroppedItemUUIDsCurrentBucketIndex >= antiLoseDroppedItemUUIDsBuckets) {
			antiLoseDroppedItemUUIDsCurrentBucketIndex = 0;
		}
		Iterator<UUID> uuidIterator = antiLoseDroppedItemUUIDsBucket.iterator();
		while (uuidIterator.hasNext()) {
			UUID uuid = uuidIterator.next();
			Entity entity = Bukkit.getEntity(uuid);
			if (!(entity instanceof Item) || entity.isDead() || !entity.isValid() || !isValuableForAntiLose((Item) entity)) {
				antiLoseDroppedItemUUIDsBucketIndexMap.remove(uuid);
				uuidIterator.remove();
				continue;
			}
			Item item = (Item) entity;
			EntityUtils.resetAge(item);
			//System.out.println("Reset age of item " + item.getItemStack().getType());
			@Nullable String teleportBackCauseString = null;
			Optional<Long> optionalOriginalDropTimestamp = PersistentDataUtils.getLong(item, originalDropTimestampPersistentDataNamespacedKey);
			if (optionalOriginalDropTimestamp.isPresent()) {
				if (System.currentTimeMillis() >= optionalOriginalDropTimestamp.get() + teleportAntiLoseItemsBackMillis) {
					teleportBackCauseString = "anti-lose task";
				}
			}
			if (teleportBackCauseString == null) {
				if (item.getLocation().getY() < item.getLocation().getWorld().getMinHeight() - yDifferenceForItemToCountAsInVoid) {
					teleportBackCauseString = "falling into the void";
				}
			}
			if (teleportBackCauseString != null) {
				processDamageEvent_teleportBackIfThrownByPlayer(null, item, teleportBackCauseString);
			}
		}
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerDropItem_setOriginalDropTimestamp(PlayerDropItemEvent event) {
		Item item = event.getItemDrop();
		//System.out.println("Setting for " + item.getItemStack().getType());
		PersistentDataUtils.setLong(item, originalDropTimestampPersistentDataNamespacedKey, System.currentTimeMillis());
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onEntityDropItem_setOriginalDropTimestamp(EntityDropItemEvent event) {
		Item item = event.getItemDrop();
		//System.out.println("Setting for " + item.getItemStack().getType());
		PersistentDataUtils.setLong(item, originalDropTimestampPersistentDataNamespacedKey, System.currentTimeMillis());
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onBlockDropItem_setOriginalDropTimestamp(BlockDropItemEvent event) {
		for (Item item : event.getItems()) {
			//System.out.println("Setting for " + item.getItemStack().getType());
			PersistentDataUtils.setLong(item, originalDropTimestampPersistentDataNamespacedKey, System.currentTimeMillis());
		}
	}

}
