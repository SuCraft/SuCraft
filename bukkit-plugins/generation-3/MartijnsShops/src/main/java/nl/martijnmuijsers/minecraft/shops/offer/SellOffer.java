package nl.martijnmuijsers.minecraft.shops.offer;

import nl.martijnmuijsers.minecraft.shops.collectionbox.CollectionBox;
import nl.martijnmuijsers.minecraft.shops.economy.Money;
import nl.martijnmuijsers.minecraft.shops.offer.amount.FiniteOfferAmount;
import nl.martijnmuijsers.minecraft.shops.offer.amount.ItemAmountOffer;
import nl.martijnmuijsers.minecraft.shops.offer.amount.OfferAmount;
import nl.martijnmuijsers.util.minecraft.item.ItemDescription;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public class SellOffer extends ItemAmountOffer {
	
	/**
	 * Do not access this constructor outside of Offer or subclasses
	 */
	protected SellOffer(OfferId id, Money price, PlayerIdentifier owner, ItemDescription itemDescription, OfferAmount amount) {
		super(id, OfferType.SELL, price, owner, itemDescription, amount);
	}
	
	/**
	 * Do not access this method outside of OfferManager
	 */
	static SellOffer create(Money price, PlayerIdentifier owner, ItemDescription itemDescription, OfferAmount amount) {
		return new SellOffer(OfferId.getNew(), price, owner, itemDescription, amount);
	}
	
	@Override
	public void addContentsToCollectionBox(CollectionBox collectionBox, boolean addMoneyToPlayerDirectly) {
		if (amount instanceof FiniteOfferAmount) {
			collectionBox.addItem(itemDescription, ((FiniteOfferAmount) amount).getAmount(), false, true);
		}
	}
	
}
