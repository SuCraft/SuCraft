package nl.martijnmuijsers.minecraft.shops.activity.sub;

import java.util.Optional;
import java.util.function.Supplier;

import org.bukkit.entity.Player;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import nl.martijnmuijsers.minecraft.shops.activity.sub.chat.InputFiniteAmountActivity;
import nl.martijnmuijsers.minecraft.shops.activity.sub.chat.InputFiniteAmountActivityCaller;
import nl.martijnmuijsers.minecraft.shops.activity.sub.chat.InputPriceActivity;
import nl.martijnmuijsers.minecraft.shops.activity.sub.chat.InputPriceActivityCaller;
import nl.martijnmuijsers.minecraft.shops.activity.sub.inventory.ChooseOptionalOfferFiniteAmountAndPriceInventoryActivity;
import nl.martijnmuijsers.minecraft.shops.activity.sub.inventory.ChooseOptionalOfferFiniteAmountAndPriceInventoryActivityCaller;
import nl.martijnmuijsers.minecraft.shops.economy.Money;
import nl.martijnmuijsers.minecraft.shops.interfaceinventory.offer.itemamount.ChooseOptionalOfferFiniteAmountAndPriceInventory.ConfirmButtonLoreFunction;
import nl.martijnmuijsers.minecraft.shops.locale.Locale;
import nl.martijnmuijsers.minecraft.shops.offer.Offer;
import nl.martijnmuijsers.minecraft.shops.offer.OfferType;
import nl.martijnmuijsers.minecraft.shops.offer.amount.FiniteOfferAmount;
import nl.martijnmuijsers.minecraft.shops.offer.amount.ItemAmountOffer;
import nl.martijnmuijsers.util.function.cached.CachedSupplier;
import nl.martijnmuijsers.util.function.cached.NotCachedException;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.item.ItemDescription;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public class ChooseOptionalOfferFiniteAmountAndPriceActivity extends ManageOptionalOfferActivity {
	
	public static final FiniteOfferAmount defaultAmount = FiniteOfferAmount.ONE;
	public static final Money defaultPrice = Money.ONE;
	
	private final ChooseOptionalOfferFiniteAmountAndPriceActivityCaller caller;
	
	private ItemDescription itemDescription;
	private OfferType offerType;
	private Supplier<FiniteOfferAmount> alreadyPresentAmountSupplier;
	private Supplier<Money> alreadyPresentMoneySupplier;
	private Supplier<? extends Optional<? extends ItemAmountOffer>> optionalOfferSupplier;
	protected FiniteOfferAmount amount;
	private FiniteOfferAmount maxAmount;
	private Money price;
	private ConfirmButtonLoreFunction confirmButtonLoreFunction;
	
	@Override
	public void baseSettingsOnOffer(Offer offer) {
		ItemAmountOffer itemAmountOffer = (ItemAmountOffer) offer;
		super.baseSettingsOnOffer(offer);
		setItemDescription(itemAmountOffer.getItemDescription());
		setOfferType(offer.getType());
		setAlreadyPresentAmountSupplier(itemAmountOffer.getAlreadyPresentAmountSupplier());
		setAlreadyPresentMoneySupplier(itemAmountOffer.getAlreadyPresentMoneySupplier());
		setAmount((FiniteOfferAmount) itemAmountOffer.getAmount());
		setPrice(offer.getPrice());
		super.baseSettingsOnOffer(offer);
	}
	
	protected class DefaultChooseFiniteAmountAndPriceInventoryActivityCaller extends DefaultManageOptionalOfferInventoryActivityCaller implements ChooseOptionalOfferFiniteAmountAndPriceInventoryActivityCaller {
		
		@Override
		public void chosen(@SuppressWarnings("hiding") FiniteOfferAmount amount, @SuppressWarnings("hiding") Money price) {
			// When called, the amount and price will be valid, as already verified by the calling ChooseFiniteAmountAndPriceInventory
			try {
				end();
			} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
			setAmount(amount);
			setPrice(price);
			getCaller().chosen(amount, price);
		}
		
		@Override
		public void wishesToEnterCustomAmount(@SuppressWarnings("hiding") FiniteOfferAmount maxAmount) {
			setMaxAmount(maxAmount);
			startSubActivity(subInputAmountActivitySupplier);
		}
		
		@Override
		public void wishesToEnterCustomPrice() {
			startSubActivity(subInputPriceActivitySupplier);
		}
		
	}
	
	@Getter
	protected final CachedSupplier<? extends ChooseOptionalOfferFiniteAmountAndPriceInventoryActivity> subOverviewActivitySupplier = new CachedSupplier<>(() -> {
		
		try {
			return new ChooseOptionalOfferFiniteAmountAndPriceInventoryActivity(getPlayer().getPlayer(), new DefaultChooseFiniteAmountAndPriceInventoryActivityCaller(), ChooseOptionalOfferFiniteAmountAndPriceActivity.this.getExitButton(), ChooseOptionalOfferFiniteAmountAndPriceActivity.this.getInventoryUpperTitle(), ChooseOptionalOfferFiniteAmountAndPriceActivity.this.amount, ChooseOptionalOfferFiniteAmountAndPriceActivity.this.price, ChooseOptionalOfferFiniteAmountAndPriceActivity.this.itemDescription, ChooseOptionalOfferFiniteAmountAndPriceActivity.this.offerType, ChooseOptionalOfferFiniteAmountAndPriceActivity.this.alreadyPresentAmountSupplier, ChooseOptionalOfferFiniteAmountAndPriceActivity.this.alreadyPresentMoneySupplier, ChooseOptionalOfferFiniteAmountAndPriceActivity.this.optionalOfferSupplier, ChooseOptionalOfferFiniteAmountAndPriceActivity.this.confirmButtonLoreFunction, ChooseOptionalOfferFiniteAmountAndPriceActivity.this.isCanShowUnlinkButton(), ChooseOptionalOfferFiniteAmountAndPriceActivity.this.isCanShowUnlinkAllButton(), ChooseOptionalOfferFiniteAmountAndPriceActivity.this.isCanShowRemoveButton());
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		return null;
		
	});
	
	@SuppressWarnings("hiding")
	protected final CachedSupplier<? extends InputFiniteAmountActivity> subInputAmountActivitySupplier = new CachedSupplier<>(() -> {
		
		try {
			Supplier<Optional<FiniteOfferAmount>> maxAmountSupplier = () -> Optional.ofNullable(ChooseOptionalOfferFiniteAmountAndPriceActivity.this.maxAmount);
			return new InputFiniteAmountActivity(getPlayer().getPlayer(), new InputFiniteAmountActivityCaller() {
				
				@Override
				public void amountInputted(FiniteOfferAmount amount) {
					setAmount(amount);
					startSubActivity(subOverviewActivitySupplier);
				}
				
				@Override
				public void cancelled() {
					startSubActivity(subOverviewActivitySupplier);
				}
				
				@Override
				public void walkedAway() {
					try {
						end();
					} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
					getCaller().walkedAwayWhileEnteringAmount();
				}
				
			}, maxAmountSupplier, () -> getPlayer().getOptionalPlayer().ifPresent(player -> Locale.sendInputAmount(player, maxAmountSupplier, "new amount")));
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		return null;
		
	});
	
	protected final CachedSupplier<? extends InputPriceActivity> subInputPriceActivitySupplier = new CachedSupplier<>(() -> {
		
		try {
			return new InputPriceActivity(getPlayer().getPlayer(), new InputPriceActivityCaller() {
				
				@Override
				public void priceInputted(@SuppressWarnings("hiding") Money price) {
					setPrice(price);
					startSubActivity(subOverviewActivitySupplier);
				}
				
				@Override
				public void cancelled() {
					startSubActivity(subOverviewActivitySupplier);
				}
				
				@Override
				public void walkedAway() {
					try {
						end();
					} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
					getCaller().walkedAwayWhileEnteringPrice();
				}
				
			});
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		return null;
		
	});
	
	public ChooseOptionalOfferFiniteAmountAndPriceActivity(Player player, ChooseOptionalOfferFiniteAmountAndPriceActivityCaller caller, Logger logger, ExitButton exitButton, Component inventoryUpperTitle, ItemAmountOffer offer, ConfirmButtonLoreFunction confirmButtonLoreFunction, boolean canShowUnlinkButton, boolean canShowUnlinkAllButton, boolean canShowRemoveButton) {
		this(player, caller, logger, exitButton, inventoryUpperTitle, (FiniteOfferAmount) offer.getAmount(), offer.getPrice(), offer.getItemDescription(), offer.getType(), offer.getAlreadyPresentAmountSupplier(), offer.getAlreadyPresentMoneySupplier(), () -> Optional.of(offer), confirmButtonLoreFunction, canShowUnlinkButton, canShowUnlinkAllButton, canShowRemoveButton);
	}
	
	public ChooseOptionalOfferFiniteAmountAndPriceActivity(Player player, ChooseOptionalOfferFiniteAmountAndPriceActivityCaller caller, Logger logger, ExitButton exitButton, Component inventoryUpperTitle, ItemDescription itemDescription, OfferType offerType, Supplier<FiniteOfferAmount> alreadyPresentAmountSupplier, Supplier<Money> alreadyPresentMoneySupplier, Supplier<Optional<? extends ItemAmountOffer>> optionalOfferSupplier, ConfirmButtonLoreFunction confirmButtonLoreFunction, boolean canShowUnlinkButton, boolean canShowUnlinkAllButton, boolean canShowRemoveButton) {
		this(player, caller, logger, exitButton, inventoryUpperTitle, defaultAmount, defaultPrice, itemDescription, offerType, alreadyPresentAmountSupplier, alreadyPresentMoneySupplier, optionalOfferSupplier, confirmButtonLoreFunction, canShowUnlinkButton, canShowUnlinkAllButton, canShowRemoveButton);
	}
	
	public ChooseOptionalOfferFiniteAmountAndPriceActivity(Player player, ChooseOptionalOfferFiniteAmountAndPriceActivityCaller caller, Logger logger, ExitButton exitButton, Component inventoryUpperTitle, FiniteOfferAmount initialAmount, Money initialPrice, ItemDescription itemDescription, OfferType offerType, Supplier<FiniteOfferAmount> alreadyPresentAmountSupplier, Supplier<Money> alreadyPresentMoneySupplier, Supplier<Optional<? extends ItemAmountOffer>> optionalOfferSupplier, ConfirmButtonLoreFunction confirmButtonLoreFunction, boolean canShowUnlinkButton, boolean canShowUnlinkAllButton, boolean canShowRemoveButton) {
		super(player, caller, logger, exitButton, inventoryUpperTitle, () -> optionalOfferSupplier.get(), canShowUnlinkButton, canShowUnlinkAllButton, canShowRemoveButton);
		this.caller = caller;
		this.amount = initialAmount;
		this.price = initialPrice;
		this.itemDescription = itemDescription;
		this.offerType = offerType;
		this.alreadyPresentAmountSupplier = alreadyPresentAmountSupplier;
		this.alreadyPresentMoneySupplier = alreadyPresentMoneySupplier;
		this.optionalOfferSupplier = optionalOfferSupplier;
		this.confirmButtonLoreFunction = confirmButtonLoreFunction;
	}
	
	public void setAmount(FiniteOfferAmount amount) {
		this.amount = amount;
		try {
			subOverviewActivitySupplier.getIfCached().setInitialAmount(amount);
		} catch (@SuppressWarnings("unused") NotCachedException e) {}
	}
	
	public void setMaxAmount(FiniteOfferAmount maxAmount) {
		this.maxAmount = maxAmount;
	}
	
	public void setPrice(Money price) {
		this.price = price;
		try {
			subOverviewActivitySupplier.getIfCached().setInitialPrice(price);
		} catch (@SuppressWarnings("unused") NotCachedException e) {}
	}
	
	public void setItemDescription(ItemDescription itemDescription) {
		this.itemDescription = itemDescription;
		try {
			subOverviewActivitySupplier.getIfCached().setItemDescription(itemDescription);
		} catch (@SuppressWarnings("unused") NotCachedException e) {}
	}
	
	public void setOfferType(OfferType offerType) {
		this.offerType = offerType;
		try {
			subOverviewActivitySupplier.getIfCached().setOfferType(offerType);
		} catch (@SuppressWarnings("unused") NotCachedException e) {}
	}
	
	public void setAlreadyPresentAmountSupplier(Supplier<FiniteOfferAmount> alreadyPresentAmountSupplier) {
		this.alreadyPresentAmountSupplier = alreadyPresentAmountSupplier;
		try {
			subOverviewActivitySupplier.getIfCached().setAlreadyPresentAmountSupplier(alreadyPresentAmountSupplier);
		} catch (@SuppressWarnings("unused") NotCachedException e) {}
	}
	
	public void setAlreadyPresentMoneySupplier(Supplier<Money> alreadyPresentMoneySupplier) {
		this.alreadyPresentMoneySupplier = alreadyPresentMoneySupplier;
		try {
			subOverviewActivitySupplier.getIfCached().setAlreadyPresentMoneySupplier(alreadyPresentMoneySupplier);
		} catch (@SuppressWarnings("unused") NotCachedException e) {}
	}
	
	@Override
	public void setOptionalOfferSupplier(Supplier<Optional<? extends Offer>> optionalOfferSupplier) {
		this.optionalOfferSupplier = () -> optionalOfferSupplier.get().map(offer -> (ItemAmountOffer) offer);
		try {
			subOverviewActivitySupplier.getIfCached().setOptionalOfferSupplier(optionalOfferSupplier);
		} catch (@SuppressWarnings("unused") NotCachedException e) {}
		super.setOptionalOfferSupplier(optionalOfferSupplier);
	}
	
}
