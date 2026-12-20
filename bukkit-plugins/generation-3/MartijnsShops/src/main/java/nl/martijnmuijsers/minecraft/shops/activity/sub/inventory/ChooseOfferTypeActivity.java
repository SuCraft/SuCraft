package nl.martijnmuijsers.minecraft.shops.activity.sub.inventory;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import nl.martijnmuijsers.minecraft.shops.interfaceinventory.offer.ChooseOfferTypeInventory;
import nl.martijnmuijsers.minecraft.shops.interfaceinventory.offer.ChooseOfferTypeInventoryListener;
import nl.martijnmuijsers.minecraft.shops.offer.OfferType;
import nl.martijnmuijsers.util.minecraft.activity.abstr.inventory.InventoryWithExitButtonActivity;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventory;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public class ChooseOfferTypeActivity extends InventoryWithExitButtonActivity implements ChooseOfferTypeInventoryListener {
	
	private final ChooseOfferTypeActivityCaller caller;
	
	private final Component inventoryUpperTitle;
	
	public ChooseOfferTypeActivity(Player player, ChooseOfferTypeActivityCaller caller, ExitButton exitButton, Component inventoryUpperTitle) {
		super(player, caller, exitButton);
		this.caller = caller;
		this.inventoryUpperTitle = inventoryUpperTitle;
	}
	
	@Override
	public void onChoose(OfferType type) {
		try {
			end();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		caller.chosen(type);
	}
	
	@Override
	public void onLink() {
		try {
			end();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		caller.linkChosen();
	}
	
	@Override
	public void onSelectItemStackFromLower(ItemStack itemStack) {
		try {
			end();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		caller.itemStackFromLowerSelected(itemStack);
	}
	
	@Override
	protected InterfaceInventory getInventory() throws PlayerOfflineException {
		return new ChooseOfferTypeInventory(getPlayer().getPlayer(), inventoryUpperTitle, getExitButton(), this);
	}
	
}
