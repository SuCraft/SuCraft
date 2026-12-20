package nl.martijnmuijsers.minecraft.shops.activity.sub.inventory;

import java.util.Optional;
import java.util.function.Supplier;

import org.bukkit.entity.Player;

import lombok.Getter;
import lombok.Setter;
import net.kyori.adventure.text.Component;
import nl.martijnmuijsers.minecraft.shops.economy.Money;
import nl.martijnmuijsers.minecraft.shops.interfaceinventory.offer.OfferManagementSettings;
import nl.martijnmuijsers.minecraft.shops.interfaceinventory.offer.itemamount.ChooseOptionalOfferFiniteAmountAndPriceInventory;
import nl.martijnmuijsers.minecraft.shops.interfaceinventory.offer.itemamount.ChooseOptionalOfferFiniteAmountAndPriceInventory.ConfirmButtonLoreFunction;
import nl.martijnmuijsers.minecraft.shops.interfaceinventory.offer.itemamount.ChooseOptionalOfferFiniteAmountAndPriceInventoryListener;
import nl.martijnmuijsers.minecraft.shops.interfaceinventory.offer.itemamount.ChooseOptionalOfferFiniteAmountAndPriceManagementSettings;
import nl.martijnmuijsers.minecraft.shops.offer.Offer;
import nl.martijnmuijsers.minecraft.shops.offer.OfferType;
import nl.martijnmuijsers.minecraft.shops.offer.amount.FiniteOfferAmount;
import nl.martijnmuijsers.minecraft.shops.offer.amount.ItemAmountOffer;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventory;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.item.ItemDescription;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public class ChooseOptionalOfferFiniteAmountAndPriceInventoryActivity extends ManageOptionalOfferInventoryActivity implements ChooseOptionalOfferFiniteAmountAndPriceInventoryListener {
	
	private final ChooseOptionalOfferFiniteAmountAndPriceInventoryActivityCaller caller;
	
	@Setter
	private FiniteOfferAmount initialAmount;
	@Setter
	private Money initialPrice;
	@Setter
	private FiniteOfferAmount originalAmount;
	@Setter
	private Money originalPrice;
	@Setter
	private ItemDescription itemDescription;
	@Setter
	private OfferType offerType;
	@Setter
	private Supplier<FiniteOfferAmount> alreadyPresentAmountSupplier;
	private Supplier<? extends Optional<? extends ItemAmountOffer>> optionalOfferSupplier;
	@Setter
	private Supplier<Money> alreadyPresentMoneySupplier;
	private final ConfirmButtonLoreFunction confirmButtonLoreFunction;
	
	/*public ChooseFiniteAmountAndPriceInventoryActivity(Player player, ChooseFiniteAmountAndPriceInventoryActivityCaller caller, ExitButton exitButton, String inventoryUpperTitle, ItemDescription itemDescription, OfferType offerType, Supplier<FiniteOfferAmount> alreadyPresentAmountSupplier, Supplier<OfferPrice> alreadyPresentMoneySupplier, Supplier<Optional<ItemAmountOffer>> optionalOfferSupplier, ConfirmButtonLoreFunction confirmButtonLoreFunction, boolean showUnlinkButton, boolean showUnlinkAllButton, boolean showRemoveButton) {
		this(player, caller, exitButton, inventoryUpperTitle, ChooseFiniteAmountAndPriceActivity.defaultAmount, ChooseFiniteAmountAndPriceActivity.defaultPrice, itemDescription, offerType, alreadyPresentAmountSupplier, alreadyPresentMoneySupplier, optionalOfferSupplier, confirmButtonLoreFunction, showUnlinkButton, showUnlinkAllButton, showRemoveButton);
	}*/
	
	public ChooseOptionalOfferFiniteAmountAndPriceInventoryActivity(Player player, ChooseOptionalOfferFiniteAmountAndPriceInventoryActivityCaller caller, ExitButton exitButton, Component inventoryUpperTitle, FiniteOfferAmount initialAmount, Money initialPrice, ItemDescription itemDescription, OfferType offerType, Supplier<FiniteOfferAmount> alreadyPresentAmountSupplier, Supplier<Money> alreadyPresentMoneySupplier, Supplier<? extends Optional<? extends ItemAmountOffer>> optionalOfferSupplier, ConfirmButtonLoreFunction confirmButtonLoreFunction, boolean canShowUnlinkButton, boolean canShowUnlinkAllButton, boolean canShowRemoveButton) {
		super(player, caller, exitButton, inventoryUpperTitle, () -> optionalOfferSupplier.get(), canShowUnlinkButton, canShowUnlinkAllButton, canShowRemoveButton);
		this.caller = caller;
		this.initialAmount = initialAmount;
		this.initialPrice = initialPrice;
		this.itemDescription = itemDescription;
		this.offerType = offerType;
		this.alreadyPresentAmountSupplier = alreadyPresentAmountSupplier;
		this.alreadyPresentMoneySupplier = alreadyPresentMoneySupplier;
		this.optionalOfferSupplier = optionalOfferSupplier;
		Optional<? extends ItemAmountOffer> optionalOffer = this.optionalOfferSupplier.get();
		if (optionalOffer.isPresent()) {
			ItemAmountOffer offer = optionalOffer.get();
			this.originalAmount = (FiniteOfferAmount) offer.getAmount();
			this.originalPrice = offer.getPrice();
		} else {
			this.originalAmount = FiniteOfferAmount.ZERO;
			this.originalPrice = Money.ZERO;
		}
		this.confirmButtonLoreFunction = confirmButtonLoreFunction;
	}
	
	@Override
	public void onClickConfirmButton(FiniteOfferAmount amount, Money price) {
		try {
			end();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		this.initialAmount = amount;
		this.initialPrice = price;
		caller.chosen(amount, price);
	}
	
	@Override
	public void onClickCustomAmountButton(FiniteOfferAmount amount, Money price, FiniteOfferAmount maxAmount) {
		try {
			end();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		this.initialAmount = amount;
		this.initialPrice = price;
		caller.wishesToEnterCustomAmount(maxAmount);
	}
	
	@Override
	public void onClickCustomPriceButton(FiniteOfferAmount amount, Money price) {
		try {
			end();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		this.initialAmount = amount;
		this.initialPrice = price;
		caller.wishesToEnterCustomPrice();
	}
	
	@Override
	public void onClickUnlinkButton(OfferManagementSettings settings) {
		if (settings instanceof ChooseOptionalOfferFiniteAmountAndPriceManagementSettings) {
			ChooseOptionalOfferFiniteAmountAndPriceManagementSettings specificSettings = (ChooseOptionalOfferFiniteAmountAndPriceManagementSettings) settings;
			this.initialAmount = specificSettings.getAmount();
			this.initialPrice = specificSettings.getPrice();
		}
		super.onClickUnlinkButton(settings);
	}
	
	@Override
	public void onClickUnlinkAllButton(OfferManagementSettings settings) {
		if (settings instanceof ChooseOptionalOfferFiniteAmountAndPriceManagementSettings) {
			ChooseOptionalOfferFiniteAmountAndPriceManagementSettings specificSettings = (ChooseOptionalOfferFiniteAmountAndPriceManagementSettings) settings;
			this.initialAmount = specificSettings.getAmount();
			this.initialPrice = specificSettings.getPrice();
		}
		super.onClickUnlinkAllButton(settings);
	}
	
	@Override
	public void onClickRemoveButton(OfferManagementSettings settings) {
		if (settings instanceof ChooseOptionalOfferFiniteAmountAndPriceManagementSettings) {
			ChooseOptionalOfferFiniteAmountAndPriceManagementSettings specificSettings = (ChooseOptionalOfferFiniteAmountAndPriceManagementSettings) settings;
			this.initialAmount = specificSettings.getAmount();
			this.initialPrice = specificSettings.getPrice();
		}
		super.onClickRemoveButton(settings);
	}
	
	@Override
	protected InterfaceInventory getInventory() throws PlayerOfflineException {
		return new ChooseOptionalOfferFiniteAmountAndPriceInventory(getPlayer().getPlayer(), getInventoryUpperTitle(), getExitButton(), initialAmount, initialPrice, originalAmount, originalPrice, itemDescription, offerType, alreadyPresentAmountSupplier, alreadyPresentMoneySupplier, optionalOfferSupplier, confirmButtonLoreFunction, isCanShowUnlinkButton(), isCanShowUnlinkAllButton(), isCanShowRemoveButton(), this);
	}
	
	@Override
	public void setOptionalOfferSupplier(Supplier<? extends Optional<? extends Offer>> optionalOfferSupplier) {
		this.optionalOfferSupplier = () -> optionalOfferSupplier.get().map(offer -> (ItemAmountOffer) offer);
		super.setOptionalOfferSupplier(optionalOfferSupplier);
	}
	
}
