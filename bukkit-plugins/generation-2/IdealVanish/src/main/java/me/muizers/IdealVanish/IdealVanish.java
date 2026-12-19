package me.muizers.IdealVanish;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Scanner;
import java.util.logging.Logger;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDropItemEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent;

import me.muizers.IdealLogbook.IdealLogbook;
import net.coreprotect.config.ConfigHandler;

public class IdealVanish extends JavaPlugin implements Listener {

	public IdealVanish plugin = this;
	public final Logger logger = Logger.getLogger("Minecraft");

	IdealLogbook logbook = null;

	// hashset of lowercase names of players that are vanished
	HashSet<String> vanished = new HashSet<String>();

	@Override
	public void onEnable() {
		log("Searching for logbook...");
		logbook = (IdealLogbook) getServer().getPluginManager().getPlugin("IdealLogbook");
		if (logbook != null) {
			log("Hooked into " + logbook.getDescription().getName() + " " + logbook.getDescription().getVersion() + "!");
		} else {
			logWarning("Could not load logbook!");
		}
		logName("Confirming folders...");
		createDirectory("plugins/IdealVanish");
		createDirectory("plugins/IdealVanish/players");
		logName("Registering events...");
		getServer().getPluginManager().registerEvents(this, this);
		logName("Loading players...");
		loadVanishes();
		for (Player p : getServer().getOnlinePlayers()) {
			updateVanish(p);
		}
		logName("Scheduling reminder...");
		Bukkit.getScheduler().scheduleSyncRepeatingTask(this, new Runnable() {
			@Override
			public void run() {
				remind();
			}
		}, 60*8*20, 60*8*20);
		logName("IdealVanish " + getDescription().getVersion() + " enabled!");
		logName("Made by Muizers :)");
	}

	@Override
	public void onDisable() {
		logName("Saving and unloading players...");
		saveVanishes();
		logName("IdealVanish " + getDescription().getVersion() + " disabled.");
		logName("Made by Muizers :)");
	}

	@EventHandler(ignoreCancelled = true)
	public void onJoin(PlayerJoinEvent event) {
		Player p = event.getPlayer();
		updateVanish(p);
		if (vanished.contains(p.getName().toLowerCase())) {
			log(p.getName() + " joined while vanished");
		}
	}

	@EventHandler(ignoreCancelled = true)
	public void onQuit(PlayerQuitEvent event) {
		Player p = event.getPlayer();
		if (vanished.contains(p.getName().toLowerCase())) {
			log(p.getName() + " quit while vanished");
		}
	}

	@EventHandler
	public void onKick(PlayerKickEvent event) {
		Player p = event.getPlayer();
		if (vanished.contains(p.getName().toLowerCase())) {
			log(p.getName() + " was kicked while vanished");
		}
	}

	public boolean isVanishedAndHasRegularPlayerNearby(Player p) {
		if (!isVanished(p)) {
			return false;
		}
		for (Player nearbyPlayer : p.getWorld().getNearbyPlayers(p.getLocation(), 64)) {
			if (!nearbyPlayer.hasPermission("idealvanish.vanish")) {
				return true;
			}
		}
		return false;
	}

	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void onPlayerPickupItem(EntityPickupItemEvent event) {
		LivingEntity entity = event.getEntity();
		if (entity instanceof Player) {
			Player p = (Player) entity;
			if (isVanishedAndHasRegularPlayerNearby(p)) {
				event.setCancelled(true);
			}
		}
	}

	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void onPlayerDropItem(EntityDropItemEvent event) {
		Entity entity = event.getEntity();
		if (entity instanceof Player) {
			Player p = (Player) entity;
			if (isVanishedAndHasRegularPlayerNearby(p)) {
				log(p.getName() + " at " + p.getLocation().getBlockX() + ", " + p.getLocation().getBlockY() + ", " + p.getLocation().getBlockZ() + " (" + p.getLocation().getWorld() + ") tried to drop an item while vanished: " + event.getItemDrop().getType());
				event.setCancelled(true);
				sendMessageCantDoActionBecauseIsVanished(p);
			}
		}
	}

	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void onBlockBreak(BlockBreakEvent event) {
		Player p = event.getPlayer();
		if (isVanishedAndHasRegularPlayerNearby(p)) {
			if (Boolean.TRUE.equals(ConfigHandler.inspecting.get(p.getName()))) {
				return;
			}
			Block block = event.getBlock();
			log(p.getName() + " at " + p.getLocation().getBlockX() + ", " + p.getLocation().getBlockY() + ", " + p.getLocation().getBlockZ() + " (" + p.getLocation().getWorld() + ") tried to break a block at " + block.getX() + ", " + block.getY() + ", " + block.getZ() + " while vanished: " + block.getType());
			event.setCancelled(true);
			sendMessageCantDoActionBecauseIsVanished(p);
		}
	}

	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void onBlockPlace(BlockPlaceEvent event) {
		Player p = event.getPlayer();
		if (isVanishedAndHasRegularPlayerNearby(p)) {
			if (Boolean.TRUE.equals(ConfigHandler.inspecting.get(p.getName()))) {
				return;
			}
			Block block = event.getBlockPlaced();
			log(p.getName() + " at " + p.getLocation().getBlockX() + ", " + p.getLocation().getBlockY() + ", " + p.getLocation().getBlockZ() + " (" + p.getLocation().getWorld() + ") tried to place a block at " + block.getX() + ", " + block.getY() + ", " + block.getZ() + " while vanished: " + block.getType());
			event.setCancelled(true);
			sendMessageCantDoActionBecauseIsVanished(p);
		}
	}

	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void onPlayerLaunchProjectile(PlayerLaunchProjectileEvent event) {
		Player p = event.getPlayer();
		if (isVanishedAndHasRegularPlayerNearby(p)) {
			Projectile projectile = event.getProjectile();
			log(p.getName() + " at " + p.getLocation().getBlockX() + ", " + p.getLocation().getBlockY() + ", " + p.getLocation().getBlockZ() + " (" + p.getLocation().getWorld() + ") tried to launch a projectile while vanished: " + projectile.getType());
			event.setCancelled(true);
			sendMessageCantDoActionBecauseIsVanished(p);
		}
	}


	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void onPlayerDamageEntity(EntityDamageByEntityEvent event) {
		Entity damager = event.getDamager();
		if (damager instanceof Player) {
			Player p = (Player) damager;
			if (isVanishedAndHasRegularPlayerNearby(p)) {
				log(p.getName() + " at " + p.getLocation().getBlockX() + ", " + p.getLocation().getBlockY() + ", " + p.getLocation().getBlockZ() + " (" + p.getLocation().getWorld() + ") tried to damage an entity while vanished: " + event.getEntity().getType());
				event.setCancelled(true);
				sendMessageCantDoActionBecauseIsVanished(p);
			}
		}
	}


	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void onEntityTargetPlayer(EntityTargetLivingEntityEvent event) {
		LivingEntity target = event.getTarget();
		if (target instanceof Player) {
			Player p = (Player) target;
			if (isVanishedAndHasRegularPlayerNearby(p)) {
				event.setCancelled(true);
			}
		}
	}

	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
		Player p = event.getPlayer();
		if (isVanishedAndHasRegularPlayerNearby(p)) {
			log(p.getName() + " at " + p.getLocation().getBlockX() + ", " + p.getLocation().getBlockY() + ", " + p.getLocation().getBlockZ() + " (" + p.getLocation().getWorld() + ") tried to interact with an entity while vanished: " + event.getRightClicked().getType());
			event.setCancelled(true);
			sendMessageCantDoActionBecauseIsVanished(p);
		}
	}

	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void onPlayerInteract(PlayerInteractEvent event) {
		Player p = event.getPlayer();
		if (isVanishedAndHasRegularPlayerNearby(p)) {
			boolean shouldBlock = false;
			if (event.getAction() == Action.PHYSICAL) {
				event.setCancelled(true);
				return;
			}
			ItemStack item = event.getItem();
			if (item != null) {
				switch (item.getType()) {
				case FLINT_AND_STEEL:
				case ENDER_EYE:
				case AXOLOTL_BUCKET:
				case TROPICAL_FISH_BUCKET:
				case COD_BUCKET:
				case SALMON_BUCKET:
				case PUFFERFISH_BUCKET:
				case OAK_BOAT:
				case SPRUCE_BOAT:
				case BIRCH_BOAT:
				case JUNGLE_BOAT:
				case ACACIA_BOAT:
				case DARK_OAK_BOAT:
				case MINECART:
				case CHEST_MINECART:
				case FURNACE_MINECART:
				case COMMAND_BLOCK_MINECART:
				case TNT_MINECART:
				case HOPPER_MINECART:
				case FIRE_CHARGE:
				case END_CRYSTAL:
				case BOW:
				case CROSSBOW:
				case LEAD:
				case SPLASH_POTION:
				case LINGERING_POTION:
				case WATER_BUCKET:
				case LAVA_BUCKET:
				case FISHING_ROD:
				case DEBUG_STICK:
					shouldBlock = true;
					break;
				default:
					break;
				}
				if (shouldBlock) {
					log(p.getName() + " at " + p.getLocation().getBlockX() + ", " + p.getLocation().getBlockY() + ", " + p.getLocation().getBlockZ() + " (" + p.getLocation().getWorld() + ") tried to interact using an item while vanished: " + (item == null ? "null" : item.getType()));
					event.setCancelled(true);
					sendMessageCantDoActionBecauseIsVanished(p);
				}
			}
			Block block = event.getClickedBlock();
			if (block != null) {
				if (!Boolean.TRUE.equals(ConfigHandler.inspecting.get(p.getName()))) {
					switch (block.getType()) {
					case HOPPER:
					case CHEST:
					case TRAPPED_CHEST:
					case ENDER_CHEST:
					case BARREL:
					case BEACON:
					case CRAFTING_TABLE:
					case BEEHIVE:
					case BEE_NEST:
					case LODESTONE:
					case RESPAWN_ANCHOR:
					case BELL:
					case COMPOSTER:
					case LECTERN:
					case SMITHING_TABLE:
					case ENCHANTING_TABLE:
					case JUKEBOX:
					case GRINDSTONE:
					case CONDUIT:
					case LOOM:
					case FLETCHING_TABLE:
					case CARTOGRAPHY_TABLE:
					case DAYLIGHT_DETECTOR:
					case REPEATER:
					case COMPARATOR:
					case FLOWER_POT:
					case OAK_SIGN:
					case BIRCH_SIGN:
					case SPRUCE_SIGN:
					case JUNGLE_SIGN:
					case ACACIA_SIGN:
					case DARK_OAK_SIGN:
					case WARPED_SIGN:
					case CRIMSON_SIGN:
					case OAK_DOOR:
					case BIRCH_DOOR:
					case SPRUCE_DOOR:
					case JUNGLE_DOOR:
					case ACACIA_DOOR:
					case DARK_OAK_DOOR:
					case WARPED_DOOR:
					case CRIMSON_DOOR:
					case IRON_DOOR:
					case OAK_FENCE_GATE:
					case BIRCH_FENCE_GATE:
					case SPRUCE_FENCE_GATE:
					case JUNGLE_FENCE_GATE:
					case ACACIA_FENCE_GATE:
					case DARK_OAK_FENCE_GATE:
					case WARPED_FENCE_GATE:
					case CRIMSON_FENCE_GATE:
					case OAK_TRAPDOOR:
					case BIRCH_TRAPDOOR:
					case SPRUCE_TRAPDOOR:
					case JUNGLE_TRAPDOOR:
					case ACACIA_TRAPDOOR:
					case DARK_OAK_TRAPDOOR:
					case WARPED_TRAPDOOR:
					case CRIMSON_TRAPDOOR:
					case IRON_TRAPDOOR:
					case OAK_BUTTON:
					case BIRCH_BUTTON:
					case SPRUCE_BUTTON:
					case JUNGLE_BUTTON:
					case ACACIA_BUTTON:
					case DARK_OAK_BUTTON:
					case WARPED_BUTTON:
					case CRIMSON_BUTTON:
					case STONE_BUTTON:
					case POLISHED_BLACKSTONE_BUTTON:
					case LEVER:
					case SWEET_BERRY_BUSH:
					case CAVE_VINES_PLANT:
					case TRIPWIRE_HOOK:
					case TRIPWIRE:
					case FURNACE:
					case BLAST_FURNACE:
					case SMOKER:
					case SHULKER_BOX:
					case BLACK_SHULKER_BOX:
					case BLUE_SHULKER_BOX:
					case BROWN_SHULKER_BOX:
					case CYAN_SHULKER_BOX:
					case GRAY_SHULKER_BOX:
					case GREEN_SHULKER_BOX:
					case LIGHT_BLUE_SHULKER_BOX:
					case LIGHT_GRAY_SHULKER_BOX:
					case LIME_SHULKER_BOX:
					case MAGENTA_SHULKER_BOX:
					case ORANGE_SHULKER_BOX:
					case PINK_SHULKER_BOX:
					case PURPLE_SHULKER_BOX:
					case RED_SHULKER_BOX:
					case WHITE_SHULKER_BOX:
					case YELLOW_SHULKER_BOX:
					case BLACK_BED:
					case BLUE_BED:
					case BROWN_BED:
					case CYAN_BED:
					case GRAY_BED:
					case GREEN_BED:
					case LIGHT_BLUE_BED:
					case LIGHT_GRAY_BED:
					case LIME_BED:
					case MAGENTA_BED:
					case ORANGE_BED:
					case PINK_BED:
					case PURPLE_BED:
					case RED_BED:
					case WHITE_BED:
					case YELLOW_BED:
					case BLACK_CANDLE:
					case BLUE_CANDLE:
					case BROWN_CANDLE:
					case CYAN_CANDLE:
					case GRAY_CANDLE:
					case GREEN_CANDLE:
					case LIGHT_BLUE_CANDLE:
					case LIGHT_GRAY_CANDLE:
					case LIME_CANDLE:
					case MAGENTA_CANDLE:
					case ORANGE_CANDLE:
					case PINK_CANDLE:
					case PURPLE_CANDLE:
					case RED_CANDLE:
					case WHITE_CANDLE:
					case YELLOW_CANDLE:
					case BLACK_CANDLE_CAKE:
					case BLUE_CANDLE_CAKE:
					case BROWN_CANDLE_CAKE:
					case CYAN_CANDLE_CAKE:
					case GRAY_CANDLE_CAKE:
					case GREEN_CANDLE_CAKE:
					case LIGHT_BLUE_CANDLE_CAKE:
					case LIGHT_GRAY_CANDLE_CAKE:
					case LIME_CANDLE_CAKE:
					case MAGENTA_CANDLE_CAKE:
					case ORANGE_CANDLE_CAKE:
					case PINK_CANDLE_CAKE:
					case PURPLE_CANDLE_CAKE:
					case RED_CANDLE_CAKE:
					case WHITE_CANDLE_CAKE:
					case YELLOW_CANDLE_CAKE:
					case ANVIL:
					case CHIPPED_ANVIL:
					case DAMAGED_ANVIL:
					case CAKE:
					case DRAGON_EGG:
					case END_PORTAL_FRAME:
					case TURTLE_EGG:
					case SEA_PICKLE:
					case PUMPKIN:
					case OAK_LOG:
					case BIRCH_LOG:
					case SPRUCE_LOG:
					case JUNGLE_LOG:
					case ACACIA_LOG:
					case DARK_OAK_LOG:
					case WARPED_STEM:
					case CRIMSON_STEM:
					case OAK_WOOD:
					case BIRCH_WOOD:
					case SPRUCE_WOOD:
					case JUNGLE_WOOD:
					case ACACIA_WOOD:
					case DARK_OAK_WOOD:
					case WARPED_HYPHAE:
					case CRIMSON_HYPHAE:
					case DIRT:
					case DIRT_PATH:
					case MYCELIUM:
					case GRASS_BLOCK:
					case PODZOL:
					case SPAWNER:
					case COARSE_DIRT:
					case SNOW:
					case SNOW_BLOCK:
					case POWDER_SNOW:
					case POWDER_SNOW_CAULDRON:
					case CAULDRON:
					case LAVA_CAULDRON:
					case WATER_CAULDRON:
					case LAVA:
					case WATER:
					case BREWING_STAND:
					case JIGSAW:
					case STRUCTURE_BLOCK:
					case COMMAND_BLOCK:
					case REPEATING_COMMAND_BLOCK:
					case CHAIN_COMMAND_BLOCK:
						shouldBlock = true;
						break;
					default:
						break;
					}
					if (shouldBlock) {
						log(p.getName() + " at " + p.getLocation().getBlockX() + ", " + p.getLocation().getBlockY() + ", " + p.getLocation().getBlockZ() + " (" + p.getLocation().getWorld() + ") tried to interact using an item while vanished: " + (item == null ? "null" : item.getType()));
						event.setCancelled(true);
						sendMessageCantDoActionBecauseIsVanished(p);
					}
				}
			}
		}
	}

	public void sendMessageCantDoActionBecauseIsVanished(Player p) {
		p.sendMessage(ChatColor.LIGHT_PURPLE + "You are vanished, and there are players nearby.");
	}

	public void log(String msg) {
		this.logger.info("IdealVanish | " + msg);
	}

	public void logName(String msg) {
		this.logger.info("IdealVanish | " + msg);
	}

	public void logWarning(String msg) {
		this.logger.warning(msg);
	}

	// load all vanished players
	public void loadVanishes() {
		String fname = "plugins/IdealVanish/players.txt";
		File target_file = new File(fname);
		if (target_file.exists()) {
			BufferedReader stream = createReadStream(fname);
			try {
				String line = stream.readLine();
				while (line != null && !line.isEmpty()) {
					vanished.add(line.toLowerCase());
					try {
						line = stream.readLine();
					} catch (IOException e) {
						logWarning("IOException while reading a line of "+fname);
					}
				}
			} catch (IOException e) {
				logWarning("IOException while reading a stream");
			}
			try {
				stream.close();
			} catch (IOException e) {
				logWarning("IOException while reading a stream");
			}
		} else {
			logWarning("Could not find "+fname+"! Maybe it doesn't exist yet?");
		}
	}

	// save all vanished players
	public void saveVanishes() {
		String fname = "plugins/IdealVanish/players.txt";
		File target_file = new File(fname);
		if (target_file.exists() == false) {
			try {
				target_file.createNewFile();
			} catch(IOException e) {
				logWarning("Error while creating a file");
			}
		}
		PrintStream stream = createWriteStream(fname);
		Iterator<String> iterator = vanished.iterator();
		while (iterator.hasNext()) {
			String name = iterator.next();
			stream.println(name.toLowerCase());
		}
		stream.close();
	}

	// flush vanish data for a player
	public void flushVanish(Player p) {
		vanished.remove(p.getName());
	}

	// create a directory
	public void createDirectory(String fname) {
		File main_dirs;
		main_dirs = new File(fname);
		if (main_dirs.exists() == false) {
			main_dirs.mkdirs();
		}
	}

	// update all external stuff for a player, to do with being vanished or others being vanished
	public void updateVanish(Player p) {
		for (Player other : getServer().getOnlinePlayers()) {
			if (other != p) {
				updateCanSee(p, other);
				updateCanSee(other, p);
			}
		}
	}

	// returns if the first player can see the second
	public boolean canSee(Player viewer, Player subject) {
		if (viewer.hasPermission("idealvanish.override")) {
			return true;
		}
		return (!vanished.contains(subject.getName().toLowerCase()));
	}

	// updates the vanish status of a viewer and a subject
	public void updateCanSee(Player viewer, Player subject) {
		if (canSee(viewer, subject)) {
			viewer.showPlayer(this, subject);
		} else {
			viewer.hidePlayer(this, subject);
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
	public void readCommand(Player player, String command, String[] arguments) {
		ChatColor LIGHT_PURPLE = ChatColor.LIGHT_PURPLE;
		ChatColor GRAY = ChatColor.GRAY;
		if (equalsParsed(command,"vanish,v,disappear,unvanish,appear")) {
			if (player.hasPermission("idealvanish.vanish")) {
				if (vanished.contains(player.getName().toLowerCase())) {
					vanished.remove(player.getName().toLowerCase());
					updateVanish(player);
					player.sendMessage(LIGHT_PURPLE + "You have appeared out of the blue.");
					log(player.getName() + " appeared out of the blue");
					if (!player.hasPermission("idealvanish.nolog")) {
						addToLogbook(player.getName() + " appeared");
					}
				} else {
					vanished.add(player.getName().toLowerCase());
					updateVanish(player);
					player.sendMessage(LIGHT_PURPLE + "You have vanished into thin air.");
					log(player.getName() + " vanished into thin air");
					if (!player.hasPermission("idealvanish.nolog")) {
						addToLogbook(player.getName() + " vanished");
					}
				}
			} else {
				player.sendMessage(GRAY + "Use an invisibility potion to vanish.");
			}
		} else if (equalsParsed(command,"isvanished,iv,isv,arevanished,isvanish,arevanish,av")) {
			if (player.hasPermission("idealvanish.isvanished")) {
				if (arguments.length == 0 || (!player.hasPermission("idealvanish.isvanished.other"))) {
					if (vanished.contains(player.getName().toLowerCase())) {
						player.sendMessage(LIGHT_PURPLE + "You are vanished.");
					} else {
						player.sendMessage(LIGHT_PURPLE + "You are not vanished.");
					}
				} else {
					if (vanished.contains(arguments[0].toLowerCase())) {
						player.sendMessage(LIGHT_PURPLE + arguments[0] + " is vanished.");
					} else {
						player.sendMessage(LIGHT_PURPLE + arguments[0] + " is not vanished.");
					}
				}
			}
		}
	}

	// console commands
	public void readConsoleCommand(String command, @SuppressWarnings("unused") String[] arguments) {
		if (equalsParsed(command,"vanish,v,disappear")) {
			log("The console is already quite invisible...");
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

	// add string to the logbook
	public void addToLogbook(String msg) {
		if (logbook != null) {
			logbook.addToLogbook(msg);
		}
	}

	// get whether a player is vanished
	public boolean isVanished(Player p) {
		return isVanished(p.getName());
	}
	public boolean isVanished(String name) {
		return vanished.contains(name.toLowerCase());
	}

	public void remind() {
		for (Player p : getServer().getOnlinePlayers()) {
			if (vanished.contains(p.getName().toLowerCase())) {
				if (!p.hasPermission("idealvanish.ignorereminder")) {
					p.sendMessage(ChatColor.LIGHT_PURPLE + "Reminder: you are vanished.");
				}
			}
		}
	}

}
