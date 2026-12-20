package nl.martijnmuijsers.minecraft.shops.activity.useoffer;

import org.bukkit.entity.Player;

import net.kyori.adventure.text.Component;
import nl.martijnmuijsers.minecraft.shops.offer.amount.ItemAmountOffer;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.log.Logger;

public class UseFiniteItemAmountOfferRemotelyActivity extends UseFiniteItemAmountOfferActivity {
	
	public UseFiniteItemAmountOfferRemotelyActivity(Player player, UseFiniteItemAmountOfferActivityCaller caller, Logger logger, ExitButton exitButton, Component inventoryUpperTitle, ItemAmountOffer offer) {
		super(player, caller, logger, exitButton, inventoryUpperTitle, offer);
	}
	
}
