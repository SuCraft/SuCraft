package nl.martijnmuijsers.minecraft.shops.offer;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.json.JSONObject;
import org.sucraft.common.itemstack.material.MaterialCategoryExtensionsKt;

import lombok.Getter;
import nl.martijnmuijsers.minecraft.shops.collectionbox.CollectionBox;
import nl.martijnmuijsers.minecraft.shops.economy.EconomyManager;
import nl.martijnmuijsers.minecraft.shops.economy.Money;
import nl.martijnmuijsers.minecraft.shops.linkedshop.blockshop.BlockShopManager;
import nl.martijnmuijsers.minecraft.shops.linkedshop.blockshop.displayitem.DisplayItemManager;
import nl.martijnmuijsers.minecraft.shops.locale.Locale;
import nl.martijnmuijsers.minecraft.shops.main.MartijnsShopsPlugin;
import nl.martijnmuijsers.minecraft.shops.offer.amount.FiniteOfferAmount;
import nl.martijnmuijsers.minecraft.shops.offer.amount.ItemAmountOffer;
import nl.martijnmuijsers.minecraft.shops.offer.amount.OfferAmount;
import nl.martijnmuijsers.minecraft.shops.util.item.MartijnsShopsInventoryUtils;
import nl.martijnmuijsers.minecraft.shops.util.sound.MartijnsShopsSound;
import nl.martijnmuijsers.serializeintosql.AbstractTableWithRowLookup;
import nl.martijnmuijsers.serializeintosql.TextKeyNonDeserializedJSONValueTable;
import nl.martijnmuijsers.util.collection.SortedList;
import nl.martijnmuijsers.util.minecraft.item.ItemDescription;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

public class OfferManager {
	
	private static OfferManager instance;
	public static OfferManager instance() {
		if (instance == null) {
			instance = new OfferManager();
		}
		return instance;
	}
	
	@Getter
	final Logger logger;
	
	private OfferManager() {
		logger = new Logger(MartijnsShopsPlugin.instance(), "Offers");
		logger.info(Logger.initializingText);
		logger.info(Logger.creatingDatabaseTableText);
		databaseTable = TextKeyNonDeserializedJSONValueTable.throughLookupFunction(MartijnsShopsPlugin.instance().getDatabaseManager().getDatabase(), "offers", OfferId::toString, offer -> offer.getId(), Offer::toJSON);
		try {
			databaseTable.createIfNotExists();
		} catch (IOException | SQLException e) {
			logger.severe("Exception while creating database table:");
			e.printStackTrace();
		}
		logger.info(Logger.readingFromDatabaseText);
		readAllFromDatabase();
	}
	
	private final AbstractTableWithRowLookup<OfferId, Offer, JSONObject> databaseTable;
	
	private final List<Offer> offers = new ArrayList<>();
	private final Map<OfferId, Offer> offersById = new HashMap<>();
	private final Map<PlayerIdentifier, List<Offer>> offersByOwner = new HashMap<>();
	
	/**
	 * @return A list of all offers (empty if there are none)
	 */
	public List<Offer> getOffers() {
		return offers;
	}
	
	/**
	 * @return A list of all offers, sorted (empty if there are none)
	 */
	public List<Offer> getSortedOffers() {
		return new SortedList<>(getOffers(), Offer.COMPARATOR);
	}
	
	/**
	 * @throws NoSuchOfferException when no offer with the id can be found
	 */
	public Offer getOfferById(OfferId id) throws NoSuchOfferException {
		Offer offer = offersById.get(id);
		if (offer == null) {
			throw new NoSuchOfferException();
		}
		return offer;
	}
	
	/**
	 * @return A list of all offers by a player, sorted (empty if there are none)
	 */
	public List<Offer> getOffersByOwner(PlayerIdentifier playerIdentifier) {
		List<Offer> offersByThisOwner = offersByOwner.get(playerIdentifier);
		if (offersByThisOwner == null) {
			offersByThisOwner = new SortedList<>(Offer.COMPARATOR);
			offersByOwner.put(playerIdentifier, offersByThisOwner);
		}
		return offersByThisOwner;
	}
	
	/**
	 * @return A list of all offers by a player, sorted (empty if there are none)
	 */
	public List<Offer> getOffersByOwner(Player player) {
		return getOffersByOwner(PlayerIdentifier.getByPlayer(player));
	}
	
	/**
	 * Do not access this method outside of Offer
	 */
	void offerPriceChanged(Offer offer, @SuppressWarnings("unused") Money oldPrice) {
		DisplayItemManager.instance().respawnDisplayItemForAllBlockShopsOfOffer(offer);
		databaseTable.saveRow(offer, e -> {
			logger.severe("Exception while saving offer with changed price to database:");
			e.printStackTrace();
		});
	}
	
	/**
	 * Do not access this method outside of Offer
	 */
	void offerOwnerChanged(Offer offer, PlayerIdentifier oldOwner) {
		getOffersByOwner(oldOwner).remove(offer);
		getOffersByOwner(offer.getOwner()).add(offer);
		databaseTable.saveRow(offer, e -> {
			logger.severe("Exception while saving offer with changed owner to database:");
			e.printStackTrace();
		});
	}
	
	/**
	 * Do not access this method outside of ItemOffer
	 */
	void offerItemDescriptionChanged(ItemOffer offer, @SuppressWarnings("unused") ItemDescription oldItemDescription) {
		DisplayItemManager.instance().respawnDisplayItemForAllBlockShopsOfOffer(offer);
		databaseTable.saveRow(offer, e -> {
			logger.severe("Exception while saving offer with changed item to database:");
			e.printStackTrace();
		});
	}
	
	/**
	 * Do not access this method outside of ItemAmountOffer
	 */
	public void offerItemAmountChanged(ItemAmountOffer offer, @SuppressWarnings("unused") OfferAmount oldAmount) {
		DisplayItemManager.instance().respawnDisplayItemForAllBlockShopsOfOffer(offer);
		databaseTable.saveRow(offer, e -> {
			logger.severe("Exception while saving offer with changed item amount to database:");
			e.printStackTrace();
		});
	}
	
	/**
	 * All requirements are assumed to have been checked
	 * This will remove the money from the player if requested (if finite)
	 */
	public BuyOffer addBuyOfferRemotelyByPlayer(Player player, ItemDescription itemDescription, OfferAmount amount, Money price, boolean takeMoney) {
		PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(player);
		Locale.hold(playerIdentifier);
		BuyOffer offer = addBuyOffer(player, itemDescription, amount, price, takeMoney);
		Locale.unhold(playerIdentifier);
		Locale.sendOfferSuccessfullyCreatedRemotely(player, offer);
		Locale.sendHeldMessages(playerIdentifier);
		MartijnsShopsSound.CREATE_OFFER_REMOTELY.play(player);
		return offer;
	}
	
	/**
	 * All requirements are assumed to have been checked
	 * This will remove the money from the player if requested (if finite)
	 */
	public BuyOffer addBuyOffer(Player owner, ItemDescription itemDescription, OfferAmount amount, Money price, boolean takeMoney) {
		return addBuyOffer(PlayerIdentifier.getByPlayer(owner), itemDescription, amount, price, takeMoney);
	}
	
	/**
	 * All requirements are assumed to have been checked
	 * This will remove the money from the player if requested (if finite)
	 */
	public BuyOffer addBuyOffer(PlayerIdentifier owner, ItemDescription itemDescription, OfferAmount amount, Money price, boolean takeMoney) {
		if (takeMoney && amount instanceof FiniteOfferAmount) {
			takeOrGiveMoneyToPlayerOrCollectionBox(owner, price.getCents()*((FiniteOfferAmount) amount).getAmount(), true, true, true);
		}
		BuyOffer offer = BuyOffer.create(price, owner, itemDescription, amount);
		addOffer(offer, false);
		return offer;
	}
	
	/**
	 * All requirements are assumed to have been checked
	 * This will remove the items from the player's inventory if requested (if finite)
	 */
	public SellOffer addSellOfferRemotelyByPlayer(Player player, ItemDescription itemDescription, OfferAmount amount, Money price, boolean takeItems) {
		PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(player);
		Locale.hold(playerIdentifier);
		SellOffer offer = addSellOffer(player, itemDescription, amount, price, takeItems);
		Locale.unhold(playerIdentifier);
		Locale.sendOfferSuccessfullyCreatedRemotely(player, offer);
		Locale.sendHeldMessages(playerIdentifier);
		MartijnsShopsSound.CREATE_OFFER_REMOTELY.play(player);
		return offer;
	}
	
	/**
	 * All requirements are assumed to have been checked
	 * This will remove the items from the player's inventory if requested (if finite)
	 */
	public SellOffer addSellOffer(Player owner, ItemDescription itemDescription, OfferAmount amount, Money price, boolean takeItems) {
		return addSellOffer(PlayerIdentifier.getByPlayer(owner), itemDescription, amount, price, takeItems);
	}
	
	/**
	 * All requirements are assumed to have been checked
	 * This will remove the items from the player's inventory if requested (if finite)
	 */
	public SellOffer addSellOffer(PlayerIdentifier owner, ItemDescription itemDescription, OfferAmount amount, Money price, boolean takeItems) {
		if (takeItems) {
			takeOrGiveItemsToPlayerOrCollectionBox(owner, itemDescription, Optional.empty(), amount, true, false, true);
		}
		SellOffer offer = SellOffer.create(price, owner, itemDescription, amount);
		addOffer(offer, false);
		return offer;
	}
	
	/**
	 * All requirements are assumed to have been checked
	 * This will take from/give to the player the difference of items or money (if finite)
	 */
	public void modifyOfferAmountAndPriceByPlayer(Player player, ItemAmountOffer offer, OfferAmount newAmount, Money newPrice, boolean giveOrTakeContents, boolean giveToInventoryFirst, boolean isViaLinkedShop) {
		OfferAmount oldAmount = offer.getAmount();
		Money oldPrice = offer.getPrice();
		Money oldTotalPrice = offer.getTotalPriceUnsafe();
		if (oldAmount.equals(newAmount) && oldPrice.equals(newPrice)) {
			return;
		}
		if (!oldAmount.equals(newAmount)) {
			offer.setAmount(newAmount);
		}
		if (!oldPrice.equals(newPrice)) {
			offer.setPrice(newPrice);
		}
		Locale.sendOfferSuccessfullyUpdated(player, offer);
		if (isViaLinkedShop) {
			MartijnsShopsSound.UPDATE_VIA_LINKED_SHOP.play(player);
		} else {
			MartijnsShopsSound.UPDATE_REMOTELY.play(player);
		}
		if (giveOrTakeContents) {
			switch (offer.getType()) {
			case SELL:
				takeOrGiveItemsToPlayerOrCollectionBox(PlayerIdentifier.getByPlayer(player), offer.getItemDescription(), Optional.of(oldAmount), newAmount, giveToInventoryFirst, false, true);
				break;
			case BUY:
				if (offer.getAmount() instanceof FiniteOfferAmount && newAmount instanceof FiniteOfferAmount) {
					takeOrGiveMoneyToPlayerOrCollectionBox(PlayerIdentifier.getByPlayer(player), Optional.of(oldTotalPrice), newPrice.multiplyUnsafeNonOfferPrice((FiniteOfferAmount) newAmount), true, true, true);
				}
				break;
			}
		}
	}
	
	/**
	 * Gives to or takes from a player (if giving: collection box by default, if taking: collection box if necessary) the net difference in a change of offer amount
	 * @param oldOfferAmount can be left out if this is a new offer
	 */
	public static void takeOrGiveItemsToPlayerOrCollectionBox(PlayerIdentifier player, ItemDescription itemDescription, Optional<OfferAmount> oldOfferAmount, OfferAmount newOfferAmount, boolean giveToInventoryFirst, boolean sendMessageIfDirect, boolean sendMessageIfCollectionBox) {
		if (!(newOfferAmount instanceof FiniteOfferAmount)) {
			return;
		}
		long newOfferAmountLong = ((FiniteOfferAmount) newOfferAmount).getAmount();
		long oldOfferAmountLong;
		if (oldOfferAmount.isPresent()) {
			if (!(oldOfferAmount.get() instanceof FiniteOfferAmount)) {
				return;
			}
			oldOfferAmountLong = ((FiniteOfferAmount) oldOfferAmount.get()).getAmount();
		} else {
			oldOfferAmountLong = 0;
		}
		takeOrGiveItemsToPlayerOrCollectionBox(player, itemDescription, newOfferAmountLong-oldOfferAmountLong, giveToInventoryFirst, sendMessageIfDirect, sendMessageIfCollectionBox);
	}
	
	/**
	 * Takes from a player (or their collection box if necessary) the number of items, or gives to a player's collection box (or their inventory first if requested) the reverse number of items if negative
	 */
	public static void takeOrGiveItemsToPlayerOrCollectionBox(PlayerIdentifier player, ItemDescription itemDescription, long netItemsToTake, boolean giveToInventoryFirst, boolean sendMessageIfDirect, boolean sendMessageIfCollectionBox) {
		if (netItemsToTake > 0) {
			long takenFromInventory = 0;
			try {
				takenFromInventory = netItemsToTake-MartijnsShopsInventoryUtils.removeItemsFromInventory(player.getPlayer(), itemDescription, netItemsToTake, sendMessageIfDirect);
			} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
			if (takenFromInventory < netItemsToTake) {
				CollectionBox.getByPlayer(player).removeItem(itemDescription, netItemsToTake-takenFromInventory, sendMessageIfCollectionBox);
			}
		} else if (netItemsToTake < 0) {
			long givenToInventory = 0;
			if (giveToInventoryFirst) {
				try {
					givenToInventory = -netItemsToTake-MartijnsShopsInventoryUtils.addItemsToInventory(player.getPlayer(), itemDescription, -netItemsToTake, sendMessageIfDirect);
				} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
			}
			if (givenToInventory < -netItemsToTake) {
				CollectionBox.getByPlayer(player).addItem(itemDescription, -netItemsToTake-givenToInventory, false, sendMessageIfCollectionBox);
			}
		}
	}
	
	/**
	 * Gives to or takes from a player (if giving: collection box if addMoneyToPlayerDirectly is false, if taking: collection box if necessary) the net difference in a change of total offer price
	 * @param oldOfferTotalPrice can be left out if this is a new offer
	 */
	public static void takeOrGiveMoneyToPlayerOrCollectionBox(PlayerIdentifier player, Optional<Money> oldOfferTotalPrice, Money newOfferTotalPrice, boolean addMoneyToPlayerDirectly, boolean sendMessageIfDirect, boolean sendMessageIfCollectionBox) {
		takeOrGiveMoneyToPlayerOrCollectionBox(player, newOfferTotalPrice.getCents()-(oldOfferTotalPrice.isPresent()?oldOfferTotalPrice.get().getCents():0), addMoneyToPlayerDirectly, sendMessageIfDirect, sendMessageIfCollectionBox);
	}
	
	/**
	 * Takes from a player (or their collection box if necessary) the amount of money, or gives to a player (or their collection box if addMoneyToPlayerDirectly is false) the reverse amount of money
	 */
	public static void takeOrGiveMoneyToPlayerOrCollectionBox(PlayerIdentifier player, long netCentsToTake, boolean addMoneyToPlayerDirectly, boolean sendMessageIfDirect, boolean sendMessageIfCollectionBox) {
		if (netCentsToTake > 0) {
			long centsLeft = EconomyManager.subtractCentsUntilZero(player, netCentsToTake, sendMessageIfDirect);
			if (centsLeft > 0) {
				CollectionBox.getByPlayer(player).subtractMoney(Money.getNonOfferPrice(centsLeft), sendMessageIfCollectionBox);
			}
		} else if (netCentsToTake < 0) {
			if (addMoneyToPlayerDirectly) {
				EconomyManager.addMoney(player, -netCentsToTake/100D, sendMessageIfDirect);
			} else {
				CollectionBox.getByPlayer(player).addMoney(Money.getNonOfferPrice(-netCentsToTake), sendMessageIfCollectionBox);
			}
		}
	}
	
	private void addOffer(Offer offer, boolean justReadFromDatabase) {
		offers.add(offer);
		offersById.put(offer.getId(), offer);
		getOffersByOwner(offer.getOwner()).add(offer);
		if (!justReadFromDatabase) {
			databaseTable.saveRow(offer, e -> {
				logger.severe("Exception while adding offer to database:");
				e.printStackTrace();
			});
		}
	}
	
	public void removeOfferByPlayer(Offer offer, Player player, boolean giveContents, boolean isViaLinkedShop) {
		Locale.sendOfferRemoved(player, offer);
		if (isViaLinkedShop) {
			MartijnsShopsSound.REMOVE_VIA_LINKED_SHOP.play(player);
		} else {
			MartijnsShopsSound.REMOVE_REMOTELY.play(player);
		}
		if (giveContents) {
			CollectionBox.getByPlayer(player).addContentsOfOffer(offer, true);
		}
		removeOffer(offer);
	}
	
	public void removeOffer(Offer offer) {
		BlockShopManager.instance().removeOfferBlockShops(offer);
		getOffersByOwner(offer.getOwner()).remove(offer);
		offersById.remove(offer.getId());
		offers.remove(offer);
		offer.setNoLongerExists();
		databaseTable.deleteRow(offer, e -> {
			logger.severe("Exception while removing offer from database:");
			e.printStackTrace();
		});
	}
	
	// TODO MUST POTENTIALLY BE UPDATED EVERY VERSION
	@SuppressWarnings("incomplete-switch")
	public static boolean canItemStackBeTraded(ItemStack itemStack) {
		//TODO make configurable of course
		if (itemStack == null) {
			return false;
		}
		Material type = itemStack.getType();
		if (MaterialCategoryExtensionsKt.isCommandBlock(type)) {
			return false;
		}
		if (MaterialCategoryExtensionsKt.isStructureDefinitionBlock(type)) {
			return false;
		}
		switch (type) {
		case COMMAND_BLOCK_MINECART:
		case DEBUG_STICK:
		case WARDEN_SPAWN_EGG:
			return false;
		}
		return true;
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
				for (JSONObject offerJSON : databaseTable.getAllRowValues()) {
					OfferType type = OfferType.valueOf(offerJSON.getString(Offer.typeDatabaseKey));
					Offer offer = null;
					switch (type) {
					case BUY:
					{
						offer = new BuyOfferBuilder().setJSON(offerJSON).build();
						break;
					}
					case SELL:
					{
						offer = new SellOfferBuilder().setJSON(offerJSON).build();
						break;
					}
					}
					if (offer != null) {
						addOffer(offer, true);
					}
				}
			} catch (IOException | SQLException e) {
				logger.severe("Exception while reading offers from database:");
				e.printStackTrace();
			}
		} else {
			logger.severe("Unable to read offers from database with version " + version);
		}
	}
	
}
