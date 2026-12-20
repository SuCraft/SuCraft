package nl.martijnmuijsers.minecraft.shops.activity.sub.inventory;

import org.bukkit.entity.Player;

import lombok.Getter;
import lombok.Setter;
import net.kyori.adventure.text.Component;
import nl.martijnmuijsers.minecraft.shops.economy.Money;
import nl.martijnmuijsers.minecraft.shops.interfaceinventory.offer.use.UseFiniteItemAmountOfferInventory;
import nl.martijnmuijsers.minecraft.shops.interfaceinventory.offer.use.UseFiniteItemAmountOfferInventoryListener;
import nl.martijnmuijsers.minecraft.shops.offer.amount.FiniteOfferAmount;
import nl.martijnmuijsers.minecraft.shops.offer.amount.ItemAmountOffer;
import nl.martijnmuijsers.util.minecraft.activity.abstr.inventory.InventoryWithExitButtonActivity;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventory;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public class UseFiniteItemAmountOfferInventoryActivity extends InventoryWithExitButtonActivity implements UseFiniteItemAmountOfferInventoryListener {
	
	private final UseFiniteItemAmountOfferInventoryActivityCaller caller;
	
	private final Component inventoryUpperTitle;
	@Setter
	private ItemAmountOffer offer;
	
	public UseFiniteItemAmountOfferInventoryActivity(Player player, UseFiniteItemAmountOfferInventoryActivityCaller caller, ExitButton exitButton, Component inventoryUpperTitle, ItemAmountOffer offer) {
		super(player, caller, exitButton);
		this.caller = caller;
		this.inventoryUpperTitle = inventoryUpperTitle;
		this.offer = offer;
	}
	
	@Override
	public void onLeftClickToUse(Money price, FiniteOfferAmount maxAmount) {
		try {
			end();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		caller.wishesToUseOne(price, maxAmount);
	}
	
	@Override
	public void onShiftLeftClickToQuickUse(Money price, FiniteOfferAmount maxAmount) {
		try {
			end();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		caller.quickUse(price, maxAmount);
	}
	
	@Override
	public void onRightToClickToEnterCustomAmount(Money price, FiniteOfferAmount maxAmount) {
		try {
			end();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		caller.wishesToUseCustomAmount(price, maxAmount);
	}
	
	@Override
	public void onOfferRemovedWhileInterfaceOpen() {
		try {
			end();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		caller.offerWasRemovedInMeantime();
	}
	
	@Override
	public void onClickForceUnlinkButton() {
		try {
			end();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		caller.forceUnlinkChosen();
	}
	
	@Override
	protected InterfaceInventory getInventory() throws PlayerOfflineException {
		return new UseFiniteItemAmountOfferInventory(getPlayer().getPlayer(), inventoryUpperTitle, getExitButton(), offer, this);
	}
	
}
