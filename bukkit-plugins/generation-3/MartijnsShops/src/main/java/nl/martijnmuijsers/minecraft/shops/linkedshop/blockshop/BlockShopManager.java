package nl.martijnmuijsers.minecraft.shops.linkedshop.blockshop;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import net.md_5.bungee.api.ChatColor;
import nl.martijnmuijsers.minecraft.shops.economy.Money;
import nl.martijnmuijsers.minecraft.shops.linkedshop.LinkedShopManager;
import nl.martijnmuijsers.minecraft.shops.linkedshop.blockshop.displayitem.DisplayItemManager;
import nl.martijnmuijsers.minecraft.shops.locale.Locale;
import nl.martijnmuijsers.minecraft.shops.main.MartijnsShopsPlugin;
import nl.martijnmuijsers.minecraft.shops.offer.BuyOffer;
import nl.martijnmuijsers.minecraft.shops.offer.ItemOffer;
import nl.martijnmuijsers.minecraft.shops.offer.Offer;
import nl.martijnmuijsers.minecraft.shops.offer.OfferManager;
import nl.martijnmuijsers.minecraft.shops.offer.SellOffer;
import nl.martijnmuijsers.minecraft.shops.offer.amount.OfferAmount;
import nl.martijnmuijsers.minecraft.shops.util.sound.MartijnsShopsSound;
import nl.martijnmuijsers.util.minecraft.block.BlockCoordinates;
import nl.martijnmuijsers.util.minecraft.block.BlockUtils;
import nl.martijnmuijsers.util.minecraft.event.AfterPlayerQuitOrPresentAtPluginDisableEvent;
import nl.martijnmuijsers.util.minecraft.item.ItemDescription;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public final class BlockShopManager implements Listener {

	private static BlockShopManager instance;
	public static BlockShopManager instance() {
		if (instance == null) {
			instance = new BlockShopManager();
		}
		return instance;
	}

	public static Logger logger;

	@SuppressWarnings("unused")
	private InteractListener interactListener;
	@SuppressWarnings("unused")
	private ChangeListener changeListener;
	@SuppressWarnings("unused")
	private TargetListener targetListener;

	private BlockShopManager() {
		logger = new Logger(LinkedShopManager.logger, "Block shops");
		logger.info(Logger.initializingText);
		BlockShopLWCManager.instance();
		logger.info(Logger.registeringEventsText);
		MartijnsShopsPlugin.instance().registerEvents(this);
		interactListener = new InteractListener(this);
		changeListener = new ChangeListener(this);
		targetListener = new TargetListener(this);
	}

	private final Map<BlockCoordinates, BlockShop> blockShopsByBlockCoordinates = new HashMap<>();
	private final Set<PlayerIdentifier> playersSelectingBlockToCreateShop = new HashSet<>();

	public boolean existsBlockShopAtBlockCoordinates(BlockCoordinates coordinates) {
		return getBlockShopByBlockCoordinates(coordinates) != null;
	}

	public boolean existsBlockShopAtBlock(Block block) {
		return existsBlockShopAtBlockCoordinates(BlockCoordinates.getByBlock(block));
	}

	public boolean existsBlockShopAtBlockOrBelow(Block block) {
		return existsBlockShopAtBlock(block) || existsBlockShopAtBlock(block.getRelative(BlockFace.DOWN));
	}

	public boolean existsBlockShopAtCoordinates(World world, int x, int y, int z) {
		return existsBlockShopAtBlockCoordinates(BlockCoordinates.getByCoordinates(world, x, y, z));
	}

	public Collection<BlockShop> getBlockShops() {
		return blockShopsByBlockCoordinates.values();
	}

	/**
	 * @return null if there is no block shop at the coordinates
	 */
	public @Nullable BlockShop getBlockShopByBlockCoordinates(@Nullable BlockCoordinates coordinates) {
		if (coordinates == null) {
			return null;
		}
		return blockShopsByBlockCoordinates.get(coordinates);
	}

	/**
	 * @return null if there is no block shop at the block
	 */
	public @Nullable BlockShop getBlockShopByBlock(@Nullable Block block) {
		return getBlockShopByBlockCoordinates(BlockCoordinates.getByBlock(block));
	}

	/**
	 * @return null if there is no block shop at the coordinates
	 */
	public @Nullable BlockShop getBlockShopByCoordinates(@NotNull World world, int x, int y, int z) {
		return getBlockShopByBlockCoordinates(BlockCoordinates.getByCoordinates(world, x, y, z));
	}

	public @NotNull List<@NotNull BlockShop> getBlockShopsByOffer(@NotNull Offer offer) {
		List<BlockShop> blockShops = new ArrayList<>();
		for (BlockShop blockShop : getBlockShops()) {
			if (blockShop.getOffer().equals(offer)) {
				blockShops.add(blockShop);
			}
		}
		return blockShops;
	}

	/**
	 * Do not access this method outside of LinkedShopManager.readAllFromDatabase
	 */
	public void blockShopReadFromDatabase(@NotNull BlockShop blockShop) {
		blockShopsByBlockCoordinates.put(blockShop.getBlockCoordinates(), blockShop);
	}

	/**
	 * This will only check if there isn't already an offer linked to that block, all the other requirements are assumed to have been checked
	 */
	public void createBuyOfferWithBlockShopAtBlockByPlayer(Player player, BlockCoordinates coordinates, ItemDescription itemDescription, OfferAmount amount, Money price, boolean takeMoney, boolean sendLinkMessage) {
		try {
			PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(player);
			Locale.hold(playerIdentifier);
			BuyOffer offer = createBuyOfferWithBlockShopAtBlock(player, coordinates, itemDescription, amount, price, takeMoney);
			Locale.unhold(playerIdentifier);
			if (sendLinkMessage) {
				Locale.sendOfferSuccessfullyCreatedAndLinkedToBlock(player, offer);
			} else {
				Locale.sendOfferSuccessfullyCreated(player, offer);
			}
			Locale.sendHeldMessages(playerIdentifier);
			MartijnsShopsSound.CREATE_OFFER_WITH_LINKED_SHOP.play(player);
			logger.info(player.getName() + " created new BUY offer with block shop at " + coordinates + ": " + ChatColor.stripColor(offer.getOneLineDescription()));
		} catch (@SuppressWarnings("unused") BlockShopAlreadyExistsException e) {
			Locale.sendOfferAlreadyExistsAtBlockCoordinates(player);
		}
	}

	/**
	 * @throws BlockShopAlreadyExistsException if there already exists a block shop at those coordinates
	 */
	public BuyOffer createBuyOfferWithBlockShopAtBlock(Player player, BlockCoordinates coordinates, ItemDescription itemDescription, OfferAmount amount, Money price, boolean takeMoney) throws BlockShopAlreadyExistsException {
		throwExceptionIfBlockShopAlreadyExistsAtCoordinates(coordinates);
		BuyOffer offer = OfferManager.instance().addBuyOffer(player, itemDescription, amount, price, takeMoney);
		linkOfferToBlock(coordinates, offer);
		return offer;
	}

	/**
	 * This will only check if there isn't already an offer linked to that block, all the other requirements are assumed to have been checked
	 */
	public void createSellOfferWithBlockShopAtBlockByPlayer(Player player, BlockCoordinates coordinates, ItemDescription itemDescription, OfferAmount amount, Money price, boolean takeItems, boolean sendLinkMessage) {
		try {
			PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(player);
			Locale.hold(playerIdentifier);
			SellOffer offer = createSellOfferWithBlockShopAtBlock(player, coordinates, itemDescription, amount, price, takeItems);
			Locale.unhold(playerIdentifier);
			if (sendLinkMessage) {
				Locale.sendOfferSuccessfullyCreatedAndLinkedToBlock(player, offer);
			} else {
				Locale.sendOfferSuccessfullyCreated(player, offer);
			}
			Locale.sendHeldMessages(playerIdentifier);
			MartijnsShopsSound.CREATE_OFFER_WITH_LINKED_SHOP.play(player);
			logger.info(player.getName() + " created new SELL offer with block shop at " + coordinates + ": " + ChatColor.stripColor(offer.getOneLineDescription()));
		} catch (@SuppressWarnings("unused") BlockShopAlreadyExistsException e) {
			Locale.sendOfferAlreadyExistsAtBlockCoordinates(player);
		}
	}

	/**
	 * @throws BlockShopAlreadyExistsException if there already exists a block shop at those coordinates
	 */
	public SellOffer createSellOfferWithBlockShopAtBlock(Player player, BlockCoordinates coordinates, ItemDescription itemDescription, OfferAmount amount, Money price, boolean takeItems) throws BlockShopAlreadyExistsException {
		throwExceptionIfBlockShopAlreadyExistsAtCoordinates(coordinates);
		SellOffer offer = OfferManager.instance().addSellOffer(player, itemDescription, amount, price, takeItems);
		linkOfferToBlock(coordinates, offer);
		return offer;
	}

	/**
	 * This will only check if there isn't already an offer linked to that block, all the other requirements are assumed to have been checked
	 */
	public void linkOfferToBlockByPlayer(Player player, BlockCoordinates coordinates, ItemOffer offer) {
		try {
			linkOfferToBlock(coordinates, offer);
			Locale.sendOfferSuccessfullyLinkedToBlock(player, offer);
			MartijnsShopsSound.LINK.play(player);
		} catch (@SuppressWarnings("unused") BlockShopAlreadyExistsException e) {
			Locale.sendOfferAlreadyExistsAtBlockCoordinates(player);
		}
	}

	/**
	 * @throws BlockShopAlreadyExistsException if there already exists a block shop at those coordinates
	 */
	public void linkOfferToBlock(BlockCoordinates coordinates, ItemOffer offer) throws BlockShopAlreadyExistsException {
		throwExceptionIfBlockShopAlreadyExistsAtCoordinates(coordinates);
		@SuppressWarnings("deprecation")
		BlockShop blockShop = BlockShop.create(offer, coordinates, BlockShop.determineBlockType(coordinates));
		blockShopsByBlockCoordinates.put(coordinates, blockShop);
		LinkedShopManager.instance().linkedShopCreated(blockShop);
		DisplayItemManager.instance().spawnDisplayItemForBlockShop(blockShop);
	}

	/**
	 * @throws NoBlockShopExistsAtCoordinatesException if there exists no block shop at those coordinates
	 */
	public void removeBlockShopFromBlockCoordinates(BlockCoordinates coordinates) throws NoBlockShopExistsAtCoordinatesException {
		throwExceptionIfNoBlockShopExistsAtCoordinates(coordinates);
		BlockShop blockShop = getBlockShopByBlockCoordinates(coordinates);
		LinkedShopManager.instance().removeLinkedShop(blockShop);
	}

	@SuppressWarnings("static-method")
	public void removeBlockShopByPlayer(BlockShop blockShop, Player player) {
		boolean isOwnBlockShop = blockShop.getOffer().getOwner().equals(PlayerIdentifier.getByPlayer(player));
		if (isOwnBlockShop) {
			logger.info("Block shop " + blockShop.getOffer().getId().toHashtagString() + " (" + ChatColor.stripColor(blockShop.getOffer().getOneLineDescription()) + ") was unlinked from " + blockShop.getBlockCoordinates() + " by " + player.getName() + " themselves");
			Locale.sendOwnBlockShopUnlinked(player, blockShop);
		} else {
			logger.info("Block shop " + blockShop.getOffer().getId().toHashtagString() + " (" + ChatColor.stripColor(blockShop.getOffer().getOneLineDescription()) + ") by " + blockShop.getOffer().getOwner().getNameOrUUIDString(false) + " was force unlinked from " + blockShop.getBlockCoordinates() + " by " + player.getName());
			Locale.sendOtherBlockShopUnlinked(player, blockShop);
		}
		MartijnsShopsSound.UNLINK.play(player);
		LinkedShopManager.instance().removeLinkedShop(blockShop);
	}

	/**
	 * Do not access this method outside of LinkedShopManager.removeLinkedShop
	 */
	public void blockShopRemoved(BlockShop blockShop) {
		DisplayItemManager.instance().removeDisplayItemForBlockShop(blockShop);
		blockShopsByBlockCoordinates.remove(blockShop.getBlockCoordinates());
	}

	public void removeOfferBlockShopsByPlayer(Offer offer, Player player, boolean isViaLinkedShop) {
		Locale.sendOfferCompletelyUnlinked(player, offer);
		if (isViaLinkedShop) {
			MartijnsShopsSound.UNLINK_ALL_VIA_LINKED_SHOP.play(player);
		} else {
			MartijnsShopsSound.UNLINK_ALL_REMOTELY.play(player);
		}
		removeOfferBlockShops(offer);
	}

	@SuppressWarnings("static-method")
	public void removeOfferBlockShops(Offer offer) {
		for (BlockShop blockShop : offer.getBlockShops()) {
			LinkedShopManager.instance().removeLinkedShop(blockShop);
		}
	}

	/**
	 * @throws BlockShopAlreadyExistsException if there already exists a block shop at those coordinates
	 */
	public void throwExceptionIfBlockShopAlreadyExistsAtCoordinates(BlockCoordinates coordinates) throws BlockShopAlreadyExistsException {
		if (getBlockShopByBlockCoordinates(coordinates) != null) {
			throw new BlockShopAlreadyExistsException();
		}
	}

	/**
	 * @throws NoBlockShopExistsAtCoordinatesException if there exists no block shop at those coordinates
	 */
	public void throwExceptionIfNoBlockShopExistsAtCoordinates(BlockCoordinates coordinates) throws NoBlockShopExistsAtCoordinatesException {
		if (getBlockShopByBlockCoordinates(coordinates) == null) {
			throw new NoBlockShopExistsAtCoordinatesException();
		}
	}

	public void startSelectingBlockToCreateShop(Player player) {
		Locale.sendSelectBlockToCreateShop(player);
		playersSelectingBlockToCreateShop.add(PlayerIdentifier.getByPlayer(player));
	}

	public void stopSelectingBlockToCreateShop(Player player, boolean sendMessage) {
		if (sendMessage) {
			Locale.sendSelectingBlockToCreateShopCancelled(player);
		}
		playersSelectingBlockToCreateShop.remove(PlayerIdentifier.getByPlayer(player));
	}

	public boolean isSelectingBlockToCreateShop(Player player) {
		return playersSelectingBlockToCreateShop.contains(PlayerIdentifier.getByPlayer(player));
	}

	public static boolean isSneakShopMaterial(Block block) {
		return isSneakShopMaterial(block.getType());
	}

	public static boolean isValidMaterial(Block block) {
		return isValidMaterial(block.getType());
	}

	// TODO make better so that it actually checks for empty blocks
	public static boolean isEmptyAbove(Block block) {
		return block.getRelative(BlockFace.UP).getType().isAir();
	}

	public static boolean isSneakShopMaterial(Material type) {
		if (!isValidMaterial(type)) {
			return false;
		}
		//TODO make configurable of course
		if (type.getKey().getKey().toLowerCase().endsWith("_slab")) {
			return true;
		}
		return false;
	}

	// TODO MUST POTENTIALLY BE UPDATED EVERY VERSION
	public static boolean isValidMaterial(Material type) {
		//TODO make configurable of course
		switch (type) {
		// From the OfficialItemStackList, vanilla
		case RAW_IRON_BLOCK:
		case IRON_BLOCK:
		case RAW_GOLD_BLOCK:
		case GOLD_BLOCK:
		case DIAMOND_BLOCK:
		case EMERALD_BLOCK:
		case LAPIS_BLOCK:
		case COAL_BLOCK:
		case QUARTZ_BLOCK:
		case QUARTZ_BRICKS:
		case QUARTZ_STAIRS:
		case QUARTZ_SLAB:
		case CHISELED_QUARTZ_BLOCK:
		case QUARTZ_PILLAR:
		case SMOOTH_QUARTZ:
		case SMOOTH_QUARTZ_STAIRS:
		case SMOOTH_QUARTZ_SLAB:
		case NETHERITE_BLOCK:
		case AMETHYST_BLOCK:
		case RAW_COPPER_BLOCK:
		case COPPER_BLOCK:
		case WAXED_COPPER_BLOCK:
		case EXPOSED_COPPER:
		case WAXED_EXPOSED_COPPER:
		case WEATHERED_COPPER:
		case WAXED_WEATHERED_COPPER:
		case OXIDIZED_COPPER:
		case WAXED_OXIDIZED_COPPER:
		case CUT_COPPER:
		case WAXED_CUT_COPPER:
		case EXPOSED_CUT_COPPER:
		case WAXED_EXPOSED_CUT_COPPER:
		case WEATHERED_CUT_COPPER:
		case WAXED_WEATHERED_CUT_COPPER:
		case OXIDIZED_CUT_COPPER:
		case WAXED_OXIDIZED_CUT_COPPER:
		case CUT_COPPER_STAIRS:
		case WAXED_CUT_COPPER_STAIRS:
		case EXPOSED_CUT_COPPER_STAIRS:
		case WAXED_EXPOSED_CUT_COPPER_STAIRS:
		case WEATHERED_CUT_COPPER_STAIRS:
		case WAXED_WEATHERED_CUT_COPPER_STAIRS:
		case OXIDIZED_CUT_COPPER_STAIRS:
		case WAXED_OXIDIZED_CUT_COPPER_STAIRS:
		case CUT_COPPER_SLAB:
		case WAXED_CUT_COPPER_SLAB:
		case EXPOSED_CUT_COPPER_SLAB:
		case WAXED_EXPOSED_CUT_COPPER_SLAB:
		case WEATHERED_CUT_COPPER_SLAB:
		case WAXED_WEATHERED_CUT_COPPER_SLAB:
		case OXIDIZED_CUT_COPPER_SLAB:
		case WAXED_OXIDIZED_CUT_COPPER_SLAB:
		case IRON_BARS:
		case IRON_CHAIN:
		case IRON_ORE:
		case GOLD_ORE:
		case DIAMOND_ORE:
		case EMERALD_ORE:
		case LAPIS_ORE:
		case COAL_ORE:
		case COPPER_ORE:
		case DEEPSLATE_IRON_ORE:
		case DEEPSLATE_GOLD_ORE:
		case DEEPSLATE_DIAMOND_ORE:
		case DEEPSLATE_EMERALD_ORE:
		case DEEPSLATE_LAPIS_ORE:
		case DEEPSLATE_COAL_ORE:
		case DEEPSLATE_COPPER_ORE:
		case NETHER_QUARTZ_ORE:
		case NETHER_GOLD_ORE:
		case ANCIENT_DEBRIS:
		case NETHERRACK:
		case SOUL_SAND:
		case SOUL_SOIL:
		case GLOWSTONE:
		case OCHRE_FROGLIGHT:
		case PEARLESCENT_FROGLIGHT:
		case VERDANT_FROGLIGHT:
		case SHROOMLIGHT:
		case BASALT:
		case POLISHED_BASALT:
		case SMOOTH_BASALT:
		case STONE:
		case STONE_STAIRS:
		case STONE_SLAB:
		case TUFF:
		case CALCITE:
		case GRANITE:
		case GRANITE_STAIRS:
		case GRANITE_SLAB:
		case GRANITE_WALL:
		case POLISHED_GRANITE:
		case POLISHED_GRANITE_STAIRS:
		case POLISHED_GRANITE_SLAB:
		case DIORITE:
		case DIORITE_STAIRS:
		case DIORITE_SLAB:
		case DIORITE_WALL:
		case POLISHED_DIORITE:
		case POLISHED_DIORITE_STAIRS:
		case POLISHED_DIORITE_SLAB:
		case ANDESITE:
		case ANDESITE_STAIRS:
		case ANDESITE_SLAB:
		case ANDESITE_WALL:
		case POLISHED_ANDESITE:
		case POLISHED_ANDESITE_STAIRS:
		case POLISHED_ANDESITE_SLAB:
		case COBBLESTONE:
		case COBBLESTONE_STAIRS:
		case COBBLESTONE_SLAB:
		case COBBLESTONE_WALL:
		case MOSSY_COBBLESTONE:
		case MOSSY_COBBLESTONE_STAIRS:
		case MOSSY_COBBLESTONE_SLAB:
		case MOSSY_COBBLESTONE_WALL:
		case NETHER_BRICKS:
		case NETHER_BRICK_STAIRS:
		case NETHER_BRICK_SLAB:
		case NETHER_BRICK_FENCE:
		case NETHER_BRICK_WALL:
		case CRACKED_NETHER_BRICKS:
		case CHISELED_NETHER_BRICKS:
		case RED_NETHER_BRICKS:
		case RED_NETHER_BRICK_STAIRS:
		case RED_NETHER_BRICK_SLAB:
		case RED_NETHER_BRICK_WALL:
		case BLACKSTONE:
		case BLACKSTONE_STAIRS:
		case BLACKSTONE_SLAB:
		case BLACKSTONE_WALL:
		case POLISHED_BLACKSTONE:
		case POLISHED_BLACKSTONE_STAIRS:
		case POLISHED_BLACKSTONE_SLAB:
		case POLISHED_BLACKSTONE_WALL:
		case POLISHED_BLACKSTONE_BRICKS:
		case POLISHED_BLACKSTONE_BRICK_STAIRS:
		case POLISHED_BLACKSTONE_BRICK_SLAB:
		case POLISHED_BLACKSTONE_BRICK_WALL:
		case CRACKED_POLISHED_BLACKSTONE_BRICKS:
		case CHISELED_POLISHED_BLACKSTONE:
		case GILDED_BLACKSTONE:
		case OBSIDIAN:
		case CRYING_OBSIDIAN:
		case DEEPSLATE:
		case COBBLED_DEEPSLATE:
		case COBBLED_DEEPSLATE_STAIRS:
		case COBBLED_DEEPSLATE_SLAB:
		case COBBLED_DEEPSLATE_WALL:
		case POLISHED_DEEPSLATE:
		case POLISHED_DEEPSLATE_STAIRS:
		case POLISHED_DEEPSLATE_SLAB:
		case POLISHED_DEEPSLATE_WALL:
		case DEEPSLATE_BRICKS:
		case DEEPSLATE_BRICK_STAIRS:
		case DEEPSLATE_BRICK_SLAB:
		case DEEPSLATE_BRICK_WALL:
		case CRACKED_DEEPSLATE_BRICKS:
		case DEEPSLATE_TILES:
		case DEEPSLATE_TILE_STAIRS:
		case DEEPSLATE_TILE_SLAB:
		case DEEPSLATE_TILE_WALL:
		case CRACKED_DEEPSLATE_TILES:
		case CHISELED_DEEPSLATE:
		case BEDROCK:
		case DIRT:
		case COARSE_DIRT:
		case MUD:
		case PACKED_MUD:
		case MUD_BRICKS:
		case MUD_BRICK_STAIRS:
		case MUD_BRICK_SLAB:
		case MUD_BRICK_WALL:
		case MOSS_BLOCK:
		case GRASS_BLOCK:
		case DIRT_PATH:
		case PODZOL:
		case MYCELIUM:
		case CRIMSON_NYLIUM:
		case WARPED_NYLIUM:
		case SNOW_BLOCK:
		case ICE:
		case PACKED_ICE:
		case BLUE_ICE:
		case CLAY:
		case SANDSTONE:
		case SANDSTONE_STAIRS:
		case SANDSTONE_SLAB:
		case SANDSTONE_WALL:
		case CHISELED_SANDSTONE:
		case SMOOTH_SANDSTONE:
		case SMOOTH_SANDSTONE_STAIRS:
		case SMOOTH_SANDSTONE_SLAB:
		case CUT_SANDSTONE:
		case CUT_SANDSTONE_SLAB:
		case RED_SANDSTONE:
		case RED_SANDSTONE_STAIRS:
		case RED_SANDSTONE_SLAB:
		case RED_SANDSTONE_WALL:
		case CHISELED_RED_SANDSTONE:
		case SMOOTH_RED_SANDSTONE:
		case SMOOTH_RED_SANDSTONE_STAIRS:
		case SMOOTH_RED_SANDSTONE_SLAB:
		case CUT_RED_SANDSTONE:
		case CUT_RED_SANDSTONE_SLAB:
		case BRICKS:
		case BRICK_STAIRS:
		case BRICK_SLAB:
		case BRICK_WALL:
		case STONE_BRICKS:
		case STONE_BRICK_STAIRS:
		case STONE_BRICK_SLAB:
		case STONE_BRICK_WALL:
		case MOSSY_STONE_BRICKS:
		case MOSSY_STONE_BRICK_STAIRS:
		case MOSSY_STONE_BRICK_SLAB:
		case MOSSY_STONE_BRICK_WALL:
		case CRACKED_STONE_BRICKS:
		case CHISELED_STONE_BRICKS:
		case SMOOTH_STONE:
		case SMOOTH_STONE_SLAB:
		case PRISMARINE:
		case PRISMARINE_STAIRS:
		case PRISMARINE_SLAB:
		case PRISMARINE_WALL:
		case DARK_PRISMARINE:
		case DARK_PRISMARINE_STAIRS:
		case DARK_PRISMARINE_SLAB:
		case PRISMARINE_BRICKS:
		case PRISMARINE_BRICK_STAIRS:
		case PRISMARINE_BRICK_SLAB:
		case SEA_LANTERN:
		case DRIED_KELP_BLOCK:
		case TUBE_CORAL_BLOCK:
		case BRAIN_CORAL_BLOCK:
		case BUBBLE_CORAL_BLOCK:
		case FIRE_CORAL_BLOCK:
		case HORN_CORAL_BLOCK:
		case DEAD_TUBE_CORAL_BLOCK:
		case DEAD_BRAIN_CORAL_BLOCK:
		case DEAD_BUBBLE_CORAL_BLOCK:
		case DEAD_FIRE_CORAL_BLOCK:
		case DEAD_HORN_CORAL_BLOCK:
		case BOOKSHELF:
		case HAY_BLOCK:
		case PUMPKIN:
		case CARVED_PUMPKIN:
		case JACK_O_LANTERN:
		case MELON:
		case BROWN_MUSHROOM_BLOCK:
		case RED_MUSHROOM_BLOCK:
		case MUSHROOM_STEM:
		case OAK_LEAVES:
		case SPRUCE_LEAVES:
		case BIRCH_LEAVES:
		case JUNGLE_LEAVES:
		case ACACIA_LEAVES:
		case DARK_OAK_LEAVES:
		case AZALEA_LEAVES:
		case FLOWERING_AZALEA_LEAVES:
		case MANGROVE_LEAVES:
		case MANGROVE_ROOTS:
		case MUDDY_MANGROVE_ROOTS:
		case NETHER_WART_BLOCK:
		case WARPED_WART_BLOCK:
		case OAK_LOG:
		case SPRUCE_LOG:
		case BIRCH_LOG:
		case JUNGLE_LOG:
		case ACACIA_LOG:
		case DARK_OAK_LOG:
		case MANGROVE_LOG:
		case CRIMSON_STEM:
		case WARPED_STEM:
		case STRIPPED_OAK_LOG:
		case STRIPPED_SPRUCE_LOG:
		case STRIPPED_BIRCH_LOG:
		case STRIPPED_JUNGLE_LOG:
		case STRIPPED_ACACIA_LOG:
		case STRIPPED_DARK_OAK_LOG:
		case STRIPPED_MANGROVE_LOG:
		case STRIPPED_CRIMSON_STEM:
		case STRIPPED_WARPED_STEM:
		case OAK_WOOD:
		case SPRUCE_WOOD:
		case BIRCH_WOOD:
		case JUNGLE_WOOD:
		case ACACIA_WOOD:
		case DARK_OAK_WOOD:
		case MANGROVE_WOOD:
		case CRIMSON_HYPHAE:
		case WARPED_HYPHAE:
		case STRIPPED_OAK_WOOD:
		case STRIPPED_SPRUCE_WOOD:
		case STRIPPED_BIRCH_WOOD:
		case STRIPPED_JUNGLE_WOOD:
		case STRIPPED_ACACIA_WOOD:
		case STRIPPED_DARK_OAK_WOOD:
		case STRIPPED_MANGROVE_WOOD:
		case STRIPPED_CRIMSON_HYPHAE:
		case STRIPPED_WARPED_HYPHAE:
		case OAK_PLANKS:
		case SPRUCE_PLANKS:
		case BIRCH_PLANKS:
		case JUNGLE_PLANKS:
		case ACACIA_PLANKS:
		case DARK_OAK_PLANKS:
		case MANGROVE_PLANKS:
		case CRIMSON_PLANKS:
		case WARPED_PLANKS:
		case OAK_STAIRS:
		case SPRUCE_STAIRS:
		case BIRCH_STAIRS:
		case JUNGLE_STAIRS:
		case ACACIA_STAIRS:
		case DARK_OAK_STAIRS:
		case MANGROVE_STAIRS:
		case CRIMSON_STAIRS:
		case WARPED_STAIRS:
		case OAK_SLAB:
		case SPRUCE_SLAB:
		case BIRCH_SLAB:
		case JUNGLE_SLAB:
		case ACACIA_SLAB:
		case DARK_OAK_SLAB:
		case MANGROVE_SLAB:
		case CRIMSON_SLAB:
		case WARPED_SLAB:
		case PETRIFIED_OAK_SLAB:
		case OAK_FENCE:
		case SPRUCE_FENCE:
		case BIRCH_FENCE:
		case JUNGLE_FENCE:
		case ACACIA_FENCE:
		case DARK_OAK_FENCE:
		case MANGROVE_FENCE:
		case CRIMSON_FENCE:
		case WARPED_FENCE:
		case SLIME_BLOCK:
		case HONEYCOMB_BLOCK:
		case HONEY_BLOCK:
		case FLETCHING_TABLE:
		case BONE_BLOCK:
		case END_STONE:
		case END_STONE_BRICKS:
		case END_STONE_BRICK_STAIRS:
		case END_STONE_BRICK_SLAB:
		case END_STONE_BRICK_WALL:
		case PURPUR_BLOCK:
		case PURPUR_STAIRS:
		case PURPUR_SLAB:
		case PURPUR_PILLAR:
		case END_ROD:
		case WHITE_WOOL:
		case ORANGE_WOOL:
		case MAGENTA_WOOL:
		case LIGHT_BLUE_WOOL:
		case YELLOW_WOOL:
		case LIME_WOOL:
		case PINK_WOOL:
		case GRAY_WOOL:
		case LIGHT_GRAY_WOOL:
		case CYAN_WOOL:
		case PURPLE_WOOL:
		case BLUE_WOOL:
		case BROWN_WOOL:
		case GREEN_WOOL:
		case RED_WOOL:
		case BLACK_WOOL:
		case GLASS:
		case TINTED_GLASS:
		case WHITE_STAINED_GLASS:
		case ORANGE_STAINED_GLASS:
		case MAGENTA_STAINED_GLASS:
		case LIGHT_BLUE_STAINED_GLASS:
		case YELLOW_STAINED_GLASS:
		case LIME_STAINED_GLASS:
		case PINK_STAINED_GLASS:
		case GRAY_STAINED_GLASS:
		case LIGHT_GRAY_STAINED_GLASS:
		case CYAN_STAINED_GLASS:
		case PURPLE_STAINED_GLASS:
		case BLUE_STAINED_GLASS:
		case BROWN_STAINED_GLASS:
		case GREEN_STAINED_GLASS:
		case RED_STAINED_GLASS:
		case BLACK_STAINED_GLASS:
		case GLASS_PANE:
		case WHITE_STAINED_GLASS_PANE:
		case ORANGE_STAINED_GLASS_PANE:
		case MAGENTA_STAINED_GLASS_PANE:
		case LIGHT_BLUE_STAINED_GLASS_PANE:
		case YELLOW_STAINED_GLASS_PANE:
		case LIME_STAINED_GLASS_PANE:
		case PINK_STAINED_GLASS_PANE:
		case GRAY_STAINED_GLASS_PANE:
		case LIGHT_GRAY_STAINED_GLASS_PANE:
		case CYAN_STAINED_GLASS_PANE:
		case PURPLE_STAINED_GLASS_PANE:
		case BLUE_STAINED_GLASS_PANE:
		case BROWN_STAINED_GLASS_PANE:
		case GREEN_STAINED_GLASS_PANE:
		case RED_STAINED_GLASS_PANE:
		case BLACK_STAINED_GLASS_PANE:
		case TERRACOTTA:
		case WHITE_TERRACOTTA:
		case ORANGE_TERRACOTTA:
		case MAGENTA_TERRACOTTA:
		case LIGHT_BLUE_TERRACOTTA:
		case YELLOW_TERRACOTTA:
		case LIME_TERRACOTTA:
		case PINK_TERRACOTTA:
		case GRAY_TERRACOTTA:
		case LIGHT_GRAY_TERRACOTTA:
		case CYAN_TERRACOTTA:
		case PURPLE_TERRACOTTA:
		case BLUE_TERRACOTTA:
		case BROWN_TERRACOTTA:
		case GREEN_TERRACOTTA:
		case RED_TERRACOTTA:
		case BLACK_TERRACOTTA:
		case WHITE_GLAZED_TERRACOTTA:
		case ORANGE_GLAZED_TERRACOTTA:
		case MAGENTA_GLAZED_TERRACOTTA:
		case LIGHT_BLUE_GLAZED_TERRACOTTA:
		case YELLOW_GLAZED_TERRACOTTA:
		case LIME_GLAZED_TERRACOTTA:
		case PINK_GLAZED_TERRACOTTA:
		case GRAY_GLAZED_TERRACOTTA:
		case LIGHT_GRAY_GLAZED_TERRACOTTA:
		case CYAN_GLAZED_TERRACOTTA:
		case PURPLE_GLAZED_TERRACOTTA:
		case BLUE_GLAZED_TERRACOTTA:
		case BROWN_GLAZED_TERRACOTTA:
		case GREEN_GLAZED_TERRACOTTA:
		case RED_GLAZED_TERRACOTTA:
		case BLACK_GLAZED_TERRACOTTA:
		case WHITE_CONCRETE:
		case ORANGE_CONCRETE:
		case MAGENTA_CONCRETE:
		case LIGHT_BLUE_CONCRETE:
		case YELLOW_CONCRETE:
		case LIME_CONCRETE:
		case PINK_CONCRETE:
		case GRAY_CONCRETE:
		case LIGHT_GRAY_CONCRETE:
		case CYAN_CONCRETE:
		case PURPLE_CONCRETE:
		case BLUE_CONCRETE:
		case BROWN_CONCRETE:
		case GREEN_CONCRETE:
		case RED_CONCRETE:
		case BLACK_CONCRETE:
		// From the OfficialItemStackList, non-vanilla
		// case SUCRAFT_RAW_IRON_STAIRS:
		// case SUCRAFT_RAW_IRON_SLAB:
		// case SUCRAFT_IRON_STAIRS:
		// case SUCRAFT_IRON_SLAB:
		// case SUCRAFT_RAW_GOLD_STAIRS:
		// case SUCRAFT_RAW_GOLD_SLAB:
		// case SUCRAFT_GOLD_STAIRS:
		// case SUCRAFT_GOLD_SLAB:
		// case SUCRAFT_DIAMOND_STAIRS:
		// case SUCRAFT_DIAMOND_SLAB:
		// case SUCRAFT_EMERALD_STAIRS:
		// case SUCRAFT_EMERALD_SLAB:
		// case SUCRAFT_COAL_STAIRS:
		// case SUCRAFT_COAL_SLAB:
		// case SUCRAFT_CHARCOAL_BLOCK:
		// case SUCRAFT_CHARCOAL_STAIRS:
		// case SUCRAFT_CHARCOAL_SLAB:
		// case SUCRAFT_QUARTZ_BRICK_STAIRS:
		// case SUCRAFT_QUARTZ_BRICK_SLAB:
		// case SUCRAFT_QUARTZ_PILLAR_STAIRS:
		// case SUCRAFT_QUARTZ_PILLAR_SLAB:
		// case SUCRAFT_CHISELED_QUARTZ_STAIRS:
		// case SUCRAFT_CHISELED_QUARTZ_SLAB:
		// case SUCRAFT_QUARTZ_SPIRAL_MEANDER:
		// case SUCRAFT_QUARTZ_SPIRAL_MEANDER_STAIRS:
		// case SUCRAFT_QUARTZ_SPIRAL_MEANDER_SLAB:
		// case SUCRAFT_NETHERITE_STAIRS:
		// case SUCRAFT_NETHERITE_SLAB:
		// case SUCRAFT_AMETHYST_STAIRS:
		// case SUCRAFT_AMETHYST_SLAB:
		// case SUCRAFT_RAW_COPPER_STAIRS:
		// case SUCRAFT_RAW_COPPER_SLAB:
		// case SUCRAFT_ANCIENT_DEBRIS_STAIRS:
		// case SUCRAFT_ANCIENT_DEBRIS_SLAB:
		// case SUCRAFT_NETHERRACK_STAIRS:
		// case SUCRAFT_NETHERRACK_SLAB:
		// case SUCRAFT_SOUL_SOIL_STAIRS:
		// case SUCRAFT_SOUL_SOIL_SLAB:
		// case SUCRAFT_SOUL_SANDSTONE:
		// case SUCRAFT_SOUL_SANDSTONE_STAIRS:
		// case SUCRAFT_SOUL_SANDSTONE_SLAB:
		// case SUCRAFT_CHISELED_SOUL_SANDSTONE:
		// case SUCRAFT_SMOOTH_SOUL_SANDSTONE:
		// case SUCRAFT_SMOOTH_SOUL_SANDSTONE_STAIRS:
		// case SUCRAFT_SMOOTH_SOUL_SANDSTONE_SLAB:
		// case SUCRAFT_CUT_SOUL_SANDSTONE:
		// case SUCRAFT_CUT_SOUL_SANDSTONE_STAIRS:
		// case SUCRAFT_CUT_SOUL_SANDSTONE_SLAB:
		// case SUCRAFT_SOUL_SANDSTONE_BRICKS:
		// case SUCRAFT_SOUL_SANDSTONE_BRICK_STAIRS:
		// case SUCRAFT_SOUL_SANDSTONE_BRICK_SLAB:
		// case SUCRAFT_BASALT_STAIRS:
		// case SUCRAFT_BASALT_SLAB:
		// case SUCRAFT_POLISHED_BASALT_STAIRS:
		// case SUCRAFT_POLISHED_BASALT_SLAB:
		// case SUCRAFT_SMOOTH_BASALT_STAIRS:
		// case SUCRAFT_SMOOTH_BASALT_SLAB:
		// case SUCRAFT_CRACKED_STONE_BRICK_STAIRS:
		// case SUCRAFT_CRACKED_STONE_BRICK_SLAB:
		// case SUCRAFT_SNOWY_STONE_BRICKS:
		// case SUCRAFT_SNOWY_STONE_BRICK_STAIRS:
		// case SUCRAFT_SNOWY_STONE_BRICK_SLAB:
		// case SUCRAFT_DIRTY_STONE_BRICKS:
		// case SUCRAFT_DIRTY_STONE_BRICK_STAIRS:
		// case SUCRAFT_DIRTY_STONE_BRICK_SLAB:
		// case SUCRAFT_TUFF_STAIRS:
		// case SUCRAFT_TUFF_SLAB:
		// case SUCRAFT_POLISHED_TUFF:
		// case SUCRAFT_POLISHED_TUFF_STAIRS:
		// case SUCRAFT_POLISHED_TUFF_SLAB:
		// case SUCRAFT_TUFF_BRICKS:
		// case SUCRAFT_TUFF_BRICK_STAIRS:
		// case SUCRAFT_TUFF_BRICK_SLAB:
		// case SUCRAFT_TUFF_PILLAR:
		// case SUCRAFT_TUFF_PILLAR_STAIRS:
		// case SUCRAFT_TUFF_PILLAR_SLAB:
		// case SUCRAFT_CHISELED_TUFF_BRICKS:
		// case SUCRAFT_CALCITE_STAIRS:
		// case SUCRAFT_CALCITE_SLAB:
		// case SUCRAFT_POLISHED_CALCITE:
		// case SUCRAFT_POLISHED_CALCITE_STAIRS:
		// case SUCRAFT_POLISHED_CALCITE_SLAB:
		// case SUCRAFT_CALCITE_BRICKS:
		// case SUCRAFT_CALCITE_BRICK_STAIRS:
		// case SUCRAFT_CALCITE_BRICK_SLAB:
		// case SUCRAFT_CALCITE_PILLAR:
		// case SUCRAFT_CALCITE_PILLAR_STAIRS:
		// case SUCRAFT_CALCITE_PILLAR_SLAB:
		// case SUCRAFT_CHISELED_CALCITE_BRICKS:
		// case SUCRAFT_DRIPSTONE_STAIRS:
		// case SUCRAFT_DRIPSTONE_SLAB:
		// case SUCRAFT_POLISHED_DRIPSTONE:
		// case SUCRAFT_POLISHED_DRIPSTONE_STAIRS:
		// case SUCRAFT_POLISHED_DRIPSTONE_SLAB:
		// case SUCRAFT_DRIPSTONE_BRICKS:
		// case SUCRAFT_DRIPSTONE_BRICK_STAIRS:
		// case SUCRAFT_DRIPSTONE_BRICK_SLAB:
		// case SUCRAFT_DRIPSTONE_PILLAR:
		// case SUCRAFT_DRIPSTONE_PILLAR_STAIRS:
		// case SUCRAFT_DRIPSTONE_PILLAR_SLAB:
		// case SUCRAFT_CHISELED_DRIPSTONE_BRICKS:
		// case SUCRAFT_GRANITE_BRICKS:
		// case SUCRAFT_GRANITE_BRICK_STAIRS:
		// case SUCRAFT_GRANITE_BRICK_SLAB:
		// case SUCRAFT_GRANITE_PILLAR:
		// case SUCRAFT_GRANITE_PILLAR_STAIRS:
		// case SUCRAFT_GRANITE_PILLAR_SLAB:
		// case SUCRAFT_CHISELED_GRANITE_BRICKS:
		// case SUCRAFT_DIORITE_BRICKS:
		// case SUCRAFT_DIORITE_BRICK_STAIRS:
		// case SUCRAFT_DIORITE_BRICK_SLAB:
		// case SUCRAFT_DIORITE_PILLAR:
		// case SUCRAFT_DIORITE_PILLAR_STAIRS:
		// case SUCRAFT_DIORITE_PILLAR_SLAB:
		// case SUCRAFT_CHISELED_DIORITE_BRICKS:
		// case SUCRAFT_ANDESITE_BRICKS:
		// case SUCRAFT_ANDESITE_BRICK_STAIRS:
		// case SUCRAFT_ANDESITE_BRICK_SLAB:
		// case SUCRAFT_ANDESITE_PILLAR:
		// case SUCRAFT_ANDESITE_PILLAR_STAIRS:
		// case SUCRAFT_ANDESITE_PILLAR_SLAB:
		// case SUCRAFT_CHISELED_ANDESITE_BRICKS:
		// case SUCRAFT_GILDED_BLACKSTONE_STAIRS:
		// case SUCRAFT_GILDED_BLACKSTONE_SLAB:
		// case SUCRAFT_OBSIDIAN_STAIRS:
		// case SUCRAFT_OBSIDIAN_SLAB:
		// case SUCRAFT_CRYING_OBSIDIAN_STAIRS:
		// case SUCRAFT_CRYING_OBSIDIAN_SLAB:
		// case SUCRAFT_DIRT_STAIRS:
		// case SUCRAFT_DIRT_SLAB:
		// case SUCRAFT_COARSE_DIRT_STAIRS:
		// case SUCRAFT_COARSE_DIRT_SLAB:
		// case SUCRAFT_MUD_STAIRS:
		// case SUCRAFT_MUD_SLAB:
		// case SUCRAFT_PACKED_MUD_STAIRS:
		// case SUCRAFT_PACKED_MUD_SLAB:
		// case SUCRAFT_FLINT_BLOCK:
		// case SUCRAFT_FLINT_STAIRS:
		// case SUCRAFT_FLINT_SLAB:
		// case SUCRAFT_FLINT_PILLAR:
		// case SUCRAFT_FLINT_PILLAR_STAIRS:
		// case SUCRAFT_FLINT_PILLAR_SLAB:
		// case SUCRAFT_FLINT_TILES:
		// case SUCRAFT_FLINT_TILE_STAIRS:
		// case SUCRAFT_FLINT_TILE_SLAB:
		// case SUCRAFT_CUT_SANDSTONE_STAIRS:
		// case SUCRAFT_SANDSTONE_BRICKS:
		// case SUCRAFT_SANDSTONE_BRICK_STAIRS:
		// case SUCRAFT_SANDSTONE_BRICK_SLAB:
		// case SUCRAFT_CUT_RED_SANDSTONE_STAIRS:
		// case SUCRAFT_RED_SANDSTONE_BRICKS:
		// case SUCRAFT_RED_SANDSTONE_BRICK_STAIRS:
		// case SUCRAFT_RED_SANDSTONE_BRICK_SLAB:
		// case SUCRAFT_CHISELED_PRISMARINE_BRICKS:
		// case SUCRAFT_PAPER_BLOCK:
		// case SUCRAFT_PAPER_STAIRS:
		// case SUCRAFT_PAPER_SLAB:
		// case SUCRAFT_OAK_BOOKSHELF_STAIRS:
		// case SUCRAFT_OAK_BOOKSHELF_SLAB:
		// case SUCRAFT_SPRUCE_BOOKSHELF:
		// case SUCRAFT_SPRUCE_BOOKSHELF_STAIRS:
		// case SUCRAFT_SPRUCE_BOOKSHELF_SLAB:
		// case SUCRAFT_BIRCH_BOOKSHELF:
		// case SUCRAFT_BIRCH_BOOKSHELF_STAIRS:
		// case SUCRAFT_BIRCH_BOOKSHELF_SLAB:
		// case SUCRAFT_JUNGLE_BOOKSHELF:
		// case SUCRAFT_JUNGLE_BOOKSHELF_STAIRS:
		// case SUCRAFT_JUNGLE_BOOKSHELF_SLAB:
		// case SUCRAFT_ACACIA_BOOKSHELF:
		// case SUCRAFT_DARK_OAK_BOOKSHELF:
		// case SUCRAFT_MANGROVE_BOOKSHELF:
		// case SUCRAFT_CRIMSON_BOOKSHELF:
		// case SUCRAFT_WARPED_BOOKSHELF:
		// case SUCRAFT_HAY_STAIRS:
		// case SUCRAFT_HAY_SLAB:
		// case SUCRAFT_THATCH:
		// case SUCRAFT_THATCH_STAIRS:
		// case SUCRAFT_THATCH_SLAB:
		// case SUCRAFT_NETHER_WART_STAIRS:
		// case SUCRAFT_NETHER_WART_SLAB:
		// case SUCRAFT_WARPED_WART_STAIRS:
		// case SUCRAFT_WARPED_WART_SLAB:
		// case SUCRAFT_OAK_LOG_STAIRS:
		// case SUCRAFT_OAK_LOG_SLAB:
		// case SUCRAFT_SPRUCE_LOG_STAIRS:
		// case SUCRAFT_SPRUCE_LOG_SLAB:
		// case SUCRAFT_BIRCH_LOG_STAIRS:
		// case SUCRAFT_BIRCH_LOG_SLAB:
		// case SUCRAFT_JUNGLE_LOG_STAIRS:
		// case SUCRAFT_JUNGLE_LOG_SLAB:
		// case SUCRAFT_ACACIA_LOG_STAIRS:
		// case SUCRAFT_ACACIA_LOG_SLAB:
		// case SUCRAFT_DARK_OAK_LOG_STAIRS:
		// case SUCRAFT_DARK_OAK_LOG_SLAB:
		// case SUCRAFT_MANGROVE_LOG_STAIRS:
		// case SUCRAFT_MANGROVE_LOG_SLAB:
		// case SUCRAFT_CRIMSON_STEM_STAIRS:
		// case SUCRAFT_CRIMSON_STEM_SLAB:
		// case SUCRAFT_WARPED_STEM_STAIRS:
		// case SUCRAFT_WARPED_STEM_SLAB:
		// case SUCRAFT_STRIPPED_OAK_LOG_STAIRS:
		// case SUCRAFT_STRIPPED_OAK_LOG_SLAB:
		// case SUCRAFT_STRIPPED_SPRUCE_LOG_STAIRS:
		// case SUCRAFT_STRIPPED_SPRUCE_LOG_SLAB:
		// case SUCRAFT_STRIPPED_BIRCH_LOG_STAIRS:
		// case SUCRAFT_STRIPPED_BIRCH_LOG_SLAB:
		// case SUCRAFT_STRIPPED_JUNGLE_LOG_STAIRS:
		// case SUCRAFT_STRIPPED_JUNGLE_LOG_SLAB:
		// case SUCRAFT_STRIPPED_ACACIA_LOG_STAIRS:
		// case SUCRAFT_STRIPPED_ACACIA_LOG_SLAB:
		// case SUCRAFT_STRIPPED_DARK_OAK_LOG_STAIRS:
		// case SUCRAFT_STRIPPED_DARK_OAK_LOG_SLAB:
		// case SUCRAFT_STRIPPED_MANGROVE_LOG_STAIRS:
		// case SUCRAFT_STRIPPED_MANGROVE_LOG_SLAB:
		// case SUCRAFT_STRIPPED_CRIMSON_STEM_STAIRS:
		// case SUCRAFT_STRIPPED_CRIMSON_STEM_SLAB:
		// case SUCRAFT_STRIPPED_WARPED_STEM_STAIRS:
		// case SUCRAFT_STRIPPED_WARPED_STEM_SLAB:
		// case SUCRAFT_OAK_WOOD_STAIRS:
		// case SUCRAFT_OAK_WOOD_SLAB:
		// case SUCRAFT_SPRUCE_WOOD_STAIRS:
		// case SUCRAFT_SPRUCE_WOOD_SLAB:
		// case SUCRAFT_BIRCH_WOOD_STAIRS:
		// case SUCRAFT_BIRCH_WOOD_SLAB:
		// case SUCRAFT_JUNGLE_WOOD_STAIRS:
		// case SUCRAFT_JUNGLE_WOOD_SLAB:
		// case SUCRAFT_ACACIA_WOOD_STAIRS:
		// case SUCRAFT_ACACIA_WOOD_SLAB:
		// case SUCRAFT_DARK_OAK_WOOD_STAIRS:
		// case SUCRAFT_DARK_OAK_WOOD_SLAB:
		// case SUCRAFT_MANGROVE_WOOD_STAIRS:
		// case SUCRAFT_MANGROVE_WOOD_SLAB:
		// case SUCRAFT_CRIMSON_HYPHAE_STAIRS:
		// case SUCRAFT_CRIMSON_HYPHAE_SLAB:
		// case SUCRAFT_WARPED_HYPHAE_STAIRS:
		// case SUCRAFT_WARPED_HYPHAE_SLAB:
		// case SUCRAFT_STRIPPED_OAK_WOOD_STAIRS:
		// case SUCRAFT_STRIPPED_OAK_WOOD_SLAB:
		// case SUCRAFT_STRIPPED_SPRUCE_WOOD_STAIRS:
		// case SUCRAFT_STRIPPED_SPRUCE_WOOD_SLAB:
		// case SUCRAFT_STRIPPED_BIRCH_WOOD_STAIRS:
		// case SUCRAFT_STRIPPED_BIRCH_WOOD_SLAB:
		// case SUCRAFT_STRIPPED_JUNGLE_WOOD_STAIRS:
		// case SUCRAFT_STRIPPED_JUNGLE_WOOD_SLAB:
		// case SUCRAFT_STRIPPED_ACACIA_WOOD_STAIRS:
		// case SUCRAFT_STRIPPED_ACACIA_WOOD_SLAB:
		// case SUCRAFT_STRIPPED_DARK_OAK_WOOD_STAIRS:
		// case SUCRAFT_STRIPPED_DARK_OAK_WOOD_SLAB:
		// case SUCRAFT_STRIPPED_MANGROVE_WOOD_STAIRS:
		// case SUCRAFT_STRIPPED_MANGROVE_WOOD_SLAB:
		// case SUCRAFT_STRIPPED_CRIMSON_HYPHAE_STAIRS:
		// case SUCRAFT_STRIPPED_CRIMSON_HYPHAE_SLAB:
		// case SUCRAFT_STRIPPED_WARPED_HYPHAE_STAIRS:
		// case SUCRAFT_STRIPPED_WARPED_HYPHAE_SLAB:
		// case SUCRAFT_RED_PLANKS:
		// case SUCRAFT_RED_PLANK_STAIRS:
		// case SUCRAFT_RED_PLANK_SLAB:
		// case SUCRAFT_ORANGE_PLANKS:
		// case SUCRAFT_ORANGE_PLANK_STAIRS:
		// case SUCRAFT_ORANGE_PLANK_SLAB:
		// case SUCRAFT_YELLOW_PLANKS:
		// case SUCRAFT_YELLOW_PLANK_STAIRS:
		// case SUCRAFT_YELLOW_PLANK_SLAB:
		// case SUCRAFT_LIME_PLANKS:
		// case SUCRAFT_LIME_PLANK_STAIRS:
		// case SUCRAFT_LIME_PLANK_SLAB:
		// case SUCRAFT_GREEN_PLANKS:
		// case SUCRAFT_GREEN_PLANK_STAIRS:
		// case SUCRAFT_GREEN_PLANK_SLAB:
		// case SUCRAFT_CYAN_PLANKS:
		// case SUCRAFT_CYAN_PLANK_STAIRS:
		// case SUCRAFT_CYAN_PLANK_SLAB:
		// case SUCRAFT_LIGHT_BLUE_PLANKS:
		// case SUCRAFT_LIGHT_BLUE_PLANK_STAIRS:
		// case SUCRAFT_LIGHT_BLUE_PLANK_SLAB:
		// case SUCRAFT_BLUE_PLANKS:
		// case SUCRAFT_BLUE_PLANK_STAIRS:
		// case SUCRAFT_BLUE_PLANK_SLAB:
		// case SUCRAFT_PURPLE_PLANKS:
		// case SUCRAFT_PURPLE_PLANK_STAIRS:
		// case SUCRAFT_PURPLE_PLANK_SLAB:
		// case SUCRAFT_MAGENTA_PLANKS:
		// case SUCRAFT_MAGENTA_PLANK_STAIRS:
		// case SUCRAFT_MAGENTA_PLANK_SLAB:
		// case SUCRAFT_PINK_PLANKS:
		// case SUCRAFT_PINK_PLANK_STAIRS:
		// case SUCRAFT_PINK_PLANK_SLAB:
		// case SUCRAFT_BROWN_PLANKS:
		// case SUCRAFT_BROWN_PLANK_STAIRS:
		// case SUCRAFT_BROWN_PLANK_SLAB:
		// case SUCRAFT_BLACK_PLANKS:
		// case SUCRAFT_BLACK_PLANK_STAIRS:
		// case SUCRAFT_BLACK_PLANK_SLAB:
		// case SUCRAFT_GRAY_PLANKS:
		// case SUCRAFT_GRAY_PLANK_STAIRS:
		// case SUCRAFT_GRAY_PLANK_SLAB:
		// case SUCRAFT_LIGHT_GRAY_PLANKS:
		// case SUCRAFT_LIGHT_GRAY_PLANK_STAIRS:
		// case SUCRAFT_LIGHT_GRAY_PLANK_SLAB:
		// case SUCRAFT_WHITE_PLANKS:
		// case SUCRAFT_WHITE_PLANK_STAIRS:
		// case SUCRAFT_WHITE_PLANK_SLAB:
		// case SUCRAFT_GUNPOWDER_BLOCK:
		// case SUCRAFT_GUNPOWDER_STAIRS:
		// case SUCRAFT_GUNPOWDER_SLAB:
		// case SUCRAFT_BONE_STAIRS:
		// case SUCRAFT_BONE_SLAB:
		// case SUCRAFT_WITHER_BONE_BLOCK:
		// case SUCRAFT_WITHER_BONE_STAIRS:
		// case SUCRAFT_WITHER_BONE_SLAB:
		// case SUCRAFT_PURPUR_PILLAR_STAIRS:
		// case SUCRAFT_PURPUR_PILLAR_SLAB:
		// case SUCRAFT_RED_WOOL_STAIRS:
		// case SUCRAFT_RED_WOOL_SLAB:
		// case SUCRAFT_ORANGE_WOOL_STAIRS:
		// case SUCRAFT_ORANGE_WOOL_SLAB:
		// case SUCRAFT_YELLOW_WOOL_STAIRS:
		// case SUCRAFT_YELLOW_WOOL_SLAB:
		// case SUCRAFT_LIME_WOOL_STAIRS:
		// case SUCRAFT_LIME_WOOL_SLAB:
		// case SUCRAFT_GREEN_WOOL_STAIRS:
		// case SUCRAFT_GREEN_WOOL_SLAB:
		// case SUCRAFT_CYAN_WOOL_STAIRS:
		// case SUCRAFT_CYAN_WOOL_SLAB:
		// case SUCRAFT_LIGHT_BLUE_WOOL_STAIRS:
		// case SUCRAFT_LIGHT_BLUE_WOOL_SLAB:
		// case SUCRAFT_BLUE_WOOL_STAIRS:
		// case SUCRAFT_BLUE_WOOL_SLAB:
		// case SUCRAFT_PURPLE_WOOL_STAIRS:
		// case SUCRAFT_PURPLE_WOOL_SLAB:
		// case SUCRAFT_MAGENTA_WOOL_STAIRS:
		// case SUCRAFT_MAGENTA_WOOL_SLAB:
		// case SUCRAFT_PINK_WOOL_STAIRS:
		// case SUCRAFT_PINK_WOOL_SLAB:
		// case SUCRAFT_BROWN_WOOL_STAIRS:
		// case SUCRAFT_BROWN_WOOL_SLAB:
		// case SUCRAFT_BLACK_WOOL_STAIRS:
		// case SUCRAFT_BLACK_WOOL_SLAB:
		// case SUCRAFT_GRAY_WOOL_STAIRS:
		// case SUCRAFT_GRAY_WOOL_SLAB:
		// case SUCRAFT_LIGHT_GRAY_WOOL_STAIRS:
		// case SUCRAFT_LIGHT_GRAY_WOOL_SLAB:
		// case SUCRAFT_WHITE_WOOL_STAIRS:
		// case SUCRAFT_WHITE_WOOL_SLAB:
		// case SUCRAFT_RED_TERRACOTTA_STAIRS:
		// case SUCRAFT_RED_TERRACOTTA_SLAB:
		// case SUCRAFT_ORANGE_TERRACOTTA_STAIRS:
		// case SUCRAFT_ORANGE_TERRACOTTA_SLAB:
		// case SUCRAFT_YELLOW_TERRACOTTA_STAIRS:
		// case SUCRAFT_YELLOW_TERRACOTTA_SLAB:
		// case SUCRAFT_LIME_TERRACOTTA_STAIRS:
		// case SUCRAFT_LIME_TERRACOTTA_SLAB:
		// case SUCRAFT_GREEN_TERRACOTTA_STAIRS:
		// case SUCRAFT_GREEN_TERRACOTTA_SLAB:
		// case SUCRAFT_CYAN_TERRACOTTA_STAIRS:
		// case SUCRAFT_CYAN_TERRACOTTA_SLAB:
		// case SUCRAFT_LIGHT_BLUE_TERRACOTTA_STAIRS:
		// case SUCRAFT_LIGHT_BLUE_TERRACOTTA_SLAB:
		// case SUCRAFT_BLUE_TERRACOTTA_STAIRS:
		// case SUCRAFT_BLUE_TERRACOTTA_SLAB:
		// case SUCRAFT_PURPLE_TERRACOTTA_STAIRS:
		// case SUCRAFT_PURPLE_TERRACOTTA_SLAB:
		// case SUCRAFT_MAGENTA_TERRACOTTA_STAIRS:
		// case SUCRAFT_MAGENTA_TERRACOTTA_SLAB:
		// case SUCRAFT_PINK_TERRACOTTA_STAIRS:
		// case SUCRAFT_PINK_TERRACOTTA_SLAB:
		// case SUCRAFT_BROWN_TERRACOTTA_STAIRS:
		// case SUCRAFT_BROWN_TERRACOTTA_SLAB:
		// case SUCRAFT_BLACK_TERRACOTTA_STAIRS:
		// case SUCRAFT_BLACK_TERRACOTTA_SLAB:
		// case SUCRAFT_GRAY_TERRACOTTA_STAIRS:
		// case SUCRAFT_GRAY_TERRACOTTA_SLAB:
		// case SUCRAFT_LIGHT_GRAY_TERRACOTTA_STAIRS:
		// case SUCRAFT_LIGHT_GRAY_TERRACOTTA_SLAB:
		// case SUCRAFT_WHITE_TERRACOTTA_STAIRS:
		// case SUCRAFT_WHITE_TERRACOTTA_SLAB:
		// case SUCRAFT_RED_CONCRETE_STAIRS:
		// case SUCRAFT_RED_CONCRETE_SLAB:
		// case SUCRAFT_ORANGE_CONCRETE_STAIRS:
		// case SUCRAFT_ORANGE_CONCRETE_SLAB:
		// case SUCRAFT_YELLOW_CONCRETE_STAIRS:
		// case SUCRAFT_YELLOW_CONCRETE_SLAB:
		// case SUCRAFT_LIME_CONCRETE_STAIRS:
		// case SUCRAFT_LIME_CONCRETE_SLAB:
		// case SUCRAFT_GREEN_CONCRETE_STAIRS:
		// case SUCRAFT_GREEN_CONCRETE_SLAB:
		// case SUCRAFT_CYAN_CONCRETE_STAIRS:
		// case SUCRAFT_CYAN_CONCRETE_SLAB:
		// case SUCRAFT_LIGHT_BLUE_CONCRETE_STAIRS:
		// case SUCRAFT_LIGHT_BLUE_CONCRETE_SLAB:
		// case SUCRAFT_BLUE_CONCRETE_STAIRS:
		// case SUCRAFT_BLUE_CONCRETE_SLAB:
		// case SUCRAFT_PURPLE_CONCRETE_STAIRS:
		// case SUCRAFT_PURPLE_CONCRETE_SLAB:
		// case SUCRAFT_MAGENTA_CONCRETE_STAIRS:
		// case SUCRAFT_MAGENTA_CONCRETE_SLAB:
		// case SUCRAFT_PINK_CONCRETE_STAIRS:
		// case SUCRAFT_PINK_CONCRETE_SLAB:
		// case SUCRAFT_BROWN_CONCRETE_STAIRS:
		// case SUCRAFT_BROWN_CONCRETE_SLAB:
		// case SUCRAFT_BLACK_CONCRETE_STAIRS:
		// case SUCRAFT_BLACK_CONCRETE_SLAB:
		// case SUCRAFT_GRAY_CONCRETE_STAIRS:
		// case SUCRAFT_GRAY_CONCRETE_SLAB:
		// case SUCRAFT_LIGHT_GRAY_CONCRETE_STAIRS:
		// case SUCRAFT_LIGHT_GRAY_CONCRETE_SLAB:
		// case SUCRAFT_WHITE_CONCRETE_STAIRS:
		// case SUCRAFT_WHITE_CONCRETE_SLAB:
		// NOT from the OfficialItemStackList are not necessary: they are all not appropriate for block shops
			return true;
		default:
			return false;
		}
	}

	public static boolean hasPermissionToCreateBlockShop(Player player, Block block) {
		return BlockUtils.canAccessAccordingToWorldGuard(player, block);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerQuit(AfterPlayerQuitOrPresentAtPluginDisableEvent event) {
		if (event.getPlugin().equals(MartijnsShopsPlugin.instance())) {
			playersSelectingBlockToCreateShop.remove(PlayerIdentifier.getByPlayer(event.getPlayer()));
		}
	}

}
