package nl.martijnmuijsers.minecraft.shops.linkedshop;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.bukkit.Material;
import org.bukkit.event.Listener;
import org.json.JSONObject;

import nl.martijnmuijsers.minecraft.shops.linkedshop.blockshop.BlockShop;
import nl.martijnmuijsers.minecraft.shops.linkedshop.blockshop.BlockShopManager;
import nl.martijnmuijsers.minecraft.shops.main.MartijnsShopsPlugin;
import nl.martijnmuijsers.minecraft.shops.offer.ItemOffer;
import nl.martijnmuijsers.minecraft.shops.offer.NoSuchOfferException;
import nl.martijnmuijsers.minecraft.shops.offer.Offer;
import nl.martijnmuijsers.minecraft.shops.offer.OfferId;
import nl.martijnmuijsers.minecraft.shops.offer.OfferManager;
import nl.martijnmuijsers.serializeintosql.AbstractTableWithRowLookup;
import nl.martijnmuijsers.serializeintosql.TextKeyNonDeserializedJSONValueTable;
import nl.martijnmuijsers.util.minecraft.block.BlockCoordinates;
import nl.martijnmuijsers.util.minecraft.item.MaterialFromOldNewEnumValueStrings;
import nl.martijnmuijsers.util.minecraft.log.Logger;

public final class LinkedShopManager implements Listener {
	
	private static LinkedShopManager instance;
	public static LinkedShopManager instance() {
		if (instance == null) {
			instance = new LinkedShopManager();
		}
		return instance;
	}
	
	public static Logger logger;
	
	private LinkedShopManager() {
		logger = new Logger(MartijnsShopsPlugin.instance(), "Linked shops");
		logger.info(Logger.initializingText);
		logger.info(Logger.creatingDatabaseTableText);
		databaseTable = TextKeyNonDeserializedJSONValueTable.throughLookupFunction(MartijnsShopsPlugin.instance().getDatabaseManager().getDatabase(), "linked_shops", LinkId::toString, linkedShop -> linkedShop.getId(), LinkedShop::toJSON);
		try {
			databaseTable.createIfNotExists();
		} catch (IOException | SQLException e) {
			logger.severe("Exception while creating database table:");
			e.printStackTrace();
		}
		BlockShopManager.instance();
		logger.info(Logger.readingFromDatabaseText);
		readAllFromDatabase();
	}
	
	private final AbstractTableWithRowLookup<LinkId, LinkedShop, JSONObject> databaseTable;
	
	private final Map<LinkId, LinkedShop> linkedShopsById = new HashMap<>();
	
	public Collection<LinkedShop> getLinkedShops() {
		return linkedShopsById.values();
	}
	
	public Optional<LinkedShop> getLinkedShopById(LinkId id) {
		return Optional.ofNullable(linkedShopsById.get(id));
	}
	
	/**
	 * Do not access this method outside of managers for subtypes of linked shops (such as BlockShopManager)
	 */
	public void linkedShopCreated(LinkedShop linkedShop) {
		linkedShopsById.put(linkedShop.getId(), linkedShop);
		databaseTable.saveRow(linkedShop, e -> {
			logger.severe("Exception while adding linked shop to database:");
			e.printStackTrace();
		});
	}
	
	public void linkedShopChanged(LinkedShop linkedShop) {
		databaseTable.saveRow(linkedShop, e -> {
			logger.severe("Exception while updating linked shop in database:");
			e.printStackTrace();
		});
	}
	
	public List<LinkedShop> getLinkedShopsByOffer(Offer offer) {
		List<LinkedShop> offerLinkedShops = new ArrayList<>();
		for (LinkedShop linkedShop : getLinkedShops()) {
			if (linkedShop.getOffer().equals(offer)) {
				offerLinkedShops.add(linkedShop);
			}
		}
		return offerLinkedShops;
	}
	
	public void removeLinkedShop(LinkedShop linkedShop) {
		switch (linkedShop.getLinkedType()) {
		case BLOCK:
		{
			BlockShopManager.instance().blockShopRemoved((BlockShop) linkedShop);
			break;
		}
		}
		linkedShopsById.remove(linkedShop.getId());
		databaseTable.deleteRow(linkedShop, e -> {
			logger.severe("Exception while removing linked shop from database:");
			e.printStackTrace();
		});
	}
	
	public void removeOfferLinkedShops(Offer offer) {
		for (LinkedShop linkedShop : offer.getLinkedShops()) {
			removeLinkedShop(linkedShop);
		}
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
				for (JSONObject linkedShopJSON : databaseTable.getAllRowValues()) {
					LinkId linkId = LinkId.fromJSON(linkedShopJSON.getJSONObject(LinkedShop.linkIdDatabaseKey));
					LinkedType linkedType = LinkedType.valueOf(linkedShopJSON.getString(LinkedShop.linkedTypeDatabaseKey));
					switch (linkedType) {
					case BLOCK:
					{
						BlockCoordinates blockCoordinates = BlockCoordinates.fromJSON(linkedShopJSON.getJSONObject(BlockShop.blockCoordinatesDatabaseKey));
						Optional<Material> blockType = Optional.empty();
						if (linkedShopJSON.has(BlockShop.blockTypeDatabaseKey)) {
							blockType = Optional.of(MaterialFromOldNewEnumValueStrings.getMaterialByOldOrNewEnumValueString(linkedShopJSON.getString(BlockShop.blockTypeDatabaseKey)));
						}
						try {
							ItemOffer offer = (ItemOffer) OfferManager.instance().getOfferById(OfferId.fromJSON(linkedShopJSON.getJSONObject(LinkedShop.offerIdDatabaseKey)));
							BlockShop blockShop = new BlockShop(linkId, offer, blockCoordinates, blockType);
							linkedShopsById.put(blockShop.getId(), blockShop);
							BlockShopManager.instance().blockShopReadFromDatabase(blockShop);
						} catch (NoSuchOfferException e) {
							logger.warning("A block shop with coordinates " + blockCoordinates + " could not be loaded; it has been removed.");
							e.printStackTrace();
						}
						break;
					}
					}
				}
			} catch (IOException | SQLException e) {
				logger.severe("Exception while reading linked shops from database:");
				e.printStackTrace();
			}
		} else {
			logger.severe("Unable to read linked shops from database with version " + version);
		}
	}
	
}
