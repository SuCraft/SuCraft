package nl.martijnmuijsers.minecraft.shops.activity.sub.inventory;

import org.bukkit.inventory.ItemStack;

import nl.martijnmuijsers.minecraft.shops.offer.OfferType;
import nl.martijnmuijsers.util.minecraft.activity.abstr.inventory.InventoryWithExitButtonActivityCaller;

public interface ChooseOfferTypeActivityCaller extends InventoryWithExitButtonActivityCaller {
	
	public void chosen(OfferType type);
	
	public void linkChosen();
	
	public void itemStackFromLowerSelected(ItemStack itemStack);
	
}
