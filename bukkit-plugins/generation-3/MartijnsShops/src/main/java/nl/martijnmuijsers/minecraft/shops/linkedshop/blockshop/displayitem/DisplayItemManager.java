package nl.martijnmuijsers.minecraft.shops.linkedshop.blockshop.displayitem;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import nl.martijnmuijsers.minecraft.shops.linkedshop.blockshop.BlockShop;
import nl.martijnmuijsers.minecraft.shops.linkedshop.blockshop.BlockShopManager;
import nl.martijnmuijsers.minecraft.shops.main.MartijnsShopsPlugin;
import nl.martijnmuijsers.minecraft.shops.offer.ItemOffer;
import nl.martijnmuijsers.minecraft.shops.offer.NoSuchOfferException;
import nl.martijnmuijsers.minecraft.shops.offer.Offer;
import nl.martijnmuijsers.minecraft.shops.offer.OfferId;
import nl.martijnmuijsers.minecraft.shops.offer.OfferManager;
import nl.martijnmuijsers.util.minecraft.block.BlockCoordinates;
import nl.martijnmuijsers.util.minecraft.item.unusable.UnusableItemManager;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.world.WorldUtils;

public final class DisplayItemManager {
	
	private static DisplayItemManager instance;
	public static DisplayItemManager instance() {
		if (instance == null) {
			instance = new DisplayItemManager();
		}
		return instance;
	}
	
	final Logger logger;
	
	@SuppressWarnings("unused")
	private PickupListener pickupListener;
	@SuppressWarnings("unused")
	private PortalListener portalListener;
	@SuppressWarnings("unused")
	private DespawnListener despawnListener;
	@SuppressWarnings("unused")
	private MergeListener mergeListener;
	@SuppressWarnings("unused")
	private DamageListener damageListener;
	
	private DisplayItemManager() {
		logger = new Logger(MartijnsShopsPlugin.instance(), "Display items");
		logger.info(Logger.initializingText);
		pickupListener = new PickupListener(this);
		portalListener = new PortalListener(this);
		despawnListener = new DespawnListener(this);
		mergeListener = new MergeListener(this);
		damageListener = new DamageListener(this);
		logger.info("Registering with unusable items...");
		UnusableItemManager.instance().registerDoNotRemoveUnusableItemPredicate(this::isDisplayItem);
		UnusableItemManager.instance().registerDoNotRemoveNewlySpawnedItemPredicate(item -> this.isSpawningDisplayItem);
		logger.info(Logger.schedulingTasksText);
		new BukkitRunnable() {
			
			@SuppressWarnings("unused")
			@Override
			public void run() {
				setChecksSinceLastRespawnAll(getChecksSinceLastRespawnAll()+1);
				Map<BlockShop, List<Item>> displayItemsByBlockShop = new HashMap<>();
				Set<Item> itemsToConsider = new HashSet<>();
				/*
				while (true) {
					int previousItemsToConsiderSize = itemsToConsider.size();
					Bukkit.getWorlds().stream().flatMap(world -> world.getEntities().stream()).filter(entity -> entity instanceof Item).map(entity -> (Item) entity).filter(DisplayItemManager.this::isDisplayItem).forEach(itemsToConsider::add);
					Set<Item> extraItemsToConsiderInSameChunks = new HashSet<>();
					itemsToConsider.stream().map(item -> item.getLocation().getChunk()).filter(Chunk::isLoaded).flatMap(chunk -> Arrays.stream(chunk.getEntities())).filter(entity -> entity instanceof Item).map(entity -> (Item) entity).filter(DisplayItemManager.this::isDisplayItem).forEach(extraItemsToConsiderInSameChunks::add);
					itemsToConsider.addAll(extraItemsToConsiderInSameChunks);
					if (itemsToConsider.size() == previousItemsToConsiderSize) {
						break;
					}
				}
				*/
				itemsToConsider = Bukkit.getWorlds().stream().flatMap(world -> world.getEntitiesByClass(Item.class).stream()).filter(DisplayItemManager.this::isDisplayItem).collect(Collectors.toSet());
				for (Item item : itemsToConsider) {
					if (respawnAllDisplayItemsAfterNumberOfChecks && getChecksSinceLastRespawnAll() >= checksForRespawnAllDisplayItems) {
						removeDisplayItemEntity(item);
						continue;
					}
					BlockCoordinates blockShopCoordinates = getDisplayItemBlockShopCoordinates(item);
					OfferId offerId = OfferId.getByNumber(getDisplayItemOfferId(item));
					try {
						OfferManager.instance().getOfferById(offerId);
					} catch (NoSuchOfferException e) {
						removeDisplayItemEntity(item);
						continue;
					}
					double intendedDisplayitemX = getIntendedDisplayItemXByBlockShopCoordinates(blockShopCoordinates);
					double intendedDisplayitemY = getIntendedDisplayItemYByBlockShopCoordinates(blockShopCoordinates);
					double intendedDisplayitemZ = getIntendedDisplayItemZByBlockShopCoordinates(blockShopCoordinates);
					Location displayItemLocation = item.getLocation();
					Location blockShopLocation = new Location(item.getWorld(), intendedDisplayitemX, intendedDisplayitemY, intendedDisplayitemZ);
					if (displayItemLocation.distance(blockShopLocation) > maxDisplayItemToBlockShopDistance) {
						removeDisplayItemEntity(item);
						continue;
					}
					BlockShop blockShop = BlockShopManager.instance().getBlockShopByBlockCoordinates(blockShopCoordinates);
					if (blockShop == null) {
						removeDisplayItemEntity(item);
						continue;
					}
					ItemOffer offer = blockShop.getOffer();
					if (!offer.getId().equals(offerId)) {
						removeDisplayItemEntity(item);
						continue;
					}
					if (!offer.matchesBlockShopDisplayItemStack(item.getItemStack())) {
						removeDisplayItemEntity(item);
						continue;
					}
					if (item.isDead()) {
						removeDisplayItemEntity(item);
						continue;
					}
					if (item.getFireTicks() > 0) {
						removeDisplayItemEntity(item);
						continue;
					}
					if (respawnDisplayItemsAfterNumerOfTicksLived && item.getTicksLived() > maxDisplayItemTicksLived) {
						removeDisplayItemEntity(item);
						continue;
					}
					List<Item> blockShopItems = displayItemsByBlockShop.get(blockShop);
					if (blockShopItems == null) {
						blockShopItems = new ArrayList<>();
						displayItemsByBlockShop.put(blockShop, blockShopItems);
					}
					blockShopItems.add(item);
				}
				for (BlockShop blockShop : BlockShopManager.instance().getBlockShops()) {
					if (blockShop.getBlockCoordinates().isChunkLoaded()) {
						Block block = blockShop.getBlockCoordinates().getBlockIfChunkIsLoaded().get();
						if (block.getChunk().isLoaded()) {
							List<Item> existingItems = displayItemsByBlockShop.get(blockShop);
							if (existingItems != null && existingItems.size() > 0) {
								if (existingItems.size() > 1) {
									for (int i = 1; i < existingItems.size(); i++) {
										removeDisplayItemEntity(existingItems.get(i));
									}
								}
							} else {
								spawnDisplayItemForBlockShop(blockShop);
							}
						}
					}
				}
				if (getChecksSinceLastRespawnAll() >= checksForRespawnAllDisplayItems) {
					setChecksSinceLastRespawnAll(0);
				}
			}
			
		}.runTaskTimer(MartijnsShopsPlugin.instance(), 2, checkDisplayItemsInterval);
	}
	
	private static final String displayItemIndicatorNamespacedKey = "display_item";
	private static final String displayItemBlockShopXNamespacedKey = "display_item_block_shop_x";
	private static final String displayItemBlockShopYNamespacedKey = "display_item_block_shop_y";
	private static final String displayItemBlockShopZNamespacedKey = "display_item_block_shop_z";
	private static final String displayItemOfferIdNamespacedKey = "display_item_offer_id";
	
	private static final int checkDisplayItemsInterval = 20*120;//20*10;//20*120;//20*5;
	//private static final double checkDisplayItemsActualCheckRatio = 1/12d;
	private static final boolean respawnAllDisplayItemsAfterNumberOfChecks = true;
	private static final int checksForRespawnAllDisplayItems = 5;//20;//60;
	private static final double maxDisplayItemToBlockShopDistance = 1.1;
	private static final boolean respawnDisplayItemsAfterNumerOfTicksLived = false;
	private static final int maxDisplayItemTicksLived = 2*checkDisplayItemsInterval*checksForRespawnAllDisplayItems;//Interval*20*60;
	
	@Getter(AccessLevel.PROTECTED)@Setter(AccessLevel.PROTECTED)
	private int checksSinceLastRespawnAll = checksForRespawnAllDisplayItems;
	@Getter
	private boolean isSpawningDisplayItem = false;
	
	public void spawnDisplayItemForBlockShop(BlockShop blockShop) {
		isSpawningDisplayItem = true;
		BlockCoordinates coordinates = blockShop.getBlockCoordinates();
		if (coordinates.isChunkLoaded()) {
			if (coordinates.getWorld().isPresent()) {
				World spawnWorld = coordinates.getWorld().get();
				double spawnX = getDisplayItemSpawnXByBlockShopCoordinates(coordinates);
				double spawnY = getDisplayItemSpawnYByBlockShopCoordinates(coordinates);
				double spawnZ = getDisplayItemSpawnZByBlockShopCoordinates(coordinates);
				Location spawnLocation = new Location(spawnWorld, spawnX, spawnY, spawnZ);
				ItemOffer offer = blockShop.getOffer();
				ItemStack itemStack = offer.getBlockShopDisplayItemStack();
				Item item = spawnWorld.dropItem(spawnLocation, itemStack);
				item.setSilent(true);
				item.setInvulnerable(true);
				item.setPortalCooldown(Integer.MAX_VALUE);
				Vector velocity = new Vector(0, 0, 0);
				item.setVelocity(velocity);
				String customName = blockShop.getDisplayItemCustomName();
				if (customName != null) {
					item.setCustomName(customName);
					item.setCustomNameVisible(true);
				}
				item.setPickupDelay(Integer.MAX_VALUE);
				/*item.setMetadata(displayItemIndicatorMetadataKey, new FixedMetadataValue(GrandExchangePlugin.instance(), 1));
				item.setMetadata(displayItemBlockShopXMetadataKey, new FixedMetadataValue(GrandExchangePlugin.instance(), coordinates.x));
				item.setMetadata(displayItemBlockShopYMetadataKey, new FixedMetadataValue(GrandExchangePlugin.instance(), coordinates.y));
				item.setMetadata(displayItemBlockShopZMetadataKey, new FixedMetadataValue(GrandExchangePlugin.instance(), coordinates.z));
				item.setMetadata(displayItemOfferIdMetadataKey, new FixedMetadataValue(GrandExchangePlugin.instance(), offer.getId().getNumber()));*/
				PersistentDataContainer persistentDataContainer = item.getPersistentDataContainer();
				persistentDataContainer.set(MartijnsShopsPlugin.instance().getNamespacedKey(displayItemIndicatorNamespacedKey), PersistentDataType.BYTE, (byte) 1);
				persistentDataContainer.set(MartijnsShopsPlugin.instance().getNamespacedKey(displayItemBlockShopXNamespacedKey), PersistentDataType.INTEGER, coordinates.x);
				persistentDataContainer.set(MartijnsShopsPlugin.instance().getNamespacedKey(displayItemBlockShopYNamespacedKey), PersistentDataType.INTEGER, coordinates.y);
				persistentDataContainer.set(MartijnsShopsPlugin.instance().getNamespacedKey(displayItemBlockShopZNamespacedKey), PersistentDataType.INTEGER, coordinates.z);
				persistentDataContainer.set(MartijnsShopsPlugin.instance().getNamespacedKey(displayItemOfferIdNamespacedKey), PersistentDataType.INTEGER, offer.getId().getNumber());
				/*Entity passengerEntity = spawnWorld.spawnEntity(spawnLocation, EntityType.ZOMBIE);
				if (passengerEntity instanceof ArmorStand) {
					ArmorStand armorStand = (ArmorStand) passengerEntity;
					armorStand.setVisible(false);
				}
				passengerEntity.setCustomName("Hi");
				passengerEntity.setCustomNameVisible(true);
				if (passengerEntity instanceof LivingEntity) {
					LivingEntity livingEntity = (LivingEntity) passengerEntity;
					livingEntity.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 100000, 100000));
				}
				item.setPassenger(passengerEntity);*/
			}
		}
		isSpawningDisplayItem = false;
	}
	
	public void respawnDisplayItemForAllBlockShopsOfOffer(Offer offer) {
		for (BlockShop blockShop : offer.getBlockShops()) {
			respawnDisplayItemForBlockShop(blockShop);
		}
	}
	
	public void removeDisplayItemForBlockShop(BlockShop blockShop) {
		if (blockShop == null) {
			return;
		}
		for (World world : Bukkit.getWorlds()) {
			for (Entity entity : world.getEntities()) {
				if (entity instanceof Item) {
					Item item = (Item) entity;
					if (isDisplayItem(item)) {
						int blockShopX = getDisplayItemBlockShopX(item);
						int blockShopY = getDisplayItemBlockShopY(item);
						int blockShopZ = getDisplayItemBlockShopZ(item);
						BlockShop itemBlockShop = BlockShopManager.instance().getBlockShopByCoordinates(world, blockShopX, blockShopY, blockShopZ);
						if (itemBlockShop != null && blockShop.equals(itemBlockShop)) {
							removeDisplayItemEntity(item);
						}
					}
				}
			}
		}
	}
	
	public void removeAllDisplayItems() {
		for (World world : Bukkit.getWorlds()) {
			for (Entity entity : world.getEntities()) {
				if (entity instanceof Item) {
					Item item = (Item) entity;
					if (isDisplayItem(item)) {
						removeDisplayItemEntity(item);
					}
				}
			}
		}
	}
	
	public void respawnAllDisplayItems() {
		for (BlockShop blockShop : BlockShopManager.instance().getBlockShops()) {
			respawnDisplayItemForBlockShop(blockShop);
		}
	}
	
	public void respawnDisplayItemForBlockShop(BlockShop blockShop) {
		if (blockShop == null) {
			return;
		}
		removeDisplayItemForBlockShop(blockShop);
		spawnDisplayItemForBlockShop(blockShop);
	}
	
	public boolean isDisplayItem(Item item) {
		return item.getPersistentDataContainer().getOrDefault(MartijnsShopsPlugin.instance().getNamespacedKey(displayItemIndicatorNamespacedKey), PersistentDataType.BYTE, (byte) 0) == 1;
	}
	
	public BlockCoordinates getDisplayItemBlockShopCoordinates(Item item) {
		int blockShopX = getDisplayItemBlockShopX(item);
		int blockShopY = getDisplayItemBlockShopY(item);
		int blockShopZ = getDisplayItemBlockShopZ(item);
		return BlockCoordinates.getByCoordinates(item.getWorld(), blockShopX, blockShopY, blockShopZ);
	}
	
	@SuppressWarnings("static-method")
	public int getDisplayItemBlockShopX(Item item) {
		return item.getPersistentDataContainer().get(MartijnsShopsPlugin.instance().getNamespacedKey(displayItemBlockShopXNamespacedKey), PersistentDataType.INTEGER);
	}
	
	@SuppressWarnings("static-method")
	public int getDisplayItemBlockShopY(Item item) {
		return item.getPersistentDataContainer().get(MartijnsShopsPlugin.instance().getNamespacedKey(displayItemBlockShopYNamespacedKey), PersistentDataType.INTEGER);
	}
	
	@SuppressWarnings("static-method")
	public int getDisplayItemBlockShopZ(Item item) {
		return item.getPersistentDataContainer().get(MartijnsShopsPlugin.instance().getNamespacedKey(displayItemBlockShopZNamespacedKey), PersistentDataType.INTEGER);
	}
	
	@SuppressWarnings("static-method")
	public int getDisplayItemOfferId(Item item) {
		return item.getPersistentDataContainer().get(MartijnsShopsPlugin.instance().getNamespacedKey(displayItemOfferIdNamespacedKey), PersistentDataType.INTEGER);
	}
	
	@SuppressWarnings("static-method")
	public void removeDisplayItemEntity(Entity entity) {
		/*Entity passenger = entity.getPassenger();
		if (passenger != null) {
			removeDisplayItem(passenger);
		}*/
		entity.remove();
	}
	
	protected static double getIntendedDisplayItemXByBlockShopCoordinates(BlockCoordinates blockShopCoordinates) {
		return blockShopCoordinates.x+0.5;
	}
	
	protected static double getIntendedDisplayItemYByBlockShopCoordinates(BlockCoordinates blockShopCoordinates) {
		double extraY = 0;
		if (WorldUtils.isBlockAtCoordinatesLoadedAndHigherThan1Block(blockShopCoordinates)) {
			extraY = 1;
		}
		return blockShopCoordinates.y+0.5+extraY;
	}
	
	protected static double getIntendedDisplayItemZByBlockShopCoordinates(BlockCoordinates blockShopCoordinates) {
		return blockShopCoordinates.z+0.5;
	}
	
	protected static double getDisplayItemSpawnXByBlockShopCoordinates(BlockCoordinates blockShopCoordinates) {
		return blockShopCoordinates.x+0.5;
	}
	
	protected static double getDisplayItemSpawnYByBlockShopCoordinates(BlockCoordinates blockShopCoordinates) {
		double extraY = 0;
		if (WorldUtils.isBlockAtCoordinatesLoadedAndHigherThan1Block(blockShopCoordinates)) {
			extraY = 1;
		}
		return blockShopCoordinates.y+1+extraY;
	}
	
	protected static double getDisplayItemSpawnZByBlockShopCoordinates(BlockCoordinates blockShopCoordinates) {
		return blockShopCoordinates.z+0.5;
	}
	
}
