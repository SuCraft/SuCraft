package nl.martijnmuijsers.minecraft.shops.offer;

import org.json.JSONObject;

import nl.martijnmuijsers.minecraft.shops.offer.amount.ItemAmountOfferBuilder;

public class SellOfferBuilder extends ItemAmountOfferBuilder {
	
	@Override
	SellOffer build() {
		return new SellOffer(id, price, owner, itemDescription, amount);
	}
	
	@Override
	public SellOfferBuilder setJSON(JSONObject json) {
		super.setJSON(json);
		return this;
	}
	
}
