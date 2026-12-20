package me.muizers.PetProtect;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Logger;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.AnimalTamer;
import org.bukkit.entity.Cat;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Horse;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Tameable;
import org.bukkit.entity.Wolf;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.entity.EntityTameEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class PetProtect extends JavaPlugin implements Listener {
	
	/** The plugin instance **/
	PetProtect plugin = this;
	/** The logger **/
	final Logger logger = Logger.getLogger("Minecraft");
	
	/** Player names and the last name they gave to reassign a pet **/
	Map<String, String> reassignmentCache = new HashMap<>();
	/** Player names and the last location they chose to teleport a mob to **/
	Map<String, Location> teleportationCache = new HashMap<>();
	/** The last cache command executed, by player name **/
	Map<String, Command> lastCacheCommands = new HashMap<>();
	
	/** The path to the configuration file **/
	String configurationFilePath = "plugins/PetProtect/configuration.txt";
	/** The path to the folder **/
	String folderPath = "plugins/PetProtect";
	
	/** Whether to set the display name of wolves and cats **/
	boolean config_pet_display_names;
	/** Whether to set the display name of wolves and cats at chunk load **/
	boolean config_pet_display_names_on_chunk_load;
	/** Locale for the display name of a wolf **/
	String[] locale_custom_named_wolf;
	/** Locale for the display name of a cat **/
	String[] locale_custom_named_cat;
	/** Locale for the display name of a horse **/
	String[] locale_custom_named_horse;
	
	/** When the plugin is enabled **/
	@Override
	public void onEnable() {
		log("Registering events...");
		getServer().getPluginManager().registerEvents(this, this);
		log("Confirmining folders...");
		createDirectory(folderPath);
		log("Loading configuration...");
		loadConfiguration();
		log(getDescription().getName() + " " + getDescription().getVersion() + " enabled!");
		if (config_pet_display_names && config_pet_display_names_on_chunk_load) {
			setAllDisplayNamesOfWolvesAndCats();
		}
	}
	
	/** When the plugin is disabled **/
	@Override
	public void onDisable() {
		log(getDescription().getName() + " " + getDescription().getVersion() + " disabled.");
	}
	
	/** Log a message to the console
	 * @param msg The message
	 */
	void log(String msg) {
		getServer().getConsoleSender().sendMessage("[PP] " + msg);
	}
	
	/** When a player interacts with an entity
	 * @param event The event
	 */
	@SuppressWarnings("deprecation")
	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
		Player p = event.getPlayer();
		Entity entity = event.getRightClicked();
		String lowerCaseName = p.getName().toLowerCase();
		if (reassignmentCache.containsKey(lowerCaseName)) {
			if (entity instanceof Tameable) {
				Tameable tameable = (Tameable) entity;
				String name = reassignmentCache.remove(lowerCaseName);
				OfflinePlayer newOwner = null;
				try {
					newOwner = Bukkit.getPlayer(name);
				} catch (Exception e) {}
				if (newOwner == null) {
					newOwner = Bukkit.getOfflinePlayer(name);
				}
				String petTypeName = getPetTypeName(entity);
				tameable.setTamed(true);
				tameable.setOwner(newOwner);
				p.sendMessage(ChatColor.GREEN + "This " + petTypeName + " has been reassigned to " + ChatColor.WHITE + name + ChatColor.GREEN + ".");
			} else {
				p.sendMessage(ChatColor.GRAY + "This entity cannot be tamed, it appears to be a " + ChatColor.WHITE + entity.getType().name().toLowerCase().replace("_", " ") + ChatColor.GRAY + ".");
			}
			event.setCancelled(true);
			removeLastCacheCommand(p);
		} else if (teleportationCache.containsKey(lowerCaseName)) {
			Location location = teleportationCache.remove(lowerCaseName);
			location.getChunk().load();
			entity.teleport(location);
			event.setCancelled(true);
			removeLastCacheCommand(p);
		} else if (isLastCacheCommand(p, Command.SEE_OWNER)) {
			if (entity instanceof Tameable) {
				Tameable tameable = (Tameable) entity;
				String petTypeName = getPetTypeName(entity);
				if (tameable.isTamed()) {
					AnimalTamer tamer = tameable.getOwner();
					if (tamer == null) {
						p.sendMessage(ChatColor.YELLOW + "The tamer of this " + petTypeName + " could not be determined. The data might be old or corrupted.");
					} else {
						String tamerName = tamer.getName();
						UUID uuid = tamer.getUniqueId();
						if (tamerName == null) {
							if (uuid != null) {
								p.sendMessage(ChatColor.YELLOW + "The name and id of the tamer of this " + petTypeName + " could not be determined. The data might be old or corrupted.");
							} else {
								p.sendMessage(ChatColor.YELLOW + "The name of the tamer of this " + petTypeName + " could not be determined. The data might be old or corrupted. However, the uuid is " + ChatColor.WHITE + uuid + ChatColor.YELLOW + ".");
							}
						} else {
							if (uuid != null) {
								p.sendMessage(ChatColor.YELLOW + "The tamer of this " + petTypeName + " is " + ChatColor.WHITE + tamerName + ChatColor.YELLOW + " (" + ChatColor.WHITE + uuid + ChatColor.YELLOW + ").");
							} else {
								p.sendMessage(ChatColor.YELLOW + "The tamer of this " + petTypeName + " is " + ChatColor.WHITE + tamerName + ChatColor.YELLOW + " (the uuid could not be determined, the data might be old).");
							}
						}
					}
				} else {
					p.sendMessage(ChatColor.YELLOW + "This " + petTypeName + " is not tamed.");
				}
			} else {
				p.sendMessage(ChatColor.GRAY + "This entity cannot be tamed, it appears to be a " + ChatColor.WHITE + entity.getType().name().toLowerCase().replace("_", " ") + ChatColor.GRAY + ".");
			}
			event.setCancelled(true);
			removeLastCacheCommand(p);
		}
	}
	
	/** Load configuration **/
	void loadConfiguration() {
		// defaults
		config_pet_display_names = false;
		config_pet_display_names_on_chunk_load = false;
		locale_custom_named_wolf = new String[] {"%p's wolf"};
		locale_custom_named_cat = new String[] {"%p's cat"};
		locale_custom_named_horse = new String[] {"%p's horse"};
		// load from file
		String fname = configurationFilePath;
		File target_file = new File(fname);
		if (target_file.exists()) {
			// the configuration file exists
			BufferedReader stream = createReadStream(fname);
			try {
				String line = stream.readLine();
				while (line != null) {
					if (!(line.startsWith("#") || line.isEmpty() || (line == ""))) {
						if (line.contains("=")) {
							int pos = line.indexOf("=");
							if (pos != (-1)) {
								String s1 = line.substring(0, pos);
								String s2 = line.substring(pos+1, line.length());
								if (s1.equalsIgnoreCase("pet_display_names")) {
									try { config_pet_display_names = Boolean.parseBoolean(s2); } catch (Exception e) {}
								} else if (s1.equalsIgnoreCase("pet_display_names_on_chunk_load")) {
									try { config_pet_display_names_on_chunk_load = Boolean.parseBoolean(s2); } catch (Exception e) {}
								} else if (s1.equalsIgnoreCase("locale_custom_named_wolf")) {
									locale_custom_named_wolf = parseStrings(s2);
								} else if (s1.equalsIgnoreCase("locale_custom_named_cat")) {
									locale_custom_named_cat = parseStrings(s2);
								} else if (s1.equalsIgnoreCase("locale_custom_named_horse")) {
									locale_custom_named_horse = parseStrings(s2);
								}
							}
						}
					}
					line = stream.readLine();
				}
			} catch (IOException e) {
				log(ChatColor.RED + "Error while loading configuration");
			}
			try {
				stream.close();
			} catch (IOException e) {
				log(ChatColor.RED + "Error while closing configuration loading stream");
			}
		} else {
			// the configuration file does not exist yet
			log(ChatColor.YELLOW + "Configuration was not found, but will be created.");
		}
		// write back to disk
		saveConfiguration();
	}
	
	/** Save configuration, write it decently with help **/
	void saveConfiguration() {
		// write to file
		String fname = configurationFilePath;
		File target_file = new File(fname);
		if (target_file.exists() == false) {
			try {
				target_file.createNewFile();
			} catch(IOException e) {
				log(ChatColor.RED + "Error while creating a file " + fname);
			}
		}
		PrintStream stream = createWriteStream(fname);
		stream.println("### Configuration file for PetProtect ###");
		stream.println("# Color codes start with �, for example �7");
		stream.println("# If you make a message just a single @, it means that no message is sent at all");
		stream.println();
		stream.println("# Whether to give a nice name to new pets");
		stream.println("pet_display_names=" + config_pet_display_names);
		stream.println();
		stream.println("# If giving pets a name, whether to give them a name at chunk load if they do not have one yet");
		stream.println("pet_display_names_on_chunk_load=" + config_pet_display_names_on_chunk_load);
		stream.println();
		stream.println("# The display name for a wolf");
		stream.println("# %p can be used as the name of the player who owns the wolf, multiple names can be separated by commas (a name will be selected randomly)");
		stream.println("locale_custom_named_wolf=" + getStringsString(locale_custom_named_wolf));
		stream.println();
		stream.println("# The display name for a cat");
		stream.println("# %p can be used as the name of the player who owns the cat, multiple names can be separated by commas (a name will be selected randomly)");
		stream.println("locale_custom_named_cat=" + getStringsString(locale_custom_named_cat));
		stream.println();
		stream.println("# The display name for a horse");
		stream.println("# %p can be used as the name of the player who owns the horse, multiple names can be separated by commas (a name will be selected randomly)");
		stream.println("locale_custom_named_horse=" + getStringsString(locale_custom_named_horse));
		stream.close();
	}
	
	/** send a message from the locale to someone
	 * @param p The player to send the message to
	 * @param localeMessage The message from the locale
	 */
	void sendLocale(Player p, String localeMessage) {
		if (!localeMessage.contains("@")) {
			p.sendMessage(localeMessage);
		}
	}
	/** send a message from the locale to someone, replacing parts of the message
	 * @param p The player to send the message to
	 * @param localeMessage The message from the locale
	 * @param args A list of strings alternating between substring and respective replacement
	 */
	void sendLocale(Player p, String localeMessage, String... args) {
		String result = localeMessage;
		for (int i = 0; i < args.length; i+=2) {
			result = result.replaceAll(args[i], args[i+1]);
		}
		sendLocale(p, result);
	}
	
	/** get a message from the locale
	 * @param localeMessage The message from the locale
	 */
	String getLocale(String localeMessage) {
		if (!localeMessage.contains("@")) {
			return localeMessage;
		}
		return "";
	}
	/** get a message from the locale, replacing parts of the message
	 * @param localeMessage The message from the locale
	 * @param args A list of strings alternating between substring and respective replacement
	 */
	String getLocale(String localeMessage, String... args) {
		String result = localeMessage;
		for (int i = 0; i < args.length; i+=2) {
			result = result.replaceAll(args[i], args[i+1]);
		}
		return getLocale(result);
	}
	
	/** returns a read stream that can be used, but it must be closed later
	 * @param filename The path to the file
	 * @return The read stream
	 */
	BufferedReader createReadStream(String filename) {
		FileInputStream fin;
		BufferedReader din = null;
		try {
			fin = new FileInputStream(filename);
			din = new BufferedReader(new InputStreamReader(fin));
	 
		} catch (IOException e) {
			log(ChatColor.RED + "Error while creating read stream for " + filename);
		}
		return din;
	}
	
	/** returns a write stream that can be used, but it must be closed later
	 * @param filename The path to the file
	 * @return The write stream
	 */
	PrintStream createWriteStream(String filename) {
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
	
	/** returns a string of damage causes separated by a comma
	 * @param causes The damage causes
	 * @return The string
	 */
	String getDamageCausesString(Iterable<DamageCause> causes) {
		String result = "";
		Iterator<DamageCause> i = causes.iterator();
		boolean first = true;
		while (i.hasNext()) {
			if (first) {
				first = false;
			} else {
				result += ",";
			}
			result += i.next().name();
		}
		return result;
	}
	
	/** returns a string of damage causes separated by a comma (with an extra space after each comma for readability)
	 * @param causes The damage causes
	 * @return The string
	 */
	String getDamageCausesString(DamageCause[] causes) {
		String result = "";
		for (int i = 0; i < causes.length; i++) {
			if (i > 0) {
				result += ", ";
			}
			result += causes[i].name();
		}
		return result;
	}
	
	/** returns a string of strings separated by a comma (with an extra space after each comma for readability)
	 * @param strings The strings
	 * @return The string
	 */
	String getStringsString(String[] strings) {
		String result = "";
		for (int i = 0; i < strings.length; i++) {
			if (i > 0) {
				result += ", ";
			}
			result += strings[i];
		}
		return result;
	}
	
	/** Create directory with the specified path
	 * @param path The path to the directory
	 */
	void createDirectory(String path) {
		File dir = new File(path);
		if (dir.exists() == false) {
			dir.mkdirs();
		}
	}
	
	/** Parse damage causes in a string divided by commas
	 * @param str The string
	 * @return A hashset of damage causes
	 */
	Set<DamageCause> parseDamageCauses(String str) {
		Set<DamageCause> result = new HashSet<>();
		String[] ss1 = str.split(",");
		for (int i = 0; i < ss1.length; i++) {
			DamageCause cause = null;
			try { cause = DamageCause.valueOf(ss1[i].toUpperCase().trim()); } catch (Exception e) {}
			if (cause != null) {
				result.add(cause);
			}
		}
		return result;
	}
	
	/** Parse strings in a string divided by commas
	 * @param str The string
	 * @return An array of strings, all trimmed
	 */
	String[] parseStrings(String str) {
		String[] ss1 = str.split(",");
		for (int i = 0; i < ss1.length; i++) {
			ss1[i] = ss1[i].trim();
		}
		return ss1;
	}
	
	/** Set good display names for all wolves and cats and horses without one, in all worlds **/
	void setAllDisplayNamesOfWolvesAndCats() {
		List<World> worldList = getServer().getWorlds();
		Iterator<World> worldIterator = worldList.iterator();
		while (worldIterator.hasNext()) {
			World world = worldIterator.next();
			Collection<Wolf> wolfList = world.getEntitiesByClass(Wolf.class);
			Iterator<Wolf> wolfIterator = wolfList.iterator();
			while (wolfIterator.hasNext()) {
				attemptToGiveWolfName(wolfIterator.next(), null);
			}
			Collection<Cat> catList = world.getEntitiesByClass(Cat.class);
			Iterator<Cat> catIterator = catList.iterator();
			while (catIterator.hasNext()) {
				attemptToGiveCatName(catIterator.next(), null);
			}
			Collection<Horse> horseList = world.getEntitiesByClass(Horse.class);
			Iterator<Horse> horseIterator = horseList.iterator();
			while (horseIterator.hasNext()) {
				attemptToGiveHorseName(horseIterator.next(), null);
			}
		}
	}
	
	/**
	 * @return A random wolf name from those defined
	 */
	public String getRandomCustomWolfName() {
		return pickRandom(locale_custom_named_wolf);
	}
	
	/**
	 * @return A random cat name from those defined
	 */
	public String getRandomCustomCatName() {
		return pickRandom(locale_custom_named_cat);
	}
	
	/**
	 * @return A random horse name from those defined
	 */
	public String getRandomCustomHorseName() {
		return pickRandom(locale_custom_named_horse);
	}
	
	/**
	 * @return A random element from the array
	 */
	public <T> T pickRandom(T[] array) {
		return array[(int) (Math.random()*array.length)];
	}
	
	/** when a command is executed
	 * @param sender The sender of the command
	 * @param cmd The command instance
	 * @param commandLabel The name of the command
	 * @param args The arguments to the command
	 * @return false
	 */
	@Override
	public boolean onCommand(CommandSender sender, org.bukkit.command.Command cmd, String commandLabel, String[] args) {
		if (sender instanceof Player) {
			readPlayerCommand((Player) sender, commandLabel, args);
		} else {
			readConsoleCommand(commandLabel, args);
		}
		return false;
	}
	
	/** The commands of PetProtect **/
	public static enum Command {
		
		REASSIGN("reassign"),
		TELEPORT("tpmob", "mobtp", "tpmonster", "monstertp", "tppet", "pettp", "teleportmob", "mobteleport", "teleportmonster", "monsterteleport", "teleportpet", "petteleport"),
		CANCEL("ppcancel", "cancelpp", "petprotectcancel", "cancelpetprotect"),
		SEE_OWNER("ppcheck", "checkpp", "petprotectcheck", "checkpetprotect", "petcheck", "checkpet", "petinfo", "infopet", "seeowner", "ownersee", "checkowner", "ownercheck", "petowner", "ownerpet");
		
		private final String[] labels;
		
		private Command(final String... labels) {
			this.labels = labels;
		}
		
		private static final Map<String, Command> BY_LABEL = new HashMap<>();
		static {
			for (Command command : values()) {
				for (String label : command.labels) {
					BY_LABEL.put(label, command);
				}
			}
		}
		
		public static Command getByLabel(String label) {
			return BY_LABEL.get(label.toLowerCase());
		}
		
	}
	
	/** when a command is executed by a player
	 * @param player The player that executed the command
	 * @param command The name of the command
	 * @param arguments The arguments to the command
	 */
	public void readPlayerCommand(Player player, String commandLabel, String[] arguments) {
		Command command = Command.getByLabel(commandLabel);
		switch (command) {
		case REASSIGN:
			if (player.hasPermission("petprotect.reassign.other")) {
				if (arguments.length > 0) {
					replaceLastCacheCommand(player, Command.REASSIGN);
					reassignmentCache.put(player.getName().toLowerCase(), arguments[0]);
					player.sendMessage(ChatColor.YELLOW + "Now right-click a pet to reassign it to " + ChatColor.WHITE + arguments[0] + ChatColor.YELLOW + ".");
				} else {
					player.sendMessage(ChatColor.WHITE + "Usage: " + ChatColor.AQUA + "/reassign <owner>" + ChatColor.DARK_GRAY + " - " + ChatColor.GRAY + "Reassign a pet");
				}
			} else {
				player.sendMessage(ChatColor.RED + "Sorry, but you don't have permissions to reassign pets.");
			}
			break;
		case TELEPORT:
			if (player.hasPermission("petprotect.teleport")) {
				Location location = null;
				String locationString = null;
				if (arguments.length == 0) {
					location = player.getLocation().clone();
					locationString = "this location";
				} else {
					String argument = arguments[0];
					if (argument.equalsIgnoreCase("here") || argument.equalsIgnoreCase("me") || argument.equalsIgnoreCase("this")) {
						location = player.getLocation().clone();
						locationString = "this location";
					} else {
						try {
							Player targetPlayer = Bukkit.getPlayer(argument);
							if (targetPlayer != null && targetPlayer.isOnline()) {
								location = targetPlayer.getLocation().clone();
								locationString = targetPlayer.getName();
							}
						} catch (Exception e) {}
					}
				}
				if (location == null) {
					player.sendMessage(ChatColor.WHITE + "What do you mean with " + ChatColor.RED + arguments[0] + ChatColor.WHITE + "? I can't find a player with that name.");
				} else {
					replaceLastCacheCommand(player, Command.TELEPORT);
					teleportationCache.put(player.getName().toLowerCase(), location);
					player.sendMessage(ChatColor.YELLOW + "Now right-click a mob to teleport it to " + ChatColor.WHITE + locationString + ChatColor.YELLOW + ".");
				}
			} else {
				player.sendMessage(ChatColor.RED + "Sorry, but you don't have permissions to teleport mobs.");
				}
			break;
		case CANCEL:
			if (!cancelLastCacheCommand(player)) {
				player.sendMessage(ChatColor.GRAY + "You did not have a pending command to cancel.");
			}
			break;
		case SEE_OWNER:
			if (player.hasPermission("petprotect.seeowner")) {
				replaceLastCacheCommand(player, Command.SEE_OWNER);
				player.sendMessage(ChatColor.YELLOW + "Now right-click a pet to see its owner.");
			} else {
				player.sendMessage(ChatColor.RED + "Sorry, but you don't have permissions to see pets' owner.");
			}
			break;
		}
	}
	
	/** when a command is executed by the console
	 * @param command The name of the command
	 * @param arguments The arguments to the command
	 */
	public void readConsoleCommand(String commandLabel, String[] arguments) {
		Command command = Command.getByLabel(commandLabel);
		switch (command) {
		case REASSIGN:
			getServer().getConsoleSender().sendMessage("The reassign command can only be used by a player!");
			break;
		case TELEPORT:
			getServer().getConsoleSender().sendMessage("The teleport command can only be used by a player!");
			break;
		case CANCEL:
			getServer().getConsoleSender().sendMessage("The cancel command can only be used by a player!");
			break;
		case SEE_OWNER:
			getServer().getConsoleSender().sendMessage("The owner seeing command can only be used by a player!");
			break;
		}
	}
	
	/**
	 * Attempt to give a wolf a name
	 */
	public void attemptToGiveWolfName(Wolf wolf, String ownerName) {
		if (config_pet_display_names) {
			if (ownerName == null) {
				if (wolf.isTamed()) {
					AnimalTamer tamer = wolf.getOwner();
					if (tamer instanceof OfflinePlayer) {
						ownerName = ((OfflinePlayer) tamer).getName();
					}
				}
			}
			if (ownerName != null) {
				String name = getLocale(getRandomCustomWolfName(), "%p", ownerName);
				if (name != "") {
					wolf.setCustomName(name);
					wolf.setCustomNameVisible(true);
				}
			}
		}
	}
	
	/**
	 * Attempt to give a cat a name
	 */
	public void attemptToGiveCatName(Cat cat, String ownerName) {
		if (config_pet_display_names) {
			if (ownerName == null) {
				if (cat.isTamed()) {
					AnimalTamer tamer = cat.getOwner();
					if (tamer instanceof OfflinePlayer) {
						ownerName = ((OfflinePlayer) tamer).getName();
					}
				}
			}
			if (ownerName != null) {
				String name = getLocale(getRandomCustomCatName(), "%p", ownerName);
				if (name != "") {
					cat.setCustomName(name);
					cat.setCustomNameVisible(true);
				}
			}
		}
	}
	
	/**
	 * Attempt to give a horse a name
	 */
	public void attemptToGiveHorseName(Horse horse, String ownerName) {
		if (config_pet_display_names) {
			if (ownerName == null) {
				if (horse.isTamed()) {
					AnimalTamer tamer = horse.getOwner();
					if (tamer instanceof OfflinePlayer) {
						ownerName = ((OfflinePlayer) tamer).getName();
					}
				}
			}
			if (ownerName != null) {
				String name = getLocale(getRandomCustomHorseName(), "%p", ownerName);
				if (name != "") {
					horse.setCustomName(name);
					horse.setCustomNameVisible(true);
				}
			}
		}
	}
	
	@SuppressWarnings("incomplete-switch")
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onCreatureSpawn(CreatureSpawnEvent event) {
		if (config_pet_display_names) {
			if (event.getSpawnReason() == SpawnReason.BREEDING) {
				LivingEntity entity = event.getEntity();
				if (entity != null) {
					switch (entity.getType()) {
					case WOLF:
						attemptToGiveWolfName((Wolf) entity, null);
						break;
					case CAT:
						attemptToGiveCatName((Cat) entity, null);
						break;
					case HORSE:
						attemptToGiveHorseName((Horse) entity, null);
						break;
					}
				}
			}
		}
	}
	
	@SuppressWarnings("incomplete-switch")
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onEntityTame(EntityTameEvent event) {
		AnimalTamer tamer = event.getOwner();
		if (tamer instanceof Player) {
			Player p = (Player) tamer;
			if (config_pet_display_names) {
				EntityType entityType = event.getEntityType();
				switch (entityType) {
				case WOLF:
					attemptToGiveWolfName((Wolf) event.getEntity(), p.getName());
					break;
				case CAT:
					attemptToGiveCatName((Cat) event.getEntity(), p.getName());
					break;
				case HORSE:
					attemptToGiveHorseName((Horse) event.getEntity(), p.getName());
					break;
				}
			}
		}
	}
	
	/** Replace the last cache command of a player with a new one **/
	public void replaceLastCacheCommand(Player player, Command command) {
		cancelLastCacheCommand(player);
		setLastCacheCommand(player, command);
	}
	
	/** Remove the last cache command of a player **/
	public void removeLastCacheCommand(Player player) {
		String lowerCaseName = player.getName().toLowerCase();
		lastCacheCommands.remove(lowerCaseName);
	}
	
	/** Cancel the last cache command of a player
	 * @return Whether there was a last cache command to cancel
	 **/
	@SuppressWarnings("incomplete-switch")
	public boolean cancelLastCacheCommand(Player player) {
		String lowerCaseName = player.getName().toLowerCase();
		Command command = lastCacheCommands.remove(lowerCaseName);
		if (command != null) {
			switch (command) {
			case REASSIGN:
				player.sendMessage(ChatColor.GRAY + "Reassigning pet cancelled.");
				reassignmentCache.remove(lowerCaseName);
				break;
			case TELEPORT:
				player.sendMessage(ChatColor.GRAY + "Teleporting mob cancelled.");
				teleportationCache.remove(lowerCaseName);
				break;
			case SEE_OWNER:
				player.sendMessage(ChatColor.GRAY + "Seeing pet's owner cancelled.");
				break;
			}
			return true;
		}
		return false;
	}
	
	/** Set the last cache command of a player **/
	public void setLastCacheCommand(Player player, Command command) {
		String lowerCaseName = player.getName().toLowerCase();
		lastCacheCommands.put(lowerCaseName, command);
	}
	
	/** Returns whether a command is a player's last cache command **/
	public boolean isLastCacheCommand(Player player, Command command) {
		return getLastCacheCommand(player) == command;
	}
	
	/** Returns a player's last cache command, or null if there is none **/
	public Command getLastCacheCommand(Player player) {
		return lastCacheCommands.get(player.getName().toLowerCase());
	}
	
	/** Returns a simple name for a pet type **/
	public String getPetTypeName(Entity entity) {
		if (entity instanceof Wolf) {
			return "wolf";
		} else if (entity instanceof Cat) {
			return "cat";
		} else if (entity instanceof Horse) {
			return "horse";
		}
		return "pet";
	}
	
	@SuppressWarnings("incomplete-switch")
	private static boolean isDye(Material type) {
		switch (type) {
		case GREEN_DYE:
		case LIME_DYE:
		case LIGHT_BLUE_DYE:
		case BLUE_DYE:
		case BROWN_DYE:
		case BLACK_DYE:
		case WHITE_DYE:
		case PURPLE_DYE:
		case PINK_DYE:
		case ORANGE_DYE:
		case YELLOW_DYE:
		case MAGENTA_DYE:
		case GRAY_DYE:
		case LIGHT_GRAY_DYE:
		case CYAN_DYE:
		case RED_DYE:
			return true;
		}
		return false;
	}
	
}
