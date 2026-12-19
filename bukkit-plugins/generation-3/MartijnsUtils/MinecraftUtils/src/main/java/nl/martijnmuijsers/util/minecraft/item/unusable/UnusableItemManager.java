package nl.martijnmuijsers.util.minecraft.item.unusable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Entity;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;

import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.plugin.dependent.BasePluginDependent;

public final class UnusableItemManager extends BasePluginDependent {
	
	private static UnusableItemManager instance;
	public static UnusableItemManager instance() {
		if (instance == null) {
			instance = new UnusableItemManager();
		}
		return instance;
	}
	
	/*
	private static final KnownUsableBasePlugin[] usableBasePlugins = {KnownUsableBasePlugin.MARTIJNS_SHOPS};
	@Override
	public KnownUsableBasePlugin[] getUsableBasePlugins() {
		return usableBasePlugins;
	}
	*/
	
	public static final String unusablePersistentDataNamespacedKeyNamespace = "unusable_items";
	public static final String unusablePersistentDataNamespacedKeyKey = "item_unusable";
	@SuppressWarnings("deprecation")
	public static final NamespacedKey unusablePersistentDataNamespacedKey = new NamespacedKey(unusablePersistentDataNamespacedKeyNamespace, unusablePersistentDataNamespacedKeyKey);
	public static final PersistentDataType<Byte, Byte> unusablePersistentDataType = PersistentDataType.BYTE;
	public static final byte unusablePersistentDataValue = (byte) 1;
	
	final Logger logger;
	
	private static final int checkEntityInventoriesForUnusableItemsInterval = 20*60;
	private static final int checkTileInventoriesForUnusableItemsInterval = 20*60*60;
	
	@SuppressWarnings("unused")
	private PickupListener pickupListener;
	@SuppressWarnings("unused")
	private MergeListener mergeListener;
	@SuppressWarnings("unused")
	private MoveListener moveListener;
	@SuppressWarnings("unused")
	private SpawnListener spawnListener;
	
	private UnusableItemManager() {
		super();
		logger = new Logger(getBasePlugin(), "Unusable items");
		logger.info(Logger.initializingText);
		pickupListener = new PickupListener(this);
		mergeListener = new MergeListener(this);
		moveListener = new MoveListener(this);
		spawnListener = new SpawnListener(this);
		logger.info(Logger.schedulingTasksText);
		new BukkitRunnable() {
			
			@Override
			public void run() {
				Set<Player> updatedPlayers = new HashSet<>();
				for (World world : Bukkit.getWorlds()) {
					for (Entity entity : world.getEntities()) {
						if (entity instanceof Item) {
							Item item = (Item) entity;
							if (isUnusable(item.getItemStack())) {
								if (!getDoNotRemoveItemBecauseOfPredicate(item)) {
									item.remove();
								}
							}
						} else {
							if (entity instanceof LivingEntity) {
								EntityEquipment equipment = ((LivingEntity) entity).getEquipment();
								if (equipment != null) {
									if (isUnusable(equipment.getItemInMainHand())) {
										equipment.setItemInMainHand(null);
										if (entity instanceof Player) {
											updatedPlayers.add((Player) entity);
										}
									}
									if (isUnusable(equipment.getItemInOffHand())) {
										equipment.setItemInOffHand(null);
										if (entity instanceof Player) {
											updatedPlayers.add((Player) entity);
										}
									}
									if (isUnusable(equipment.getHelmet())) {
										equipment.setHelmet(null);
										if (entity instanceof Player) {
											updatedPlayers.add((Player) entity);
										}
									}
									if (isUnusable(equipment.getChestplate())) {
										equipment.setChestplate(null);
										if (entity instanceof Player) {
											updatedPlayers.add((Player) entity);
										}
									}
									if (isUnusable(equipment.getLeggings())) {
										equipment.setLeggings(null);
										if (entity instanceof Player) {
											updatedPlayers.add((Player) entity);
										}
									}
									if (isUnusable(equipment.getBoots())) {
										equipment.setBoots(null);
										if (entity instanceof Player) {
											updatedPlayers.add((Player) entity);
										}
									}
								}
							}
							if (entity instanceof InventoryHolder) {
								Inventory inventory = ((InventoryHolder) entity).getInventory();
								if (removeAllUnusableItemsFromInventory(inventory)) {
									if (entity instanceof Player) {
										updatedPlayers.add((Player) entity);
									}
									for (HumanEntity viewer : inventory.getViewers()) {
										if (viewer instanceof Player) {
											((Player) viewer).updateInventory();
										}
									}
								}
							}
						}
					}
				}
				for (Player updatedPlayer : updatedPlayers) {
					updatedPlayer.updateInventory();
				}
			}
			
		}.runTaskTimer(getBasePlugin(), 1, checkEntityInventoriesForUnusableItemsInterval);
		new BukkitRunnable() {
			
			@Override
			public void run() {
				Set<Player> updatedPlayers = new HashSet<>();
				for (World world : Bukkit.getWorlds()) {
					for (Chunk chunk : world.getLoadedChunks()) {
						for (BlockState blockState : chunk.getTileEntities()) {
							if (blockState != null) {
								if (blockState instanceof InventoryHolder) {
									Inventory inventory = ((InventoryHolder) blockState).getInventory();
									if (removeAllUnusableItemsFromInventory(inventory)) {
										for (HumanEntity viewer : inventory.getViewers()) {
											if (viewer instanceof Player) {
												((Player) viewer).updateInventory();
											}
										}
									}
								}
							}
						}
					}
				}
				for (Player updatedPlayer : updatedPlayers) {
					updatedPlayer.updateInventory();
				}
			}
			
		}.runTaskTimer(getBasePlugin(), 3, checkTileInventoriesForUnusableItemsInterval);
	}

	private List<Predicate<Item>> doNotRemoveUnusableItemPredicates = new ArrayList<>();
	private List<Predicate<Item>> doNotRemoveNewlySpawnedItemPredicates = new ArrayList<>();
	
	public static boolean removeAllUnusableItemsFromInventory(Inventory inventory) {
		boolean updated = false;
		if (inventory != null) {
			for (int i = 0; i < inventory.getSize(); i++) {
				if (isUnusable(inventory.getItem(i))) {
					inventory.setItem(i, null);
					updated = true;
				}
			}
		}
		return updated;
	}
	
	@SuppressWarnings("static-method")
	public static boolean isUnusable(ItemStack itemStack) {
		if (itemStack == null) {
			return false;
		}
		ItemMeta itemMeta = itemStack.getItemMeta();
		if (itemMeta == null) {
			return false;
		}
		return itemMeta.getPersistentDataContainer().getOrDefault(unusablePersistentDataNamespacedKey, unusablePersistentDataType, (byte) 0) == unusablePersistentDataValue;
	}
	
	public void registerDoNotRemoveUnusableItemPredicate(Predicate<Item> doNotRemoveUnusableItemPredicate) {
		doNotRemoveUnusableItemPredicates.add(doNotRemoveUnusableItemPredicate);
	}
	
	public boolean getDoNotRemoveItemBecauseOfPredicate(Item item) {
		for (Predicate<Item> doNotRemoveUnusableItemPredicate : doNotRemoveUnusableItemPredicates) {
			if (doNotRemoveUnusableItemPredicate.test(item)) {
				return true;
			}
		}
		return false;
	}
	
	public void registerDoNotRemoveNewlySpawnedItemPredicate(Predicate<Item> doNotRemoveNewlySpawnedItemPredicate) {
		doNotRemoveNewlySpawnedItemPredicates.add(doNotRemoveNewlySpawnedItemPredicate);
	}
	
	public boolean getDoNotRemoveNewlySpawnedItemBecauseOfPredicate(Item item) {
		for (Predicate<Item> doNotRemoveNewlySpawnedItemPredicate : doNotRemoveNewlySpawnedItemPredicates) {
			if (doNotRemoveNewlySpawnedItemPredicate.test(item)) {
				return true;
			}
		}
		return false;
	}
	
}
