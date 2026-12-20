package nl.martijnmuijsers.minecraft.shops.collectionbox;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.scheduler.BukkitRunnable;

import nl.martijnmuijsers.minecraft.shops.economy.EconomyManager;
import nl.martijnmuijsers.minecraft.shops.locale.Locale;
import nl.martijnmuijsers.minecraft.shops.main.MartijnsShopsPlugin;
import nl.martijnmuijsers.serializeintosql.AbstractTableWithRowLookup;
import nl.martijnmuijsers.serializeintosql.TextKeyJSONValueTable;
import nl.martijnmuijsers.util.minecraft.item.InventoryUtils;
import nl.martijnmuijsers.util.minecraft.item.ItemDescription;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

public class CollectionBoxManager implements Listener {
	
	private static CollectionBoxManager instance;
	public static CollectionBoxManager instance() {
		if (instance == null) {
			instance = new CollectionBoxManager();
		}
		return instance;
	}
	
	public static Logger logger;
	
	private CollectionBoxManager() {
		logger = new Logger(MartijnsShopsPlugin.instance(), "Collection boxes");
		logger.info(Logger.initializingText);
		logger.info(Logger.creatingDatabaseTableText);
		databaseTable = TextKeyJSONValueTable.throughLookupFunction(MartijnsShopsPlugin.instance().getDatabaseManager().getDatabase(), "collection_boxes", playerIdentifier -> playerIdentifier.getUUID().toString(), collectionBox -> collectionBox.owner, CollectionBox::toJSON, CollectionBox::fromJSON);
		try {
			databaseTable.createIfNotExists();
		} catch (IOException | SQLException e) {
			logger.severe("Exception while creating database table:");
			e.printStackTrace();
		}
		logger.info(Logger.readingFromDatabaseText);
		readAllFromDatabase();
		logger.info(Logger.registeringEventsText);
		MartijnsShopsPlugin.instance().registerEvents(this);
	}
	
	final AbstractTableWithRowLookup<PlayerIdentifier, CollectionBox, CollectionBox> databaseTable;
	
	private final Map<PlayerIdentifier, CollectionBox> collectionBoxes = new HashMap<>();
	
	@EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
	public void onPlayerJoinToNotifyIfCollectionBoxIsNotEmpty(PlayerJoinEvent event) {
		PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(event.getPlayer());
		new BukkitRunnable() {
			
			@Override
			public void run() {
				try {
					Player player = playerIdentifier.getPlayer();
					CollectionBox collectionBox = getCollectionBoxByPlayer(player);
					if (collectionBox.hasMoney()) {
						if (collectionBox.hasItems()) {
							Locale.sendCollectionBoxHasMoneyAndItems(player);
						} else {
							Locale.sendCollectionBoxHasMoney(player);
						}
					} else if (collectionBox.hasItems()) {
						Locale.sendCollectionBoxHasItems(player);
					}
				} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
			}
			
		}.runTaskLater(MartijnsShopsPlugin.instance(), 20);
	}
	
	/**
	 * @return All collection boxes
	 */
	public Collection<CollectionBox> getCollectionBoxes() {
		return collectionBoxes.values();
	}
	
	/**
	 * @return The collection box of the given player (will create one if it doesn't exist)
	 */
	public CollectionBox getCollectionBoxByPlayer(Player player) {
		return getCollectionBoxByPlayer(PlayerIdentifier.getByPlayer(player));
	}
	
	/**
	 * @return The collection box of the given player (will create one if it doesn't exist)
	 */
	public CollectionBox getCollectionBoxByPlayer(PlayerIdentifier playerIdentifier) {
		CollectionBox collectionBox = collectionBoxes.get(playerIdentifier);
		if (collectionBox == null) {
			collectionBox = new CollectionBox(playerIdentifier);
			collectionBoxes.put(playerIdentifier, collectionBox);
		}
		return collectionBox;
	}
	
	public void letPlayerCollectMoneyFromCollectionBox(Player player, boolean sendMessage, boolean playSound) {
		getCollectionBoxByPlayer(player).letPlayerCollectMoney(sendMessage, playSound);
	}
	
	public void letPlayerCollectItemsFromCollectionBox(Player player, ItemDescription itemDescription, Optional<Long> maxAmount, boolean sendMessage, boolean playSound, boolean dropIfNotFit) {
		getCollectionBoxByPlayer(player).letPlayerCollectItems(itemDescription, maxAmount, sendMessage, playSound, dropIfNotFit);
	}
	
	/**
	 * @return 0 if player is offline
	 */
	public long getPlayerSpendableMoneyFromWalletAndCollectionBox(PlayerIdentifier playerIdentifier) {
		try {
			Player player = playerIdentifier.getPlayer();
			return EconomyManager.getMoney(player).getCents()+CollectionBox.getByPlayer(player).getMoney().getCents();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		return 0;
	}
	
	/**
	 * @return 0 if player is offline
	 */
	public long getPlayerSpendableItemsFromInventoryAndCollectionBox(PlayerIdentifier playerIdentifier, ItemDescription itemDescription) {
		try {
			Player player = playerIdentifier.getPlayer();
			return InventoryUtils.getNumberOfItemsInInventory(player, itemDescription)+CollectionBox.getByPlayer(player).getItemAmount(itemDescription);
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		return 0;
	}
	
	/**
	 * Do not access this method outside CollectionBox
	 */
	void saveToDatabase(CollectionBox collectionBox) {
		databaseTable.saveRow(collectionBox, e -> {
			logger.severe("Exception while saving collection box to database:");
			e.printStackTrace();
		});
	}
	
	private void readAllFromDatabase() {
		int version;
		try {
			version = MartijnsShopsPlugin.instance().getDatabaseManager().getDatabase().getVersion();
		} catch (IOException | SQLException e) {
			logger.severe("Exception while reading database version:");
			e.printStackTrace();
			return;
		}
		if (version <= 1) {
			try {
				for (CollectionBox collectionBox : databaseTable.getAllRowValues()) {
					collectionBoxes.put(collectionBox.owner, collectionBox);
				}
			} catch (IOException | SQLException e) {
				logger.severe("Exception while reading collection boxes from database:");
				e.printStackTrace();
			}
		} else {
			logger.severe("Unable to read collection boxes from database with version " + version);
		}
	}
	
}
