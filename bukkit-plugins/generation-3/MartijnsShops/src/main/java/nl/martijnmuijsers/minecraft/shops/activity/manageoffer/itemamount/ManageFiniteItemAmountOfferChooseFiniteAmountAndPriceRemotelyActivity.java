package nl.martijnmuijsers.minecraft.shops.activity.manageoffer.itemamount;

import org.bukkit.entity.Player;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import nl.martijnmuijsers.minecraft.shops.activity.sub.ChooseOptionalOfferFiniteAmountAndPriceActivity;
import nl.martijnmuijsers.minecraft.shops.activity.sub.ChooseOptionalOfferFiniteAmountAndPriceActivityCaller;
import nl.martijnmuijsers.minecraft.shops.interfaceinventory.offer.itemamount.ChooseOptionalOfferFiniteAmountAndPriceInventory.ConfirmButtonLoreFunction;
import nl.martijnmuijsers.minecraft.shops.offer.amount.ItemAmountOffer;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.log.Logger;

@Getter
public class ManageFiniteItemAmountOfferChooseFiniteAmountAndPriceRemotelyActivity extends ChooseOptionalOfferFiniteAmountAndPriceActivity {
	
	public ManageFiniteItemAmountOfferChooseFiniteAmountAndPriceRemotelyActivity(Player player, ChooseOptionalOfferFiniteAmountAndPriceActivityCaller caller, Logger logger, ExitButton exitButton, Component inventoryUpperTitle, ItemAmountOffer offer, ConfirmButtonLoreFunction confirmButtonLoreFunction) {
		super(player, caller, logger, exitButton, inventoryUpperTitle, offer, confirmButtonLoreFunction, false, true, true);
	}
	
}
