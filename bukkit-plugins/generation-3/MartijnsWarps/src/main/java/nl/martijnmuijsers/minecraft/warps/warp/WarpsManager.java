package nl.martijnmuijsers.minecraft.warps.warp;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.jetbrains.annotations.Nullable;
import org.sucraft.common.chunk.ChunkCoordinates;

import lombok.Getter;
import nl.martijnmuijsers.minecraft.warps.activity.WarpSelectionActivity;
import nl.martijnmuijsers.minecraft.warps.command.CommandName;
import nl.martijnmuijsers.minecraft.warps.locale.Locale;
import nl.martijnmuijsers.minecraft.warps.main.MartijnsWarpsPlugin;
import nl.martijnmuijsers.minecraft.warps.player.settings.PlayerSettingsManager;
import nl.martijnmuijsers.serializeintosql.AbstractTableWithRowLookup;
import nl.martijnmuijsers.serializeintosql.TextKeyJSONValueTable;
import nl.martijnmuijsers.util.collection.CollectionUtils;
import nl.martijnmuijsers.util.minecraft.activity.ActivityManager;
import nl.martijnmuijsers.util.minecraft.activity.abstr.inventory.ItemizedSelectionActivityCaller;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventoryManager;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;
import nl.martijnmuijsers.util.minecraft.player.settings.Setting;
import nl.martijnmuijsers.util.minecraft.world.MultipleChunkTickets;
import nl.martijnmuijsers.util.minecraft.world.WorldDoesNotExistException;
import nl.martijnmuijsers.util.minecraft.world.WorldUtils;
import nl.martijnmuijsers.util.string.StringUtils;

public class WarpsManager {
	
	private static WarpsManager instance = null;
	public static WarpsManager instance() {
		if (instance == null) {
			instance = new WarpsManager();
		}
		return instance;
	}
	
	public static Logger logger;
	
	public static final boolean keepWarpsLoaded = false;
	public static final boolean onlyEverKeepLoadedIfUsed = true;//TODO implement
	public static final @Nullable Integer minKeepLoadedRadius = 2;//TODO implement
	public static final @Nullable Integer maxKeepLoadedRadius = 2;//TODO implement
	
	public static final String spawnWarpName = "Spawn";
	
	private WarpsManager() {
		logger = new Logger(MartijnsWarpsPlugin.instance(), "Warps");
		logger.info(Logger.initializingText);
		logger.info(Logger.creatingDatabaseTableText);
		databaseTable = TextKeyJSONValueTable.throughLookupFunction(MartijnsWarpsPlugin.instance().getDatabaseManager().getDatabase(), "warps", Function.identity(), Warp::getId, Warp::toJSON, Warp::fromJSON);
		try {
			databaseTable.createIfNotExists();
		} catch (IOException | SQLException e) {
			logger.severe("Exception while creating database table:");
			e.printStackTrace();
		}
		logger.info(Logger.readingFromDatabaseText);
		readAllFromDatabase();
		logger.info(Logger.schedulingTasksText);
		if (keepWarpsLoaded) {
			Bukkit.getScheduler().runTaskLater(MartijnsWarpsPlugin.instance(), () -> {
				for (Warp warp : warps) {
					if (warp.getKeepLoaded().isPresent() && warp.getKeepLoaded().get() == KeepLoaded.ALWAYS) { 
						loadRadiusAroundWarp(warp);
					}
				}
			}, 1L);
		}
	}
	
	final AbstractTableWithRowLookup<String, Warp, Warp> databaseTable;
	
	@Getter
	List<Warp> warps = new ArrayList<>();
	private Map<String, Warp> warpsById;
	private Map<String, Warp> warpsByNormalizedAlias;
	
	public void addWarp(Warp warp) {
		warps.add(warp);
		saveToDatabase(warp);
		recalculateWarpsByIdOrLowerCaseAlias();
	}
	
	public void removeWarp(Warp warp) {
		warps.remove(warp);
		databaseTable.deleteRow(warp, e -> {
			logger.severe("Exception while removing warp from database:");
			e.printStackTrace();
		});
		recalculateWarpsByIdOrLowerCaseAlias();
	}
	
	public Optional<Warp> getWarpById(String id) {
		return Optional.ofNullable(warpsById.get(id));
	}
	
	public List<Warp> getVisibleWarpsSorted(Player player) {
		return CollectionUtils.getSorted(getVisibleWarps(player));
	}
	
	public List<Warp> getVisibleWarps(Player player) {
		return warps.stream().filter(warp -> warp.isVisibleTo(player)).collect(Collectors.toList());
	}
	
	public List<Warp> getUsedWarps(Player player) {
		return PlayerSettingsManager.instance().getPlayerSettings(player).getUsedWarpIds().orElse(Collections.emptyList()).stream().map(warpsById::get).filter(Objects::nonNull).collect(Collectors.toList());
	}
	
	public Optional<Warp> getWarpByGivenArguments(String... arguments) {
		return getWarpByGivenString(String.join(" ", arguments));
	}
	
	public Optional<Warp> getWarpByGivenString(String givenString) {
		return Optional.ofNullable(warpsByNormalizedAlias.get(normalizeAlias(givenString)));
	}
	
	public Optional<Warp> getSpawnWarp() {
		return getWarpByGivenString(spawnWarpName);
	}
	
	public static String normalizeAlias(String alias) {
		return alias.toLowerCase().replaceAll("[\\_\\- \\:\\/\\.\\:\\!\\?\\<\\>\\,\\~\\(\\)\\@\\*\\+\\|]", "");
	}
	
	//TODO make sure this method is called appropriately
	public void recalculateWarpsByIdOrLowerCaseAlias() {
		warpsById = new HashMap<>();
		warpsByNormalizedAlias = new HashMap<>();
		for (Warp warp : warps) {
			warpsById.put(warp.getId(), warp);
			warp.getAliases().ifPresent(aliases -> aliases.forEach(alias -> warpsByNormalizedAlias.put(normalizeAlias(alias), warp)));
			warpsByNormalizedAlias.put(normalizeAlias(warp.getId()), warp);
			warp.getDisplayName().ifPresent(name -> warpsByNormalizedAlias.put(normalizeAlias(name), warp));
		}
	}
	
	public void executeWarpCommand(Player player, String... arguments) {
		PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(player);
		if (arguments.length == 0) {
			ActivityManager.instance().startActivity(new WarpSelectionActivity(player, new ItemizedSelectionActivityCaller<Warp>() {
				
				@Override
				public void exitButtonClicked() {
					try {
						InterfaceInventoryManager.instance().planToCloseInterfaceInventory(playerIdentifier.getPlayer());
					} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
				}
				
				@Override
				public void escapeKeyPressed() {
					exitButtonClicked();
				}
				
				@Override
				public void selected(Warp itemizedObject, int itemizedObjectIndex, int pageLookingAt, ClickType clickType, boolean mayBeDoubleClick) {
					try {
						teleportPlayerToWarp(playerIdentifier.getPlayer(), itemizedObject);
					} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
				}
				
			}));
			return;
		}
		String nameToSearchFor = StringUtils.concatenateSpaced(arguments);
		Optional<Warp> optionalWarp = getWarpByGivenString(nameToSearchFor);
		if (!optionalWarp.isPresent()) {
			Locale.sendNoWarpExists(player, nameToSearchFor);
			player.sendMessage(ChatColor.WHITE + "Use " + ChatColor.GREEN + "/" + CommandName.WARP.name + ChatColor.WHITE + " to see an overview of the warps.");
			return;
		}
		teleportPlayerToWarp(player, optionalWarp.get());
	}
	
	public void teleportPlayerToWarp(Player player, Warp warp) {
		if (keepWarpsLoaded && warp.getKeepLoaded().isPresent() && warp.getKeepLoaded().get() == KeepLoaded.IF_USED) {
			loadRadiusAroundWarp(warp);
		}
		try {
			WorldUtils.teleport(player, warp.getLocation().getLocation(), MartijnsWarpsPlugin.instance(), true, true, true, true, player, result -> {
				if (result) {
					logger.info(player.getName() + " warped to " + warp.getDisplayName().map(ChatColor::stripColor).orElse(warp.getId()));
				} else {
					logger.info(player.getName() + " tried to warp to " + warp.getDisplayName().map(ChatColor::stripColor).orElse(warp.getId()) + ", but the teleport was blocked by a blocker");
				}
			});
		} catch (@SuppressWarnings("unused") WorldDoesNotExistException e) {
			player.sendMessage(ChatColor.WHITE + "The warp is in a parallel universe and could not be reached.");
		}
		Setting<List<String>> usedWarpIdsSetting = PlayerSettingsManager.instance().getPlayerSettings(player).getUsedWarpIds();
		List<String> usedWarpIds = usedWarpIdsSetting.orElse(new ArrayList<>());
		if (!usedWarpIds.contains(warp.getId())) {
			usedWarpIds.add(warp.getId());
			usedWarpIdsSetting.set(usedWarpIds);
		}
	}
	
	public Optional<Warp> getClosestWarp(Player player) {
		return getClosestWarp(player.getLocation(), Double.POSITIVE_INFINITY);
	}
	
	public Optional<Warp> getClosestWarp(Player player, double maxDistance) {
		return getClosestWarp(player.getLocation(), getVisibleWarps(player), maxDistance);
	}
	
	public Optional<Warp> getClosestWarp(Location location) {
		return getClosestWarp(location, Double.POSITIVE_INFINITY);
	}
	
	public Optional<Warp> getClosestWarp(Location location, double maxDistance) {
		return getClosestWarp(location, getWarps(), maxDistance);
	}
	
	public Optional<Warp> getClosestWarp(Location location, Iterable<Warp> possibleWarps) {
		return getClosestWarp(location, possibleWarps, Double.POSITIVE_INFINITY);
	}
	
	public Optional<Warp> getClosestWarp(Location location, Iterable<Warp> possibleWarps, double maxDistance) {
		Warp foundWarp = null;
		for (Warp possibleWarp : possibleWarps) {
			try {
				if (possibleWarp.getLocation().getWorld().equals(location.getWorld())) {
					double distance = possibleWarp.getDistance(location);
					if (distance < maxDistance || maxDistance == Double.POSITIVE_INFINITY) {
						if (foundWarp == null || distance < foundWarp.getDistance(location)) {
							foundWarp = possibleWarp;
						}
					}
				}
			} catch (@SuppressWarnings("unused") WorldDoesNotExistException e) {}
		}
		return Optional.ofNullable(foundWarp);
	}
	
	private final Set<Warp> loadedWarps = new HashSet<>();
	
	public void loadRadiusAroundWarp(Warp warp) {
		if (!keepWarpsLoaded) {
			return;
		}
		if (warp.getKeepLoadedRadius().isEmpty()) {
			return;
		}
		if (!loadedWarps.add(warp)) {
			return;
		}
		ChunkCoordinates chunkCoordinates = warp.getChunk();
		int keepLoadedRadius = warp.getKeepLoadedRadius().get();
		for (int dx = -keepLoadedRadius; dx <= keepLoadedRadius; dx++) {
			for (int dz = -keepLoadedRadius; dz <= keepLoadedRadius; dz++) {
				MultipleChunkTickets.incrementTicketCount(MartijnsWarpsPlugin.instance(), chunkCoordinates.getRelative(dx, dz));
			}
		}
	}
	
	public void unloadRadiusAroundWarp(Warp warp) {
		if (!keepWarpsLoaded) {
			return;
		}
		if (warp.getKeepLoadedRadius().isEmpty()) {
			return;
		}
		if (!loadedWarps.remove(warp)) {
			return;
		}
		ChunkCoordinates chunkCoordinates = warp.getChunk();
		int keepLoadedRadius = warp.getKeepLoadedRadius().get();
		for (int dx = -keepLoadedRadius; dx <= keepLoadedRadius; dx++) {
			for (int dz = -keepLoadedRadius; dz <= keepLoadedRadius; dz++) {
				MultipleChunkTickets.decrementTicketCount(MartijnsWarpsPlugin.instance(), chunkCoordinates.getRelative(dx, dz));
			}
		}
	}
	
	//TODO make sure this method is called appropriately
	public void saveToDatabase(Warp warp) {
		databaseTable.saveRow(warp, e -> {
			logger.severe("Exception while saving warp to database:");
			e.printStackTrace();
		});
	}
	
	private void readAllFromDatabase() {
		int version;
		try {
			version = MartijnsWarpsPlugin.instance().getDatabaseManager().getDatabase().getVersion();
		} catch (IOException | SQLException e) {
			logger.severe("Exception while reading database version:");
			e.printStackTrace();
			return;
		}
		if (version <= 1) {
			try {
				for (Warp warp : databaseTable.getAllRowValues()) {
					warps.add(warp);
				}
			} catch (IOException | SQLException e) {
				logger.severe("Exception while reading warps from database:");
				e.printStackTrace();
			}
		} else {
			logger.severe("Unable to read warps from database with version " + version);
		}
		recalculateWarpsByIdOrLowerCaseAlias();
	}
	
}
