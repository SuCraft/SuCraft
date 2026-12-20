package nl.martijnmuijsers.minecraft.shops.collectionbox;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import org.bukkit.entity.Player;
import org.json.JSONArray;
import org.json.JSONObject;

import lombok.Getter;
import nl.martijnmuijsers.minecraft.shops.economy.EconomyManager;
import nl.martijnmuijsers.minecraft.shops.economy.Money;
import nl.martijnmuijsers.minecraft.shops.locale.Locale;
import nl.martijnmuijsers.minecraft.shops.offer.Offer;
import nl.martijnmuijsers.minecraft.shops.util.item.MartijnsShopsInventoryUtils;
import nl.martijnmuijsers.minecraft.shops.util.item.OfficialItemStackList;
import nl.martijnmuijsers.minecraft.shops.util.sound.MartijnsShopsSound;
import nl.martijnmuijsers.util.minecraft.item.ItemDescription;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;
import nl.martijnmuijsers.util.minecraft.string.MalformedUUIDStringException;

public class CollectionBox {
	
	static final String ownerDatabaseKey = "owner";
	static final String moneyDatabaseKey = "money";
	static final String itemsDatabaseKey = "items";
	static final String itemDescriptionDatabaseKey = "description";
	static final String itemAmountDatabaseKey = "amount";
	
	@Getter
	protected final PlayerIdentifier owner;
	@Getter
	protected Money money = Money.ZERO;
	@Getter
	protected Map<ItemDescription, Long> itemAmounts = new HashMap<>();
	
	/**
	 * Do not access this constructor outside of CollectionBoxManager
	 */
	CollectionBox(PlayerIdentifier owner) {
		this.owner = owner;
	}
	
	public boolean hasMoney() {
		return !money.equals(Money.ZERO);
	}
	
	public void addMoney(@SuppressWarnings("hiding") Money money, boolean sendMessage) {
		if (sendMessage) {
			try {
				Locale.sendMoneyAddedToCollectionBox(owner.getPlayer(), money);
			} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		}
		this.money = this.money.addNonOfferPrice(money).first();
		CollectionBoxManager.instance().saveToDatabase(this);
	}
	
	public void subtractMoney(@SuppressWarnings("hiding") Money money, boolean sendTakenMessage) {
		if (sendTakenMessage) {
			try {
				Locale.sendMoneyTakenFromCollectionBox(owner.getPlayer(), money);
			} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		}
		this.money = this.money.subtractNonOfferPrice(money).first();
		CollectionBoxManager.instance().saveToDatabase(this);
	}
	
	public void clearMoney() {
		money = Money.ZERO;
		CollectionBoxManager.instance().saveToDatabase(this);
	}
	
	public boolean hasItems() {
		return !itemAmounts.isEmpty();
	}
	
	public long getItemAmount(ItemDescription itemDescription) {
		Long existingAmount = itemAmounts.get(itemDescription);
		if (existingAmount == null) {
			return 0;
		}
		return existingAmount;
	}
	
	public void addItem(ItemDescription itemDescription, long amount, boolean justReadFromDatabase, boolean sendMessage) {
		if (amount > 0) {
			ItemDescription itemDescriptionClone = itemDescription.clone();
			if (sendMessage) {
				try {
					Locale.sendItemAddedToCollectionBox(owner.getPlayer(), itemDescriptionClone, amount);
				} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
			}
			Long existingAmount = itemAmounts.get(itemDescriptionClone);
			itemAmounts.put(itemDescriptionClone, amount+((existingAmount==null)?0:existingAmount));
			if (!justReadFromDatabase) {
				CollectionBoxManager.instance().saveToDatabase(this);
			}
		}
	}
	
	public void removeItem(ItemDescription itemDescription, long amount, boolean sendTakenMessage) {
		if (amount > 0) {
			ItemDescription itemDescriptionClone = itemDescription.clone();
			Long existingAmount = itemAmounts.get(itemDescriptionClone);
			if (existingAmount == null) {
				existingAmount = 0L;
			}
			long newAmount = existingAmount-amount;
			if (newAmount > 0) {
				itemAmounts.put(itemDescriptionClone, newAmount);
			} else {
				itemAmounts.remove(itemDescriptionClone);
			}
			if (sendTakenMessage) {
				try {
					Locale.sendItemTakenFromCollectionBox(owner.getPlayer(), itemDescriptionClone, amount);
				} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
			}
			CollectionBoxManager.instance().saveToDatabase(this);
		}
	}
	
	public void addContentsOfOffer(Offer offer, boolean addMoneyToPlayerDirectly) {
		offer.addContentsToCollectionBox(this, addMoneyToPlayerDirectly);
	}
	
	public void letPlayerCollectMoney(boolean sendMessage, boolean playSound) {
		try {
			Player player = owner.getPlayer();
			/*if (!hasMoney() && !hasItems()) {
				Locale.sendCollectionBoxNoMoneyOrItems(player);
				return;
			}*/
			/*if (!hasMoney()) {
				Locale.sendCollectionBoxNoMoney(player);
			} else {
				EconomyManager.addMoney(owner, money);
				Locale.sendCollectedMoneyFromCollectionBox(player, money, EconomyManager.getMoney(player));
				clearMoney();
			}*/
			if (hasMoney()) {
				EconomyManager.addMoney(owner, money);
				if (sendMessage) {
					Locale.sendCollectedMoneyFromCollectionBox(player, money, EconomyManager.getMoney(player));
				}
				if (playSound) {
					MartijnsShopsSound.COLLECT_MONEY.play(player);
				}
				clearMoney();
			}
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
	}
	
	public void letPlayerCollectItems(ItemDescription itemDescription, Optional<Long> amount, boolean sendMessage, boolean playSound, boolean dropIfNotFit) {
		try {
			Player player = owner.getPlayer();
			/*if (&& !hasMoney() && !hasItems()) {
				Locale.sendCollectionBoxNoMoneyOrItems(player);
				return;
			}*/
			/*if (!hasItems()) {
				Locale.sendCollectionBoxNoItems(player);
			} else {
				player.sendMessage("Collecting items normally here...");
			}*/
			long amountToGive = getItemAmount(itemDescription);
			if (amount.isPresent()) {
				amountToGive = Math.min(amountToGive, amount.get());
			}
			if (amountToGive > 0) {
				Locale.hold(owner);
				long amountCollected;
				if (dropIfNotFit) {
					MartijnsShopsInventoryUtils.addItemsToInventoryOrDrop(player, itemDescription, amountToGive, false, sendMessage);
					amountCollected = amountToGive;
				} else {
					amountCollected = amountToGive-MartijnsShopsInventoryUtils.addItemsToInventory(player, itemDescription, amountToGive, false);
				}
				removeItem(itemDescription, amountCollected, false);
				Locale.unhold(owner);
				if (amountCollected > 0) {
					if (sendMessage) {
						Locale.sendCollectedItemsFromCollectionBox(player, itemDescription, amountCollected);
					}
					if (playSound) {
						MartijnsShopsSound.COLLECT_ITEMS.play(player);
					}
				}
				Locale.sendHeldMessages(owner);
			}
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
	}
	
	public Supplier<List<CollectionBoxItemSlot>> getItemSlotSupplier() {
		return () -> OfficialItemStackList.sortItemDescriptionsInPlace(new ArrayList<>(itemAmounts.keySet())).stream().map(itemDescription -> new CollectionBoxItemSlot(this, itemDescription)).collect(Collectors.toList());
	}
	
	JSONObject toJSON() {
		JSONObject json = new JSONObject();
		json.put(ownerDatabaseKey, owner.getUUID().toString());
		json.put(moneyDatabaseKey, money.toJSON());
		JSONArray itemsJSON = new JSONArray();
		for (Entry<ItemDescription, Long> item : itemAmounts.entrySet()) {
			ItemDescription itemDescription = item.getKey();
			long amount = item.getValue();
			JSONObject itemJSON = new JSONObject();
			itemJSON.put(itemDescriptionDatabaseKey, itemDescription.toJSON());
			itemJSON.put(itemAmountDatabaseKey, amount);
			itemsJSON.put(itemJSON);
		}
		json.put(itemsDatabaseKey, itemsJSON);
		return json;
	}
	
	static CollectionBox fromJSON(JSONObject json) {
		String uuidString = json.getString(ownerDatabaseKey);
		PlayerIdentifier playerIdentifier;
		try {
			playerIdentifier = PlayerIdentifier.getByUUIDString(uuidString, false).get();
		} catch (MalformedUUIDStringException e) {
			// Cannot happen unless database has been corrupted
			CollectionBoxManager.logger.severe("Could not parse a UUID from a string value '" + uuidString + "' for a collection box: some data has been discarded!");
			e.printStackTrace();
			return null;
		} catch (NoSuchElementException e) {
			// Cannot happen unless database has been corrupted
			CollectionBoxManager.logger.severe("Could not create a player identifier for the UUID '" + uuidString + "' for acollection box: some data has been discarded!");
			e.printStackTrace();
			return null;
		}
		CollectionBox collectionBox = new CollectionBox(playerIdentifier);
		collectionBox.money = Money.fromJSONNonOfferPrice(json.getJSONObject(moneyDatabaseKey));
		for (Object itemObject : json.getJSONArray(itemsDatabaseKey)) {
			JSONObject itemJSON = (JSONObject) itemObject;
			ItemDescription itemDescription = ItemDescription.fromJSON(itemJSON.getJSONObject(itemDescriptionDatabaseKey));
			long amount = itemJSON.getLong(itemAmountDatabaseKey);
			collectionBox.addItem(itemDescription, amount, true, false);
		}
		return collectionBox;
	}
	
	public static CollectionBox getByPlayer(Player player) {
		return CollectionBoxManager.instance().getCollectionBoxByPlayer(player);
	}
	
	public static CollectionBox getByPlayer(PlayerIdentifier playerIdentifier) {
		return CollectionBoxManager.instance().getCollectionBoxByPlayer(playerIdentifier);
	}
	
	@Override
	public boolean equals(Object obj) {
		if (!(obj instanceof CollectionBox)) {
			return false;
		}
		CollectionBox o = (CollectionBox) obj;
		return o.owner.equals(owner);
	}
	
	@Override
	public int hashCode() {
		return owner.hashCode();
	}
	
}
