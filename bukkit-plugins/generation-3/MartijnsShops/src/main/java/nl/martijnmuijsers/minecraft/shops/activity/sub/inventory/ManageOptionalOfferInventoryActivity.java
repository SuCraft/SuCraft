package nl.martijnmuijsers.minecraft.shops.activity.sub.inventory;

import java.util.Optional;
import java.util.function.Supplier;

import org.bukkit.entity.Player;

import lombok.Getter;
import lombok.Setter;
import net.kyori.adventure.text.Component;
import nl.martijnmuijsers.minecraft.shops.interfaceinventory.offer.ManageOptionalOfferInventoryListener;
import nl.martijnmuijsers.minecraft.shops.interfaceinventory.offer.OfferManagementSettings;
import nl.martijnmuijsers.minecraft.shops.offer.Offer;
import nl.martijnmuijsers.util.minecraft.activity.abstr.inventory.InventoryWithExitButtonActivity;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public abstract class ManageOptionalOfferInventoryActivity extends InventoryWithExitButtonActivity implements ManageOptionalOfferInventoryListener {
	
	private final ManageOptionalOfferInventoryActivityCaller caller;
	
	private final Component inventoryUpperTitle;
	@Setter
	private Supplier<? extends Optional<? extends Offer>> optionalOfferSupplier;
	@Setter
	private boolean canShowUnlinkButton;
	private boolean canShowUnlinkAllButton;
	private boolean canShowRemoveButton;
	
	/*public ChooseFiniteAmountAndPriceInventoryActivity(Player player, ChooseFiniteAmountAndPriceInventoryActivityCaller caller, ExitButton exitButton, String inventoryUpperTitle, ItemDescription itemDescription, OfferType offerType, Supplier<FiniteOfferAmount> alreadyPresentAmountSupplier, Supplier<OfferPrice> alreadyPresentMoneySupplier, Supplier<Optional<ItemAmountOffer>> optionalOfferSupplier, ConfirmButtonLoreFunction confirmButtonLoreFunction, boolean showUnlinkButton, boolean showUnlinkAllButton, boolean showRemoveButton) {
		this(player, caller, exitButton, inventoryUpperTitle, ChooseFiniteAmountAndPriceActivity.defaultAmount, ChooseFiniteAmountAndPriceActivity.defaultPrice, itemDescription, offerType, alreadyPresentAmountSupplier, alreadyPresentMoneySupplier, optionalOfferSupplier, confirmButtonLoreFunction, showUnlinkButton, showUnlinkAllButton, showRemoveButton);
	}*/
	
	public ManageOptionalOfferInventoryActivity(Player player, ManageOptionalOfferInventoryActivityCaller caller, ExitButton exitButton, Component inventoryUpperTitle, Supplier<? extends Optional<? extends Offer>> optionalOfferSupplier, boolean canShowUnlinkButton, boolean canShowUnlinkAllButton, boolean canShowRemoveButton) {
		super(player, caller, exitButton);
		this.caller = caller;
		this.inventoryUpperTitle = inventoryUpperTitle;
		this.optionalOfferSupplier = optionalOfferSupplier;
		this.canShowUnlinkButton = canShowUnlinkButton;
		this.canShowUnlinkAllButton = canShowUnlinkAllButton;
		this.canShowRemoveButton = canShowRemoveButton;
	}
	
	@Override
	public void onClickUnlinkButton(OfferManagementSettings settings) {
		try {
			end();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		caller.unlinkChosen();
	}
	
	@Override
	public void onClickUnlinkAllButton(OfferManagementSettings settings) {
		try {
			end();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		caller.unlinkAllChosen();
	}
	
	@Override
	public void onClickRemoveButton(OfferManagementSettings settings) {
		try {
			end();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		caller.removeChosen();
	}
	
	@Override
	public void onOfferRemovedWhileInterfaceOpen() {
		try {
			end();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		caller.offerWasRemovedInMeantime();
	}
	
}
