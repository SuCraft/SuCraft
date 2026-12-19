package me.muizers.IdealPlayerInfo;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map.Entry;
import java.util.Scanner;
import java.util.logging.Logger;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.plugin.java.JavaPlugin;

import nl.martijnmuijsers.minecraft.rewardtokens.tokens.TokensManager;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public class IdealPlayerInfo extends JavaPlugin implements Listener {

	/** variables **/

	public final Logger logger = Logger.getLogger("Minecraft");

	public static int tid = 0;

	// hashmap of playernames and with it a set of gift codes they successfully claimed
	HashMap<String, HashSet<String>> claimed_codes = new HashMap<>();

	/** basic **/

	@Override
	public void onEnable() {
		log("Confirming folders...");
		createDirectory("info");
		log("Loading data...");
		loadData();
		log("Registering events...");
		getServer().getPluginManager().registerEvents(this, this);
		log("Starting scheduler...");
		tid = Bukkit.getScheduler().scheduleSyncRepeatingTask(this, new Runnable() {
			@Override
			public void run() {
				saveData();
			}
		}, 1L, 60*20L); // every minute
		log("IdealPlayerInfo " + getDescription().getVersion() + " enabled!");
		log("Made by Muizers :)");
	}

	@Override
	public void onDisable() {
		log("Saving data...");
		saveData();
		log("IdealPlayerInfo " + getDescription().getVersion() + " disabled.");
		log("Made by Muizers :)");
	}

	public void log(String msg) {
		this.logger.info("[IPI] " + msg);
	}

	public void logWithoutName(String msg) {
		this.logger.info(msg);
	}

	public void logWarning(String msg) {
		this.logger.warning("[IPI] " + msg);
	}

	/** commands **/

	// when a command is executed
	@Override
	public boolean onCommand(CommandSender sender, Command cmd, String commandLabel, String[] args) {
		if (sender instanceof Player) {
			readCommand((Player) sender, commandLabel, args);
		}
		return false;
	}

	// player commands
	public void readCommand(Player player, String command, String[] arguments) {
		ChatColor YELLOW = ChatColor.YELLOW;
		ChatColor DARK_GRAY = ChatColor.DARK_GRAY;
		ChatColor WHITE = ChatColor.WHITE;
		ChatColor GREEN = ChatColor.GREEN;
		ChatColor GOLD = ChatColor.GOLD;
		ChatColor BLUE = ChatColor.BLUE;

		// Replaced by SuCraft-DiscordInfo
//		if (command.equalsIgnoreCase("discord")) {
//			player.sendMessage(ChatColor.WHITE + "Join our Discord server at: " + ChatColor.AQUA + "https://discord.gg/egH7dGX");
//		} else

		if (command.equalsIgnoreCase("redeem")) {
			if (arguments.length == 0) {
				player.sendMessage(BLUE + "/redeem <code>" + DARK_GRAY + " - " + WHITE + "Redeem a gift code");
			} else {
				if (arguments[0].equalsIgnoreCase("wind")) {
					String code = "Wind";
					if (hasClaimedCode(player, code.toLowerCase())) {
						alreadyClaimed(player, code);
					} else {
						setClaimedCode(player, code.toLowerCase(), true);
						claiming(player, code);
						reward(player, "5 Reward Tokens");
						TokensManager.instance().addTokens(PlayerIdentifier.getByPlayer(player), 5);
					}
				} else if (arguments[0].equalsIgnoreCase("discord")) {
					String code = "Discord";
					if (hasClaimedCode(player, code.toLowerCase())) {
						alreadyClaimed(player, code);
					} else {
						setClaimedCode(player, code.toLowerCase(), true);
						claiming(player, code);
						reward(player, "10 Reward Tokens");
						TokensManager.instance().addTokens(PlayerIdentifier.getByPlayer(player), 10);
					}
				} else if (arguments[0].equalsIgnoreCase("monorepo")) {
					String code = "Monorepo";
					if (hasClaimedCode(player, code.toLowerCase())) {
						alreadyClaimed(player, code);
					} else {
						setClaimedCode(player, code.toLowerCase(), true);
						claiming(player, code);
						reward(player, "5 Reward Tokens");
						TokensManager.instance().addTokens(PlayerIdentifier.getByPlayer(player), 5);
					}
				} else if (arguments[0].equalsIgnoreCase("beginner")) {
					String code = "Beginner";
					if (hasClaimedCode(player, code.toLowerCase())) {
						alreadyClaimed(player, code);
					} else {
						PlayerInventory inv = player.getInventory();
						if (countFullSlots(inv.getContents()) > 3) {
							inventoryTooFull(player);
						} else {
							setClaimedCode(player, code.toLowerCase(), true);
							claiming(player, code);
							reward(player, "Items to help you build your first house");
							inv.addItem(
									new ItemStack(Material.OAK_SIGN),
									new ItemStack(Material.OAK_DOOR),
									new ItemStack(Material.OAK_LOG, 32),
									new ItemStack(Material.COBBLESTONE, 64),
									new ItemStack(Material.CRAFTING_TABLE),
									new ItemStack(Material.COAL, 8),
									new ItemStack(Material.FURNACE),
									new ItemStack(Material.LADDER, 10),
									new ItemStack(Material.WOODEN_SWORD),
									new ItemStack(Material.WOODEN_SHOVEL),
									new ItemStack(Material.WOODEN_PICKAXE),
									new ItemStack(Material.WOODEN_AXE),
									new ItemStack(Material.TORCH, 32),
									new ItemStack(Material.GLASS_PANE, 32),
									new ItemStack(Material.SHEARS),
									new ItemStack(Material.BONE_MEAL, 10),
									new ItemStack(Material.VINE, 4),
									new ItemStack(Material.BROWN_MUSHROOM, 2),
									new ItemStack(Material.RED_MUSHROOM, 2),
									new ItemStack(Material.CACTUS, 2),
									new ItemStack(Material.MELON_SEEDS, 4),
									new ItemStack(Material.PUMPKIN_SEEDS, 4),
									new ItemStack(Material.WHEAT_SEEDS, 4),
									new ItemStack(Material.FISHING_ROD)
							);
						}
					}
				/*} else if (arguments[0].equalsIgnoreCase("10years") || arguments[0].equalsIgnoreCase("tenyears")) {
					String code = "10 Years";
					if (hasClaimedCode(player, code.toLowerCase())) {
						alreadyClaimed(player, code);
					} else {
						TenYears
					}*/
				} else {
					notExist(player, arguments[0]);
				}
			}
		}
	}

	// already claimed
	private static void alreadyClaimed(Player p, String str) {
		p.sendMessage(ChatColor.AQUA + "You have already redeemed " + ChatColor.WHITE + str + ChatColor.AQUA + "!");
	}

	// claiming
	private static void claiming(Player p, String str) {
		p.sendMessage(ChatColor.AQUA + "You have redeemed code " + ChatColor.WHITE + str + ChatColor.AQUA + ".");
	}

	// reward
	private static void reward(Player p, String str) {
		p.sendMessage(ChatColor.AQUA + "(" + ChatColor.WHITE + str + ChatColor.AQUA + ")");
	}

	// not exist
	private static void notExist(Player p, String str) {
		p.sendMessage(ChatColor.WHITE + str + ChatColor.AQUA + " does not exist!");
	}

	// inventory too full
	private static void inventoryTooFull(Player p) {
		p.sendMessage(ChatColor.WHITE + "Your inventory is too full at the moment!");
	}

	/** claimed codes **/

	public boolean hasClaimedCode(String name, String code) {
		if (claimed_codes.containsKey(name.toLowerCase())) {
			HashSet<String> set = claimed_codes.get(name.toLowerCase());
			return (set.contains(code));
		}
		return false;
	}

	public boolean hasClaimedCode(Player p, String code) {
		return hasClaimedCode(p.getName(), code);
	}

	public void setClaimedCode(String name, String code, boolean claimed) {
		if (claimed_codes.containsKey(name.toLowerCase())) {
			HashSet<String> set = claimed_codes.get(name.toLowerCase());
			if (claimed) {
				if (!set.contains(code)) {
					set.add(code);
					claimed_codes.put(name.toLowerCase(), set);
				}
			} else {
				if (set.contains(code)) {
					set.remove(code);
					claimed_codes.put(name.toLowerCase(), set);
				}
			}
		} else {
			if (claimed) {
				HashSet<String> set = new HashSet<>();
				set.add(code);
				claimed_codes.put(name.toLowerCase(), set);
			}
		}
	}

	public void setClaimedCode(Player p, String code, boolean claimed) {
		setClaimedCode(p.getName(), code, claimed);
	}

	/** events **/

	/** utility **/

	// returns if the string equals one of the indices in the second string, where they are separated with a comma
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

	/** files utility **/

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

	// creates a directory if it doesn't exist yet
	public void createDirectory(String path) {
		File path_dir;
		path_dir = new File(path);
		if (path_dir.exists() == false) {
			path_dir.mkdirs();
		}
	}

	/** files **/

	// save all data
	public void saveData() {
		// claimed codes
		String fname = "info/claimed.txt";
		File target_file = new File(fname);
		if (target_file.exists() == false) {
			try {
				target_file.createNewFile();
			} catch(IOException e) {
				logWarning("Error while creating claimed.txt");
			}
		}
		PrintStream stream = createWriteStream(fname);
		Iterator<Entry<String, HashSet<String>>> fiterator = claimed_codes.entrySet().iterator();
		while (fiterator.hasNext()) {
			Entry<String, HashSet<String>> fentry = fiterator.next();
			String fresult = fentry.getKey()+":";
			boolean ffirst = true;
			Iterator<String> titerator = fentry.getValue().iterator();
			while (titerator.hasNext()) {
				String code = titerator.next();
				if (!ffirst) {
					fresult += ",";
				} else {
					ffirst = false;
				}
				fresult += code;
			}
			stream.println(fresult);
		}
		stream.close();
	}

	// load all data
	public void loadData() {
		// claimed codes
		String fname = "info/claimed.txt";
		File target_file = new File(fname);
		if (target_file.exists()) {
			BufferedReader stream = createReadStream(fname);
			String line;
			try {
				line = stream.readLine();
			} catch (IOException e) {
				System.out.println("IOException while reading the first line of claimed.txt");
				line = null;
			}
			while (line != null) {
				if (line != "") {
					Scanner fscanner = new Scanner(line);
					fscanner.useDelimiter(":");
					if (fscanner.hasNext()) {
						String name = fscanner.next();
						if (fscanner.hasNext()) {
							String codes = fscanner.next();
							Scanner sscanner = new Scanner(codes);
							sscanner.useDelimiter(",");
							HashSet<String> set = new HashSet<>();
							while (sscanner.hasNext()) {
								set.add(sscanner.next());
							}
							sscanner.close();
							claimed_codes.put(name.toLowerCase(), set);
						}
					}
					fscanner.close();
				} else {
					System.out.println("Found an empty line in claimed.txt");
				}
				try {
					line = stream.readLine();
				} catch (IOException e) {
					System.out.println("IOException while reading a line of claimed.txt");
				}
			}
		} else {
			logWarning("Could not find claimed.txt! Maybe it doesn't exist yet?");
		}
	}

	String getArgumentsString(String[] arguments, int begin) {
		if (arguments.length > begin) {
			String result = arguments[begin];
			for (int i = begin+1; i < arguments.length; i++) {
				result += " " + arguments[i];
			}
			return result;
		}
		return "";
	}
	String getArgumentsString(String[] arguments) {
		return getArgumentsString(arguments, 0);
	}

	private static int countFullSlots(ItemStack[] slots) {
		int result = 0;
		for (ItemStack is : slots) {
			if (is != null) {
				if (!is.getType().equals(Material.AIR)) {
					if (is.getAmount() > 0) {
						result++;
					}
				}
			}
		}
		return result;
	}

}
