package nl.martijnmuijsers.minecraft.shops.interfaceinventory.offer;

import org.bukkit.inventory.ItemStack;

import nl.martijnmuijsers.minecraft.shops.offer.OfferType;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.InterfaceWithExitButtonListener;

public interface ChooseOfferTypeInventoryListener extends InterfaceWithExitButtonListener {
	
	public void onChoose(OfferType type);
	
	public void onLink();
	
	public void onSelectItemStackFromLower(ItemStack itemStack);
	
}
