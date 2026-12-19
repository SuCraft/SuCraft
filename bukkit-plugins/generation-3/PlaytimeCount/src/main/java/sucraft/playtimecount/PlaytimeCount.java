package sucraft.playtimecount;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

public class PlaytimeCount extends JavaPlugin implements Listener {
	
	private static final long addPlaytimeSecondsInterval = 60;
	private static final long defaultTimeoutSeconds = 3*3600;
	
	public static PlaytimeCount instance = null;
	
	@Override
	public void onEnable() {
		instance = this;
		Bukkit.getPluginManager().registerEvents(this, this);
		Database.initialize();
		for (Player player : Bukkit.getOnlinePlayers()) {
			loadPlayerData(player);
		}
		new BukkitRunnable() {
			
			@Override
			public void run() {
				for (Player player : Bukkit.getOnlinePlayers()) {
					secondsPlaytimeByPlayer.put(player.getUniqueId(), secondsPlaytimeByPlayer.get(player.getUniqueId()) + addPlaytimeSecondsInterval);
				}
			}
			
		}.runTaskTimer(this, addPlaytimeSecondsInterval*20, addPlaytimeSecondsInterval*20);
	}
	
	@Override
	public void onDisable() {
		for (Player player : Bukkit.getOnlinePlayers()) {
			savePlayerData(player);
			unloadPlayerData(player);
		}
	}
	
	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void onPlayerJoin(PlayerJoinEvent event) {
		loadPlayerData(event.getPlayer());
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerQuit(PlayerQuitEvent event) {
		savePlayerData(event.getPlayer());
		unloadPlayerData(event.getPlayer());
	}
	
	public final Set<UUID> playersWithLoadedData = new HashSet<>();
	public final Map<UUID, Long> secondsPlaytimeByPlayer = new HashMap<>();
	public final Map<UUID, Boolean> canSkipTimeoutByPlayer = new HashMap<>();
	public final Set<UUID> playersLoggedInThisSession = new HashSet<>();
	public final Set<UUID> olderPlayers = new HashSet<>();
	
	private void loadPlayerData(Player player) {
		UUID uuid = player.getUniqueId();
		if (playersWithLoadedData.contains(uuid)) {
			return;
		}
		playersWithLoadedData.add(uuid);
		Database.get().loadPlayer(uuid);
		if (!playersLoggedInThisSession.contains(uuid)) {
			playersLoggedInThisSession.add(uuid);
			new Thread(() -> {
				String uuidString = uuid.toString();
				try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(Database.folder+"/older_players.txt")))) {
					String line;
					while ((line = reader.readLine()) != null) {
						if (line.equals(uuidString)) {
							synchronized (olderPlayers) {
								olderPlayers.add(uuid);
							}
							return;
						}
					}
				} catch (IOException e) {
					Log.warning("IOException while reading older players file:");
					e.printStackTrace();
				}
			}).start();
		}
	}
	
	private void savePlayerData(Player player) {
		UUID uuid = player.getUniqueId();
		if (!playersWithLoadedData.contains(uuid)) {
			return;
		}
		Database.get().savePlayer(uuid);
	}
	
	private void unloadPlayerData(Player player) {
		UUID uuid = player.getUniqueId();
		if (!playersWithLoadedData.contains(uuid)) {
			return;
		}
		playersWithLoadedData.remove(uuid);
		secondsPlaytimeByPlayer.remove(uuid);
		canSkipTimeoutByPlayer.remove(uuid);
	}
	
	public boolean hasPlayedAtLeast(Player player, long seconds) {
		UUID uuid = player.getUniqueId();
		Long playedSeconds = secondsPlaytimeByPlayer.get(uuid);
		return playedSeconds != null && playedSeconds >= seconds;
	}
	
	public boolean hasPlayedAtLeastOrIsOldPlayer(Player player, long seconds) {
		synchronized (olderPlayers) {
			if (olderPlayers.contains(player.getUniqueId())) {
				return true;
			}
		}
		return hasPlayedAtLeast(player, seconds);
	}
	
	public boolean isInTimeout(Player player, long timeoutSeconds) {
		UUID uuid = player.getUniqueId();
		if (canSkipTimeoutByPlayer.get(uuid)) {
			return false;
		}
		synchronized (olderPlayers) {
			if (olderPlayers.contains(uuid)) {
				return false;
			}
		}
		return !hasPlayedAtLeast(player, timeoutSeconds);
	}
	
	public boolean isInDefaultTimeout(Player player) {
		return isInTimeout(player, defaultTimeoutSeconds);
	}
	
}
