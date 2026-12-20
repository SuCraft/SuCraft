package nl.martijnmuijsers.minecraft.shops.linkedshop.blockshop;

import java.util.Optional;
import java.util.stream.Stream;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.json.JSONObject;

import lombok.Getter;
import nl.martijnmuijsers.minecraft.homes.home.HomesManager;
import nl.martijnmuijsers.minecraft.homes.home.SetHomeSlot;
import nl.martijnmuijsers.minecraft.homes.player.permission.MartijnsHomesPermission;
import nl.martijnmuijsers.minecraft.shops.linkedshop.LinkId;
import nl.martijnmuijsers.minecraft.shops.linkedshop.LinkedShop;
import nl.martijnmuijsers.minecraft.shops.linkedshop.LinkedShopManager;
import nl.martijnmuijsers.minecraft.shops.linkedshop.LinkedType;
import nl.martijnmuijsers.minecraft.shops.offer.ItemOffer;
import nl.martijnmuijsers.minecraft.warps.warp.Warp;
import nl.martijnmuijsers.minecraft.warps.warp.WarpsManager;
import nl.martijnmuijsers.util.minecraft.block.BlockCoordinates;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.string.MinecraftStringUtils;
import nl.martijnmuijsers.util.minecraft.world.WorldDoesNotExistException;
import nl.martijnmuijsers.util.minecraft.world.WorldUtils;

public class BlockShop extends LinkedShop {
	
	public static final String blockCoordinatesDatabaseKey = "block_coordinates";
	public static final String blockTypeDatabaseKey = "block_type";
	
	/**
	 * Do not access this constructor outside of LinkedShopManager.readAllFromDatabase or BlockShop.create
	 */
	public BlockShop(LinkId id, ItemOffer offer, BlockCoordinates coordinates, Optional<Material> blockType) {
		super(id, LinkedType.BLOCK, offer);
		this.offer = offer;
		this.coordinates = coordinates;
		this.blockType = blockType;
	}
	
	@SuppressWarnings("hiding")
	@Getter
	protected ItemOffer offer;
	protected BlockCoordinates coordinates;
	protected Optional<Material> blockType;
	
	public BlockCoordinates getBlockCoordinates() {
		return coordinates;
	}
	
	public Optional<Block> getBlockIfChunkIsLoaded() {
		return coordinates.getBlockIfChunkIsLoaded();
	}
	
	/**
	 * @return Never returns the cached known version, always re-determines the block type
	 */
	public static Optional<Material> determineBlockTypeIfChunkIsLoaded(BlockCoordinates coordinates) {
		Optional<Block> block = coordinates.getBlockIfChunkIsLoaded();
		if (block.isPresent()) {
			return Optional.of(block.get().getType());
		}
		return Optional.empty();
	}
	
	public Optional<Material> getBlockTypeCachedOrIfChunkIsLoaded() {
		if (!blockType.isPresent()) {
			blockType = determineBlockTypeIfChunkIsLoaded(coordinates);
			if (blockType.isPresent()) {
				LinkedShopManager.instance().linkedShopChanged(this);
			}
		}
		return blockType;
	}
	
	/**
	 * @deprecated Not recommended to use this since it will load the chunk
	 */
	/*@Deprecated
	public Optional<Block> getBlock() {
		return coordinates.getBlock();
	}*/
	
	/**
	 * @deprecated Don't use this since it will load the chunk (it's okay to use once if the block shop is just being created for example)
	 * @return Never returns the cached known version, always re-determines the block type
	 */
	@Deprecated
	public static Optional<Material> determineBlockType(BlockCoordinates coordinates) {
		Optional<Block> block = coordinates.getBlock();
		if (block.isPresent()) {
			return Optional.of(block.get().getType());
		}
		return Optional.empty();
	}
	
	/**
	 * @deprecated Warning: this may load the chunk if the block type was not already cached
	 */
	/*@Deprecated
	public Optional<Material> getBlockType() {
		if (!blockType.isPresent()) {
			blockType = determineBlockType(coordinates);
			if (blockType.isPresent()) {
				LinkedShopManager.instance().linkedShopChanged(this);
			}
		}
		return blockType;
	}*/
	
	@Deprecated
	@Override
	public String getLocationLoreLine(Player viewer) {
		String locationDescription;
		findLocationDescription: {
			try {
				Optional<Location> optionalLocation = getBlockCoordinates().getLocation();
				if (optionalLocation.isPresent()) {
					Location location = optionalLocation.get();
					Optional<Warp> optionalWarp = WarpsManager.instance().getClosestWarp(location, WarpsManager.instance().getVisibleWarps(viewer), 500);
					if (optionalWarp.isPresent()) {
						Warp warp = optionalWarp.get();
						long distance = Math.round(warp.getDistance(location));
						locationDescription = "(" + distance + " blocks from /warp " + ChatColor.GRAY + warp.getDisplayName().map(ChatColor::stripColor).orElse(warp.getAliases().flatMap(aliases -> aliases.stream().findFirst()).map(ChatColor::stripColor).orElse(warp.getId())) + ChatColor.DARK_GRAY + ")";
						break findLocationDescription;
					}
					Optional<SetHomeSlot> optionalOwnHome = HomesManager.instance().getClosestHome(location, HomesManager.instance().getHomesList(PlayerIdentifier.getByPlayer(viewer)).getSetHomesStream(), 500);
					if (optionalOwnHome.isPresent()) {
						SetHomeSlot ownHome = optionalOwnHome.get();
						long distance = Math.round(ownHome.getLocation().distance(location));
						locationDescription = "(" + distance + " blocks from your home " + ownHome.getColoredName().replace("" + ChatColor.GRAY, "" + ChatColor.DARK_GRAY).replace("" + ChatColor.WHITE, "" + ChatColor.GRAY) + ChatColor.DARK_GRAY + ")";
						break findLocationDescription;
					}
					if (MartijnsHomesPermission.HOME_OTHER.has(viewer) && MartijnsHomesPermission.LIST_HOMES_OTHER.has(viewer)) {
						Stream<SetHomeSlot> otherHomesStream;
						if (MartijnsHomesPermission.HOME_MARTIJN.has(viewer) && MartijnsHomesPermission.LIST_HOMES_MARTIJN.has(viewer)) {
							otherHomesStream = HomesManager.instance().getAllSetHomesStream();
						} else {
							otherHomesStream = HomesManager.instance().getAllSetHomesExceptMartijnsStream();
						}
						Optional<SetHomeSlot> optionalOtherHome = HomesManager.instance().getClosestHome(location, otherHomesStream, 500);
						if (optionalOtherHome.isPresent()) {
							SetHomeSlot otherHome = optionalOtherHome.get();
							long distance = Math.round(otherHome.getLocation().distance(location));
							locationDescription = "(" + distance + " blocks from the home " + otherHome.getColoredName().replace("" + ChatColor.GRAY, "" + ChatColor.DARK_GRAY).replace("" + ChatColor.WHITE, "" + ChatColor.GRAY) + ChatColor.DARK_GRAY + " of " + ChatColor.GRAY + otherHome.getPlayerIdentifier().getNameOrUUIDString(false) + ChatColor.DARK_GRAY + ")";
							break findLocationDescription;
						}
					}
					Optional<Warp> optionalSpawnWarp = WarpsManager.instance().getSpawnWarp();
					if (optionalSpawnWarp.isPresent()) {
						Warp spawnWarp = optionalSpawnWarp.get();
						try {
							if (spawnWarp.getLocation().getWorld().equals(location.getWorld())) {
								double distance = spawnWarp.getDistance(location);
								if (distance <= 3000) {
									locationDescription = "(" + Math.round(distance) + " blocks from " + ChatColor.GRAY + "spawn" + ChatColor.DARK_GRAY + ")";
									break findLocationDescription;
								}
							}
						} catch (@SuppressWarnings("unused") WorldDoesNotExistException e) {}
					}
					if (viewer.getLocation().getWorld().equals(location.getWorld())) {
						double distance = viewer.getLocation().distance(location);
						if (distance <= 100) {
							locationDescription = "(" + Math.round(distance) + " blocks from where " + ChatColor.GRAY + "you" + ChatColor.DARK_GRAY + " are)";
							break findLocationDescription;
						}
					}
					locationDescription = "in " + ChatColor.GRAY + WorldUtils.getWorldDisplayName(location.getWorld(), ChatColor.DARK_GRAY + "the " + ChatColor.GRAY, true);
					break findLocationDescription;
				}
			} catch (@SuppressWarnings("unused") WorldDoesNotExistException e) {}
			locationDescription = "in a parallel universe";
		}
		return "" + ChatColor.GRAY + getBlockCoordinates().x + ", " + getBlockCoordinates().y + ", " + getBlockCoordinates().z + ChatColor.DARK_GRAY + " " + locationDescription;
	}
	
	public String getDisplayItemCustomName() {
		return MinecraftStringUtils.toSubscriptSkipChatColors(offer.getBlockShopDisplayItemCustomName());
	}
	
	@Override
	public JSONObject toJSON() {
		JSONObject json = super.toJSON();
		json.put(blockCoordinatesDatabaseKey, coordinates.toJSON());
		if (blockType.isPresent()) {
			json.put(blockTypeDatabaseKey, blockType.get().name());
		}
		return json;
	}
	
	/**
	 * Do not access this method outside of BlockShopManager
	 */
	static BlockShop create(ItemOffer offer, BlockCoordinates coordinates, Optional<Material> blockType) {
		return new BlockShop(LinkId.getNew(), offer, coordinates, blockType);
	}
	
}
