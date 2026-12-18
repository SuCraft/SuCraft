package me.muizers.CreativeFlySuCraft;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Scanner;
import java.util.logging.Logger;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerToggleFlightEvent;
import org.bukkit.plugin.java.JavaPlugin;

import me.muizers.IdealLogbook.IdealLogbook;

public class CreativeFlySuCraft extends JavaPlugin implements Listener {
	
	public CreativeFlySuCraft plugin = this;
	public final Logger logger = Logger.getLogger("Minecraft");
	
	IdealLogbook logbook = null;
	int tid;
	int sid;
	
	// hashmap that will keep the players and if they have creative flying enabled
	HashMap<Player, Boolean> creativefly_enabled = new HashMap<>();
	
	// hashset that will store the players that have flown
	HashSet<String> fly_cache = new HashSet<>();
	
	@Override
	public void onEnable() {
		log("Searching for logbook...");
		logbook = (IdealLogbook) getServer().getPluginManager().getPlugin("IdealLogbook");
		if (logbook != null) {
			log("Hooked into " + logbook.getDescription().getName() + " " + logbook.getDescription().getVersion() + "!");
		} else {
			logWarning("Could not load logbook!");
		}
		log("Confirming folders...");
		createDirectory("plugins/CreativeFly");
		createDirectory("plugins/CreativeFly/players");
		log("Registering events...");
		getServer().getPluginManager().registerEvents(this, this);
		log("Loading players...");
		for (Player p : getServer().getOnlinePlayers()) {
			load(p);
		}
		log("Scheduling log...");
		tid = Bukkit.getScheduler().scheduleSyncRepeatingTask(this, new Runnable() {
			@Override
			public void run() {
				clearFlyCache();
			}
		}, 24000L, 24000L); // every 20 minutes, with a 20 minute offset at the start
		log("Scheduling fix...");
		sid = Bukkit.getScheduler().scheduleSyncRepeatingTask(this, new Runnable() {
			@Override
			public void run() {
				fixPoorCreatives();
			}
		}, 100L, 100L);
		log("Scheduling reminder...");
		Bukkit.getScheduler().scheduleSyncRepeatingTask(this, new Runnable() {
			@Override
			public void run() {
				remind();
			}
		}, 60*8*20, 60*8*20);
		log("CreativeFly " + getDescription().getVersion() + " enabled!");
		log("Made by Muizers :)");
	}
	
	@Override
	public void onDisable() {
		log("Saving players...");
		for (Player p : getServer().getOnlinePlayers()) {
			save(p);
			flush(p);
		}
		log("CreativeFly " + getDescription().getVersion() + " disabled.");
		log("Made by Muizers :)");
	}
	
	public void fixPoorCreatives() {
		for (Player p : getServer().getOnlinePlayers()) {
			if (p.getGameMode() == GameMode.CREATIVE) {
				if (!p.getAllowFlight()) {
					p.setAllowFlight(false);
					p.setAllowFlight(true);
					log("Fixed creative flying for " + p.getName());
				}
			}
		}
	}
	
	@EventHandler
	public void onJoin(PlayerJoinEvent event) {
		Player p = event.getPlayer();
		load(p);
	}
	
	@EventHandler
	public void onQuit(PlayerQuitEvent event) {
		Player p = event.getPlayer();
		save(p);
		flush(p);
	}
	
	@EventHandler
	public void onKick(PlayerKickEvent event) {
		Player p = event.getPlayer();
		save(p);
		flush(p);
	}
	
	@EventHandler
	public void onWorldChange(PlayerChangedWorldEvent event) {
		updateFlightAccess(event.getPlayer());
	}
	
	@EventHandler
	public void onTeleport(PlayerTeleportEvent event) {
		updateFlightAccess(event.getPlayer());
	}
	
	@EventHandler
	public void onDeath(PlayerDeathEvent event) {
		updateFlightAccess(event.getEntity());
	}
	
	@EventHandler
	public void onRespawn(PlayerRespawnEvent event) {
		updateFlightAccess(event.getPlayer());
	}
	
	@EventHandler
	public void onFly(PlayerToggleFlightEvent event) {
		addFlyCache(event.getPlayer());
	}
	
	public void log(String msg) {
		this.logger.info("CreativeFly | " + msg);
	}
	
	public void logWarning(String msg) {
		this.logger.warning("CreativeFly | " + msg);
	}
	
	// save data for a player
	public void save(Player p) {
		String fname = "plugins/CreativeFly/players/"+p.getName().toLowerCase()+".cf";
		File target_file = new File(fname);
		if (target_file.exists() == false) {
			try {
				target_file.createNewFile();
			} catch(@SuppressWarnings("unused") IOException e) {
				logWarning("Error while creating a file");
			}
		}
		try (PrintStream stream = createWriteStream(fname)) {
			stream.println("creativefly_enabled:"+creativefly_enabled.get(p));
		}
	}
	
	// flush data for a player
	public void flush(Player p) {
		creativefly_enabled.remove(p);
	}
	
	// load data for a player
	public void load(Player p) {
		String fname = "plugins/CreativeFly/players/"+p.getName().toLowerCase()+".cf";
		File target_file = new File(fname);
		creativefly_enabled.put(p, false);
		if (target_file.exists()) {
			try (BufferedReader stream = createReadStream(fname)) {
				String line = stream.readLine();
				while (line != null) {
					if (line != "" && !line.startsWith("#")) {
						try (Scanner scanner = new Scanner(line)) {
							scanner.useDelimiter(":");
							if (scanner.hasNext()) {
								String option = scanner.next();
								if (scanner.hasNext()) {
									String value = scanner.next();
									if (option.equalsIgnoreCase("creativefly_enabled")) {
										boolean result;
										try {
											result = Boolean.parseBoolean(value); 
										} catch (@SuppressWarnings("unused") Exception e) {
											result = false;
											logWarning("Exception while parsing creativefly_enabled of " + p.getName() + "!");
										}
										creativefly_enabled.put(p, result);
									}
								}
							}
						}
					}
					line = stream.readLine();
				}
			} catch (@SuppressWarnings("unused") IOException e) {
				logWarning("IOException while reading a stream for " + p.getName() + "!");
			}
		} else {
			logWarning("Could not find data for " + p.getName() + "! Maybe it doesn't exist yet?");
		}
		p.setAllowFlight(creativefly_enabled.get(p));
	}
	
	// returns a read stream that can be used, but it must be closed later
	public BufferedReader createReadStream(String filename) {
		FileInputStream fin;
		BufferedReader din = null;
		try {
			fin = new FileInputStream(filename);
			//din = new DataInputStream(fin);
			din = new BufferedReader(new InputStreamReader(fin));
	 
		} catch (@SuppressWarnings("unused") IOException e) {
			logWarning("Error while creating read stream for " + filename);
		}
		return din;
	}
	
	// returns a write stream that can be used, but it must be closed later
	public PrintStream createWriteStream(String filename) {
		FileOutputStream fout;
		PrintStream ps = null;
		try {
			fout = new FileOutputStream(filename);
			ps = new PrintStream(fout);
		} catch (@SuppressWarnings("unused") IOException e) {
			logWarning("Error while creating write stream for " + filename);
		}
		return ps;
	}
	
	// create a directory
	public void createDirectory(String fname) {
	File main_dirs;
		main_dirs = new File(fname);
		if (main_dirs.exists() == false) {
			main_dirs.mkdirs();
		}
	}
	
	// when a command is executed
	@Override
	public boolean onCommand(CommandSender sender, Command cmd, String commandLabel, String[] args) {
		if (sender instanceof Player) {
			readCommand((Player) sender, commandLabel, args);
		} else {
			readConsoleCommand(commandLabel, args);
		}
		return false;
	}
		
	// player commands
	public void readCommand(Player player, String command, @SuppressWarnings("unused") String[] arguments) {
		ChatColor GRAY = ChatColor.GRAY;
		ChatColor RED = ChatColor.RED;
		if (command.equalsIgnoreCase("fly") || command.equalsIgnoreCase("flight") || command.equalsIgnoreCase("creativefly") || command.equalsIgnoreCase("cfly") || command.equalsIgnoreCase("creativef") || command.equalsIgnoreCase("cf") || command.equalsIgnoreCase("survivalfly") || command.equalsIgnoreCase("flysurvival") || command.equalsIgnoreCase("flycreative") || command.equalsIgnoreCase("startfly") || command.equalsIgnoreCase("stopfly") || command.equalsIgnoreCase("flystart") || command.equalsIgnoreCase("flystop") || command.equalsIgnoreCase("land") || command.equalsIgnoreCase("flying")) {
			if (player.getGameMode() == GameMode.SURVIVAL) {
				if (player.hasPermission("creativefly.fly.survival")) {
					switchFlight(player);
					sendFlightUpdateManual(player);
					player.sendMessage(RED + "Note that this mode is logged and only to be used for Moderator purposes!");
				} else {
					player.sendMessage(GRAY + "You can't fly right now.");
				}
			} else if (player.getGameMode() == GameMode.ADVENTURE) {
				if (player.hasPermission("creativefly.fly.adventure")) {
					switchFlight(player);
					sendFlightUpdateManual(player);
					player.sendMessage(RED + "Note that this mode is logged and only to be used for Moderator purposes!");
				} else {
					player.sendMessage(GRAY + "You can't fly right now.");
				}
			} else {
				player.sendMessage(GRAY + "You can always fly in Creative mode, remember? ;)");
			}
		}
	}
	
	// console commands
	public void readConsoleCommand(@SuppressWarnings("unused") String command, @SuppressWarnings("unused") String[] arguments) {
		log("Maybe I'll implement a flying console sometime, but for now I'll have to dissapoint you, sorry. ~ Muizers :)");
	}
	
	// switch fly mode
	public void switchFlight(Player p) {
		p.setAllowFlight(!p.getAllowFlight());
		if (!p.getAllowFlight()) {
			p.setFlying(false);
		}
		updateInternalFlightEnabled(p);
	}
	
	// put fly mode to off
	public void disableFlight(Player p) {
		p.setAllowFlight(false);
		updateInternalFlightEnabled(p);
	}
	
	// put fly mode to on
	public void enableFlight(Player p) {
		p.setAllowFlight(true);
		updateInternalFlightEnabled(p);
	}
	
	// update the internal hasmap
	public void updateInternalFlightEnabled(Player p) {
		creativefly_enabled.put(p, p.getAllowFlight());
	}
	
	// send fly status message after manual switch
	public void sendFlightUpdateManual(Player p) {
		ChatColor WHITE = ChatColor.WHITE;
		if (p.getAllowFlight()) {
			p.sendMessage(WHITE + "You can now " + ChatColor.GREEN + "fly" + WHITE + "!");
		} else {
			p.sendMessage(WHITE + "You have " + ChatColor.RED + "stopped" + WHITE + " flying.");
		}
	}
	
	// send fly status message after automatic switch
	public void sendFlightUpdateAuto(Player p) {
		ChatColor WHITE = ChatColor.WHITE;
		if (p.getAllowFlight()) {
			p.sendMessage(WHITE + "Your flight has been " + ChatColor.GREEN + " enabled!");
		} else {
			p.sendMessage(WHITE + "Your flight has been " + ChatColor.RED + " disabled.");
		}
	}
	
	// update the flight access by checking permissions
	public void updateFlightAccess(Player p) {
		if (p.getGameMode() == GameMode.SURVIVAL) {
			if (!p.hasPermission("creativefly.fly.survival")) {
				if (p.getAllowFlight()) {
					disableFlight(p);
					sendFlightUpdateAuto(p);
				}
			}
		} else if (p.getGameMode() == GameMode.ADVENTURE) {
			if (!p.hasPermission("creativefly.fly.adventure")) {
				if (p.getAllowFlight()) {
					disableFlight(p);
					sendFlightUpdateAuto(p);
				}
			}
		} else if (p.getGameMode() == GameMode.CREATIVE) {
			p.setAllowFlight(true);
		}
	}
	
	// clears the fly cache
	public void clearFlyCache() {
		fly_cache.clear();
	}
	
	// add a player to the fly cache
	public void addFlyCache(Player p) {
		if ((!p.hasPermission("creativefly.nolog")) && (!(p.getGameMode() == GameMode.CREATIVE))) {
			if (!fly_cache.contains(p.getName().toLowerCase())) {
				fly_cache.add(p.getName().toLowerCase());
				addToLogbook(p.getName() + " flew");
			}
		}
	}
	
	// adds to the logbook if available
	public void addToLogbook(String msg) {
		if (logbook != null) {
			logbook.addToLogbook(msg);
		}
	}
	
	public void remind() {
		for (Player p : getServer().getOnlinePlayers()) {
			if (creativefly_enabled.containsKey(p) && creativefly_enabled.get(p)) {
				if (!p.hasPermission("creativefly.ignorereminder")) {
					p.sendMessage(ChatColor.WHITE + "Reminder: you have fly mode enabled.");
					p.sendMessage(ChatColor.RED + "Note that this mode is logged and only to be used for Moderator purposes!");
				}
			}
		}
	}
	
}
