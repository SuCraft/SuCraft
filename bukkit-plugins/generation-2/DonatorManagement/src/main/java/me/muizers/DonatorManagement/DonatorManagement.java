package me.muizers.DonatorManagement;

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

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import me.muizers.IdealLogbook.IdealLogbook;

public class DonatorManagement extends JavaPlugin implements Listener {

	/** The following Donator advantages should be given manually:
	 * - Corresponding permission group
	 * - Extra homes (RewardTokens) (/granthomes)
	 */

	private IdealLogbook logbook = null;

	// map of the lowercase player names with types of donator
	private HashMap<String, DonatorType> donatorTypes = new HashMap<>();
	// map of the lowercase player names with the amount they paid
	private HashMap<String, Double> donatedAmounts = new HashMap<>();

	// chance of getting a special enchantment when you are a donator
	// DISABLED SINCE SUCRAFT X
	/*
	private double chanceOfDonatorEnchantment = 1D/9D;
	*/
	// level required to get a special enchantment when you are a donator
	// DISABLED SINCE SUCRAFT X
	/*
	private int levelForDonatorEnchantment = 25;
	*/

	@Override
	public void onEnable() {
		log("Searching for logbook...");
		logbook = (IdealLogbook) getServer().getPluginManager().getPlugin("IdealLogbook");
		if (logbook != null) {
			log("Hooked into " + logbook.getDescription().getName() + " " + logbook.getDescription().getVersion() + "!");
		} else {
			log(ChatColor.RED + "Could not load logbook!");
		}
		log("Confirming folders...");
		createDirectory("plugins/DonatorManagement");
		log("Registering events...");
		getServer().getPluginManager().registerEvents(this, this);
		log("Loading data...");
		loadData();
		log("Updating donator types...");
		updateDonatorTypes();
		log("Starting scheduler...");
		Bukkit.getScheduler().scheduleSyncRepeatingTask(this, new Runnable() {
			@Override
			public void run() {
				saveData();
			}
		}, 4500L, 36000L); // every 30 minutes
		log(getDescription().getName() + " " + getDescription().getVersion() + " enabled!");
		log(ChatColor.WHITE + "Made by " + ChatColor.GREEN + "Muizers" + ChatColor.WHITE + " :)");
	}

	@Override
	public void onDisable() {
		log("Saving data...");
		saveData();
		log(getDescription().getName() + " " + getDescription().getVersion() + " disabled.");
		log(ChatColor.WHITE + "Made by " + ChatColor.GREEN + "Muizers" + ChatColor.WHITE + " :)");
	}

	void log(String msg) {
		getServer().getConsoleSender().sendMessage(ChatColor.WHITE + "[" + getDescription().getName() + "] " + msg);
	}

	boolean equalsParsed(String str, String indices) {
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

	void addToLogbook(String msg) {
		if (logbook != null) {
			logbook.addToLogbook(msg);
		}
	}

	@Override
	public boolean onCommand(CommandSender sender, Command cmd, String commandLabel, String[] args) {
		if (sender instanceof Player) {
			readCommand((Player) sender, commandLabel, args);
		} else {
			readConsoleCommand(commandLabel, args);
		}
		return false;
	}

	void readCommand(Player p, String cmd, String[] args) {
		if (equalsParsed(cmd, "donate,donator,don,d,donatorhelp,donatorinfo,helpdonator,donatorshelp,donatorsinfo,helpdonators,donatings,donating,donation,donations,donators,howtodonate,donatecoin,donatecoins,donationcoin,donationcoins,buydonator,donatorbuy,coin,coins,exchangecoins,exchangecoin,coinexchange,coinsexchange,traits,buytraits,trait,traitbuy,traitsbuy,buytrait,donatortrait,donatortraits,donatorstrait,donatorstraits,vip,member,members,advantage,advantages")) {
			double amount = getDonatedAmount(p);
			if (amount > 0) {
				p.sendMessage(ChatColor.GREEN + "Thanks for donating! :)");
				p.sendMessage(ChatColor.WHITE + "You donated " + ChatColor.AQUA + "�" + amount + ChatColor.WHITE + ", and you are a " + getDonatorType(p).toStringColor() + ChatColor.WHITE + ".");
				//p.sendMessage(ChatColor.WHITE + "To view information about your status, or to donate again, visit:");
				sendDonateURL(p);
			} else {
				p.sendMessage(ChatColor.AQUA + "Help SuCraft now, donate! :)");
				p.sendMessage(ChatColor.WHITE + "As a Donator, you will get several fun features, such as a D in chat, extra Reward Tokens, extra homes, custom join/leave messages and more...");
				sendDonateURL(p);
			}
		}
	}

	public void sendDonateURL(Player player) {
		player.sendMessage(ChatColor.WHITE + "Check the Discord server information channel :) " + ChatColor.GREEN + "https://discord.gg/egH7dGX");
	}

	void readConsoleCommand(String cmd, String[] args) {
		if (equalsParsed(cmd, "donate,donator,don,d,donatorhelp,donatorinfo,helpdonator,donatorshelp,donatorsinfo,helpdonators,donatings,donating,donation,donations,donators,howtodonate,donatecoin,donatecoins,donationcoin,donationcoins,buydonator,donatorbuy,coin,coins,exchangecoins,exchangecoin,coinexchange,coinsexchange,traits,buytraits,trait,traitbuy,traitsbuy,buytrait,donatortrait,donatortraits,donatorstrait,donatorstraits,vip,member,members,advantage,advantages")) {
			log(ChatColor.GREEN + "/adddonatedamount <player> <amount>" + ChatColor.GRAY + " - " + ChatColor.WHITE + "Add an amount of money donated for a player");
			log(ChatColor.GREEN + "/setdonatedamount <player> <amount>" + ChatColor.GRAY + " - " + ChatColor.WHITE + "Set an amount of money donated for a player");
			log(ChatColor.GREEN + "/getdonatedamount <player>" + ChatColor.GRAY + " - " + ChatColor.WHITE + "See an amount of money donated for a player");
		} else if (equalsParsed(cmd, "adddonatedamount")) {
			if (args.length >= 2) {
				double amount = 0;
				try { amount = Double.parseDouble(args[1]); } catch (Exception e) {}
				if (amount != 0) {
					if (donatedAmounts.containsKey(args[0].toLowerCase())) {
						donatedAmounts.put(args[0].toLowerCase(), donatedAmounts.get(args[0].toLowerCase())+amount);
					} else {
						donatedAmounts.put(args[0].toLowerCase(), amount);
					}
					updateDonatorTypes();
					log(ChatColor.GREEN + "Successful");
				} else {
					log(ChatColor.RED + "Unsuccessful");
				}
			} else {
				log(ChatColor.GREEN + "/adddonatedamount <player> <amount>" + ChatColor.GRAY + " - " + ChatColor.WHITE + "Add an amount of money donated for a player");
			}
		} else if (equalsParsed(cmd, "setdonatedamount")) {
			if (args.length >= 2) {
				double amount = Double.MIN_VALUE;
				try { amount = Double.parseDouble(args[1]); } catch (Exception e) {}
				if (amount != Double.MIN_VALUE) {
					donatedAmounts.put(args[0].toLowerCase(), amount);
					updateDonatorTypes();
					log(ChatColor.GREEN + "Successful");
				} else {
					log(ChatColor.RED + "Unsuccessful");
				}
			} else {
				log(ChatColor.GREEN + "/setdonatedamount <player> <amount>" + ChatColor.GRAY + " - " + ChatColor.WHITE + "Set an amount of money donated for a player");
			}
		} else if (equalsParsed(cmd, "getdonatedamount")) {
			if (args.length >= 1) {
				if (donatedAmounts.containsKey(args[0].toLowerCase())) {
					log(args[0] + " has donated �" + donatedAmounts.get(args[0].toLowerCase()));
				} else {
					log(args[0] + " has not donated yet");
				}
			} else {
				log(ChatColor.GREEN + "/getdonatedamount <player> <amount>" + ChatColor.GRAY + " - " + ChatColor.WHITE + "See an amount of money donated for a player");
			}
		}
	}

	public boolean hasAdvantage(Player player, String advantage) {
		return hasAdvantage(player.getName(), advantage);
	}

	public boolean hasAdvantage(String name, String advantage) {
		String lname = name.toLowerCase();
		if (advantage.equalsIgnoreCase("stonedonator")) {
			return isDonator(lname, DonatorType.STONE);
		} else if (advantage.equalsIgnoreCase("irondonator")) {
			return isDonator(lname, DonatorType.IRON);
		} else if (advantage.equalsIgnoreCase("golddonator")) {
			return isDonator(lname, DonatorType.GOLD);
		} else if (advantage.equalsIgnoreCase("diamonddonator")) {
			return isDonator(lname, DonatorType.DIAMOND);
		} else if (advantage.equalsIgnoreCase("stonetokens")) {
			return isDonator(lname, DonatorType.STONE);
		} else if (advantage.equalsIgnoreCase("irontokens")) {
			return isDonator(lname, DonatorType.IRON);
		} else if (advantage.equalsIgnoreCase("goldtokens")) {
			return isDonator(lname, DonatorType.GOLD);
		} else if (advantage.equalsIgnoreCase("diamondtokens")) {
			return isDonator(lname, DonatorType.DIAMOND);
		}
		return false;
	}

	public ArrayList<String> getAllPlayersWithAdvantage(String advantage) {
		ArrayList<String> result = new ArrayList<>();
		Iterator<Entry<String, Double>> i = donatedAmounts.entrySet().iterator();
		while (i.hasNext()) {
			Entry<String, Double> entry = i.next();
			if (hasAdvantage(entry.getKey(), advantage)) {
				result.add(entry.getKey());
			}
		}
		return result;
	}

	// 1.2 = 20% bonus, so what is returned is a factor
	public double getRewardTokensBonus(Player player) {
		return getRewardTokensBonus(player.getName());
	}
	public double getRewardTokensBonus(String name) {
		if (hasAdvantage(name, "diamondtokens")) {
			return 3;
		} else if (hasAdvantage(name, "goldtokens")) {
			return 2;
		} else if (hasAdvantage(name, "irontokens")) {
			return 1.5;
		} else if (hasAdvantage(name, "stonetokens")) {
			return 1.2;
		} else {
			return 1;
		}
	}

	public boolean isDonator(String name, DonatorType type) {
		DonatorType pType = getDonatorType(name);
		switch (type) {
		case NONE: return true;
		case STONE: return (pType == DonatorType.DIAMOND || pType == DonatorType.GOLD || pType == DonatorType.IRON || pType == DonatorType.STONE);
		case IRON: return (pType == DonatorType.DIAMOND || pType == DonatorType.GOLD || pType == DonatorType.IRON);
		case GOLD: return (pType == DonatorType.DIAMOND || pType == DonatorType.GOLD);
		case DIAMOND: return (pType == DonatorType.DIAMOND);
		default: return false;
		}
	}

	// get the donator type of a player
	public DonatorType getDonatorType(Player player) {
		return getDonatorType(player.getName());
	}
	public DonatorType getDonatorType(String name) {
		if (donatorTypes.containsKey(name.toLowerCase())) {
			return donatorTypes.get(name.toLowerCase());
		}
		return DonatorType.NONE;
	}

	// get the donator type correct for a certain amount of money donated
	public DonatorType getDonatorType(double amount) {
		if (amount < 5) {
			return DonatorType.NONE;
		} else if (amount < 12) {
			return DonatorType.STONE;
		} else if (amount < 20) {
			return DonatorType.IRON;
		} else if (amount < 30) {
			return DonatorType.GOLD;
		} else {
			return DonatorType.DIAMOND;
		}
	}

	// creates a directory if it doesn't exist yet
	public void createDirectory(String path) {
		File path_dir;
		path_dir = new File(path);
		if (path_dir.exists() == false) {
			path_dir.mkdirs();
		}
	}

	// returns a read stream that can be used, but it must be closed later
	public BufferedReader createReadStream(String filename) {
		FileInputStream fin;
		BufferedReader din = null;
		try {
			fin = new FileInputStream(filename);
			//din = new DataInputStream(fin);
			din = new BufferedReader(new InputStreamReader(fin));
		} catch (IOException e) {
			log(ChatColor.RED + "error while creating read stream for " + filename);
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
			log(ChatColor.RED + "Error while creating write stream for " + filename);
		}
		return ps;
	}

	public double getDonatedAmount(Player p) {
		return getDonatedAmount(p.getName());
	}
	public double getDonatedAmount(String name) {
		String lname = name.toLowerCase();
		if (donatedAmounts.containsKey(lname)) {
			return donatedAmounts.get(lname);
		}
		return 0;
	}

	// save donated amounts
	private void saveData() {
		String fname = "plugins/DonatorManagement/amounts.txt";
		File target_file = new File(fname);
		if (target_file.exists() == false) {
			try {
				target_file.createNewFile();
			} catch(IOException e) {
				log(ChatColor.RED + "Error while creating amounts.txt");
			}
		}
		PrintStream stream = createWriteStream(fname);
		Iterator<Entry<String, Double>> iterator = donatedAmounts.entrySet().iterator();
		while (iterator.hasNext()) {
			Entry<String, Double> entry = iterator.next();
			stream.println(entry.getKey().toLowerCase()+":"+entry.getValue());
		}
		stream.close();
	}

	// load donated amounts
	private void loadData() {
		String fname = "plugins/DonatorManagement/amounts.txt";
		File target_file = new File(fname);
		if (target_file.exists()) {
			BufferedReader stream = createReadStream(fname);
			String line;
			try {
				line = stream.readLine();
			} catch (IOException e) {
				log(ChatColor.RED + "IOException while reading the first line of amounts.txt");
				line = null;
			}
			while (line != null) {
				if (line != "") {
					try {
						String[] ss = line.split(":");
						if (ss.length >= 2) {
							double amount = 0;
							try { amount = Double.parseDouble(ss[1]); } catch (Exception e) {}
							if (amount > 0) {
								donatedAmounts.put(ss[0].toLowerCase(), amount);
							}
						}
					} catch (Exception e) {
						System.out.println("Error while parsing a line of amounts.txt");
					}
				} else {
					System.out.println("Found an empty line in amounts.txt");
				}
				try {
					line = stream.readLine();
				} catch (IOException e) {
					System.out.println("IOException while reading a line of amounts.txt");
				}
			}
			try {
				stream.close();
			} catch (IOException e) {
				log(ChatColor.RED + "IOException while closing the stream for amounts.txt");
			}
		} else {
			log(ChatColor.RED + "Could not find amounts.txt! Maybe it doesn't exist yet?");
		}
	}

	// update donator types according to donated amounts
	private void updateDonatorTypes() {
		donatorTypes = new HashMap<>();
		Iterator<Entry<String, Double>> i = donatedAmounts.entrySet().iterator();
		while (i.hasNext()) {
			Entry<String, Double> entry = i.next();
			DonatorType type = getDonatorType(entry.getValue());
			if (type != null) {
				if (type != DonatorType.NONE) {
					donatorTypes.put(entry.getKey().toLowerCase(), type);
				}
			}
		}
	}

}
