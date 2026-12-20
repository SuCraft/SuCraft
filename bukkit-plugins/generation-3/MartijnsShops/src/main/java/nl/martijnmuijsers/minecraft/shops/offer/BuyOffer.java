package nl.martijnmuijsers.minecraft.shops.offer;

import org.bukkit.ChatColor;

import nl.martijnmuijsers.minecraft.shops.collectionbox.CollectionBox;
import nl.martijnmuijsers.minecraft.shops.economy.EconomyManager;
import nl.martijnmuijsers.minecraft.shops.economy.Money;
import nl.martijnmuijsers.minecraft.shops.offer.amount.ItemAmountOffer;
import nl.martijnmuijsers.minecraft.shops.offer.amount.OfferAmount;
import nl.martijnmuijsers.util.minecraft.item.ItemDescription;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public class BuyOffer extends ItemAmountOffer {
	
	/**
	 * Do not access this constructor outside of Offer or subclasses
	 */
	protected BuyOffer(OfferId id, Money price, PlayerIdentifier owner, ItemDescription itemDescription, OfferAmount amount) {
		super(id, OfferType.BUY, price, owner, itemDescription, amount);
	}
	
	/**
	 * Do not access this method outside of OfferManager
	 */
	static BuyOffer create(Money price, PlayerIdentifier owner, ItemDescription itemDescription, OfferAmount amount) {
		return new BuyOffer(OfferId.getNew(), price, owner, itemDescription, amount);
	}
	
	@Override
	public String getBlockShopDisplayItemCustomName() {
		String displayName = super.getBlockShopDisplayItemCustomName();
		if (displayName == null) {
			return displayName;
		}
		return ChatColor.BLUE + "\u23F7 " + displayName;
		//return displayName+ChatColor.BLUE+" ⛀";
		//return displayName+ChatColor.GRAY+" ("+OfferType.BUY.preferredChatColor+OfferType.BUY.capitalizedUseWord+ChatColor.GRAY+")";
	}
	
	@Override
	public void addContentsToCollectionBox(CollectionBox collectionBox, boolean addMoneyToPlayerDirectly) {
		if (addMoneyToPlayerDirectly) {
			EconomyManager.addMoney(collectionBox.getOwner(), getTotalPriceUnsafe());
			return;
		}
		collectionBox.addMoney(getTotalPriceUnsafe(), true);
	}
	
}
