package me.muizers.IdealServerInfo;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map.Entry;
import java.util.Scanner;
import java.util.logging.Logger;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class IdealServerInfo extends JavaPlugin implements Listener {

	public final Logger logger = Logger.getLogger("Minecraft");

	// version of SuCraft

	// public String version = "?.?.?";

	// hashmap of lowercase player names, together with an arraylist of their ips
	HashMap<String, ArrayList<String>> ips = new HashMap<>();

	@Override
	public void onEnable() {
		log("Registering events...");
		getServer().getPluginManager().registerEvents(this, this);
		log("Loading IPs...");
		loadIPs();
		// log("Loading version...");
		// loadVersion();
		log("Starting scheduler...");
		Bukkit.getScheduler().scheduleSyncRepeatingTask(this, new Runnable() {
			@Override
			public void run() {
				saveIPs();
			}
		}, 2000L, 10*60*20L); // every 10 minutes
		log("IdealServerInfo " + getDescription().getVersion() + " enabled!");
		log("Made by Muizers :)");
	}

	@Override
	public void onDisable() {
		log("Saving IPs...");
		saveIPs();
		log("IdealServerInfo " + getDescription().getVersion() + " disabled.");
		log("Made by Muizers :)");
	}

	public void log(String msg) {
		this.logger.info("[IdealServerInfo] " + msg);
	}

	public void logWarning(String msg) {
		this.logger.warning("[IdealServerInfo] " + msg);
	}

	/**
	 * Disabled when activating new open-source code: this is no longer desired
	 */
	/*
	@EventHandler(priority = EventPriority.HIGHEST)
	public void onCommand(PlayerCommandPreprocessEvent event) {
		Player p = event.getPlayer();
		ChatColor GRAY = ChatColor.GRAY;
		ChatColor AQUA = ChatColor.AQUA;
		ChatColor GOLD = ChatColor.GOLD;
		ChatColor WHITE = ChatColor.WHITE;
		ChatColor YELLOW = ChatColor.YELLOW;
		String msg = event.getMessage();
		if (equalsParsedOrStartsWithSpace(msg, "/version,/bukkit,/server,/minecraft,/mc,/craftbukkit,/spigot,/ver,/spout")) {
			p.sendMessage(WHITE + "~ " + GOLD + "SuCraft X version " + version + WHITE + "!");
			event.setCancelled(true);
		} else if (equalsParsed(msg, "/sucraft,/su,/help,/rules,/tutorial,/info,/instruction,/instructions,/sc")) {
			//p.sendMessage(GREEN + "Website under construction.");
			p.sendMessage(GRAY + "Here are some useful facts:");
			p.sendMessage(GRAY + "- " + GOLD + "SuCraft" + WHITE + " has been online since 2011 in survival");
			p.sendMessage(GRAY + "- " + WHITE + "Our Discord server is at: " + YELLOW + "https://discord.gg/egH7dGX");
			//p.sendMessage(WHITE + "- Don't ask for op, Moderators are only added when I need them");
			//p.sendMessage(WHITE + "- If you grief, your house and stuff could be removed in a rollback");
			//p.sendMessage(WHITE + "- " + AQUA + "/warps" + WHITE + " shows you the major warps");
			//p.sendMessage(WHITE + "- Want to build in creative? Use " + AQUA + "/requestcreative");
			//p.sendMessage(WHITE + "- Report bugs, players or grief with " + AQUA + "/report");
			//p.sendMessage(WHITE + "- Request features with " + AQUA + "/requestfeature");
			p.sendMessage(GRAY + "- " + WHITE + "Use " + AQUA + "/sethome" + WHITE + " to set a home and " + AQUA + "/home" + WHITE + " to go there");
			//p.sendMessage(WHITE + "- Use " + AQUA + "/ach" + WHITE + " to check achievements");
			//p.sendMessage(WHITE + "- At " + AQUA + "/rewards" + WHITE + " you can exchange SuCraft Reward Tokens");
			//p.sendMessage(GOLD + "Want to become a " + GREEN + "Donator" + GOLD + "? :) " + AQUA + "/donations");
			p.sendMessage(GRAY + "- " + WHITE + "Rules are: don't grief (we have automatic detection and rollback)");
			p.sendMessage(GRAY + "- " + WHITE + "No world resets ever, feel free to come play for a bit any time!");
			//p.sendMessage(WHITE + "- Feel free to invite your friends and play together :)");
			event.setCancelled(true);
		}
	}
	*/

	@EventHandler(priority = EventPriority.HIGHEST)
	public void onPlayerJoin(PlayerJoinEvent event) {
		Player p = event.getPlayer();
		String name = p.getName().toLowerCase();
		String ip = p.getAddress().toString().replace("/", "");
		if (ip.indexOf(":") != (-1)) {
			ip = ip.substring(0, ip.indexOf(":"));
		}
		if (ips.containsKey(name)) {
			ArrayList<String> list = ips.get(name);
			if (!list.contains(ip)) {
				list.add(ip);
				ips.put(name, list);
			}
		} else {
			ArrayList<String> list = new ArrayList<>();
			list.add(ip);
			ips.put(name, list);
		}
	}

	// save all ips
	public void saveIPs() {
		File target_file = new File("player ips.txt");
		if (target_file.exists() == false) {
			try {
				target_file.createNewFile();
			} catch (IOException e) {
				logWarning("IOException while creating 'player ips.txt'");
			}
		}
		if (target_file.exists()) {
			PrintStream stream = createWriteStream("player ips.txt");
			Iterator<Entry<String, ArrayList<String>>> player_iterator = ips.entrySet().iterator();
			while (player_iterator.hasNext()) {
				Entry<String, ArrayList<String>> player_entry = player_iterator.next();
				String result = player_entry.getKey() + "=";
				Iterator<String> ip_iterator = player_entry.getValue().iterator();
				while (ip_iterator.hasNext()) {
					String ip_entry = ip_iterator.next();
					result += ip_entry + ",";
				}
				stream.println(result.substring(0, result.length()-1));
			}
			stream.close();
		}
	}

	// load all ips
	public void loadIPs() {
		String fname = "player ips.txt";
		File target_file = new File(fname);
		if (target_file.exists()) {
			BufferedReader stream = createReadStream(fname);
			try {
				String line = stream.readLine();
				while (line != null) {
					try {
						if ((line != "") && (!line.isEmpty())) {
							if (line.indexOf("=") != (-1)) {
								Scanner scanner = new Scanner(line);
								scanner.useDelimiter("=");
								if (scanner.hasNext()) {
									String name = scanner.next();
									if (scanner.hasNext()) {
										String ips_string = scanner.next();
										Scanner ips_scanner = new Scanner(ips_string);
										ips_scanner.useDelimiter(",");
										ArrayList<String> ip_list = new ArrayList<>();
										while (ips_scanner.hasNext()) {
											String this_ip = ips_scanner.next();
											ip_list.add(this_ip);
										}
										ips_scanner.close();
										ips.put(name.toLowerCase(), ip_list);
									}
								}
								scanner.close();
							}
						}
					} catch (Exception e) {
						logWarning("Exception while reading a line of "+fname);
					}
					try {
						line = stream.readLine();
					} catch (IOException e) {
						logWarning("IOException while reading a line of "+fname);
					}
				}
				stream.close();
			} catch (IOException e) {
				logWarning("IOException while reading a stream");
			}
		} else {
			logWarning("Could not find "+fname+"! Maybe it doesn't exist yet?");
		}
	}

	// load the SuCraft version
	// public void loadVersion() {
	// 	String fname = "sucraft-version.txt";
	// 	File target_file = new File(fname);
	// 	if (target_file.exists()) {
	// 		BufferedReader stream = createReadStream(fname);
	// 		try {
	// 			String line = stream.readLine();
	// 			if (line != null && !line.isEmpty()) {
	// 				version = line;
	// 			}
	// 			stream.close();
	// 		} catch (IOException e) {
	// 			logWarning("IOException while reading the stream of "+fname);
	// 		}
	// 	} else {
	// 		logWarning("Could not find "+fname+"! Maybe it doesn't exist yet?");
	// 	}
	// }

	// returns a read stream that can be used, but it must be closed later
	public BufferedReader createReadStream(String filename) {
		FileInputStream fin;
		BufferedReader din = null;
		try {
			fin = new FileInputStream(filename);
			//din = new DataInputStream(fin);
			din = new BufferedReader(new InputStreamReader(fin));
		} catch (IOException e) {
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
		} catch (IOException e) {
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

	// returns if the string equals one of the indices in the second string, where they are separated with a comma
	public boolean equalsParsed(String str, String indices) {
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

	// returns if the string equals parsed, or if the string starts with any of them followed by a space
	public boolean equalsParsedOrStartsWithSpace(String str, String indices) {
		if (equalsParsed(str, indices)) {
			return true;
		}
		boolean result = false;
		Scanner scanner = new Scanner(indices);
		scanner.useDelimiter(",");
		while (scanner.hasNext()) {
			if (str.toLowerCase().startsWith(scanner.next().toLowerCase() + " ")) {
				result = true;
			}
		}
		scanner.close();
		return result;
	}

	/*@EventHandler(priority = EventPriority.MONITOR)
	public void onPlayerDeath(PlayerDeathEvent event) {
		Player p = event.getEntity();
		p.sendMessage(ChatColor.DARK_GREEN + "||||||||||" + ChatColor.DARK_AQUA + "Creator" + ChatColor.WHITE + " Martijn: Oh dear, you're dead! Try " + ChatColor.GRAY + "/deathtp" + ChatColor.WHITE + " to get back to the place you died.");
	}*/

}
