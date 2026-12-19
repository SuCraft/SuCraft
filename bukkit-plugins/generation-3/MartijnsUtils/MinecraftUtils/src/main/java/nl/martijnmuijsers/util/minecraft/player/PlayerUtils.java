package nl.martijnmuijsers.util.minecraft.player;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import lombok.experimental.UtilityClass;
import nl.martijnmuijsers.util.collection.Pair;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.world.WorldUtils;
import nl.martijnmuijsers.util.string.StringUtils;

@UtilityClass
public class PlayerUtils {
	
	private @Nullable Logger logger = null;
	public @NotNull Logger getLogger() {
		if (logger == null) {
			logger = new Logger(false, "Utils / Players");
		}
		return logger;
	}
	
	private final List<Predicate<Player>> vanishedProviders = new ArrayList<>();
	
	//TODO make MartijnsVanish use this
	// Actually, maybe not necessary due to added canSee check
	public void registerVanishedProvider(Predicate<Player> vanishedProvider) {
		vanishedProviders.add(vanishedProvider);
	}
	
	public boolean isVanished(Player player) {
		for (Predicate<Player> vanishedProvider : vanishedProviders) {
			if (vanishedProvider.test(player)) {
				return true;
			}
		}
		// Otherwise, if not registered, we can just check if there exists at least one other online player that can't see this player, then we regard them as vanished
		for (Player otherPlayer : Bukkit.getOnlinePlayers()) {
			if (!otherPlayer.getUniqueId().equals(player.getUniqueId())) {
				if (!otherPlayer.canSee(player)) {
					return true;
				}
			}
		}
		return false;
	}
	
	private Map<String, Map<String, Pair<String, UUID>>> lowerCaseToOriginalCasePlayerNameAndUUIDMaps = new HashMap<>();
	
	/**
	 * This uses the default world name, to get the playerdata folder worldname/playerdata, where worldname is the name of the first world (Bukkit.getWorlds().get(0))
	 */
	public Map<String, Pair<String, UUID>> loadLowerCaseToOriginalCasePlayerNameAndUUIDMap() {
		return loadLowerCaseToOriginalCasePlayerNameAndUUIDMap(WorldUtils.getMainWorld().getName()+"/playerdata");
	}
	
	public Map<String, Pair<String, UUID>> loadLowerCaseToOriginalCasePlayerNameAndUUIDMap(String worldPlayerDataFolder) {
		Map<String, Pair<String, UUID>> lowerCaseToOriginalCaseNames = lowerCaseToOriginalCasePlayerNameAndUUIDMaps.get(worldPlayerDataFolder);
		if (lowerCaseToOriginalCaseNames == null) {
			lowerCaseToOriginalCaseNames = new HashMap<>();
			for (File worldPlayerDataFile : new File(worldPlayerDataFolder).listFiles()) {
				if (worldPlayerDataFile.getName().endsWith(".dat")) {
					String playerUUIDString = worldPlayerDataFile.getName().substring(0, worldPlayerDataFile.getName().length()-".dat".length());
					try {
						UUID playerUUID = UUID.fromString(playerUUIDString);
						OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(playerUUID);
						if (offlinePlayer != null) {
							String name = offlinePlayer.getName();
							if (name != null) {
								Pair<String, UUID> existingOriginalCasePlayerNameAndUUID = lowerCaseToOriginalCaseNames.get(name.toLowerCase());
								boolean replace = false;
								if (existingOriginalCasePlayerNameAndUUID == null) {
									replace = true;
								} else {
									OfflinePlayer existingOfflinePlayer = Bukkit.getOfflinePlayer(existingOriginalCasePlayerNameAndUUID.second());
									if (offlinePlayer.getLastLogin() > existingOfflinePlayer.getLastLogin()) {
										replace = true;
									} else if (offlinePlayer.getLastLogin() == existingOfflinePlayer.getLastLogin()) {
										if (StringUtils.countCapitalLetters(name) > StringUtils.countCapitalLetters(existingOriginalCasePlayerNameAndUUID.first())) {
											replace = true;
										}
									}
								}
								if (replace) {
									lowerCaseToOriginalCaseNames.put(name.toLowerCase(), new Pair<>(name, playerUUID));
								}
							}
						}
					} catch (@SuppressWarnings("unused") Exception e) {}
				}
			}
			lowerCaseToOriginalCasePlayerNameAndUUIDMaps.put(worldPlayerDataFolder, lowerCaseToOriginalCaseNames);
		}
		return lowerCaseToOriginalCaseNames;
	}
	
	/*
	public static boolean doesMojangAccountExistForName(String playerName) {
		PlayerProfile profile = Bukkit.createProfile(playerName);
		if (profile.completeFromCache(true, true)) {
			getLogger().info("Found a Mojang account for player with name '" + playerName + "' in cache, with UUID '" + profile.getId() + "'");
			return true;
		}
		getLogger().info("Doing Mojang account lookup for player with name '" + playerName + "'...");
		if (profile.complete(false, true)) {
			getLogger().info("Found a Mojang account for player with name '" + playerName + "' after lookup, with UUID '" + profile.getId() + "'");
			return true;
		}
		return false;
	}
	*/
	
	/**
	 * @return an empty optional if it cannot be determined (maybe rate-limited or connection issue, or format error of result)
	 */
	@SuppressWarnings("deprecation")
	public @NotNull Optional<Boolean> doesMojangAccountExistForName(@NotNull String playerName) {
		getLogger().info("Doing Mojang account lookup for player with name '" + playerName + "'...");
		String uuid = "";
		try (BufferedReader in = new BufferedReader(new InputStreamReader(new URL("https://api.mojang.com/users/profiles/minecraft/" + playerName).openStream()))) {
			uuid = (((JsonObject) new JsonParser().parse(in)).get("id")).toString().replaceAll("\"", "");
			uuid = uuid.replaceAll("(\\w{8})(\\w{4})(\\w{4})(\\w{4})(\\w{12})", "$1-$2-$3-$4-$5");
		} catch (Exception e) {
			getLogger().info("Found no Mojang account for player with name '" + playerName + "' (resulted in exception of type " + e.getClass().getName() + ")");
			return Optional.empty();
		}
		boolean exists = !uuid.isBlank();
		if (exists) {
			getLogger().info("Found a Mojang account for player with name '" + playerName + "' and UUID '" + uuid + "'");
		} else {
			getLogger().info("Found no Mojang account for player with name '" + playerName + "' (resulting UUID is blank)");
		}
		return Optional.of(exists);
	}
	
	public final long millisIn24Hours = 1000L * 3600 * 24;
	
	private final long numberOfUniquePlayersThatJoinedInTheLast24HoursLastLookupTimeValidityInMillis = 1000L * 60 * 10; // 10 minutes
	
	private @Nullable Integer numberOfUniquePlayrsThatJoinedInTheLast24HoursAtLastLookup = null;
	private long numberOfUniquePlayersThatJoinedInTheLast24HoursLastLookupTimestamp = 0;
	
	public int getNumberOfUniquePlayersThatJoinedInTheLast24Hours() {
		if (numberOfUniquePlayrsThatJoinedInTheLast24HoursAtLastLookup == null || numberOfUniquePlayersThatJoinedInTheLast24HoursLastLookupTimestamp + numberOfUniquePlayersThatJoinedInTheLast24HoursLastLookupTimeValidityInMillis < System.currentTimeMillis()) {
			numberOfUniquePlayrsThatJoinedInTheLast24HoursAtLastLookup = 0;
			numberOfUniquePlayersThatJoinedInTheLast24HoursLastLookupTimestamp = System.currentTimeMillis();
			for (File file : new File(Bukkit.getWorlds().get(0).getName() + "/playerdata/").listFiles()) {
				if (!file.isDirectory()) {
					if (file.getName().endsWith(".dat")) {
						long lastModified = file.lastModified();
						long currentTime = System.currentTimeMillis();
						if (lastModified >= currentTime - millisIn24Hours && lastModified <= currentTime) {
							numberOfUniquePlayrsThatJoinedInTheLast24HoursAtLastLookup++;
						}
					}
				}
			}
		}
		return numberOfUniquePlayrsThatJoinedInTheLast24HoursAtLastLookup;
	}
	
	public boolean isPlayerNameLegal(String name) {
		if (name.length() < 2 || name.length() > 16) {
			return false;
		}
		for (char c : name.toCharArray()) {
			if (!((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || (c == '_'))) {
				// The username is illegal: shouldn't invoke a command with this name or such
				return false;
			}
		}
		return true;
	}
	
}
