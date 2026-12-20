package nl.martijnmuijsers.minecraft.shops.interfaceinventory.offer.itemamount;

import lombok.Value;
import nl.martijnmuijsers.minecraft.shops.economy.Money;
import nl.martijnmuijsers.minecraft.shops.interfaceinventory.offer.OfferManagementSettings;
import nl.martijnmuijsers.minecraft.shops.offer.amount.FiniteOfferAmount;

@Value
public class ChooseOptionalOfferFiniteAmountAndPriceManagementSettings implements OfferManagementSettings {
	
	FiniteOfferAmount amount;
	Money price;
	
}
