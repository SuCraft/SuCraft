package nl.martijnmuijsers.minecraft.shops.offer;

import org.json.JSONObject;

import lombok.AccessLevel;
import lombok.Getter;
import nl.martijnmuijsers.minecraft.shops.economy.Money;
import nl.martijnmuijsers.util.minecraft.item.ItemDescription;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public abstract class ItemOfferBuilder extends OfferBuilder {
	
	@Getter(AccessLevel.PACKAGE)
	protected ItemDescription itemDescription;
	
	public ItemOfferBuilder() {
		super();
	}
	
	public ItemOfferBuilder(ItemDescription itemDescription) {
		super();
		this.itemDescription = itemDescription;
	}
	
	public ItemOfferBuilder(OfferId id, OfferType type, Money price, PlayerIdentifier owner, ItemDescription itemDescription) {
		super(id, type, price, owner);
		this.itemDescription = itemDescription;
	}
	
	public ItemOfferBuilder setItemDescription(ItemDescription itemDescription) {
		this.itemDescription = itemDescription;
		return this;
	}
	
	@Override
	public ItemOfferBuilder setJSON(JSONObject json) {
		super.setJSON(json);
		return setItemDescription(ItemDescription.fromJSON(json.getJSONObject(ItemOffer.itemDatabaseKey)));
	}
	
}
