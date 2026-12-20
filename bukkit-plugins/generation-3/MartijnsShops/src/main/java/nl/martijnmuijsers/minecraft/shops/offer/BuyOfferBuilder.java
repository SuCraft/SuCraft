package nl.martijnmuijsers.minecraft.shops.offer;

import org.json.JSONObject;

import nl.martijnmuijsers.minecraft.shops.offer.amount.ItemAmountOfferBuilder;

public class BuyOfferBuilder extends ItemAmountOfferBuilder {
	
	@Override
	BuyOffer build() {
		return new BuyOffer(id, price, owner, itemDescription, amount);
	}
	
	@Override
	public BuyOfferBuilder setJSON(JSONObject json) {
		super.setJSON(json);
		return this;
	}
	
}
