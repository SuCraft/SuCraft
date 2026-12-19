package me.muizers.IdealMobSpawners;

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
import java.util.UUID;
import java.util.logging.Logger;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Chunk;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.IronGolem;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Skeleton;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import com.destroystokyo.paper.event.entity.PlayerNaturallySpawnCreaturesEvent;

import me.muizers.IdealLogbook.IdealLogbook;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import nl.martijnmuijsers.util.minecraft.item.MaterialGroups;

public class IdealMobSpawners extends JavaPlugin implements Listener {

	public IdealMobSpawners plugin = this;
	public final Logger logger = Logger.getLogger("Minecraft");

	IdealLogbook logbook = null;

	//DonatorManagement dm = null;
	//public static final String spawnerDropChanceBonusPermission = "idealmobspawners.spawner_drop_chance_bonus";

	double pig_spawner_drop_chance = 0.0; // nu alleen rewards, ivm breeding
	double pig_spawner_drop_chance_non_donators = 0.015;
	double egg_drop_chance = 0.02; // get some random spawner eggs
	double disc_drop_chance = 0.05; // get a random disc
	double special_drop_chance = 0.1; // get other special stuff
	double special_head_chance = 0.1; // get a head as special
	double special_bedrock_chance = 0.02; // get bedrock as special
	double special_golden_apple_chance = 0.04; // get an enchanted golden apple as special
	double special_name_tag_chance = 0.35; // get name tag as special
	double special_nether_star_chance = 0.06; // get a nether star as special
	double special_elytra_chance = 0.06; // get an elytra as special
	boolean drop_pig_from_other = false; // whether it is possible to drop pig
											// spawners out of other spawners

	double getSpawnerWealthGeneration(Entity entity) {
		switch (entity.getType()) {
		case CREEPER: return 1;//0.05;
		case SKELETON: case ZOMBIE: case SPIDER: return 1;//0.2;
		case CAVE_SPIDER: return 1;//0.25;
		case BLAZE: case MAGMA_CUBE: return 1;
		case SILVERFISH: return 1;
		default:
			break;
		}
		return 1;
	}


	// Replaced by SuCraft-MonsterFreeAreas
//	private WorldGuardPlugin wg = null;

	private HashMap<String, HashMap<Integer, HashMap<Integer, Double>>> chunk_lucks = new HashMap<>();
	private double chunk_luck_decrease_per_mob = 0.04;// 25 mobs
	private double chunk_luck_increase_over_time = 0.00035;// 1 day, if 100% uptime

	private HashSet<UUID> non_drop_mobs = new HashSet<>();

	// factor for the chance of entities becoming special jockeys
	// Replaced by SuCraft-CustomJockeys
//	private double jockeyChanceFactor = 2.8;

	// Replaced by SuCraft-Giants
//	private final int sessionOnlyOneGiantSpawnChunkDistance = 3;
	// Replaced by SuCraft-CustomJockeys
//	private final int sessionOnlyOneJockeySpawnChunkDistance = 3;

	// Replaced by SuCraft-Core
//	@Value
//	private static class ChunkCoordinates {
//
//		String worldName;
//		int x, z;
//
//		public ChunkCoordinates getRelative(int dx, int dz) {
//			return new ChunkCoordinates(worldName, x + dx, z + dz);
//		}
//
//		public int getMiddleBlockX() {
//			return x * 16 + 8;
//		}
//
//		public int getMiddleBlockZ() {
//			return z * 16 + 8;
//		}
//
//		public double getSquaredDistanceToMiddle(Vector vector) {
//			double dx = getMiddleBlockX() - vector.getX();
//			double dz = getMiddleBlockZ() - vector.getZ();
//			return dx * dx + dz * dz;
//		}
//
//		public static ChunkCoordinates createForChunk(Chunk chunk) {
//			return new ChunkCoordinates(chunk.getWorld().getName(), chunk.getX(), chunk.getZ());
//		}
//
//		public static ChunkCoordinates createForLocation(Location location) {
//			return createForChunk(location.getChunk());
//		}
//
//		@Override
//		public String toString() {
//			return "(" + worldName + ": " + x + ", " + z + ")";
//		}
//
//	}

	// Replaced by SuCraft-Giants
//	private Set<ChunkCoordinates> sessionGiantSpawnedInChunks = new HashSet<>();
	// Replaced by SuCraft-CustomJockeys
//	private Set<ChunkCoordinates> sessionJockeySpawnedInChunks = new HashSet<>();

//	public boolean containsChunkNearby(Set<ChunkCoordinates> chunks, ChunkCoordinates chunk) {
//		return chunks.contains(chunk);
//	}
//
//	public void addChunk(Set<ChunkCoordinates> chunks, ChunkCoordinates chunk, int chunkDistance) {
//		for (int dx = -chunkDistance; dx <= chunkDistance; dx++) {
//			for (int dz = -chunkDistance; dz <= chunkDistance; dz++) {
//				ChunkCoordinates relativeChunk = chunk.getRelative(dx, dz);
//				chunks.add(relativeChunk);
//			}
//		}
//	}

	@SuppressWarnings("deprecation")
	public static boolean isSpawnReasonThatCouldBeMobFarm(SpawnReason reason) {
		switch (reason) {
		case DEFAULT:
		case DISPENSE_EGG:
		case EGG:
		case LIGHTNING:
		case NATURAL:
		case NETHER_PORTAL:
		case PATROL:
		case RAID:
		case REINFORCEMENTS:
		case SPAWNER:
		case VILLAGE_DEFENSE:
			return true;
		case BEEHIVE:
		case BREEDING:
		case BUILD_IRONGOLEM:
		case BUILD_SNOWMAN:
		case BUILD_WITHER:
		case CHUNK_GEN:
		case COMMAND:
		case CURED:
		case CUSTOM:
		case DROWNED:
		case ENDER_PEARL:
		case EXPLOSION:
		case FROZEN:
		case INFECTION:
		case JOCKEY:
		case MOUNT:
		case OCELOT_BABY:
		case PIGLIN_ZOMBIFIED:
		case SHEARED:
		case SHOULDER_ENTITY:
		case SILVERFISH_BLOCK:
		case SLIME_SPLIT:
		case SPAWNER_EGG:
		case TRAP:
		case VILLAGE_INVASION:
			return false;
		}
		return false;
	}

	// Replaced by SuCraft-TemporaryMobFarmLimits
//	public static final long numberOfMobsSpawnedThatClassifyItAsMobFarm = 300L;//500L;
//	public static final int mobFarmMarkChunkDistance = 2;

	// Replaced by SuCraft-TemporaryMobFarmLimits
//	public static final long decreaseNumberOfMobsSpawnedForMobFarmCountsIntervalInTicks = 20L * 10; // 10 seconds
//	public static final long decreaseNumberOfMobsSpawnedForMobFarmCountsAmount = 3;//5; // so 3 mobs per 10 seconds is allowed

	// Replaced by SuCraft-TemporaryMobFarmLimits
//	public static final double minMobFarmFactor = 0;
//	public static final double maxMobFarmFactor = 1;
//	public static final double mobFarmFactorIncreaseDueToLagAmount = 0.1;
//	public static final double mobFarmFactorDecreaseDueToLagAmount = 0.3;
	//public static final long mobFarmFactorIncreaseDueToLagIntervalInTicks = 20L * 9; // 9 seconds
	//public static final long mobFarmFactorDecreaseDueToLagIntervalInTicks = 20L * 4; // 4 seconds
	public static final int tpsValueToUseIndex = 0; // over 1 minute
//	public static final double tpsBelowWhichToLowerMobFarmFactor = 19.6;
//	public static final double tpsAboveWhichToRaiseMobFarmFactor = 19.99;

	public static final long timeCountAsActiveMobFarmInMillis = 1000L * 5; // 5 seconds

	// Replaced by SuCraft-TemporaryMobFarmLimits
//	public static double mobFarmFactor = maxMobFarmFactor;
	public long lastMobFarmSpawnTime = 0;

	/*public static final List<Supplier<Boolean>> canIncreaseMobFarmFactorLocks = new ArrayList<>(); // Can be added to by other plugins to not increase mob farm factor when other performance factors are still set lower too (so that the other factors will be restored first)
	public boolean canIncreaseMobFarmFactor() {
		for (Supplier<Boolean> lock : canIncreaseMobFarmFactorLocks) {
			if (!lock.get()) {
				return false;
			}
		}
		return true;
	}
	*/
	// Replaced by SuCraft-TemporaryMobFarmLimits
//	private Map<Pair<ChunkCoordinates, EntityType>, Long> numberOfMobsSpawnedPerChunk = new HashMap<>();

	// Replaced by SuCraft-TemporaryMobFarmLimits
//	public void incrementNumberOfMobsSpawnedInChunk(EntityType mobType, SpawnReason spawnReason, ChunkCoordinates chunk) {
//		for (int dx = -mobFarmMarkChunkDistance; dx <= mobFarmMarkChunkDistance; dx++) {
//			for (int dz = -mobFarmMarkChunkDistance; dz <= mobFarmMarkChunkDistance; dz++) {
//				ChunkCoordinates relativeChunk = chunk.getRelative(dx, dz);
//				Pair<ChunkCoordinates, EntityType> chunkAndMobType = new Pair<>(relativeChunk, mobType);
//				long numberOfMobsSpawnedBefore = numberOfMobsSpawnedPerChunk.getOrDefault(chunkAndMobType, 0L);
//				long newNumberOfMobsSpawned = numberOfMobsSpawnedBefore + 1;
//				numberOfMobsSpawnedPerChunk.put(chunkAndMobType, newNumberOfMobsSpawned);
//				if (numberOfMobsSpawnedBefore < numberOfMobsSpawnedThatClassifyItAsMobFarm && newNumberOfMobsSpawned >= numberOfMobsSpawnedThatClassifyItAsMobFarm) {
//					Player closestPlayer = null;
//					double closestDistance = 0;
//					for (Player player : Bukkit.getOnlinePlayers()) {
//						if (player.getWorld().getName().equals(relativeChunk.getWorldName())) {
//							double distance = relativeChunk.getSquaredDistanceToMiddle(player.getLocation().clone().toVector());
//							if (closestPlayer == null || distance < closestDistance) {
//								closestPlayer = player;
//								closestDistance = distance;
//							}
//						}
//					}
//					String closestPlayerName = closestPlayer == null ? "<none>" : closestPlayer.getName();
//					logger.info("The chunk " + relativeChunk + " has been marked as a mob farm for mobs of type " + mobType + " (with " + newNumberOfMobsSpawned + " spawns this session), due to a spawn with reason " + spawnReason + " and closest player " + closestPlayerName);
//				}
//			}
//		}
//	}

	public boolean areThereActiveMobFarms() {
		return lastMobFarmSpawnTime != 0 && lastMobFarmSpawnTime + timeCountAsActiveMobFarmInMillis >= System.currentTimeMillis();
	}

	// Replaced by SuCraft-TemporaryMobFarmLimits
//	public boolean isProbablyMobFarm(EntityType mobType, ChunkCoordinates chunk) {
//		Pair<ChunkCoordinates, EntityType> chunkAndMobType = new Pair<>(chunk, mobType);
//		return numberOfMobsSpawnedPerChunk.getOrDefault(chunkAndMobType, 0L) >= numberOfMobsSpawnedThatClassifyItAsMobFarm;
//	}

	public static final double tpsBelowToSpawnNothing = 15;

	/*public static final double[] spawnRadiusTPSLimits = {
			19.9,
			19,
			18,
			17,
			15,
			13,
			10,
			6
	};
	public static final double[] spawnRadiusFactors = {
			0.9,
			0.8,
			0.7,
			0.6,
			0.5,
			0.4,
			0.3,
			0.2,
	};*/

	@Override
	public void onEnable() {
		log("Confirming folders...");
		createDirectory("plugins/IdealMobSpawners");
		log("Searching for logbook...");
		logbook = (IdealLogbook) getServer().getPluginManager().getPlugin(
				"IdealLogbook");
		if (logbook != null) {
			log("Hooked into " + logbook.getDescription().getName() + " "
					+ logbook.getDescription().getVersion() + "!");
		} else {
			logWarning("Could not load logbook!");
		}
		/*log("Searching for DonatorManagement...");
		dm = (DonatorManagement) getServer().getPluginManager().getPlugin(
				"DonatorManagement");
		if (dm != null) {
			log("Hooked into " + dm.getDescription().getName() + " "
					+ dm.getDescription().getVersion() + "!");
		} else {
			logWarning("Could not load DonatorManagement!");
		}*/
		// Replaced by SuCraft-MonsterFreeAreas
//		log("Searching for WorldGuard...");
//		wg = (WorldGuardPlugin) getServer().getPluginManager().getPlugin(
//				"WorldGuard");
//		if (wg != null) {
//			log("Hooked into " + wg.getDescription().getName() + " "
//					+ wg.getDescription().getVersion() + "!");
//		} else {
//			logWarning("Could not load WorldGuard!");
//		}
		log("Loading chunk lucks...");
		loadChunkLucks();
		log("Loading non-drop mobs...");
		loadNonDropMobs();
		log("Updating non-drop mobs...");
		updateNonDropMobs();
		log("Registering events...");
		getServer().getPluginManager().registerEvents(this, this);
		log("Starting schedulers...");
		Bukkit.getScheduler().scheduleSyncRepeatingTask(this, new Runnable() {
			@Override
			public void run() {
				incrementChunkLucks();
			}
		}, 600L, 600L);
		Bukkit.getScheduler().scheduleSyncRepeatingTask(this, new Runnable() {
			@Override
			public void run() {
				saveChunkLucks();
				updateNonDropMobs();
				saveNonDropMobs();
			}
		}, 12000L, 12000L); // every 10 minutes
		/*Bukkit.getScheduler().scheduleSyncRepeatingTask(this, () -> {
			// Update the mob farm factor (increase)
			double tps = Bukkit.getTPS()[tpsValueToUseIndex];
			if (tps > tpsAboveWhichToRaiseMobFarmFactor) {
				if (canIncreaseMobFarmFactor()) {
					if (mobFarmFactor < maxMobFarmFactor) {
						mobFarmFactor = Math.min(maxMobFarmFactor, mobFarmFactor + mobFarmFactorIncreaseDueToLagAmount);
						logger.info("Due to high TPS (" + tps + "), increased mob farm factor to " + mobFarmFactor);
					}
				}
			}
		}, mobFarmFactorIncreaseDueToLagIntervalInTicks, mobFarmFactorIncreaseDueToLagIntervalInTicks);
		Bukkit.getScheduler().scheduleSyncRepeatingTask(this, () -> {
			// Update the mob farm factor (decrease)
			double tps = Bukkit.getTPS()[tpsValueToUseIndex];
			if (tps < tpsBelowWhichToLowerMobFarmFactor) {
				if (mobFarmFactor > minMobFarmFactor) {
					mobFarmFactor = Math.max(minMobFarmFactor, mobFarmFactor - mobFarmFactorDecreaseDueToLagAmount);
					logger.info("Due to low TPS (" + tps + "), decreased mob farm factor to " + mobFarmFactor);
				}
			}
		}, mobFarmFactorDecreaseDueToLagIntervalInTicks, mobFarmFactorDecreaseDueToLagIntervalInTicks);*/

		// Replaced by SuCraft-TemporaryMobFarmLimits
//		Bukkit.getScheduler().runTaskTimer(this, () -> {
//			Iterator<Entry<Pair<ChunkCoordinates, EntityType>, Long>> iterator = numberOfMobsSpawnedPerChunk.entrySet().iterator();
//			while (iterator.hasNext()) {
//				Entry<Pair<ChunkCoordinates, EntityType>, Long> entry = iterator.next();
//				if (entry.getValue() <= decreaseNumberOfMobsSpawnedForMobFarmCountsAmount) {
//					iterator.remove();
//				}
//			}
//			numberOfMobsSpawnedPerChunk.replaceAll((key, value) -> value - decreaseNumberOfMobsSpawnedForMobFarmCountsAmount);
//		}, decreaseNumberOfMobsSpawnedForMobFarmCountsIntervalInTicks, decreaseNumberOfMobsSpawnedForMobFarmCountsIntervalInTicks);

		// Replaced by SuCraft-AxolotlColorInLore
//		Bukkit.getScheduler().runTaskLater(this, () -> {
//			axolotlScoopListener = new Listener() {
//
//				@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
//				public void onCustomPlayerScoopEntity(CustomPlayerScoopEntityEvent event) {
//					//logger.info("Scoop");
//					if (event.getEntity().getType().equals(EntityType.AXOLOTL)) {
//						if (event.getResultingItem().getType().equals(Material.AXOLOTL_BUCKET)) {
//							//logger.info("Axolotl bucket");
//							PlayerInventory inventory = event.getPlayer().getInventory();
//							for (int slot = 0; slot < inventory.getSize(); slot++) {
//								ItemStack item = inventory.getItem(slot);
//								if (item != null) {
//									if (item.equals(event.getResultingItem())) {
//										//logger.info("Found in slot " + slot);
//										ItemMeta itemMeta = item.getItemMeta();
//										if (itemMeta == null) {
//											itemMeta = Bukkit.getItemFactory().getItemMeta(item.getType());
//										}
//										if (itemMeta instanceof AxolotlBucketMeta) {
//											String variantName = null;
//											TextColor color = null;
//											if (((AxolotlBucketMeta) itemMeta).hasVariant()) {
//												Variant variant = ((AxolotlBucketMeta) itemMeta).getVariant();
//												/*
//												if (variant.equals(Variant.LUCY)) {
//													variantName = "Leucistic";
//												} else {
//													variantName = variant.name();
//													variantName = variantName.substring(0, 1) + variantName.substring(1).toLowerCase();
//												}
//												 */
//												switch (variant) {
//												case BLUE:
//													variantName = "Blue";
//													color = TextColor.color(179,183,252);
//													break;
//												case CYAN:
//													variantName = "Cyan";
//													color = TextColor.color(239,247,255);
//													break;
//												case GOLD:
//													variantName = "Gold";
//													color = TextColor.color(254,214,29);
//													break;
//												case LUCY:
//													variantName = "Pink";
//													color = TextColor.color(255,199,234);
//													break;
//												case WILD:
//													variantName = "Brown";
//													color = TextColor.color(139,105,77);
//													break;
//												}
//												if (variantName == null) {
//													variantName = "Unknown variant";
//												}
//												if (color == null) {
//													color = NamedTextColor.GRAY;
//												}
//											} else {
//												variantName = "Unknown variant";
//												color = NamedTextColor.GRAY;
//											}
//											List<Component> lore = itemMeta.lore();
//											if (lore == null) {
//												lore = new ArrayList<>();
//											}
//											lore.add(0, Component.text(variantName).color(color).decoration(TextDecoration.ITALIC, false));
//											itemMeta.lore(lore);
//											item.setItemMeta(itemMeta);
//											inventory.setItem(slot, item);
//											//logger.info("Set!");
//										}
//										return;
//									}
//								}
//							}
//						}
//					}
//				}
//
//			};
//			Bukkit.getPluginManager().registerEvents(axolotlScoopListener, this);
//		}, 1L);

		log("IdealMobSpawners " + getDescription().getVersion() + " enabled!");
		log("Made by Muizers :)");
	}

	@Override
	public void onDisable() {
		log("Saving chunk lucks...");
		saveChunkLucks();
		log("Saving non-drop mobs...");
		saveNonDropMobs();
		log("IdealMobSpawners " + getDescription().getVersion() + " disabled.");
		log("Made by Muizers :)");
	}

	public void log(String msg) {
		this.logger.info("[IMS] " + msg);
	}

	public void logWithoutName(String msg) {
		this.logger.info(msg);
	}

	public void logWarning(String msg) {
		this.logger.warning("[IMS] " + msg);
	}

	// Replaced by SuCraft-AxolotlColorInLore
//	private Listener axolotlScoopListener = null;

	String[] displayNamePrefixes = {
			"Ancient",
			"Broken",
			"Weathered",
			"Damaged",
			"Old",
			"Aged",
			"Antique",
			"Timeworn",
			"Worn",
			"Tattered",
			"Severed",
			"Dusty",
			"Grimy",
			"Stained",
			"Cracked"
	};

	Material[] rewards = {
			Material.LEATHER_HELMET, Material.LEATHER_CHESTPLATE,
			Material.LEATHER_BOOTS, Material.LEATHER_LEGGINGS,
			Material.LEATHER_HELMET, Material.LEATHER_CHESTPLATE,
			Material.LEATHER_BOOTS, Material.LEATHER_LEGGINGS,
			Material.LEATHER_HELMET, Material.LEATHER_CHESTPLATE,
			Material.LEATHER_BOOTS, Material.LEATHER_LEGGINGS,
			Material.LEATHER_HELMET, Material.LEATHER_CHESTPLATE,
			Material.LEATHER_BOOTS, Material.LEATHER_LEGGINGS,

			Material.IRON_HELMET, Material.IRON_CHESTPLATE,
			Material.IRON_BOOTS, Material.IRON_LEGGINGS,

			Material.DIAMOND_HELMET, Material.DIAMOND_CHESTPLATE,
			Material.DIAMOND_BOOTS, Material.DIAMOND_LEGGINGS,

			Material.BOW, Material.BOW, Material.BOW,
			Material.BOW, Material.BOW, Material.BOW,
			Material.BOW, Material.BOW, Material.BOW,

			Material.STONE_SWORD, Material.STONE_SWORD, Material.STONE_SWORD, Material.STONE_SWORD,

			Material.IRON_SWORD, Material.IRON_SWORD,

			Material.DIAMOND_SWORD,

			Material.GOLDEN_SWORD,

			Material.GOLDEN_HELMET, Material.GOLDEN_CHESTPLATE,
			Material.GOLDEN_BOOTS, Material.GOLDEN_LEGGINGS,

			Material.CHAINMAIL_HELMET, Material.CHAINMAIL_CHESTPLATE,
			Material.CHAINMAIL_BOOTS, Material.CHAINMAIL_LEGGINGS,
	};

	Enchantment[] bow_enchantments = { Enchantment.POWER,
			Enchantment.FLAME, Enchantment.INFINITY,
			Enchantment.PUNCH };

	Enchantment[] sword_enchantments = { Enchantment.BANE_OF_ARTHROPODS,
			Enchantment.SHARPNESS, Enchantment.SMITE,
			Enchantment.FIRE_ASPECT, Enchantment.KNOCKBACK,
			Enchantment.LOOTING };

	Enchantment[] armor_enchantments = { Enchantment.PROTECTION,
			Enchantment.BLAST_PROTECTION, Enchantment.UNBREAKING,
			Enchantment.FIRE_PROTECTION, Enchantment.PROJECTILE_PROTECTION,
			Enchantment.THORNS };

	// TODO MUST POTENTIALLY BE UPDATED EVERY VERSION
	ItemStack[] specialHeads = {
			new ItemStack(Material.WITHER_SKELETON_SKULL),
			new ItemStack(Material.SKELETON_SKULL),
			new ItemStack(Material.ZOMBIE_HEAD),
			new ItemStack(Material.CREEPER_HEAD)
	};

	ItemStack[] specialMinerals = {
			new ItemStack(Material.DIAMOND, 3),
			new ItemStack(Material.EMERALD, 3),
			new ItemStack(Material.GOLD_INGOT, 10),
			new ItemStack(Material.IRON_INGOT, 10),
			new ItemStack(Material.COBWEB, 32),
			new ItemStack(Material.COAL, 64)
	};

	@EventHandler(priority = EventPriority.HIGH)
	public void onBreak(BlockBreakEvent event) {
		if (!event.isCancelled()) {
			Player p = event.getPlayer();
			Block b = event.getBlock();
			if ((b.getType() == Material.SPAWNER)
					&& (b.getState() instanceof CreatureSpawner)) {
				if (p.getGameMode() == GameMode.SURVIVAL) {
					EntityType spawnedType = ((CreatureSpawner) b.getState()).getSpawnedType();
					boolean is_friendly_spawner;
					switch (spawnedType) {
					case SPIDER: case ZOMBIE: case SKELETON: case CAVE_SPIDER: case BLAZE: case SILVERFISH: case MAGMA_CUBE:
						is_friendly_spawner = false;
						break;
					default:
						is_friendly_spawner = true;
						break;
					}
					if (is_friendly_spawner) {
						boolean holdingHoe = false;
						if (p.getEquipment().getItemInMainHand() != null) {
							switch (p.getEquipment().getItemInMainHand().getType()) {
							case WOODEN_HOE: case STONE_HOE: case IRON_HOE: case GOLDEN_HOE: case DIAMOND_HOE: case NETHERITE_HOE:
								holdingHoe = true;
								break;
							default: break;
							}
						}
						if (holdingHoe) {
							log(p.getName() + " destroyed up a friendly spawner");
							/*Location loc = b.getLocation();
							loc.getWorld().dropItem(loc,
									new ItemStack(Material.SPAWNER));*/
							event.setExpToDrop(0);
							p.sendMessage(Component.text("You destroyed the spawner.", NamedTextColor.GRAY));
						} else {
							log(p.getName() + " attempted to destroy a friendly spawner");
							event.setCancelled(true);
							p.sendMessage(ChatColor.GRAY + "You cannot pick up this type of spawner. Use a hoe to break this block, to confirm you are sure you want to lose it.");
						}
					} else {
						/*if (getServer().getOnlinePlayers().size() > 1) {
							getServer().broadcastMessage(ChatColor.BLUE + "Monster spawner" + ChatColor.GRAY + " Minigame: " + ChatColor.WHITE + "A spawner was found by " + ChatColor.AQUA + p.getName() + ChatColor.WHITE + "!");
						}*/
						/*double pig_spawner_drop_chance_now;
						if (p.hasPermission(spawnerDropChanceBonusPermission)) {
							pig_spawner_drop_chance_now = pig_spawner_drop_chance_donators;
						} else {
							pig_spawner_drop_chance_now = pig_spawner_drop_chance_non_donators;
						}*/
						double pig_spawner_drop_chance_now = pig_spawner_drop_chance_non_donators;
						if (Math.random() < pig_spawner_drop_chance_now) {
							Material type = Material.SPAWNER;
							ItemStack itemstack = new ItemStack(type);
							log(p.getName()
									+ " got mob spawner reward: Pig spawner");
							Location loc = b.getLocation();
							later(() -> loc.getWorld().dropItem(loc, itemstack));
							p.sendMessage(ChatColor.GRAY + "A "
									+ ChatColor.DARK_AQUA + "pig spawner"
									+ ChatColor.GRAY + " appears!");
							p.sendMessage(ChatColor.GRAY + "You can place this spawner, but you won't be able to pick it up again!");
							p.sendMessage(ChatColor.GRAY + "You can use a spawn egg on a spawner to change its type.");
						} else {
							if (Math.random() >= pig_spawner_drop_chance
									|| !drop_pig_from_other) {
								double random = Math.random();
								if (random >= egg_drop_chance
										+ disc_drop_chance + special_drop_chance) {
									Material type = rewards[(int) Math
											.floor(Math.random()
													* rewards.length)];
									ItemStack itemstack = new ItemStack(type);
									Enchantment enchantment = null;
									if (shouldEnchant(type)) {
										while (enchantment == null) {
											if (isBow(type)) {
												enchantment = bow_enchantments[(int) Math
														.floor(Math.random()
																* bow_enchantments.length)];
											} else if (isSword(type)) {
												enchantment = sword_enchantments[(int) Math
														.floor(Math.random()
																* sword_enchantments.length)];
											} else if (isArmor(type)) {
												enchantment = armor_enchantments[(int) Math
														.floor(Math.random()
																* armor_enchantments.length)];
											} else {
												logWarning("Could not identify mob spawner drop ("
														+ p.getName()
														+ ") as a bow, sword or armor!");
												type = Material.STONE_AXE;
												logWarning("Made it a stone axe");
												enchantment = Enchantment.UNBREAKING;
											}
											if (!enchantment
													.canEnchantItem(itemstack)) {
												enchantment = null;
											}
										}
									}
									int level = 2 + ((int) Math.floor(Math
											.random() * 2));
									level = Math.min(
											enchantment.getMaxLevel(),
											level);
									itemstack.addEnchantment(enchantment,
											level);
									String trimmedItemName = trimItemNameC(type);
									log(p.getName()
											+ " got mob spawner reward: "
											+ trimmedItemName
											+ " with "
											+ trimEnchantmentName(enchantment)
											+ " " + level);
									ItemMeta itemMeta = itemstack.getItemMeta();
									if (itemMeta instanceof Damageable){
							            Damageable damageableItemMeta = (Damageable) itemMeta;
							            damageableItemMeta.setDamage(1+(int) Math.floor(Math.random()*(type.getMaxDurability()-1)));
							        }
									String displayNamePrefix = chooseT(displayNamePrefixes);
									itemMeta.setDisplayName(ChatColor.ITALIC + "" + ChatColor.GRAY + displayNamePrefix + " " + trimmedItemName);
									itemstack.setItemMeta(itemMeta);
									Location loc = b.getLocation();
									later(() -> loc.getWorld().dropItem(loc, itemstack));
									p.sendMessage(ChatColor.GRAY
											+ "An enchanted "
											+ ChatColor.DARK_AQUA
											+ trimmedItemName
											+ ChatColor.GRAY + " appears!");
									/*} else {
										logWarning("Enchantment or itemstack was null when trying to drop item!");
										logWarning("Dropping emerald instead");
										Location loc = b.getLocation();
										loc.getWorld()
												.dropItem(
														loc,
														new ItemStack(
																Material.EMERALD));
										p.sendMessage(ChatColor.GRAY
												+ "An emerald appears!");
									}*/
								} else if (random >= disc_drop_chance + special_drop_chance) {
									/*int mob = choose(65, 93, 92, 96, 98, 90,
											91, 94, 95, 120);*/
									//Material type = Material.MONSTER_EGG;
									// TODO MUST POTENTIALLY BE UPDATED EVERY VERSION
									Material[] types = new Material[] {
											Material.AXOLOTL_SPAWN_EGG,
											Material.BAT_SPAWN_EGG,
											Material.BEE_SPAWN_EGG,
											//Material.CAT_SPAWN_EGG,
											//Material.CAVE_SPIDER_SPAWN_EGG,
											Material.CHICKEN_SPAWN_EGG,
											Material.COD_SPAWN_EGG,
											Material.COW_SPAWN_EGG,
											//Material.DOLPHIN_SPAWN_EGG,
											//Material.DONKEY_SPAWN_EGG,
											//Material.FOX_SPAWN_EGG,
											Material.GLOW_SQUID_SPAWN_EGG,
											Material.GOAT_SPAWN_EGG,
											//Material.HORSE_SPAWN_EGG,
											//Material.LLAMA_SPAWN_EGG,
											//Material.MAGMA_CUBE_SPAWN_EGG,
											Material.MOOSHROOM_SPAWN_EGG,
											//Material.MULE_SPAWN_EGG,
											//Material.OCELOT_SPAWN_EGG,
											Material.PANDA_SPAWN_EGG,
											Material.PARROT_SPAWN_EGG,
											Material.PIG_SPAWN_EGG,
											Material.POLAR_BEAR_SPAWN_EGG,
											Material.PUFFERFISH_SPAWN_EGG,
											Material.RABBIT_SPAWN_EGG,
											Material.SALMON_SPAWN_EGG,
											Material.SHEEP_SPAWN_EGG,
											//Material.SKELETON_HORSE_SPAWN_EGG,
											//Material.SKELETON_SPAWN_EGG,
											Material.SLIME_SPAWN_EGG,
											//Material.SPIDER_SPAWN_EGG,
											Material.SQUID_SPAWN_EGG,
											Material.TROPICAL_FISH_SPAWN_EGG,
											Material.TURTLE_SPAWN_EGG,
											//Material.VILLAGER_SPAWN_EGG,
											//Material.WITCH_SPAWN_EGG,
											//Material.WITHER_SKELETON_SPAWN_EGG,
											//Material.WOLF_SPAWN_EGG,
											//Material.ZOMBIE_HORSE_SPAWN_EGG,
											//Material.ZOMBIE_PIGMAN_SPAWN_EGG,
											//Material.ZOMBIE_VILLAGER_SPAWN_EGG
									};
									Material type = types[(int) (Math.random()*types.length)];
									/*ItemStack itemstack = new ItemStack(
											type,
											2 + ((int) Math.floor(Math.random() * 3)));*/
									ItemStack itemstack = new ItemStack(type);
									//itemstack.setDurability((short) mob);
									Location loc = b.getLocation();
									later(() -> loc.getWorld().dropItem(loc, itemstack));
									log(p.getName()
											+ " got mob spawner reward: spawner egg ("
											+ type.name() + ")");
									p.sendMessage(ChatColor.GRAY
											+ "A spawner egg appears!");
									p.sendMessage(ChatColor.GRAY + "You can use a spawn egg on a spawner to change its type, but you won't be able to pick the spawner up again!");
								} else if (random >= special_drop_chance) {
									Material disc = chooseT(
											Material.MUSIC_DISC_11,
											Material.MUSIC_DISC_13,
											Material.MUSIC_DISC_BLOCKS,
											Material.MUSIC_DISC_CAT,
											Material.MUSIC_DISC_CHIRP,
											Material.MUSIC_DISC_FAR,
											Material.MUSIC_DISC_MALL,
											Material.MUSIC_DISC_MELLOHI,
											Material.MUSIC_DISC_STAL,
											Material.MUSIC_DISC_STRAD,
											Material.MUSIC_DISC_WAIT,
											Material.MUSIC_DISC_WARD
									);
									ItemStack itemstack = new ItemStack(disc);
									Location loc = b.getLocation();
									later(() -> loc.getWorld().dropItem(loc, itemstack));
									log(p.getName()
											+ " got mob spawners reward: disc ("
											+ disc + " = "
											+ itemstack.getType().toString()
											+ ")");
									p.sendMessage(ChatColor.GRAY
											+ "A music disc appears!");
								} else {
									double random2 = Math.random();
									if (random2 < special_head_chance) {
										ItemStack itemStack = pickRandom(specialHeads);
										Location loc = b.getLocation();
										later(() -> loc.getWorld().dropItem(loc, itemStack));
										log(p.getName()
												+ " got mob spawners reward: skull ("
												+ itemStack.getType().name()
												+ ")");
										p.sendMessage(ChatColor.GRAY
												+ "A skull appears!");
									} else {
										random2 -= special_head_chance;
										if (random2 < special_bedrock_chance) {
											ItemStack itemStack = new ItemStack(Material.BEDROCK);
											Location loc = b.getLocation();
											later(() -> loc.getWorld().dropItem(loc, itemStack));
											log(p.getName()
													+ " got mob spawners reward: bedrock");
											p.sendMessage(ChatColor.GRAY
													+ "A strange block appears!");
										} else {
											random2 -= special_bedrock_chance;
											if (random2 < special_golden_apple_chance) {
												ItemStack itemStack = new ItemStack(Material.ENCHANTED_GOLDEN_APPLE);
												Location loc = b.getLocation();
												later(() -> loc.getWorld().dropItem(loc, itemStack));
												log(p.getName()
														+ " got mob spawners reward: enchanted golden apple");
												p.sendMessage(ChatColor.GRAY
														+ "A powerful apple appears!");
											} else {
												random2 -= special_golden_apple_chance;
												if (random2 < special_name_tag_chance) {
													ItemStack itemStack = new ItemStack(Material.NAME_TAG);
													Location loc = b.getLocation();
													later(() -> loc.getWorld().dropItem(loc, itemStack));
													log(p.getName()
															+ " got mob spawners reward: name tag");
													p.sendMessage(ChatColor.GRAY
															+ "A name tag appears!");
												} else {
													random2 -= special_name_tag_chance;
													if (random2 < special_nether_star_chance) {
														ItemStack itemStack = new ItemStack(Material.NETHER_STAR);
														Location loc = b.getLocation();
														later(() -> loc.getWorld().dropItem(loc, itemStack));
														log(p.getName()
																+ " got mob spawners reward: nether star");
														p.sendMessage(ChatColor.GRAY
																+ "A mysterious star appears!");
													} else {
														random2 -= special_nether_star_chance;
														if (random2 < special_elytra_chance) {
															ItemStack itemStack = new ItemStack(Material.ELYTRA);
															Location loc = b.getLocation();
															later(() -> loc.getWorld().dropItem(loc, itemStack));
															log(p.getName()
																	+ " got mob spawners reward: elytra");
															p.sendMessage(ChatColor.GRAY
																	+ "A set of heavenly wings appears!");
														} else {
															ItemStack itemStack = pickRandom(specialMinerals);
															Location loc = b.getLocation();
															later(() -> loc.getWorld().dropItem(loc, itemStack));
															log(p.getName()
																	+ " got mob spawners reward: random loot ("
																	+ itemStack.getAmount() + " " + itemStack.getType()
																	+ ")");
															p.sendMessage(ChatColor.GRAY
																	+ "Some loot appears!");
														}
													}
												}
											}
										}
									}
								}
							} else {
								log(p.getName()
										+ " got mob spawner reward: nothing...");
								/*Location loc = b.getLocation();
								loc.getWorld().dropItem(loc,
										new ItemStack(Material.SPAWNER));
								p.sendMessage(ChatColor.GRAY + "A "
										+ ChatColor.DARK_AQUA + "pig spawner"
										+ ChatColor.GRAY
										+ " dropped to the ground!");
								p.sendMessage(ChatColor.DARK_GRAY + "You can use a spawn egg on a spawner to change its type, but you won't be able to pick it up again!");*/
								/*
								log(p.getName()
										+ " got mob spawner reward: pig spawner");
								Location loc = b.getLocation();
								loc.getWorld().dropItem(loc,
										new ItemStack(Material.SPAWNER));
								p.sendMessage(ChatColor.GRAY + "A "
										+ ChatColor.DARK_AQUA + "pig spawner"
										+ ChatColor.GRAY
										+ " dropped to the ground!");
								p.sendMessage(ChatColor.DARK_GRAY + "You can use a spawn egg on a spawner to change its type, but you won't be able to pick it up again!");
								*/
							}
						}
					}
				} else if (p.getGameMode() == GameMode.CREATIVE) {
					/*Location loc = b.getLocation();
					loc.getWorld().dropItem(loc,
							new ItemStack(Material.SPAWNER));*/
				}
			}
		}
	}

	public String trimItemName(Material type) {
		return trimEnum(type.name());
	}

	public String trimItemNameC(Material type) {
		return trimEnumC(type.name());
	}

	public String trimEnchantmentName(Enchantment enchantment) {
		return enchantment.getKey().toString();
	}

	public String trimEnum(String name) {
		return name.toLowerCase().replaceAll("_", " ");
	}

	public String trimEnumC(String name) {
		String trimmed = name.toLowerCase().replaceAll("_", " ");
		StringBuilder capitalBuilder = new StringBuilder();
		boolean lastWhitespace = true;
		for (char c : trimmed.toCharArray()) {
			if (lastWhitespace) {
				c = Character.toUpperCase(c);
			}
			capitalBuilder.append(c);
			lastWhitespace = c == ' ';
		}
		return capitalBuilder.toString();
	}

	public boolean shouldEnchant(Material type) {
		return isBow(type) || isSword(type) || isArmor(type);
	}

	public boolean isBow(Material type) {
		return (type == Material.BOW);
	}

	public boolean isSword(Material type) {
		return MaterialGroups.isSword(type);
	}

	public boolean isArmor(Material type) {
		return MaterialGroups.isArmor(type);
	}

	// returns if the string equals one of the indices in the second string,
	// where they are separated with a comma
	public boolean equalsParsed(String str, String indices) {
		boolean result = false;
		@SuppressWarnings("resource")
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

	// get the best location to tp to, given the desired location
	public Location getBetterLocation(Location loc) {
		Location nloc = loc.clone();
		while ((!isEmpty(nloc.getBlock().getType()))
				|| (!isEmpty(nloc.getBlock().getRelative(BlockFace.UP)
						.getType()))) {
			nloc.setY(nloc.getY() + 1);
		}
		while (isEmpty(nloc.getBlock().getType())
				&& isEmpty(nloc.getBlock().getRelative(BlockFace.DOWN)
						.getType())) {
			nloc.setY(nloc.getY() - 1);
		}
		return nloc;
	}

	// TODO use some MinecraftUtils hasAnyBoundingBox method for this
	public boolean isEmpty(Material type) {
		if ((type == Material.AIR)
				|| (type == Material.DEAD_BUSH)
				|| (type == Material.POWERED_RAIL)
				|| (type == Material.DETECTOR_RAIL)
				|| (type == Material.BREWING_STAND)
				|| (type == Material.BROWN_MUSHROOM)
				|| (type == Material.RED_MUSHROOM)
				|| (type == Material.WATER)
				|| (type == Material.LAVA)
				|| (type == Material.MELON_STEM)
				|| (type == Material.PUMPKIN_STEM)
				|| (type == Material.FIRE) || (type == Material.LEVER)
				|| (type == Material.LADDER) || (type == Material.STONE_BUTTON)
				|| (type == Material.REDSTONE_WIRE) || (type == Material.TORCH)
				|| (type == Material.PAINTING) || (type == Material.TRIPWIRE)
				|| (type == Material.VINE)) {
			return true;
		}
		return false;
	}

	@SuppressWarnings("unused")
	private static int chooseI(int... options) {
		return options[(int) Math.floor(Math.random() * options.length)];
	}

	@SafeVarargs
	private static <T> T chooseT(T... options) {
		return options[(int) Math.floor(Math.random() * options.length)];
	}

	/*
	@EventHandler
	public void onBlockDamageEvent(BlockDamageEvent event) {
		if (!event.isCancelled()) {
			Player p = event.getPlayer();
			if (p.isOp()) {
				if (p.getEquipment().getItemInMainHand().getType() == Material.MAGMA_CREAM) {
					Block b = event.getBlock();
					if (b.getType() == Material.SPAWNER) {
						BlockState state = b.getState();
						if (state instanceof CreatureSpawner) {
							CreatureSpawner spawner = (CreatureSpawner) state;
							spawner.setSpawnedType(EntityType.ZOMBIE);
							spawner.setDelay(2);
							p.sendMessage("" + spawner.getSpawnedType());
						}
					} else if (b.getType() == Material.BEDROCK) {
						p.sendMessage("Changed bedrock to crystal!");
						Location loc = b.getLocation();
						Location cloc = loc.clone().add(0.5, -1.0, 0.5);
						loc.getWorld().spawnEntity(cloc,
								EntityType.ENDER_CRYSTAL);
					}
				}
			}
		}
	}
	*/

	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void onPlayerNaturallySpawnCreatures(PlayerNaturallySpawnCreaturesEvent event) {
		double tps = Bukkit.getTPS()[tpsValueToUseIndex];
		if (tps < tpsBelowToSpawnNothing) {
			event.setCancelled(true);
		}
		/*
		for (int spawnRadiusTPSLimitI = 0; spawnRadiusTPSLimitI < spawnRadiusTPSLimits.length; spawnRadiusTPSLimitI++) {
			double tpsLimit = spawnRadiusTPSLimits[spawnRadiusTPSLimitI];
			double spawnRadiusFactor = spawnRadiusFactors[spawnRadiusTPSLimitI];
			if (tps < tpsLimit) {
				byte newSpawnRadius = (byte) Math.round(spawnRadiusFactor * event.getSpawnRadius());
				if (newSpawnRadius < 1) {
					newSpawnRadius = 1;
				}
				if (newSpawnRadius > event.getSpawnRadius()) {
					newSpawnRadius = event.getSpawnRadius();
				}
				event.setSpawnRadius(newSpawnRadius);
				return;
			}
		}
		*/
	}

//	@EventHandler
//	public void onPreCreatureSpawn(PreCreatureSpawnEvent event) {
//		if (!event.isCancelled()) {
//			EntityType type = event.getType();
//			if (isSpawnReasonThatCouldBeMobFarm(event.getReason())) {
//				if (isProbablyMobFarm(type, ChunkCoordinates.createForLocation(event.getSpawnLocation()))) {
//					lastMobFarmSpawnTime = System.currentTimeMillis();
//					if (mobFarmFactor < 0.0001) { // Basically zero
//
//					}
//				}
//			}
//		}
//	}

	// Replaced by SuCraft-TemporaryMobFarmLimits
//	public static boolean canSpawnFromBucket(EntityType type) {
//		switch (type) {
//		case AXOLOTL:
//		case COD:
//		case PUFFERFISH:
//		case SALMON:
//		case TROPICAL_FISH:
//			return true;
//		default:
//			return false;
//		}
//	}

	@EventHandler
	public void onCreatureSpawn(CreatureSpawnEvent event) {
		// Replaced by SuCraft-MonsterFreeAreas
//		if (!event.isCancelled()) {
//			LivingEntity entity = event.getEntity();
//			EntityType type = entity.getType();
			// Replaced by SuCraft-TemporaryMobFarmLimits
//			if (!canSpawnFromBucket(type) && isSpawnReasonThatCouldBeMobFarm(event.getSpawnReason())) {
//				if (isProbablyMobFarm(type, ChunkCoordinates.createForLocation(event.getLocation()))) {
//					lastMobFarmSpawnTime = System.currentTimeMillis();
//					if (Math.random() >= mobFarmFactor) {
//						event.setCancelled(true);
//						return;
//					}
//				}
//			}
//			if (isHostile(type)) {
//				if (isNaturalSpawnReason(event.getSpawnReason())) {
//					if (wg != null) {
//						World w = entity.getWorld();
//						if (w.getName().equalsIgnoreCase("filmworld")) {
//							RegionManager region_manager = WorldGuard.getInstance().getPlatform().getRegionContainer().get(BukkitAdapter.adapt(w));
//							ProtectedRegion this_region = region_manager.getRegion("z_gotha");
//							if (this_region != null) {
//								Location loc = entity.getLocation();
//								ApplicableRegionSet applicables = region_manager.getApplicableRegions(BlockVector3.at(loc.getX(), loc.getY(), loc.getZ()));
//								boolean isInFarm = false;
//								boolean isInCity = false;
//								for (ProtectedRegion applicable : applicables) {
//									if (applicable.getId().endsWith("farm")) {
//										isInFarm = true;
//									} else if (applicable.getId().endsWith("city") || applicable.getId().equalsIgnoreCase("z_gotha")) {
//										isInCity = true;
//									}
//								}
//								if (isInCity) {
//									if (!isInFarm) {
//										if (loc.getY() > 45 || isDeepSeaHostile(type)) {
//											//System.out.println("Cancelled mob spawning event (IdealMobSpawners)");
//											event.setCancelled(true);
//										}
//									}
//								}
//							}
//						}
//					}
//				}
//			}
//		}
		if (!event.isCancelled()) {
			SpawnReason spawnReason = event.getSpawnReason();
			LivingEntity entity = event.getEntity();
			if (spawnReason == SpawnReason.SPAWNER) {
				if (entity != null) {
					if (entity instanceof Skeleton
							|| entity instanceof IronGolem) {
						entity.setMetadata(
								"shouldDrop",
								new FixedMetadataValue(this, Boolean.FALSE));
						non_drop_mobs.add(entity.getUniqueId());
					}
				}
			} else if (spawnReason == SpawnReason.VILLAGE_DEFENSE
					|| spawnReason == SpawnReason.NATURAL
					|| spawnReason == SpawnReason.DEFAULT) {
				if (entity != null) {
					if (entity instanceof IronGolem) {
						entity.setMetadata(
								"shouldDrop",
								new FixedMetadataValue(this, Boolean.FALSE));
						non_drop_mobs.add(entity.getUniqueId());
					}
				}
			}
		}
	}

	/*@EventHandler(priority = EventPriority.LOWEST)
	public void onCreatureSpawn1(CreatureSpawnEvent event) {
		System.out.println("CreatureSpawnEvent " + System.identityHashCode(event) + " at LOWEST: " + event.isCancelled());
	}

	@EventHandler(priority = EventPriority.LOW)
	public void onCreatureSpawn2(CreatureSpawnEvent event) {
		System.out.println("CreatureSpawnEvent " + System.identityHashCode(event) + " at LOW: " + event.isCancelled());
	}

	@EventHandler(priority = EventPriority.NORMAL)
	public void onCreatureSpawn3(CreatureSpawnEvent event) {
		System.out.println("CreatureSpawnEvent " + System.identityHashCode(event) + " at NORMAL: " + event.isCancelled());
	}

	@EventHandler(priority = EventPriority.HIGH)
	public void onCreatureSpawn4(CreatureSpawnEvent event) {
		System.out.println("CreatureSpawnEvent " + System.identityHashCode(event) + " at HIGH: " + event.isCancelled());
	}

	@EventHandler(priority = EventPriority.HIGHEST)
	public void onCreatureSpawn5(CreatureSpawnEvent event) {
		System.out.println("CreatureSpawnEvent " + System.identityHashCode(event) + " at HIGHEST: " + event.isCancelled());
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onCreatureSpawn6(CreatureSpawnEvent event) {
		System.out.println("CreatureSpawnEvent " + System.identityHashCode(event) + " at MONITOR: " + event.isCancelled());
	}*/

	// Replaced by SuCraft-TemporaryMobFarmLimits
//	@SuppressWarnings("incomplete-switch")
//	@EventHandler(priority = EventPriority.MONITOR)
//	public void onCreatureSpawnMonitor(CreatureSpawnEvent event) {
		/*if (event.isCancelled()) {
			if (event.getSpawnReason() == SpawnReason.NATURAL && event.getLocation().getWorld().getName().startsWith("film")) {
				System.out.println("Uncancelled a spawn event");
				event.setCancelled(false);
			}
		}*/
//		if (!event.isCancelled()) {
//			SpawnReason spawnReason = event.getSpawnReason();
//			LivingEntity entity = event.getEntity();
//			Location loc = event.getLocation();
//			incrementNumberOfMobsSpawnedInChunk(entity.getType(), spawnReason, ChunkCoordinates.createForLocation(loc));

			// Replaced by SuCraft-Giants
//			if (loc.getY() > 45 && loc.getWorld().getEnvironment() != Environment.THE_END) {
//				if (spawnReason == SpawnReason.NATURAL
//						|| spawnReason == SpawnReason.VILLAGE_INVASION
//						//|| spawnReason == SpawnReason.SPAWNER_EGG
//						) {
//					if (entity instanceof Zombie) {
//						if (Math.random() < 0.003) {
//							ChunkCoordinates chunkCoordinates = ChunkCoordinates.createForLocation(loc);
//							if (!containsChunkNearby(sessionGiantSpawnedInChunks, chunkCoordinates)) {
//								loc.getWorld().spawnEntity(loc, EntityType.GIANT);
//								addChunk(sessionGiantSpawnedInChunks, chunkCoordinates, sessionOnlyOneGiantSpawnChunkDistance);
//							}
//						}
//					}

					// Replaced by SuCraft-CustomJockeys
//					double chance = 0;
//					switch (entity.getType()) {
//					case ZOMBIE:
//						chance = 1D / 200D * jockeyChanceFactor;
//						break;
//					case SKELETON:
//						chance = 1D / 120D * jockeyChanceFactor;
//						break;
//					case CREEPER:
//						chance = 1D / 300D * jockeyChanceFactor;
//						break;
//					case ZOMBIFIED_PIGLIN:
//						chance = 1D / 120D * jockeyChanceFactor;
//						break;
//					case ENDERMAN:
//						chance = 1D / 300D * jockeyChanceFactor;
//						break;
//					}
//					if (chance > 0) {
//						if (Math.random() < chance) {
//							if (entity.getLocation().getBlock().getLightLevel() > 0) {
//								double rand = Math.random();
//								EntityType vehicleType = null;
//								if (entity.getType() == EntityType.ZOMBIE && rand < 0.01) {//rand < 0.03) {
//									vehicleType = EntityType.ZOMBIE_HORSE;
//								} else if (rand < 0.4) {
//									vehicleType = EntityType.SPIDER;
//								} else if (rand < 0.5) {
//									vehicleType = EntityType.WOLF;
//								} else if (rand < 0.6) {
//									vehicleType = EntityType.CAVE_SPIDER;
//								} else if (rand < 0.7) {
//									vehicleType = EntityType.PIG;
//								} else if (rand < 0.8) {
//									vehicleType = EntityType.COW;
//								} else if (rand < 0.9) {
//									vehicleType = EntityType.SHEEP;
//								} else {
//									vehicleType = EntityType.GOAT;
//								}
//								if (vehicleType != null) {
//									ChunkCoordinates chunkCoordinates = ChunkCoordinates.createForLocation(loc);
//									if (!containsChunkNearby(sessionJockeySpawnedInChunks, chunkCoordinates)) {
//										Entity vehicle = loc.getWorld().spawnEntity(loc,
//												vehicleType);
//										if (vehicle != null) {
//											if (!vehicle.isDead()) {
//												if (vehicle.addPassenger(entity)) {
//													addChunk(sessionJockeySpawnedInChunks, chunkCoordinates, sessionOnlyOneJockeySpawnChunkDistance);
//												} else {
//													vehicle.remove();
//												}
//											}
//										}
//									}
//								}
//							}
//						}
//					}

			// Replaced by SuCraft-Giants
//				}
//			}
//		}
//	}

	@EventHandler
	public void onEntityDeath(EntityDeathEvent event) {
		LivingEntity entity = event.getEntity();

		// Replaced by SuCraft-ZombieHorses
//		if (entity instanceof Zombie) {
//			if (entity.isInsideVehicle() && entity.getVehicle() instanceof ZombieHorse) {
//				boolean playerCloseEnough = false;
//				for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
//					if (onlinePlayer.getWorld().equals(entity.getWorld())) {
//						if (onlinePlayer.getLocation().distance(entity.getLocation()) <= 25) {
//							playerCloseEnough = true;
//							break;
//						}
//					}
//				}
//				boolean lastDamageByEntity = entity.getLastDamageCause() instanceof EntityDamageByEntityEvent || entity.getKiller() != null;
//				if (!(playerCloseEnough || lastDamageByEntity)) {
//					ZombieHorse zombieHorse = (ZombieHorse) entity.getVehicle();
//					if (!zombieHorse.isTamed()) {
//						zombieHorse.damage(zombieHorse.getHealth() * 2);
//					}
//				}
//			}
//		}

		if (entity.fromMobSpawner()) {
			if (Math.random() >= getSpawnerWealthGeneration(entity)) { // to let monster spawners (the actual spawner blocks, that is)
																// generate
																// a small part of
																// their usual
																// advantage
				event.setDroppedExp(0);
				event.getDrops().clear();
			}
		}
		Chunk chunk = entity.getLocation().getChunk();
		if (chunk != null) {
			subtractChunkLuckAndKeepAboveZero(chunk, chunk_luck_decrease_per_mob);
			/*double luck = getChunkLuck(chunk);
			if (Math.random() >= luck) {
				// Temporarily disabled reducing drops due to chunk luck
				//event.getDrops().clear();
			} else {
				subtractChunkLuckAndKeepAboveZero(chunk, luck
					* chunk_luck_decrease_per_mob);
			}*/
		}
	}

	// Replaced by SuCraft-MonsterFreeAreas
	// whether an entity type is hostile and can spawn in deep oceans
//	static boolean isDeepSeaHostile(EntityType type) {
//		switch (type) {
//		case DROWNED:
//			return true;
//		default:
//			return false;
//		}
//	}

	// Replaced by SuCraft-MonsterFreeAreas
	// whether an entity type is hostile
	// TODO MUST POTENTIALLY BE UPDATED EVERY VERSION
//	static boolean isHostile(EntityType type) {
//		switch (type) {
//		case ENDERMITE:
//		case RAVAGER:
//		case SHULKER:
//		case VINDICATOR:
//		case VEX:
//		case ZOMBIE_VILLAGER:
//		case ILLUSIONER:
//		case ZOMBIE_HORSE:
//		case SKELETON_HORSE:
//		case HUSK:
//		case PHANTOM:
//		case STRAY:
//		case EVOKER:
//		case EVOKER_FANGS:
//		case DROWNED:
//		case BLAZE:
//		case CAVE_SPIDER:
//		case SPIDER:
//		case ZOMBIE:
//		case SKELETON:
//		case GHAST:
//		case MAGMA_CUBE:
//		case CREEPER:
//		case ZOMBIFIED_PIGLIN:
//		case ENDER_DRAGON:
//		case GIANT:
//		case SILVERFISH:
//		case IRON_GOLEM:
//		case WITCH:
//		case ENDERMAN:
//		case WITHER:
//		case PILLAGER:
//		case WOLF:
//			return true;
//		default:
//			return false;
//		}
//	}


	// Replaced by SuCraft-MonsterFreeAreas
	// TODO MUST POTENTIALLY BE UPDATED EVERY VERSION
//	@SuppressWarnings("deprecation")
//	static boolean isNaturalSpawnReason(SpawnReason reason) {
//		switch (reason) {
//		case CHUNK_GEN:
//		case JOCKEY:
//		case LIGHTNING:
//		case MOUNT:
//		case NATURAL:
//		case REINFORCEMENTS:
//		case VILLAGE_INVASION:
//		case PATROL:
//		case RAID:
//		case VILLAGE_DEFENSE:
//			return true;
//		default:
//			return false;
//		}
//	}

	public double getChunkLuck(Chunk chunk) {
		return getChunkLuck(chunk.getWorld(), chunk.getX(), chunk.getZ());
	}

	public double getChunkLuck(World world, int x, int z) {
		return getChunkLuck(world.getName(), x, z);
	}

	public double getChunkLuck(String worldName, int x, int z) {
		if (chunk_lucks.containsKey(worldName.toLowerCase())) {
			HashMap<Integer, HashMap<Integer, Double>> map1 = chunk_lucks
					.get(worldName.toLowerCase());
			if (map1.containsKey(x)) {
				HashMap<Integer, Double> map2 = map1.get(x);
				if (map2.containsKey(z)) {
					return map2.get(z);
				}
			}
		}
		return 1;
	}

	public void setChunkLuck(Chunk chunk, double amount) {
		setChunkLuck(chunk.getWorld(), chunk.getX(), chunk.getZ(), amount);
	}

	public void setChunkLuck(World world, int x, int z, double amount) {
		setChunkLuck(world.getName(), x, z, amount);
	}

	public void setChunkLuck(String worldName, int x, int z, double amount) {
		HashMap<Integer, HashMap<Integer, Double>> map1;
		if (chunk_lucks.containsKey(worldName.toLowerCase())) {
			map1 = chunk_lucks.get(worldName.toLowerCase());
		} else {
			map1 = new HashMap<>();
		}
		HashMap<Integer, Double> map2;
		if (map1.containsKey(x)) {
			map2 = map1.get(x);
		} else {
			map2 = new HashMap<>();
		}
		map2.put(z, amount);
		map1.put(x, map2);
		chunk_lucks.put(worldName.toLowerCase(), map1);
	}

	private void subtractChunkLuckAndKeepAboveZero(Chunk chunk, double amount) {
		subtractChunkLuckAndKeepAboveZero(chunk.getWorld(), chunk.getX(),
				chunk.getZ(), amount);
	}

	private void subtractChunkLuckAndKeepAboveZero(World world, int x, int z,
			double amount) {
		subtractChunkLuckAndKeepAboveZero(world.getName(), x, z, amount);
	}

	private void subtractChunkLuckAndKeepAboveZero(String worldName, int x,
			int z, double amount) {
		setChunkLuck(worldName, x, z,
				Math.max(0.01, getChunkLuck(worldName, x, z) - amount));
	}

	void incrementChunkLucks() {
		HashMap<String, HashMap<Integer, HashMap<Integer, Double>>> map1 = new HashMap<>();
		Iterator<Entry<String, HashMap<Integer, HashMap<Integer, Double>>>> i1 = chunk_lucks
				.entrySet().iterator();
		while (i1.hasNext()) {
			Entry<String, HashMap<Integer, HashMap<Integer, Double>>> e1 = i1
					.next();
			HashMap<Integer, HashMap<Integer, Double>> map2 = new HashMap<>();
			Iterator<Entry<Integer, HashMap<Integer, Double>>> i2 = e1
					.getValue().entrySet().iterator();
			while (i2.hasNext()) {
				Entry<Integer, HashMap<Integer, Double>> e2 = i2.next();
				HashMap<Integer, Double> map3 = new HashMap<>();
				Iterator<Entry<Integer, Double>> i3 = e2.getValue().entrySet()
						.iterator();
				while (i3.hasNext()) {
					Entry<Integer, Double> e3 = i3.next();
					double val = e3.getValue() + chunk_luck_increase_over_time;
					if (val < 1) {
						map3.put(e3.getKey(), val);
					}
				}
				map2.put(e2.getKey(), map3);
			}
			map1.put(e1.getKey(), map2);
		}
		chunk_lucks = map1;
	}

	// returns a read stream that can be used, but it must be closed later
	public BufferedReader createReadStream(String filename) {
		FileInputStream fin;
		BufferedReader din = null;
		try {
			fin = new FileInputStream(filename);
			// din = new DataInputStream(fin);
			din = new BufferedReader(new InputStreamReader(fin));
		} catch (@SuppressWarnings("unused") IOException e) {
			log(ChatColor.RED + "Error while creating read stream for "
					+ filename);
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
			log(ChatColor.RED + "Error while creating write stream for "
					+ filename);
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

	@SuppressWarnings("resource")
	private void loadChunkLucks() {
		String fname = "plugins/IdealMobSpawners/chunk_lucks.txt";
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
								setChunkLuck(ss[0], Integer.parseInt(ss[1]),
										Integer.parseInt(ss[2]),
										Double.parseDouble(ss[3]));
							} catch (@SuppressWarnings("unused") Exception e) {
							}
						}
					}
					try {
						line = stream.readLine();
					} catch (@SuppressWarnings("unused") IOException e) {
						System.out
								.println("IOException while reading a line of '"
										+ fname + "'");
					}
				}
			} catch (@SuppressWarnings("unused") IOException e) {
				log(ChatColor.RED + "IOException while reading a stream '"
						+ fname + "'");
			}
			try {
				stream.close();
			} catch (@SuppressWarnings("unused") IOException e) {
				log(ChatColor.RED + "IOException while reading a stream '"
						+ fname + "'");
			}
		} else {
			log(ChatColor.RED + "Could not find '" + fname
					+ "'! Maybe it doesn't exist yet?");
		}
	}

	@SuppressWarnings("resource") void saveChunkLucks() {
		String fname = "plugins/IdealMobSpawners/chunk_lucks.txt";
		File target_file = new File(fname);
		if (target_file.exists() == false) {
			try {
				target_file.createNewFile();
			} catch (@SuppressWarnings("unused") IOException e) {
				log(ChatColor.RED + "Error while creating a file '" + fname
						+ "'");
			}
		}
		PrintStream stream = createWriteStream(fname);
		Iterator<Entry<String, HashMap<Integer, HashMap<Integer, Double>>>> i1 = chunk_lucks.entrySet().iterator();
		while (i1.hasNext()) {
			Entry<String, HashMap<Integer, HashMap<Integer, Double>>> e1 = i1.next();
			Iterator<Entry<Integer, HashMap<Integer, Double>>> i2 = e1.getValue().entrySet().iterator();
			while (i2.hasNext()) {
				Entry<Integer, HashMap<Integer, Double>> e2 = i2.next();
				Iterator<Entry<Integer, Double>> i3 = e2.getValue().entrySet().iterator();
				while (i3.hasNext()) {
					Entry<Integer, Double> e3 = i3.next();
					stream.println(e1.getKey() + ":" + e2.getKey() + ":" + e3.getKey() + ":" + e3.getValue());
				}
			}
		}
		stream.close();
	}

	@SuppressWarnings("resource")
	private void loadNonDropMobs() {
		String fname = "plugins/IdealMobSpawners/non_drop_mobs.txt";
		File target_file = new File(fname);
		if (target_file.exists()) {
			BufferedReader stream = createReadStream(fname);
			try {
				String line = stream.readLine();
				while (line != null) {
					if (line != "") {
						UUID uuid = UUID.fromString(line);
						if (uuid != null) {
							non_drop_mobs.add(uuid);
						}
					}
					try {
						line = stream.readLine();
					} catch (@SuppressWarnings("unused") IOException e) {
						System.out
								.println("IOException while reading a line of '"
										+ fname + "'");
					}
				}
			} catch (@SuppressWarnings("unused") IOException e) {
				log(ChatColor.RED + "IOException while reading a stream '"
						+ fname + "'");
			}
			try {
				stream.close();
			} catch (@SuppressWarnings("unused") IOException e) {
				log(ChatColor.RED + "IOException while reading a stream '"
						+ fname + "'");
			}
		} else {
			log(ChatColor.RED + "Could not find '" + fname
					+ "'! Maybe it doesn't exist yet?");
		}
	}

	@SuppressWarnings("resource") void saveNonDropMobs() {
		String fname = "plugins/IdealMobSpawners/non_drop_mobs.txt";
		File target_file = new File(fname);
		if (target_file.exists() == false) {
			try {
				target_file.createNewFile();
			} catch (@SuppressWarnings("unused") IOException e) {
				log(ChatColor.RED + "Error while creating a file '" + fname
						+ "'");
			}
		}
		PrintStream stream = createWriteStream(fname);
		Iterator<UUID> i = non_drop_mobs.iterator();
		while (i.hasNext()) {
			stream.println(i.next().toString());
		}
		stream.close();
	}

	void updateNonDropMobs() {
		// guuids are all the UUIDs with an entity
		HashSet<UUID> guuids = new HashSet<>();
		Iterator<World> iw = getServer().getWorlds().iterator();
		while (iw.hasNext()) {
			World w = iw.next();
			Iterator<Entity> ie = w.getEntities().iterator();
			while (ie.hasNext()) {
				Entity e = ie.next();
				UUID uuid = e.getUniqueId();
				Iterator<UUID> iu = non_drop_mobs.iterator();
				boolean found = false;
				while (iu.hasNext() && (!found)) {
					UUID nuuid = iu.next();
					if (uuid.compareTo(nuuid) == 0) {
						found = true;
						guuids.add(nuuid);
					}
				}
				if (found) {
					e.setMetadata("shouldDrop", new FixedMetadataValue(this,
							Boolean.FALSE));
				}
			}
		}
		non_drop_mobs = guuids;
	}

	public static <T> T pickRandom(T[] array) {
		return array[(int) (Math.random()*array.length)];
	}

	public void later(Runnable runnable) {
		new BukkitRunnable() {

			@Override
			public void run() {
				runnable.run();
			}

		}.runTaskLater(this, 1L);
	}

}
