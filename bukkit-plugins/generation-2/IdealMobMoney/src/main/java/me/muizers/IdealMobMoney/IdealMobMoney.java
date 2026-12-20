package me.muizers.IdealMobMoney;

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
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.logging.Logger;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Chunk;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.block.data.Ageable;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Rabbit;
import org.bukkit.entity.Rabbit.Type;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.event.inventory.InventoryPickupItemEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerFishEvent.State;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

/*
import me.muizers.AchievementHiscores.AchievementHiscores;
import me.muizers.IdealGod.IdealGod;
*/
import me.muizers.IdealMobSpawners.IdealMobSpawners;
import nl.martijnmuijsers.minecraft.economy.api.MartijnsEconomyAPI;

public class IdealMobMoney extends JavaPlugin implements Listener {

	//private IdealGod ig = null;

	/* ACHIEVEMENTS DISABLED */
	/*
	Main achievementsPlugin = null;
	final String achievementsPluginName = "Achievements";
	final StatDefinition<CommonDataGen.Long, Long> achievementsIndividualOccurrenceMoneyPickupStatDefinition = StoredStatDefinition.create(CommonDataGen.Long.class, Long.class, LongAddCombinationStrategy.INSTANCE, "idealmobmoney_individual_occurrence_money_pickup", Optional.empty());
	final StatDefinition<NoStatKey, Long> achievementsMoneyPickupStatDefinition = CalculatedStatDefinition.create(NoStatKey.class, Long.class, "idealmobmoney_money_pickup", Optional.empty(), StatCalculation.createForDefinition(IncludedCalculationDefinition.Long_FormulateAsNoStatKey_REDUCED(achievementsIndividualOccurrenceMoneyPickupStatDefinition, otherStatKey -> otherStatKey.getNumber())));
	*/

	private IdealMobSpawners ims = null;

	private Logger logger = null;

	HashMap<String, HashMap<EntityType, Double>> luckPercentages = new HashMap<>();
	HashMap<String, Double> savedAmounts = new HashMap<>();

	int luckPercentagesIncrementScheduler = 0;

	private int secondsToIncrementLuckPercentages = 12;

	private double globalMobWinningsFactor = 0.4;
	private double globalBlockWinningsFactor = 2;
	private double globalFishingWinningsFactor = 0.1;
	private double globalBreedingWinningsFactor = 0.4;

	private final double ancientPickaxeDropChance = 0.00001;

	private Material nuggetItem = Material.GOLD_INGOT;
	private String nuggetText = "Money nugget";

	// hashmap of lowercase player names with their block break saldo
	private HashMap<String, Integer> block_break_saldos = new HashMap<>();
	// hashmap of lowercase player names with their block place saldo
	private HashMap<String, Integer> block_place_saldos = new HashMap<>();
	// hashmap of lowercase player names with their playtime saldo (in minutes)
	private HashMap<String, Integer> playtime_saldos = new HashMap<>();
	// hashmap of lowercase player names with their amount of money they've earned with mob drops
	private HashMap<String, Integer> drop_totals = new HashMap<>();

	// settings for numbers
	private double block_break_factor = 1.5; // 1000 creds cost 1500 block break
	private double block_place_factor = 0.6; // 1000 creds cost 600 block place
	private double playtime_factor = 3.6; // 1000 creds cost 60 hours (3600 minutes) playtime

	@Override
	public void onEnable() {
		logger = this.getLogger();
		log("Confirming folders...");
		createDirectory("plugins/IdealMobMoney");
		log("Searching for economy...");
		log("Successfully hooked into OpenEconomy. Cheers!");
		/*log("Searching for god plugin...");
		if (!setupGodPlugin()) {
			log("It's useful if you also install a god plugin.");
		} else {
        	log("Successfully hooked into IdealGod. Cheers!");
		}
		*/
		/* ACHIEVEMENTS DISABLED */
		/*
		log("Searching for " + achievementsPluginName + "...");
		achievementsPlugin = (Main) getServer().getPluginManager().getPlugin(achievementsPluginName);
		if (achievementsPlugin != null) {
			log("Hooked into " + achievementsPlugin.getDescription().getName() + " " + achievementsPlugin.getDescription().getVersion() + "!");
			log("Registering stats");
			Stats.get().registerDefinition(achievementsIndividualOccurrenceMoneyPickupStatDefinition);
			Stats.get().registerDefinition(achievementsMoneyPickupStatDefinition);
		} else {
			log("Could not find " + achievementsPluginName + "!");
		}
		*/
		if (!setupMobSpawnersPlugin()) {
			log("It's useful if you also install a mob spawners plugin.");
		} else {
        	log("Successfully hooked into IdealMobSpawners. Cheers!");
		}
		log("Loading saldos...");
		loadSaldos();
		log("Registering events...");
		getServer().getPluginManager().registerEvents(this, this);
		log(getDescription().getName() + " " + getDescription().getVersion() + " enabled!");
		log("Starting schedulers...");
		luckPercentagesIncrementScheduler = Bukkit.getScheduler().scheduleSyncRepeatingTask(this, new Runnable() {
			@Override
			public void run() {
				incrementLuckPercentages();
			}
		}, 20L*secondsToIncrementLuckPercentages, 20L*secondsToIncrementLuckPercentages);
		Bukkit.getScheduler().scheduleSyncRepeatingTask(this, new Runnable() {
			@Override
			public void run() {
				incrementPlaytimes();
			}
		}, 1200L, 1200L); // every minute
		Bukkit.getScheduler().scheduleSyncRepeatingTask(this, new Runnable() {
			@Override
			public void run() {
				saveSaldos();
			}
		}, 1200*30L, 1200*30L); // every half hour
		log("Made by Muizers :)");
	}

	@Override
	public void onDisable() {
		log("Saving saldos...");
		saveSaldos();
		log(getDescription().getName() + " " + getDescription().getVersion() + " disabled.");
		log("Made by Muizers :)");
	}

	void log(String msg) {
		logger.info(msg);
		//getServer().getConsoleSender().sendMessage(ChatColor.WHITE + "[" + getDescription().getName() + "] " + msg);
	}

	@Override
	public boolean onCommand(CommandSender sender, Command cmd, String commandLabel, String[] args) {
		if (sender instanceof Player) {
			return readCommand((Player) sender, commandLabel, args);
		}
		return readConsoleCommand(commandLabel, args);
	}

	private static boolean readCommand(Player p, String cmd, @SuppressWarnings("unused") String[] args) {
		if (cmd.equalsIgnoreCase("imm") || cmd.equalsIgnoreCase("idealmobmoney")) {
			p.sendMessage(ChatColor.GRAY + "This command is for the console only.");
		} else {
			return false;
		}
		return true;
	}

	private boolean readConsoleCommand(String cmd, String[] args) {
		if (cmd.equalsIgnoreCase("imm") || cmd.equalsIgnoreCase("idealmobmoney")) {
			if (args.length == 0) {
				log(ChatColor.GOLD + "Full write-out of the luck percentages");
				Iterator<Entry<String, HashMap<EntityType, Double>>> i1 = luckPercentages.entrySet().iterator();
				while (i1.hasNext()) {
					Entry<String, HashMap<EntityType, Double>> entry1 = i1.next();
					Iterator<Entry<EntityType, Double>> i2 = entry1.getValue().entrySet().iterator();
					while (i2.hasNext()) {
						Entry<EntityType, Double> entry2 = i2.next();
						log(ChatColor.WHITE + entry1.getKey() + ChatColor.GRAY + " - " + ChatColor.WHITE + entry2.getKey().toString() + ChatColor.GRAY + " - " + ChatColor.WHITE + entry2.getValue());
					}
				}
				log(ChatColor.GOLD + "Full write-out of the saved amounts");
				Iterator<Entry<String, Double>> i3 = savedAmounts.entrySet().iterator();
				while (i3.hasNext()) {
					Entry<String, Double> entry3 = i3.next();
					log(ChatColor.WHITE + entry3.getKey() + ChatColor.GRAY + " - " + ChatColor.WHITE + entry3.getValue());
				}
			} else {
				@SuppressWarnings("deprecation")
				OfflinePlayer offlineTarget = getServer().getOfflinePlayer(args[0]);
				if (offlineTarget.isOnline()) {
					Player target = offlineTarget.getPlayer();
					dropNuggets(target, "imm command", target.getLocation(), 5);
				}
			}
		} else {
			return false;
		}
		return true;
	}

	@SuppressWarnings("incomplete-switch")
	@EventHandler(priority = EventPriority.MONITOR)
	public void onBlockBreakEvent(BlockBreakEvent event) {
		if (!event.isCancelled()) {
			Player p = event.getPlayer();
			ItemStack is = p.getEquipment().getItemInMainHand();
			boolean valid = true;
			if (is != null) {
				if (is.getEnchantments().containsKey(Enchantment.SILK_TOUCH)) {
					valid = false;
				}
			}
			Block b = event.getBlock();
			Material mat = b.getType();
			if (mat == Material.SPAWNER) {
				boolean is_pig_spawner = (((CreatureSpawner) b.getState()).getSpawnedType() == EntityType.PIG);
				if (!is_pig_spawner) {
					double rand = Math.random();
					double chance = 0.2;
					double max_money = 20*((globalBlockWinningsFactor-1)/2+1);
					int amount = (int) Math.floor((-1)*(rand-chance)*max_money);
					if (amount > 0) {
						dropNuggets(p, "breaking spawner", b.getLocation(), amount);
					}
				}
			}
			if (valid) {
				double rand;
				double chance;
				double max_money;
				int amount;
				switch (mat) {
				case COAL_ORE: case DEEPSLATE_COAL_ORE: case COPPER_ORE: case DEEPSLATE_COPPER_ORE:
					rand = Math.random();
					chance = 1D/60D*((globalBlockWinningsFactor-1)/2+1);
					max_money = 20*((globalBlockWinningsFactor-1)/2+1);
					amount = (int) Math.floor((-1)*(rand-chance)*max_money);
					if (amount > 0) {
						dropNuggets(p, "breaking coal ore", b.getLocation(), amount);
					}
					/*
					if (Math.random() < 0.003) {
						b.getLocation().getWorld().dropItem(b.getLocation(), new ItemStack(Material.DIAMOND));
						p.sendMessage(ChatColor.AQUA + "You found a diamond in the coal!");
					}
					*/
					if (Math.random() < ancientPickaxeDropChance) {
						dropAncientPickaxe(p, b.getLocation());
					}
					break;
				case DIAMOND_ORE: case DEEPSLATE_DIAMOND_ORE:
					rand = Math.random();
					chance = 1D/24D*((globalBlockWinningsFactor-1)/2+1);
					max_money = 24*((globalBlockWinningsFactor-1)/2+1);
					amount = (int) Math.floor((-1)*(rand-chance)*max_money);
					if (amount > 0) {
						dropNuggets(p, "breaking diamond ore", b.getLocation(), amount);
					}
					/*
					if (Math.random() < 0.01) {
						b.getLocation().getWorld().dropItem(b.getLocation(), new ItemStack(Material.COAL));
						p.sendMessage(ChatColor.AQUA + "You found a piece of coal in the diamond!");
					}
					*/
					if (Math.random() < ancientPickaxeDropChance) {
						dropAncientPickaxe(p, b.getLocation());
					}
					break;
				case LAPIS_ORE: case DEEPSLATE_LAPIS_ORE:
					rand = Math.random();
					chance = 1D/12D*((globalBlockWinningsFactor-1)/2+1);
					max_money = 7*((globalBlockWinningsFactor-1)/2+1);
					amount = (int) Math.floor((-1)*(rand-chance)*max_money);
					if (amount > 0) {
						dropNuggets(p, "breaking lapis ore", b.getLocation(), amount);
					}
					if (Math.random() < ancientPickaxeDropChance) {
						dropAncientPickaxe(p, b.getLocation());
					}
					/*
					if (Math.random() < 0.0001) {
						b.getLocation().getWorld().dropItem(b.getLocation(), new ItemStack(Material.NETHER_STAR));
						p.sendMessage(ChatColor.AQUA + "You uncover a strange piece of technology from the rock!");
					}
					*/
					break;
				case REDSTONE_ORE: case DEEPSLATE_REDSTONE_ORE: case IRON_ORE: case DEEPSLATE_IRON_ORE: case GOLD_ORE: case DEEPSLATE_GOLD_ORE:
					rand = Math.random();
					chance = 1D/50D*((globalBlockWinningsFactor-1)/2+1);
					max_money = 8*((globalBlockWinningsFactor-1)/2+1);
					amount = (int) Math.floor((-1)*(rand-chance)*max_money);
					if (amount > 0) {
						dropNuggets(p, "breaking redstone ore", b.getLocation(), amount);
					}
					if (Math.random() < ancientPickaxeDropChance) {
						dropAncientPickaxe(p, b.getLocation());
					}
					break;
				case EMERALD_ORE: case DEEPSLATE_EMERALD_ORE:
					rand = Math.random();
					chance = 1D/21D*((globalBlockWinningsFactor-1)/2+1);
					max_money = 12*((globalBlockWinningsFactor-1)/2+1);
					amount = (int) Math.floor((-1)*(rand-chance)*max_money);
					if (amount > 0) {
						dropNuggets(p, "breaking emerald ore", b.getLocation(), amount);
					}
					if (Math.random() < ancientPickaxeDropChance) {
						dropAncientPickaxe(p, b.getLocation());
					}
					break;
				case COBWEB:
					rand = Math.random();
					chance = 1D/50D;
					max_money = 10;
					amount = (int) Math.floor((-1)*(rand-chance)*max_money);
					if (amount > 0) {
						dropNuggets(p, "breaking cobweb", b.getLocation(), amount);
					}
					/*
					if (Math.random() < 0.005) {
						b.getLocation().getWorld().dropItem(b.getLocation(), new ItemStack(Material.ENDER_PEARL));
						p.sendMessage(ChatColor.AQUA + "An odd artefact was stuck in the web!");
					}
					*/
					break;
				case MELON:
					rand = Math.random();
					chance = 1D/100D*((globalBlockWinningsFactor-1)/2+1);
					max_money = 2*((globalBlockWinningsFactor-1)/2+1);
					amount = (int) Math.floor((-1)*(rand-chance)*max_money);
					if (amount > 0) {
						dropNuggets(p, "breaking melon", b.getLocation(), amount);
					}
					break;
				case WHEAT_SEEDS:
					Ageable ageable = (Ageable) b.getState().getBlockData();
					if (ageable.getAge() == ageable.getMaximumAge()) {
						rand = Math.random();
						chance = 1D/100D*((globalBlockWinningsFactor-1)/2+1);
						max_money = 3*((globalBlockWinningsFactor-1)/2+1);
						amount = (int) Math.floor((-1)*(rand-chance)*max_money);
						if (amount > 0) {
							dropNuggets(p, "breaking wheat", b.getLocation(), amount);
						}
					}
					/*
					if (Math.random() < 0.0009) {
						b.getLocation().getWorld().dropItem(b.getLocation(), new ItemStack(Material.EMERALD));
						p.sendMessage(ChatColor.AQUA + "You found an emerald between the crops!");
					}
					*/
					break;
				case NETHER_QUARTZ_ORE: case NETHER_GOLD_ORE:
					rand = Math.random();
					chance = 1D/50D*((globalBlockWinningsFactor-1)/2+1);
					max_money = 6*((globalBlockWinningsFactor-1)/2+1);
					amount = (int) Math.floor((-1)*(rand-chance)*max_money);
					if (amount > 0) {
						dropNuggets(p, "breaking nether quartz ore", b.getLocation(), amount);
					}
					break;
				/*
				case GRASS:
					if (Math.random() < 0.002) {
						ItemStack iss = new ItemStack(Material.CHARCOAL);
						//iss.setDurability((short) 1);
						b.getLocation().getWorld().dropItem(b.getLocation(), iss);
						p.sendMessage(ChatColor.AQUA + "There was charcoal in the sand! Perhaps there was once a campfire here?");
					}
					break;
				*/
				/*
				case STONE_BRICKS: case CHISELED_STONE_BRICKS: case CRACKED_STONE_BRICKS:
					if (Math.random() < 0.0002) {
						ItemStack s = new ItemStack(Material.CLOCK);
						s = setName(s, ChatColor.GOLD + "Ancient clockwork");
						b.getLocation().getWorld().dropItem(b.getLocation(), s);
						p.sendMessage(ChatColor.AQUA + "You discover an old piece of technology in the bricks!");
					}
					break;
				*/
				}
			}
		}
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onPlayerFishEvent(PlayerFishEvent event) {
		if (!event.isCancelled()) {
			if (event.getState() == State.CAUGHT_FISH) {
				double rand = Math.random();
				double chance = 1D/5D*((globalFishingWinningsFactor-1)/2+1);
				double max_money = 6*((globalFishingWinningsFactor-1)/2+1);
				int amount = (int) Math.floor((-1)*(rand-chance)*max_money);
				if (amount > 0) {
					dropNuggets(event.getPlayer(), "fishing", event.getHook().getLocation(), amount, new Vector(0, 0.7, 0));
				}
			}
		}
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onCreatureSpawnEvent(CreatureSpawnEvent event) {
		if (!event.isCancelled()) {
			if (event.getSpawnReason() == SpawnReason.BREEDING) {
				double rand = Math.random();
				double chance = 1D/100D*((globalBreedingWinningsFactor-1)/2+1);
				double max_money = 14*((globalBreedingWinningsFactor-1)/2+1);
				int amount = (int) Math.floor((-1)*(rand-chance)*max_money);
				if (amount > 0) {
					dropNuggets(null, "breeding", event.getLocation(), amount, new Vector(0, 0.7, 0));
				}
			}
		}
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onEntityDeathEvent(EntityDeathEvent event) {
		LivingEntity entity = event.getEntity();
		Player p = entity.getKiller();
		if (p != null) {
			if (shouldDrop(entity)) {
				if (isValidWorld(p.getWorld())) {
					if (isValidGameMode(p.getGameMode())) {
						//if (!hasGodmode(p)) {
							if (!p.isFlying()) {
								//System.out.println("DEBUG | " + p.getName() + " will get something");
								double luck = 1;
								if (ims != null) {
									Chunk chunk = entity.getLocation().getChunk();
									if (chunk != null) {
										luck = ims.getChunkLuck(chunk);
									}
								}
								//System.out.println("DEBUG | luck after chunk is " + luck);
								if (Math.random() < luck) {
									//System.out.println("DEBUG | got lucky enough 1");
									EntityType type = entity.getType();
									double defaultTypeAmount = getDefaultDrop(entity);
									double defaultAmount = defaultTypeAmount*globalMobWinningsFactor*getPersonalWinningsFactor(p);
									//System.out.println("DEBUG | default amount: " + defaultAmount + " ( type " + defaultTypeAmount + " , global " + globalMobWinningsFactor + " , personal " + getPersonalWinningsFactor(p) + " )");
									double amount = defaultAmount;
									if (amount > 0) {
										double luckPerc = getLuckPercentage(p, type);
										//System.out.println("DEBUG | luck perc := " + luckPerc);
										double random = Math.random()*(luckPerc/100D);
										//System.out.println("DEBUG | random := " + random);
										amount *= random;
										// get cred max based on saldos
										//System.out.println("DEBUG | drop total for player = " + getDropTotal(p));
										if (getDropTotal(p) >= 500) {
											int block_break = getBlockBreakSaldo(p);
											int block_place = getBlockPlaceSaldo(p);
											int playtime = getPlaytimeSaldo(p);
											double minimal = Math.min(Math.min(block_break*(1/block_break_factor), block_place*(1/block_place_factor)), playtime*(1/playtime_factor));
											// X is the amount you get because of too little saldos (1 = all, 0 = none)
											double X;
											if (minimal >= 0) {
												X = 1;
											} else {
												// -200 means 0.5 the cred, -400 means 0.25 the cred, -600 means 0.125 the cred
												X = Math.pow(1/2, minimal*(-1)/200);
											}
											if (block_place_saldos.containsKey(p.getName().toLowerCase())) {
												block_place_saldos.put(p.getName().toLowerCase(), block_place_saldos.get(p.getName().toLowerCase())-((int) Math.floor(block_place_factor*X*amount)));
											} else {
												block_place_saldos.put(p.getName().toLowerCase(), -((int) Math.floor(block_place_factor*X*amount)));
											}
											if (block_break_saldos.containsKey(p.getName().toLowerCase())) {
												block_break_saldos.put(p.getName().toLowerCase(), block_break_saldos.get(p.getName().toLowerCase())-((int) Math.floor(block_break_factor*X*amount)));
											} else {
												block_break_saldos.put(p.getName().toLowerCase(), -((int) Math.floor(block_break_factor*X*amount)));
											}
											if (playtime_saldos.containsKey(p.getName().toLowerCase())) {
												playtime_saldos.put(p.getName().toLowerCase(), playtime_saldos.get(p.getName().toLowerCase())-((int) Math.floor(playtime_factor*X*amount)));
											} else {
												playtime_saldos.put(p.getName().toLowerCase(), -((int) Math.floor(playtime_factor*X*amount)));
											}
											//System.out.println("DEBUG | determined saldo based x as " + X);
											amount = X*amount;
										}
										addSavedAmount(p, amount);
										luckPerc -= 13/*<- ook afhankelijk van entity maken ('down rate')*/*amount/defaultAmount;
										setLuckPercentage(p, type, Math.max(0, luckPerc));
										//System.out.println("DEBUG | player ends up with saved amount " + getSavedAmount(p));
										if (Math.random() < getSavedAmount(p)/getDropMoneyAtAmount(p)) {
											int int_amount = (int) Math.floor(getSavedAmount(p));
											//System.out.println("DEBUG | player will get " + int_amount);
											subtractSavedAmount(p, int_amount);
											addDropTotal(p, int_amount);
											dropNuggets(p, "killing " + entity.getType().name().toLowerCase().replace('_', ' '), entity.getLocation(), int_amount, entity.getVelocity());
											//econ.depositPlayer(p.getName(), int_amount);
										}
									}
								}
							}// else {
								//System.out.println("DEBUG | " + p.getName() + " didn't get a money drop because they are flying");
							//}
						//}
					}
				}
			}
		}
	}

	/*
	private boolean setupGodPlugin() {
		Plugin plugin = getServer().getPluginManager().getPlugin("IdealGod");
        if (plugin == null) {
            return false;
        }
        if (plugin instanceof JavaPlugin) {
        	if (plugin instanceof IdealGod) {
        		ig = (IdealGod) plugin;
        		return true;
        	}
        }
        return false;
    }

	private boolean setupAchievementsPlugin() {
		Plugin plugin = getServer().getPluginManager().getPlugin("AchievementHiscores");
        if (plugin == null) {
            return false;
        }
        if (plugin instanceof JavaPlugin) {
        	if (plugin instanceof AchievementHiscores) {
        		ah = (AchievementHiscores) plugin;
        		return true;
        	}
        }
        return false;
    }
    */

	private boolean setupMobSpawnersPlugin() {
		Plugin plugin = getServer().getPluginManager().getPlugin("IdealMobSpawners");
        if (plugin == null) {
            return false;
        }
        if (plugin instanceof JavaPlugin) {
        	if (plugin instanceof IdealMobSpawners) {
        		ims = (IdealMobSpawners) plugin;
        		return true;
        	}
        }
        return false;
    }

	double getDefaultDrop(Entity entity) {
		EntityType type = entity.getType();
		switch (type) {

		case ENDER_DRAGON: return 40;
		case WITHER: return 40;
		case ZOMBIE: case DROWNED: case HUSK: case ZOMBIE_VILLAGER: return 2.2;
		case SKELETON: case STRAY: return 3;
		case WITHER_SKELETON: return 2.8;
		case CREEPER: return 5;
		case MAGMA_CUBE: return 1;
		case ENDERMAN: return 3.6;
		case GHAST: return 10;
		case ZOMBIFIED_PIGLIN: return 1.6;
		case BLAZE: return 4;
		case SLIME: return 1;
		case SILVERFISH: case ENDERMITE: return 1;
		case SPIDER: case CAVE_SPIDER: return 3;
		case WITCH: return 10;
		case GIANT: return 10;
		case BAT: return 0.5;
		case GUARDIAN: return 1;
		case ELDER_GUARDIAN: return 17;
		case EVOKER: return 6;
		case ILLUSIONER: return 6;
		case PILLAGER: return 2.6;
		case HOGLIN: case ZOGLIN: return 4;
		case PHANTOM: return 13;
		case RAVAGER: return 7;
		case SHULKER: return 4.5;
		case SQUID: case GLOW_SQUID: return 0.2;
		case VEX: return 0.2;
		case VINDICATOR: return 4;
		case PIGLIN_BRUTE: return 7.5;

		case AXOLOTL:
		case BEE:
		case CAT:
		case CHICKEN:
		case COD:
		case COW:
		case DOLPHIN:
		case DONKEY:
		case FOX:
		case GOAT:
		case HORSE:
		case IRON_GOLEM:
		case LLAMA:
		case MULE:
        case MOOSHROOM:
		case OCELOT:
		case PANDA:
		case PARROT:
		case PIG:
		case PIGLIN:
		case PLAYER:
		case POLAR_BEAR:
		case PUFFERFISH:
		case SALMON:
		case SHEEP:
		case SKELETON_HORSE:
        case SNOW_GOLEM:
		case STRIDER:
		case TRADER_LLAMA:
		case TROPICAL_FISH:
		case TURTLE:
		case VILLAGER:
		case WANDERING_TRADER:
		case WOLF:
		case ZOMBIE_HORSE:
			return 0;

		case AREA_EFFECT_CLOUD:
		case ARMOR_STAND:
		case ARROW:
		case DRAGON_FIREBALL:
		case ITEM:
		case EGG:
		case END_CRYSTAL:
		case ENDER_PEARL:
		case EYE_OF_ENDER:
		case EVOKER_FANGS:
		case EXPERIENCE_ORB:
		case FALLING_BLOCK:
		case FIREBALL:
		case FIREWORK_ROCKET:
		case FISHING_BOBBER:
		case GLOW_ITEM_FRAME:
		case ITEM_FRAME:
		case LEASH_KNOT:
		case LIGHTNING_BOLT:
		case LLAMA_SPIT:
		case MARKER:
		case MINECART:
		case CHEST_MINECART:
		case COMMAND_BLOCK_MINECART:
		case FURNACE_MINECART:
		case HOPPER_MINECART:
		case SPAWNER_MINECART:
		case TNT_MINECART:
		case PAINTING:
		case TNT:
		case SHULKER_BULLET:
		case SMALL_FIREBALL:
		case SNOWBALL:
		case SPECTRAL_ARROW:
		case SPLASH_POTION:
		case EXPERIENCE_BOTTLE:
		case TRIDENT:
		case UNKNOWN:
		case WITHER_SKULL:
			return 0;

		case RABBIT:
		{
			if (entity instanceof Rabbit) {
				if (((Rabbit) entity).getRabbitType() == Type.THE_KILLER_BUNNY) {
					return 10;
				}
			}
			return 0;
		}

		}
		return 0;
	}

	double getLuckPercentage(Player p, EntityType type) {
		if (luckPercentages.containsKey(p.getName().toLowerCase())) {
			HashMap<EntityType, Double> hm = luckPercentages.get(p.getName().toLowerCase());
			if (hm.containsKey(type)) {
				return hm.get(type);
			}
			return 100;
		}
		return 100;
	}

	void setLuckPercentage(Player p, EntityType type, double luckPerc) {
		HashMap<EntityType, Double> hm;
		if (luckPercentages.containsKey(p.getName().toLowerCase())) {
			hm = luckPercentages.get(p.getName().toLowerCase());
		} else {
			hm = new HashMap<>();
		}
		hm.put(type, luckPerc);
		luckPercentages.put(p.getName().toLowerCase(), hm);
	}

	void incrementLuckPercentages() {
		Iterator<Entry<String, HashMap<EntityType, Double>>> iterator1 = luckPercentages.entrySet().iterator();
		HashMap<String, HashMap<EntityType, Double>> newLuckPercentages = new HashMap<>();
		while (iterator1.hasNext()) {
			Entry<String, HashMap<EntityType, Double>> entry1 = iterator1.next();
			String p = entry1.getKey();
			HashMap<EntityType, Double> hm = entry1.getValue();
			Iterator<Entry<EntityType, Double>> iterator2 = hm.entrySet().iterator();
			HashMap<EntityType, Double> newHm = new HashMap<>();
			while (iterator2.hasNext()) {
				Entry<EntityType, Double> entry2 = iterator2.next();
				EntityType type = entry2.getKey();
				double luckPerc = entry2.getValue();
				double newLuckPerc = Math.min(luckPerc+1, 100);
				if (newLuckPerc < 100) {
					newHm.put(type, newLuckPerc);
				}
			}
			if (newHm.size() > 0) {
				newLuckPercentages.put(p, newHm);
			}
		}
		luckPercentages = newLuckPercentages;
	}

	private double getSavedAmount(Player p) {
		if (savedAmounts.containsKey(p.getName().toLowerCase())) {
			return savedAmounts.get(p.getName().toLowerCase());
		}
		return 0;
	}

	private void setSavedAmount(Player p, double amount) {
		if (amount != 0) {
			savedAmounts.put(p.getName().toLowerCase(), amount);
		} else {
			if (savedAmounts.containsKey(p.getName().toLowerCase())) {
				savedAmounts.remove(p.getName().toLowerCase());
			}
		}
	}

	private void addSavedAmount(Player p, double amount) {
		setSavedAmount(p, amount+getSavedAmount(p));
	}

	private void subtractSavedAmount(Player p, double amount) {
		setSavedAmount(p, getSavedAmount(p)-amount);
	}

	private static boolean isValidWorld(World world) {
		return isValidWorld(world.getName());
	}

	private static boolean isValidWorld(String name) {
		return (name.equalsIgnoreCase("filmworld") || name.equalsIgnoreCase("nworld") || name.equalsIgnoreCase("filmworld_the_end") || name.equalsIgnoreCase("nworld_the_end") || name.equalsIgnoreCase("filmworld_nether") || name.equalsIgnoreCase("filmworld_nether_2") || name.equalsIgnoreCase("nworld_nether") || name.equalsIgnoreCase("berk") || name.equalsIgnoreCase("des") || name.equalsIgnoreCase("deb") || name.equalsIgnoreCase("neb") || name.equalsIgnoreCase("world") || name.equalsIgnoreCase("world_nether") || name.equalsIgnoreCase("world_the_end"));
	}

	private static boolean isValidGameMode(GameMode gm) {
		return (gm == GameMode.SURVIVAL || gm == GameMode.ADVENTURE);
	}

	/*
	private boolean hasGodmode(Player p) {
		if (ig == null) {
			return false;
		}
		return ig.hasGodmode(p);
	}
	*/

	private void dropNuggets(Player reasonPlayer, String reason, Location loc, int amount) {
		dropNuggets(reasonPlayer, reason, loc, amount, new Vector());
	}

	private void dropNuggets(Player reasonPlayer, String reason, Location loc, int amount, Vector velocity) {
		if (amount <= 0) {
			return;
		}
		Player reasonPlayerToUse = reasonPlayer;
		if (reasonPlayerToUse == null) {
			for (Player player : loc.getWorld().getPlayers()) {
				double distance = player.getLocation().distance(loc);
				if (distance < 50) {
					if (reasonPlayerToUse == null || distance < reasonPlayerToUse.getLocation().distance(loc)) {
						reasonPlayerToUse = player;
					}
				}
			}
		}
		log("Dropping " + amount + " Gold Credits for " + reasonPlayerToUse.getName() + " for reason '" + reason + "'");
		for (int i = 0; i < 3; i++) {
			ItemStack is = new ItemStack(nuggetItem, amount);
			ItemMeta meta = getServer().getItemFactory().getItemMeta(nuggetItem);
			meta.setDisplayName(nuggetText);
			is.setItemMeta(meta);
			World w = loc.getWorld();
			Item item;
			try {
				item = w.dropItem(loc, is);
			} catch (@SuppressWarnings("unused") Exception e) {
				continue;
			}
			try {
				item.setVelocity(velocity);
			} catch (@SuppressWarnings("unused") Exception e) {}
			break;
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST)
	public void onPlayerPickupItem(EntityPickupItemEvent event) {
		if (!event.isCancelled()) {
			LivingEntity entity = event.getEntity();
			Item item = event.getItem();
			ItemStack is = item.getItemStack();
			if (entity instanceof Player) {
				Player p = (Player) entity;
				if (is.getType() == nuggetItem) {
					if (is.hasItemMeta()) {
						ItemMeta meta = is.getItemMeta();
						if (meta.hasDisplayName()) {
							if (meta.getDisplayName().equalsIgnoreCase(nuggetText)) {
								event.setCancelled(true);
								if (isValidGameMode(p.getGameMode())) {
									World w = p.getWorld();
									if (isValidWorld(w)) {
										//if (!hasGodmode(p)) {
											int amount = is.getAmount();
											if (amount > 0) {
												MartijnsEconomyAPI.addMoney(p, amount);
												/*if (ah != null) {
													ah.incrementMoneyEarnedMobDrops(p, amount);
													ah.incrementMoneyEarnedTotal(p, amount);
												}*/
												/* ACHIEVEMENTS DISABLED */
												/*
												if (achievementsPlugin != null) {
													Stats.get().incrementLong(achievementsIndividualOccurrenceMoneyPickupStatDefinition, CommonDataGen.Long.class, p, new CommonDataGen.Long(amount));
												}
												*/
												log(p.getName() + " picked up " + amount + " Gold Credits");
												p.sendMessage(ChatColor.GOLD + "" + amount + " Gold Credit" + ((amount==1)?"":"s") + " found");
												//w.playSound(p.getLocation(), Sound.NOTE_BASS_GUITAR, 1, choose(1.1F, 1.2F, 1.3F, 1.4F));
												w.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1, 1.2F);
												item.setPickupDelay(Integer.MAX_VALUE);
												item.remove();
											}
										//}
									}
								}
							}
						}
					}
				}
			} else {
				if (is.getType() == nuggetItem) {
					if (is.hasItemMeta()) {
						ItemMeta meta = is.getItemMeta();
						if (meta.hasDisplayName()) {
							if (meta.getDisplayName().equalsIgnoreCase(nuggetText)) {
								event.setCancelled(true);
							}
						}
					}
				}
			}
		}
	}

	float choose(float... options) {
		return options[(int) Math.floor(Math.random()*options.length)];
	}

	public boolean shouldDrop(LivingEntity entity) {
		return entity.getEntitySpawnReason() != SpawnReason.SPAWNER;
	}

	double getPersonalWinningsFactor(Player p) {
		return getPersonalWinningsFactor(MartijnsEconomyAPI.getMoney(p));
	}

	double getDropMoneyAtAmount(Player p) {
		double amountOwned = MartijnsEconomyAPI.getMoney(p);
		if (amountOwned <= 70) {
			return 8;
		}
		if (amountOwned <= 200) {
			return 12;
		}
		if (amountOwned <= 500) {
			return 20;
		}
		if (amountOwned <= 2000) {
			return 30;
		}
		return 40;
	}

	double getPersonalWinningsFactor(double amount) {
		if (amount <= 100) {
			return linearInterpolate(amount, 0, 100, 3/*2*//*1.3*/, 2/*1.5*//*1*/);
		}
		if (amount <= 500) {
			return linearInterpolate(amount, 100, 500, 2/*1.5*//*1*/, 1.3/*1.2*//*0.8*/);
		}
		if (amount <= 1500) {
			return linearInterpolate(amount, 500, 1500, 1.3/*1.2*//*0.8*/, 0.7/*0.65*/);
		}
		if (amount <= 4000) {
			return linearInterpolate(amount, 1500, 4000, 0.7/*0.65*/, 0.55);
		}
		if (amount <= 10000) {
			return linearInterpolate(amount, 4000, 10000, 0.55, 0.45);
		}
		return 0.45;
	}

	double linearInterpolate(double x, double x1, double x2, double y1, double y2) {
		return (x/(x2-x1))*(y2-y1)+y1;
	}

	@EventHandler(priority = EventPriority.HIGHEST)
	public void onInventoryMoveItem(InventoryMoveItemEvent event) {
		if (!event.isCancelled()) {
			ItemStack is = event.getItem();
			if (is.hasItemMeta()) {
				ItemMeta meta = is.getItemMeta();
				if (meta.hasDisplayName()) {
					if (meta.getDisplayName().equalsIgnoreCase(nuggetText)) {
						event.setItem(new ItemStack(Material.AIR));
					}
				}
			}
		}
	}

	@SuppressWarnings("deprecation")
	@EventHandler(priority = EventPriority.HIGHEST)
	public void onInventoryClick(InventoryClickEvent event) {
		if (!event.isCancelled()) {
			ItemStack is = event.getCursor();
			if (is.hasItemMeta()) {
				ItemMeta meta = is.getItemMeta();
				if (meta.hasDisplayName()) {
					if (meta.getDisplayName().equalsIgnoreCase(nuggetText)) {
						event.setCursor(new ItemStack(Material.AIR));
					}
				}
			}
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST)
	public void onInventoryPickupItem(InventoryPickupItemEvent event) {
		if (!event.isCancelled()) {
			Item item = event.getItem();
			ItemStack is = item.getItemStack();
			if (is.hasItemMeta()) {
				ItemMeta meta = is.getItemMeta();
				if (meta.hasDisplayName()) {
					if (meta.getDisplayName().equalsIgnoreCase(nuggetText)) {
						event.setCancelled(true);
					}
				}
			}
		}
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onBlockBreakMonitor(BlockBreakEvent event) {
		if (!event.isCancelled()) {
			Player p = event.getPlayer();
			if (p.getGameMode() == GameMode.SURVIVAL) {
				String name = p.getName().toLowerCase();
				if (block_break_saldos.containsKey(name)) {
					block_break_saldos.put(name, block_break_saldos.get(name)+1);
				} else {
					block_break_saldos.put(name, 1);
				}
			}
		}
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onBlockPlaceMonitor(BlockPlaceEvent event) {
		if (!event.isCancelled()) {
			Player p = event.getPlayer();
			if (p.getGameMode() == GameMode.SURVIVAL) {
				String name = p.getName().toLowerCase();
				if (block_place_saldos.containsKey(name)) {
					block_place_saldos.put(name, block_place_saldos.get(name)+1);
				} else {
					block_place_saldos.put(name, 1);
				}
			}
		}
	}

	public void incrementPlaytimes() {
		for (Player p : getServer().getOnlinePlayers()) {
			String name = p.getName().toLowerCase();
			if (playtime_saldos.containsKey(name)) {
				playtime_saldos.put(name, playtime_saldos.get(name)+1);
			} else {
				playtime_saldos.put(name, 1);
			}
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
		} catch (@SuppressWarnings("unused") IOException e) {
			log(ChatColor.RED + "Error while creating read stream for " + filename);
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
			log(ChatColor.RED + "Error while creating write stream for " + filename);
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

	// save saldos
	@SuppressWarnings("resource")
	void saveSaldos() {
		String fname = "plugins/IdealMobMoney/block_break_saldos.txt";
		File target_file = new File(fname);
		if (target_file.exists() == false) {
			try {
				target_file.createNewFile();
			} catch(@SuppressWarnings("unused") IOException e) {
				log(ChatColor.RED + "Error while creating a file '" + fname + "'");
			}
		}
		PrintStream stream = createWriteStream(fname);
		Iterator<Entry<String, Integer>> i = block_break_saldos.entrySet().iterator();
		while (i.hasNext()) {
			Entry<String, Integer> entry = i.next();
			stream.println(entry.getKey() + ":" + entry.getValue());
		}
		stream.close();
		fname = "plugins/IdealMobMoney/block_place_saldos.txt";
		target_file = new File(fname);
		if (target_file.exists() == false) {
			try {
				target_file.createNewFile();
			} catch(@SuppressWarnings("unused") IOException e) {
				log(ChatColor.RED + "Error while creating a file '" + fname + "'");
			}
		}
		 stream = createWriteStream(fname);
		i = block_place_saldos.entrySet().iterator();
		while (i.hasNext()) {
			Entry<String, Integer> entry = i.next();
			stream.println(entry.getKey() + ":" + entry.getValue());
		}
		stream.close();
		fname = "plugins/IdealMobMoney/playtime_saldos.txt";
		target_file = new File(fname);
		if (target_file.exists() == false) {
			try {
				target_file.createNewFile();
			} catch(@SuppressWarnings("unused") IOException e) {
				log(ChatColor.RED + "Error while creating a file '" + fname + "'");
			}
		}
		 stream = createWriteStream(fname);
		i = playtime_saldos.entrySet().iterator();
		while (i.hasNext()) {
			Entry<String, Integer> entry = i.next();
			stream.println(entry.getKey() + ":" + entry.getValue());
		}
		stream.close();
		fname = "plugins/IdealMobMoney/drop_totals.txt";
		target_file = new File(fname);
		if (target_file.exists() == false) {
			try {
				target_file.createNewFile();
			} catch(@SuppressWarnings("unused") IOException e) {
				log(ChatColor.RED + "Error while creating a file '" + fname + "'");
			}
		}
		 stream = createWriteStream(fname);
		i = drop_totals.entrySet().iterator();
		while (i.hasNext()) {
			Entry<String, Integer> entry = i.next();
			stream.println(entry.getKey() + ":" + entry.getValue());
		}
		stream.close();
		fname = "plugins/IdealMobMoney/saved_amounts.txt";
		target_file = new File(fname);
		if (target_file.exists() == false) {
			try {
				target_file.createNewFile();
			} catch(@SuppressWarnings("unused") IOException e) {
				log(ChatColor.RED + "Error while creating a file '" + fname + "'");
			}
		}
		 stream = createWriteStream(fname);
		Iterator<Entry<String, Double>> i2 = savedAmounts.entrySet().iterator();
		while (i2.hasNext()) {
			Entry<String, Double> entry = i2.next();
			stream.println(entry.getKey() + ":" + entry.getValue());
		}
		stream.close();
	}

	// load saldos
	@SuppressWarnings("resource")
	void loadSaldos() {
		String fname = "plugins/IdealMobMoney/block_break_saldos.txt";
		File target_file = new File(fname);
		if (target_file.exists()) {
			BufferedReader stream = createReadStream(fname);
			try {
				String line = stream.readLine();
				while (line != null) {
					if (line != "" && !line.startsWith("#")) {
						if (line.indexOf(":") != (-1)) {
							String[] ss = line.split(":");
							try {
								block_break_saldos.put(ss[0], Integer.parseInt(ss[1]));
							} catch (@SuppressWarnings("unused") Exception e) {}
						}
					}
					try {
						line = stream.readLine();
					} catch (@SuppressWarnings("unused") IOException e) {
						System.out.println("IOException while reading a line of '" + fname + "'");
					}
				}
			} catch (@SuppressWarnings("unused") IOException e) {
				log(ChatColor.RED + "IOException while reading a stream '" + fname + "'");
			}
			try {
				stream.close();
			} catch (@SuppressWarnings("unused") IOException e) {
				log(ChatColor.RED + "IOException while reading a stream '" + fname + "'");
			}
		} else {
			log(ChatColor.RED + "Could not find '" + fname + "'! Maybe it doesn't exist yet?");
		}
		fname = "plugins/IdealMobMoney/block_place_saldos.txt";
		target_file = new File(fname);
		if (target_file.exists()) {
			BufferedReader stream = createReadStream(fname);
			try {
				String line = stream.readLine();
				while (line != null) {
					if (line != "" && !line.startsWith("#")) {
						if (line.indexOf(":") != (-1)) {
							String[] ss = line.split(":");
							try {
								block_place_saldos.put(ss[0], Integer.parseInt(ss[1]));
							} catch (@SuppressWarnings("unused") Exception e) {}
						}
					}
					try {
						line = stream.readLine();
					} catch (@SuppressWarnings("unused") IOException e) {
						System.out.println("IOException while reading a line of '" + fname + "'");
					}
				}
			} catch (@SuppressWarnings("unused") IOException e) {
				log(ChatColor.RED + "IOException while reading a stream '" + fname + "'");
			}
			try {
				stream.close();
			} catch (@SuppressWarnings("unused") IOException e) {
				log(ChatColor.RED + "IOException while reading a stream '" + fname + "'");
			}
		} else {
			log(ChatColor.RED + "Could not find '" + fname + "'! Maybe it doesn't exist yet?");
		}
		fname = "plugins/IdealMobMoney/playtime_saldos.txt";
		target_file = new File(fname);
		if (target_file.exists()) {
			BufferedReader stream = createReadStream(fname);
			try {
				String line = stream.readLine();
				while (line != null) {
					if (line != "" && !line.startsWith("#")) {
						if (line.indexOf(":") != (-1)) {
							String[] ss = line.split(":");
							try {
								playtime_saldos.put(ss[0], Integer.parseInt(ss[1]));
							} catch (@SuppressWarnings("unused") Exception e) {}
						}
					}
					try {
						line = stream.readLine();
					} catch (@SuppressWarnings("unused") IOException e) {
						System.out.println("IOException while reading a line of '" + fname + "'");
					}
				}
			} catch (@SuppressWarnings("unused") IOException e) {
				log(ChatColor.RED + "IOException while reading a stream '" + fname + "'");
			}
			try {
				stream.close();
			} catch (@SuppressWarnings("unused") IOException e) {
				log(ChatColor.RED + "IOException while reading a stream '" + fname + "'");
			}
		} else {
			log(ChatColor.RED + "Could not find '" + fname + "'! Maybe it doesn't exist yet?");
		}
		fname = "plugins/IdealMobMoney/drop_totals.txt";
		target_file = new File(fname);
		if (target_file.exists()) {
			BufferedReader stream = createReadStream(fname);
			try {
				String line = stream.readLine();
				while (line != null) {
					if (line != "" && !line.startsWith("#")) {
						if (line.indexOf(":") != (-1)) {
							String[] ss = line.split(":");
							try {
								drop_totals.put(ss[0], Integer.parseInt(ss[1]));
							} catch (@SuppressWarnings("unused") Exception e) {}
						}
					}
					try {
						line = stream.readLine();
					} catch (@SuppressWarnings("unused") IOException e) {
						System.out.println("IOException while reading a line of '" + fname + "'");
					}
				}
			} catch (@SuppressWarnings("unused") IOException e) {
				log(ChatColor.RED + "IOException while reading a stream '" + fname + "'");
			}
			try {
				stream.close();
			} catch (@SuppressWarnings("unused") IOException e) {
				log(ChatColor.RED + "IOException while reading a stream '" + fname + "'");
			}
		} else {
			log(ChatColor.RED + "Could not find '" + fname + "'! Maybe it doesn't exist yet?");
		}
		fname = "plugins/IdealMobMoney/saved_amounts.txt";
		target_file = new File(fname);
		if (target_file.exists()) {
			BufferedReader stream = createReadStream(fname);
			try {
				String line = stream.readLine();
				while (line != null) {
					if (line != "" && !line.startsWith("#")) {
						if (line.indexOf(":") != (-1)) {
							String[] ss = line.split(":");
							try {
								savedAmounts.put(ss[0], Double.parseDouble(ss[1]));
							} catch (@SuppressWarnings("unused") Exception e) {}
						}
					}
					try {
						line = stream.readLine();
					} catch (@SuppressWarnings("unused") IOException e) {
						System.out.println("IOException while reading a line of '" + fname + "'");
					}
				}
			} catch (@SuppressWarnings("unused") IOException e) {
				log(ChatColor.RED + "IOException while reading a stream '" + fname + "'");
			}
			try {
				stream.close();
			} catch (@SuppressWarnings("unused") IOException e) {
				log(ChatColor.RED + "IOException while reading a stream '" + fname + "'");
			}
		} else {
			log(ChatColor.RED + "Could not find '" + fname + "'! Maybe it doesn't exist yet?");
		}
	}

	void addDropTotal(Player p, int amount) {
		addDropTotal(p.getName(), amount);
	}
	void addDropTotal(String name, int amount) {
		if (drop_totals.containsKey(name.toLowerCase())) {
			drop_totals.put(name.toLowerCase(), drop_totals.get(name.toLowerCase())+amount);
		} else {
			drop_totals.put(name.toLowerCase(), amount);
		}
	}
	int getDropTotal(Player p) {
		return getDropTotal(p.getName());
	}
	int getDropTotal(String name) {
		if (drop_totals.containsKey(name.toLowerCase())) {
			return drop_totals.get(name.toLowerCase());
		}
		return 0;
	}
	int getBlockBreakSaldo(Player p) {
		return getBlockBreakSaldo(p.getName());
	}
	int getBlockBreakSaldo(String name) {
		if (block_break_saldos.containsKey(name.toLowerCase())) {
			return block_break_saldos.get(name.toLowerCase());
		}
		return 0;
	}
	int getBlockPlaceSaldo(Player p) {
		return getBlockPlaceSaldo(p.getName());
	}
	int getBlockPlaceSaldo(String name) {
		if (block_place_saldos.containsKey(name.toLowerCase())) {
			return block_place_saldos.get(name.toLowerCase());
		}
		return 0;
	}
	int getPlaytimeSaldo(Player p) {
		return getPlaytimeSaldo(p.getName());
	}
	int getPlaytimeSaldo(String name) {
		if (playtime_saldos.containsKey(name.toLowerCase())) {
			return playtime_saldos.get(name.toLowerCase());
		}
		return 0;
	}

	@SuppressWarnings("deprecation")
	public void dropAncientPickaxe(Player p, Location loc) {
		ItemStack iss = new ItemStack(Material.DIAMOND_PICKAXE);
		iss.setDurability((short) (Material.DIAMOND_PICKAXE.getMaxDurability()-50));
		loc.getWorld().dropItem(loc, iss);
		ItemMeta meta = getServer().getItemFactory().getItemMeta(Material.DIAMOND_PICKAXE);
		meta.setDisplayName(ChatColor.GOLD + "Ancient pickaxe");
		List<String> lore = new ArrayList<>();
		lore.add(ChatColor.GRAY + "From times long forgotten...");
		meta.setLore(lore);
		iss.setItemMeta(meta);
		Map<Enchantment, Integer> enchs = new HashMap<>();
		enchs.put(Enchantment.SMITE, 3);
		enchs.put(Enchantment.UNBREAKING, 2);
		enchs.put(Enchantment.FORTUNE, 2);
		enchs.put(Enchantment.LOOTING, 2);
		enchs.put(Enchantment.KNOCKBACK, 2);
		enchs.put(Enchantment.EFFICIENCY, 1);
		iss.addEnchantments(enchs);
		p.sendMessage(ChatColor.AQUA + "You found an ancient pickaxe sticking out of the rock!");
	}

	public static ItemStack setName(ItemStack is, String name) {
		ItemMeta meta;
		if ((!is.hasItemMeta()) || (is.getItemMeta() == null)) {
			meta = Bukkit.getItemFactory().getItemMeta(is.getType());
		} else {
			meta = is.getItemMeta();
		}
		meta.setDisplayName(name);
		is.setItemMeta(meta);
		return is;
	}

}
