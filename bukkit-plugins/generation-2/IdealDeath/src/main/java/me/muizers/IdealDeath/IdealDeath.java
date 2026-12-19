package me.muizers.IdealDeath;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map.Entry;
import java.util.Scanner;
import java.util.Set;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.scheduler.BukkitRunnable;
import org.sucraft.common.chunk.ChunkCoordinates;

import nl.martijnmuijsers.util.minecraft.bukkit.SchedulerUtils;
import nl.martijnmuijsers.util.minecraft.world.MultipleChunkTickets;
import nl.martijnmuijsers.util.minecraft.world.WorldUtils;

/*
import me.muizers.AchievementHiscores.AchievementHiscores;
*/

public class IdealDeath extends JavaPlugin implements Listener {
	
	private static IdealDeath instance = null;
	
	/* ACHIEVEMENTS DISABLED */
	/*
	Main achievementsPlugin = null;
	final String achievementsPluginName = "Achievements";
	final StatDefinition<NoStatKey, Long> achievementsPVPKillStatDefinition = StoredStatDefinition.create(NoStatKey.class, Long.class, LongAddCombinationStrategy.INSTANCE, "idealdeath_pvp_kill", Optional.of("idealdeath_pvp_die"));
	final StatDefinition<NoStatKey, Long> achievementsPVPDieStatDefinition = StoredStatDefinition.create(NoStatKey.class, Long.class, LongAddCombinationStrategy.INSTANCE, "idealdeath_pvp_die", Optional.of("idealdeath_pvp_kill"));
	*/
	
	//private HashSet<Location> respawnLocations = new HashSet<>();
	private HashMap<String, Location> deathLocations = new HashMap<>();
	private HashMap<String, Integer> teleportTimes = new HashMap<>();
	
	private static String[] defeatMessages = new String[] {
		"%k has murdered %v!",
		"%v was slain by %k",
		"%v was defeated by %v!",
		"%k killed %v!",
		"%v died at the hand of %k!",
		"%v was killed by %k in cold blood!",
		"%k won a battle with %v!",
		"%v died before %k did!",
		"%k dealt the final blow to %v!",
		"%v collapsed before %k!",
		"%k triumphed over %v!",
		"%v faced extermination by %k!",
		"%k vanquished %v!",
		"%v was assassinated by %k!",
		"%v was wiped out by %k!",
		"%k executed %v!",
		"%v was finished by %k!",
		"%k put an end to %v!",
		"%k eradicated %v!",
		"%k eliminated %v!",
		"%k annihilated %v!",
		"%v was liquidated by %k!"
	};
	
	/** The time players have to do deathtp, in ticks **/
	private static final int initialTeleportTime = 24000;

	public static final boolean keepDeathLocationsLoaded = true;
	private static final int keepDeathLocationLoadedRadius = 2;
	public static final boolean keepRespawnLocationsLoadedDuringDeath = true;//TODO implement
	private static final int keepRespawnLocationLoadedRadius = 2;//TODO implement
	
	@Override
	public void onEnable() {
		instance = this;
		/* ACHIEVEMENTS DISABLED */
		/*
		log("Searching for " + achievementsPluginName + "...");
		achievementsPlugin = (Main) getServer().getPluginManager().getPlugin(achievementsPluginName);
		if (achievementsPlugin != null) {
			log("Hooked into " + achievementsPlugin.getDescription().getName() + " " + achievementsPlugin.getDescription().getVersion() + "!");
			log("Registering stats");
			Stats.get().registerDefinition(achievementsPVPKillStatDefinition);
			Stats.get().registerDefinition(achievementsPVPDieStatDefinition);
		} else {
			log("Could not find " + achievementsPluginName + "!");
		}
		*/
		//getServer().dispatchCommand(getServer().getConsoleSender(), "gameRule keepInventory true");
		//loadRespawnLocations();
		loadDeathLocations();
		createDirectory("plugins/IdealDeath");
		log("IdealDeath enabled!");
		getServer().getPluginManager().registerEvents(this, this);
		getServer().getScheduler().scheduleSyncRepeatingTask(this, new Runnable() {
			@Override
			public void run() {
				HashMap<String, Integer> newTeleportTimes = new HashMap<>();
				for (Entry<String, Integer> entry : teleportTimes.entrySet()) {
					@SuppressWarnings("deprecation")
					OfflinePlayer offlinePlayer = getServer().getOfflinePlayer(entry.getKey());
					int value = entry.getValue();
					int newValue;
					if (offlinePlayer.isOnline()) {
						newValue = value-20;
					} else {
						newValue = value-1;
					}
					if (newValue > 0) {
						newTeleportTimes.put(entry.getKey(), newValue);
						if (offlinePlayer.isOnline()) {
							Player player = (Player) offlinePlayer;
							if (newValue <= 12000 && value > 12000) {
								player.sendMessage(ChatColor.GRAY + "Your grave teleport has 10 minutes left.");
							} else if (newValue <= 6000 && value > 6000) {
								player.sendMessage(ChatColor.GRAY + "Your grave teleport has 5 minutes left.");
							} else if (newValue <= 1200 && value > 1200) {
								player.sendMessage(ChatColor.GRAY + "Your grave teleport has 1 minute left.");
							}
						}
					} else {
						if (keepDeathLocationsLoaded) {
							unloadRadiusAroundDeathLocation(entry.getKey());
						}
						deathLocations.remove(entry.getKey());
						if (offlinePlayer.isOnline()) {
							((Player) offlinePlayer).sendMessage(ChatColor.GRAY + "Your grave teleport has expired.");
						}
					}
				}
				teleportTimes = newTeleportTimes;
			}
		}, 20, 20);
		getServer().getScheduler().scheduleSyncRepeatingTask(this, new Runnable() {
			@Override
			public void run() {
				saveDeathLocations();
			}
		}, 1200, 1200);
	}
	
	@Override
	public void onDisable() {
		saveDeathLocations();
		log("IdealDeath disabled!");
	}
	
	/*@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void onDeath1(PlayerDeathEvent event) {
		System.out.println(event.getEntity().getName() + " LOWEST: " + event.getDeathMessage());
	}
	
	@EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
	public void onDeath2(PlayerDeathEvent event) {
		System.out.println(event.getEntity().getName() + " LOW: " + event.getDeathMessage());
	}
	
	@EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
	public void onDeath3(PlayerDeathEvent event) {
		System.out.println(event.getEntity().getName() + " NORMAL: " + event.getDeathMessage());
	}
	
	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void onDeath4(PlayerDeathEvent event) {
		System.out.println(event.getEntity().getName() + " HIGH: " + event.getDeathMessage());
	}
	
	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void onDeath5(PlayerDeathEvent event) {
		System.out.println(event.getEntity().getName() + " HIGHEST: " + event.getDeathMessage());
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onDeath6(PlayerDeathEvent event) {
		System.out.println(event.getEntity().getName() + " MONITOR: " + event.getDeathMessage());
		System.out.println("Handlers:");
		for (RegisteredListener listener : PlayerDeathEvent.getHandlerList().getRegisteredListeners()) {
			System.out.println("- " + listener.getPlugin().getName() + " " + listener.getPriority() + ": " + listener.getClass().getName());
		}
	}*/
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onRespawn(PlayerRespawnEvent event) {
		log(event.getPlayer().getName() + " respawned at: " + event.getRespawnLocation());
	}
	
	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void onDeath(PlayerDeathEvent event) {
		Player player = event.getEntity();
		boolean killedInSafePVP = false;
		Player killer = null;
		EntityDamageEvent lastDamageEvent = player.getLastDamageCause();
		if (lastDamageEvent instanceof EntityDamageByEntityEvent) {
			EntityDamageByEntityEvent alternateEvent = (EntityDamageByEntityEvent) lastDamageEvent;
			Entity damager = alternateEvent.getDamager();
			if (damager instanceof Player) {
				killedInSafePVP = true;
				killer = (Player) damager;
			} else if (damager instanceof Projectile) {
				ProjectileSource shooter = ((Projectile) damager).getShooter();
				if (shooter instanceof Player) {
					killedInSafePVP = true;
					killer = (Player) shooter;
				}
			}
		}
		Location deathLocation = player.getLocation();
		log(player.getName() + " died at: " + deathLocation);
		String lowerCasePlayerName = player.getName().toLowerCase();
		if (keepDeathLocationsLoaded) {
			unloadRadiusAroundDeathLocation(lowerCasePlayerName);
		}
		deathLocations.put(lowerCasePlayerName, deathLocation);
		if (keepDeathLocationsLoaded) {
			loadRadiusAroundDeathLocation(lowerCasePlayerName);
		}
		teleportTimes.put(lowerCasePlayerName, initialTeleportTime);
		if (killedInSafePVP) {
			event.setDeathMessage(getDefeatMessage(player, killer));
			ItemStack headItem = new ItemStack(Material.PLAYER_HEAD);
			ItemMeta itemMeta = headItem.getItemMeta();
			if (itemMeta instanceof SkullMeta) {
				SkullMeta skullMeta = (SkullMeta) itemMeta;
				skullMeta.setOwningPlayer(player);
				headItem.setItemMeta(skullMeta);
				deathLocation.getWorld().dropItem(deathLocation, headItem);
			}
		}
		new BukkitRunnable() {
			
			@Override
			public void run() {
				// Replaced by SuCraft-DeathMessages
//				sendQuote(player);
				player.sendMessage(ChatColor.GREEN + "Use " + ChatColor.WHITE + "/grave" + ChatColor.GREEN + " to go back to your grave.");
			}
			
		}.runTaskLater(this, 2);
	}
	
	/*
	@EventHandler(priority = EventPriority.MONITOR)
	public void onEntityDamage(EntityDamageEvent event) {
		if (!event.isCancelled()) {
			Entity entity = event.getEntity();
			if (entity instanceof Player) {
				Player player = (Player) entity;
				if (player.getGameMode() == GameMode.CREATIVE) {
					event.setCancelled(true);
					event.setDamage(0);
					return;
				}
				boolean killedInSafePVP = false;
				Player killer = null;
				if (event instanceof EntityDamageByEntityEvent) {
					EntityDamageByEntityEvent alternateEvent = (EntityDamageByEntityEvent) event;
					Entity damager = alternateEvent.getDamager();
					if (damager instanceof Player) {
						killedInSafePVP = true;
						killer = (Player) damager;
					} else if (damager instanceof Projectile) {
						ProjectileSource shooter = ((Projectile) damager).getShooter();
						if (shooter instanceof Player) {
							killedInSafePVP = true;
							killer = (Player) shooter;
						}
					}
				}
				if (player.getHealth()-event.getFinalDamage() <= 0) {
					playerIsDead(player, killedInSafePVP, killer);
					event.setCancelled(true);
					event.setDamage(0);
				}
			}
		}
	}
	*/
	
	/** Stop killer potions **/
	@EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
	public void onEntityRegainHealth(EntityRegainHealthEvent event) {
		Entity entity = event.getEntity();
		if (entity instanceof Player) {
			Player player = (Player) entity;
			double resultingHealth = player.getHealth()+event.getAmount();
			if (resultingHealth > 10000 || resultingHealth < 0) {
				event.setCancelled(true);
				event.setAmount(0);
			}
		}
	}
	
	private static String getDefeatMessage(Player victim, Player killer) {
		return ChatColor.RED + "PVP"/* + ChatColor.GRAY + " Minigame"*/ + ChatColor.DARK_GRAY + " - " + ChatColor.WHITE + defeatMessages[(int) Math.floor(defeatMessages.length*Math.random())].replaceAll("%v", ChatColor.AQUA + victim.getName() + ChatColor.WHITE).replaceAll("%k", ChatColor.AQUA + killer.getName() + ChatColor.WHITE);
	}
	
	public static IdealDeath getInstance() {
		return instance;
	}
	
	/*
	private static Location snapLocation(Location location) {
		float newPitch = round(location.getPitch(), 45);
		if (newPitch > 90) {
			newPitch = 90;
		}
		if (newPitch < -90) {
			newPitch = -90;
		}
		float newYaw = round(location.getYaw(), 45);
		if (newYaw > 180) {
			newYaw -= 360;
		}
		if (newYaw < -180) {
			newYaw += 180;
		}
		double newX = round(location.getX(), 0.5);
		double newY = round(location.getY(), 0.5);
		double newZ = round(location.getZ(), 0.5);
		return new Location(location.getWorld(), newX, newY, newZ, newYaw, newPitch);
	}
	*/
	
	/*
	private static float round(float value, float round) {
		return Math.round(value/round)*round;
	}
	*/
	
	/*
	private static double round(double value, double round) {
		return Math.round(value/round)*round;
	}
	*/
	
	static void log(String msg) {
		Bukkit.getConsoleSender().sendMessage(msg);
	}
	
	/*
	private void addRespawnLocation(Location location) {
		Location actualLocation = snapLocation(location);
		respawnLocations.add(actualLocation);
		saveRespawnLocations();
	}
	*/
	
	/*
	@SuppressWarnings("resource")
	private void loadRespawnLocations() {
		BufferedReader stream = createReadStream("plugins/IdealDeath/respawnLocations.txt");
		if (stream != null) {
			try {
				for (String line = stream.readLine(); line != null; line = stream.readLine()) {
					try {
						String[] split = line.split(":");
						respawnLocations.add(new Location(getServer().getWorld(split[0]), Double.parseDouble(split[1]), Double.parseDouble(split[2]), Double.parseDouble(split[3]), Float.parseFloat(split[4]), Float.parseFloat(split[5])));
					} catch (Exception e) {}
				}
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		try {
			if (stream != null) {
				stream.close();
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	*/
	
	/*
	@SuppressWarnings("resource")
	private void saveRespawnLocations() {
		try {
			PrintStream stream = createWriteStream("plugins/IdealDeath/respawnLocations.txt");
			for (Location location : respawnLocations) {
				stream.println(location.getWorld().getName()+":"+location.getX()+":"+location.getY()+":"+location.getZ()+":"+location.getYaw()+":"+location.getPitch());
			}
			stream.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	*/
	
	@SuppressWarnings("resource")
	public void loadDeathLocations() {
		BufferedReader stream = createReadStream("plugins/IdealDeath/deathLocations.txt");
		if (stream != null) {
			try {
				for (String line = stream.readLine(); line != null; line = stream.readLine()) {
					try {
						String[] split = line.split(":");
						deathLocations.put(split[6], new Location(getServer().getWorld(split[0]), Double.parseDouble(split[1]), Double.parseDouble(split[2]), Double.parseDouble(split[3]), Float.parseFloat(split[4]), Float.parseFloat(split[5])));
						teleportTimes.put(split[6], Integer.parseInt(split[7]));
					} catch (Exception e) {}
				}
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		try {
			if (stream != null) {
				stream.close();
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	@SuppressWarnings("resource")
	public void saveDeathLocations() {
		try {
			PrintStream stream = createWriteStream("plugins/IdealDeath/deathLocations.txt");
			for (Entry<String, Location> entry : deathLocations.entrySet()) {
				try {
					Location location = entry.getValue();
					stream.println(location.getWorld().getName()+":"+location.getX()+":"+location.getY()+":"+location.getZ()+":"+location.getYaw()+":"+location.getPitch()+":"+entry.getKey()+":"+teleportTimes.get(entry.getKey()));
				} catch (Exception e) {}
			}
			stream.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	/** create a directory **/
	static void createDirectory(String fname) {
		File main_dirs;
		main_dirs = new File(fname);
		if (main_dirs.exists() == false) {
			main_dirs.mkdirs();
		}
	}
	
	/** returns a read stream that can be used, but it must be closed later **/
	static BufferedReader createReadStream(String filename) {
		FileInputStream fin;
		BufferedReader din = null;
		try {
			fin = new FileInputStream(filename);
			din = new BufferedReader(new InputStreamReader(fin));
		} catch (IOException e) {
			System.out.println("Error while creating read stream for " + filename);
		}
		return din;
	}
	
	/** returns a write stream that can be used, but it must be closed later **/
	static PrintStream createWriteStream(String filename) {
		FileOutputStream fout;
		PrintStream ps = null;
		try {
			fout = new FileOutputStream(filename);
			ps = new PrintStream(fout);
		} catch (IOException e) {
			System.out.println("Error while creating write stream for " + filename);
		}
		return ps;
	}
	
	/*
	public Location getNearestRespawnPoint(Location location) {
		Location bestLocation = null;
		double bestDistance = 1000000000;
		for (Location respawnLocation : respawnLocations) {
			if (respawnLocation.getWorld().getName().equalsIgnoreCase(location.getWorld().getName())) {
				double distance = location.distance(respawnLocation);
				if (distance < bestDistance) {
					bestLocation = respawnLocation;
					bestDistance = distance;
				}
			}
		}
		if (bestLocation == null) {
			return getBetterLocation(location.getWorld().getSpawnLocation());
		}
		return getBetterLocation(bestLocation);
	}
	*/
	
	/** when a command is executed **/
	@Override
	public boolean onCommand(CommandSender sender, Command cmd, String commandLabel, String[] args) {
		if (sender instanceof Player) {
			readCommand((Player) sender, commandLabel, args);
		} else {
			readConsoleCommand(commandLabel, args);
		}
		return false;
	}
	
	/** player commands **/
	@SuppressWarnings("unused")
	private void readCommand(Player player, String cmd, String[] args) {
		/*if (cmd.equalsIgnoreCase("setrespawn")) {
			if (player.hasPermission("idealdeath.setrespawn")) {
				addRespawnLocation(player.getLocation());
				player.sendMessage(ChatColor.GREEN + "Respawn location added!");
			} else {
				player.sendMessage(ChatColor.RED + "You don't have permission for that.");
			}
		} else */if (equalsParsed(cmd, "deathtp,grave,gravestone,death,dietp,deathteleport,tpdeath,teleportdeath,back,die,died,gravetp")) {
			if (deathLocations.containsKey(player.getName().toLowerCase())) {
				WorldUtils.teleport(
						player,
						deathLocations.get(player.getName().toLowerCase()),
						nl.martijnmuijsers.util.minecraft.wrapper.main.MartijnsUtilsWrapperPlugin.instance(),
						true,
						true,
						true,
						true,
						player,
						success -> { if (success) { player.sendMessage(ChatColor.AQUA + "Teleported to your grave."); } });
			} else {
				player.sendMessage(ChatColor.WHITE + "You have not died recently.");
			}
		}
	}
	
	/** console commands **/
	@SuppressWarnings("unused")
	private void readConsoleCommand(String cmd, String[] args) {}
	
	/** returns if the string equals one of the indices in the second string, where they are separated with a comma **/
	@SuppressWarnings("resource")
	private static boolean equalsParsed(String str, String indices) {
		boolean result = false;
		Scanner scanner = new Scanner(indices);
		scanner.useDelimiter(",");
		while (scanner.hasNext()) {
			if (str.equalsIgnoreCase(scanner.next())) {
				result = true;
			}
		}
		scanner.close();
		return result;
	}
	
	@EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
	public void onPlayerJoin(PlayerJoinEvent event) {
		final Player player = event.getPlayer();
		if (deathLocations.containsKey(player.getName().toLowerCase())) {
			SchedulerUtils.runLaterForPlayerIfStillOnline(this, player, onlinePlayer -> {
				if (deathLocations.containsKey(onlinePlayer.getName().toLowerCase())) {
					onlinePlayer.sendMessage(ChatColor.RED + "For your info: you still have a grave teleport.");
				}
			}, 40L);
		}
		if (keepDeathLocationsLoaded) {
			SchedulerUtils.runLaterForPlayerIfStillOnline(this, player, onlinePlayer -> {
				loadRadiusAroundDeathLocation(onlinePlayer.getName().toLowerCase());
			}, 1L);
		}
	}
	
	@EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
	public void onPlayerQuit(PlayerQuitEvent event) {
		if (keepDeathLocationsLoaded) {
			unloadRadiusAroundDeathLocation(event.getPlayer().getName().toLowerCase());
		}
	}
	
	private final Set<String> loadedDeathLocations = new HashSet<>();
	
	public void loadRadiusAroundDeathLocation(String lowerCasePlayerName) {
		if (!keepDeathLocationsLoaded) {
			return;
		}
		Location location = deathLocations.get(lowerCasePlayerName);
		if (location == null) {
			return;
		}
		if (!loadedDeathLocations.add(lowerCasePlayerName)) {
			return;
		}
		ChunkCoordinates chunkCoordinates = org.sucraft.common.location.LocationCoordinates.Companion.getCoordinates(location).getChunkCoordinates();
		for (int dx = -keepDeathLocationLoadedRadius; dx <= keepDeathLocationLoadedRadius; dx++) {
			for (int dz = -keepDeathLocationLoadedRadius; dz <= keepDeathLocationLoadedRadius; dz++) {
				MultipleChunkTickets.incrementTicketCount(this, chunkCoordinates.getRelative(dx, dz));
			}
		}
	}
	
	public void unloadRadiusAroundDeathLocation(String lowerCasePlayerName) {
		if (!keepDeathLocationsLoaded) {
			return;
		}
		Location location = deathLocations.get(lowerCasePlayerName);
		if (location == null) {
			return;
		}
		if (!loadedDeathLocations.remove(lowerCasePlayerName)) {
			return;
		}
		ChunkCoordinates chunkCoordinates = org.sucraft.common.location.LocationCoordinates.Companion.getCoordinates(location).getChunkCoordinates();
		for (int dx = -keepDeathLocationLoadedRadius; dx <= keepDeathLocationLoadedRadius; dx++) {
			for (int dz = -keepDeathLocationLoadedRadius; dz <= keepDeathLocationLoadedRadius; dz++) {
				MultipleChunkTickets.decrementTicketCount(this, chunkCoordinates.getRelative(dx, dz));
			}
		}
	}
	
	// Replaced by SuCraft-IdealDeath
//	private static void sendQuote(Player player) {
//		String msg = "";
//		String person = "";
//		int choice = (int) Math.floor(Math.random()*48);
//		switch (choice) {
//		case 0: default: msg = "Oh dear, you're dead!"; break;
//		case 1: msg = "Rest in peace."; break;
//		case 2: msg = "I desire the things which will destroy me in the end"; person = "Sylvia Plath"; break;
//		case 3: msg = "There is no end to this but death."; person = "Unknown"; break;
//		case 4: msg = "The day of my birth, my death began its walk. It is walking toward me, without hurrying."; person = "Jean Cocteau"; break;
//		case 5: msg = "Death is beautiful when to be seen as a law - it is as common as life."; person = "Henry David Thoreau"; break;
//		case 6: msg = "Living is what scares me. Dying is easy."; person = "Unknown"; break;
//		case 7: msg = "A man who would not die for something is not fit to live."; person = "Martin Luther King"; break;
//		case 8: msg = "I didn't attend the funeral, but I sent a nice letter saying I approved of it."; person = "Mark Twain"; break;
//		case 9: msg = "Our dead are never dead to us, until we have forgotten them."; person = "George Eliot"; break;
//		case 10: msg = "Suicide is man's way of telling God, 'You can't fire me - I quit.'"; person = "Bill Maher"; break;
//		case 11: msg = "I saw a few die of hunger; of eating, a hundred thousand."; person = "Benjamin Franklin"; break;
//		case 12: msg = "The life of the dead is placed in the memory of the living."; person = "Marcus Tullius Cicero"; break;
//		case 13: msg = "The day which we fear as our last is but the birthday of eternity."; person = "Lucius Annaeus Seneca"; break;
//		case 14: msg = "Die, verb: To stop sinning suddenly."; person = "Elbert Hubbard"; break;
//		case 15: msg = "A friend who does, it's something of you who dies."; person = "Gustave Flaubert"; break;
//		case 16: msg = "No one can confidently say that he will still be living tomorrow."; person = "Euripides"; break;
//		case 17: msg = "I'm not afraid of death; I just don't want to be there when it happens."; person = "Woody Allen"; break;
//		case 18: msg = "To the well-organized mind, death is but the next great adventure."; person = "J.K. Rowling"; break;
//		case 19: msg = "I'm the one that's got to die when it's time for me to die, so let me live my life the way I want to."; person = "Jimi Hendrix"; break;
//		case 20: msg = "Death ends a life, not a relationship."; person = "Mitch Albom"; break;
//		case 21: msg = "A thing is not necessarily true because a man dies for it."; person = "Oscar Wilde"; break;
//		case 22: msg = "I don't want to die without any scars."; person = "Chuck Palahniuk"; break;
//		case 23: msg = "Don't feel bad, I'm usually about to die."; person = "Rick Riordan"; break;
//		case 24: msg = "I could die for you. But I couldn't, and wouldn't, live for you."; person = "Ayn Rand"; break;
//		case 25: msg = "To die will be an awfully big adventure."; person = "J.M. Barrie"; break;
//		case 26: msg = "Better to flee from death than feel its grip."; person = "Homerus"; break;
//		case 27: msg = "When a great life sets it leaves an afterglow on the sky far into the night."; person = "Austin O'Malley"; break;
//		case 28: msg = "We all labour against our own cure, for death is the cure of all diseases."; person = "Thomas Browne"; break;
//		case 29: msg = "You only live twice. Once when you are born and once when you look death in the face."; person = "Ian Fleming"; break;
//		case 30: msg = "The world's an inn, and death the journey's end."; person = "John Dryden"; break;
//		case 31: msg = "As soon as one is born, one starts dying."; person = "Luigi Pirandello"; break;
//		case 32: msg = "Death doesn't bargain."; person = "August Strindberg"; break;
//		case 33: msg = "Death is when the monsters get you."; person = "Stephen King"; break;
//		case 34: msg = "No one on his deathbed ever said, 'I wish I had spent more time on my business.'"; person = "Paul E. Tsongas"; break;
//		case 35: msg = "Death is the dropping of the flower, that the fruit may swell."; person = "Henry Ward Beecher"; break;
//		case 36: msg = "Some people die, others just run out of fuel."; person = "Carmen Boullosa"; break;
//		case 37: msg = "There are some dead who are more alive than the living."; person = "Romain Rolland"; break;
//		case 38: msg = "We live as we die, and die as we live.."; person = "Edward Counsel"; break;
//		case 39: msg = "Death always leaves one singer to mourn."; person = "Katherine Anne Porter"; break;
//		case 40: msg = "Shun death, is my advice."; person = "Robert Browning"; break;
//		case 41: msg = "Death lies dormant in each of us and will bloom in time."; person = "Dean Koontz"; break;
//		case 42: msg = "One day the ordinariness will be terminally punctuated by the extraordinary full stop of death.."; person = "Glen Duncan"; break;
//		case 43: msg = "That's life. Still the best alternative to death."; person = "Cody McFadyen"; break;
//		case 44: msg = "Death has a hundred hands and walks by a thousand ways."; person = "T.S. Eliot"; break;
//		case 45: msg = "Death will get you sober."; person = "Elizabeth Selvin"; break;
//		case 46: msg = "Life is hard, but death is even harder."; person = "Peter Kreeft"; break;
//		case 47: msg = "å�ƒå¾—è‹¦ä¸­è‹¦ï¼Œæ–¹ä¸ºäººä¸Šäºº"; person = "Chinese proverb"; break;
//		}
//		if (person == "") {
//			player.sendMessage(ChatColor.GRAY + msg);
//		} else {
//			player.sendMessage(ChatColor.GRAY + "" + '"' + msg + '"' + "" + ChatColor.DARK_GRAY + " ~" + ChatColor.WHITE + person);
//		}
//	}
	
	
	/** get the best location to tp to, given the desired location **/
	/*
	private static Location getBetterLocation(Location loc) {
		if (loc == null) {
			return null;
		}
		Location nloc = loc.clone();
		if (nloc == null) {
			return loc;
		}
		if (nloc.getY() > 254 || nloc.getY() < 2) {
			return nloc;
		}
		Block nb = nloc.getBlock();
		if (nb == null) {
			return nloc;
		}
		while ((!isEmpty(nb.getType()))||(!isEmpty(nb.getRelative(BlockFace.UP).getType()))) {
			nloc.setY(nloc.getY()+1);
			if (nloc.getY() > 254 || nloc.getY() < 2) {
				return nloc;
			}
			nb = nloc.getBlock();
			if (nb == null) {
				return nloc;
			}
		}
		while (isEmpty(nb.getType()) && isEmpty(nb.getRelative(BlockFace.DOWN).getType())) {
			nloc.setY(nloc.getY()-1);
			if (nloc.getY() > 254 || nloc.getY() < 2) {
				return nloc;
			}
			nb = nloc.getBlock();
			if (nb == null) {
				return nloc;
			}
		}
		return nloc;
	}
	*/
	
	/*
	public static boolean isEmpty(Material type) {
		if ((type==Material.AIR)||(type==Material.TALL_GRASS)||(type==Material.DEAD_BUSH)||(type==Material.RAIL)||(type==Material.POWERED_RAIL)||(type==Material.DETECTOR_RAIL)||(type==Material.BREWING_STAND)||(type==Material.BROWN_MUSHROOM)||(type==Material.RED_MUSHROOM)||(type==Material.SUGAR_CANE)||(type==Material.WATER)||(type==Material.LILY_PAD)||(type==Material.LAVA)||(type==Material.WATER)||(type==Material.LAVA)||(type==Material.WHEAT_SEEDS)||(type==Material.MELON_STEM)||(type==Material.PUMPKIN_STEM)||(type==Material.REPEATER)||(type==Material.FIRE)||(type==Material.LEVER)||(type==Material.LADDER)||(type==Material.STONE_BUTTON)||(type==Material.REDSTONE_WIRE)||(type==Material.TORCH)||(type==Material.REDSTONE_TORCH)||(type==Material.NETHER_WART_BLOCK)||(type==Material.PAINTING)||(type==Material.POPPY)||(type==Material.NETHER_PORTAL)||(type==Material.OAK_SAPLING)||(type==Material.OAK_SIGN)||(type==Material.OAK_WALL_SIGN)||(type==Material.TRIPWIRE)||(type==Material.VINE)||(type==Material.OAK_BUTTON)||(type==Material.WHITE_CARPET)||(type==Material.POTATO)||(type==Material.CARROT)||(type==Material.ACTIVATOR_RAIL)||(type==Material.HEAVY_WEIGHTED_PRESSURE_PLATE)||(type==Material.LIGHT_WEIGHTED_PRESSURE_PLATE)) {
			return true;
		}
		return false;
	}
	*/
	
	/*private  static boolean isEmpty(Material type) {
		if ((type==Material.AIR)||(type==Material.TALL_GRASS)||(type==Material.DEAD_BUSH)||(type==Material.RAILS)||(type==Material.POWERED_RAIL)||(type==Material.DETECTOR_RAIL)||(type==Material.BREWING_STAND)||(type==Material.BROWN_MUSHROOM)||(type==Material.RED_MUSHROOM)||(type==Material.SUGAR_CANE_BLOCK)||(type==Material.WATER)||(type==Material.WATER_LILY)||(type==Material.LAVA)||(type==Material.STATIONARY_WATER)||(type==Material.STATIONARY_LAVA)||(type==Material.CROPS)||(type==Material.MELON_STEM)||(type==Material.PUMPKIN_STEM)||(type==Material.DIODE_BLOCK_ON)||(type==Material.DIODE_BLOCK_OFF)||(type==Material.FIRE)||(type==Material.LEVER)||(type==Material.LADDER)||(type==Material.STONE_BUTTON)||(type==Material.REDSTONE_WIRE)||(type==Material.TORCH)||(type==Material.REDSTONE_TORCH_OFF)||(type==Material.NETHER_WARTS)||(type==Material.PAINTING)||(type==Material.YELLOW_FLOWER)||(type==Material.RED_ROSE)||(type==Material.PORTAL)||(type==Material.REDSTONE_TORCH_ON)||(type==Material.SAPLING)||(type==Material.WALL_SIGN)||(type==Material.SIGN_POST)||(type==Material.TRIPWIRE)||(type==Material.VINE)||(type==Material.WOOD_BUTTON)||(type==Material.CARPET)||(type==Material.POTATO)||(type==Material.CARROT)||(type==Material.ACTIVATOR_RAIL)||(type==Material.GOLD_PLATE)||(type==Material.IRON_PLATE)||(type==Material.LONG_GRASS)||(type==Material.DOUBLE_PLANT)) {
			return true;
		}
		return false;
	}*/
	
}
