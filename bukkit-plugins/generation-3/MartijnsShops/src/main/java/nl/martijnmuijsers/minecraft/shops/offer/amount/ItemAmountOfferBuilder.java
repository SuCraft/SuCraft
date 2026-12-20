package nl.martijnmuijsers.minecraft.shops.offer.amount;

import org.json.JSONObject;

import lombok.AccessLevel;
import lombok.Getter;
import nl.martijnmuijsers.minecraft.shops.economy.Money;
import nl.martijnmuijsers.minecraft.shops.offer.ItemOfferBuilder;
import nl.martijnmuijsers.minecraft.shops.offer.OfferId;
import nl.martijnmuijsers.minecraft.shops.offer.OfferType;
import nl.martijnmuijsers.util.minecraft.item.ItemDescription;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public abstract class ItemAmountOfferBuilder extends ItemOfferBuilder {
	
	@Getter(AccessLevel.PACKAGE)
	protected OfferAmount amount;
	
	public ItemAmountOfferBuilder() {
		super();
	}
	
	public ItemAmountOfferBuilder(OfferAmount amount) {
		super();
		this.amount = amount;
	}
	
	public ItemAmountOfferBuilder(OfferId id, OfferType type, Money price, PlayerIdentifier owner, ItemDescription itemDescription, OfferAmount amount) {
		super(id, type, price, owner, itemDescription);
		this.amount = amount;
	}
	
	public ItemAmountOfferBuilder setAmount(OfferAmount amount) {
		this.amount = amount;
		return this;
	}
	
	@Override
	public ItemOfferBuilder setJSON(JSONObject json) {
		super.setJSON(json);
		return setAmount(OfferAmount.fromDatabaseString(json.getString(ItemAmountOffer.amountDatabaseKey)));
	}
	
}
