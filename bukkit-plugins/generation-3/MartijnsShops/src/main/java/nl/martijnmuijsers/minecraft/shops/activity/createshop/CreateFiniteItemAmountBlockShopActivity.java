package nl.martijnmuijsers.minecraft.shops.activity.createshop;

import java.util.Optional;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import lombok.Getter;
import lombok.experimental.Accessors;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import nl.martijnmuijsers.minecraft.shops.activity.sub.ChooseOptionalOfferFiniteAmountAndPriceActivity;
import nl.martijnmuijsers.minecraft.shops.activity.sub.ChooseOptionalOfferFiniteAmountAndPriceActivityCaller;
import nl.martijnmuijsers.minecraft.shops.activity.sub.OwnOrOtherOfferSelectionActivity;
import nl.martijnmuijsers.minecraft.shops.activity.sub.OwnOrOtherOfferSelectionActivityCaller;
import nl.martijnmuijsers.minecraft.shops.activity.sub.inventory.ChooseOfferTypeActivity;
import nl.martijnmuijsers.minecraft.shops.activity.sub.inventory.ChooseOfferTypeActivityCaller;
import nl.martijnmuijsers.minecraft.shops.economy.Money;
import nl.martijnmuijsers.minecraft.shops.interfaceinventory.offer.itemamount.ChooseOptionalOfferFiniteAmountAndPriceInventory;
import nl.martijnmuijsers.minecraft.shops.linkedshop.blockshop.BlockShopManager;
import nl.martijnmuijsers.minecraft.shops.locale.Locale;
import nl.martijnmuijsers.minecraft.shops.offer.ItemOffer;
import nl.martijnmuijsers.minecraft.shops.offer.Offer;
import nl.martijnmuijsers.minecraft.shops.offer.OfferManager;
import nl.martijnmuijsers.minecraft.shops.offer.OfferType;
import nl.martijnmuijsers.minecraft.shops.offer.amount.FiniteOfferAmount;
import nl.martijnmuijsers.minecraft.shops.offer.amount.OfferAmount;
import nl.martijnmuijsers.minecraft.shops.player.permission.MartijnsShopsPermission;
import nl.martijnmuijsers.minecraft.shops.util.item.OfficialItemStackList;
import nl.martijnmuijsers.util.function.cached.CachedSupplier;
import nl.martijnmuijsers.util.function.cached.NotCachedException;
import nl.martijnmuijsers.util.minecraft.activity.Activity;
import nl.martijnmuijsers.util.minecraft.activity.abstr.FinishableCompositeActivity;
import nl.martijnmuijsers.util.minecraft.activity.abstr.inventory.ItemStackSelectionActivity;
import nl.martijnmuijsers.util.minecraft.activity.abstr.inventory.ItemStackSelectionActivityCaller;
import nl.martijnmuijsers.util.minecraft.block.BlockCoordinates;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.item.ItemDescription;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public class CreateFiniteItemAmountBlockShopActivity extends FinishableCompositeActivity {
	
	private final Logger logger;
	
	private static final Component inventoriesUpperTitle = Component.text("Create a shop");
	
	private final BlockCoordinates blockCoordinates;
	@Accessors(fluent = true)
	private final boolean wasStartedBySneaking;
	private OfferType chosenOfferType;
	private ItemDescription selectedItemToTrade;
	private OfferAmount chosenAmount;
	private Money chosenPrice;
	private Offer chosenOfferToLink;
	
	private final CachedSupplier<? extends ChooseOfferTypeActivity> subChooseOfferTypeActivity = new CachedSupplier<>(() -> {
		
		try {
			return new ChooseOfferTypeActivity(getPlayer().getPlayer(), new ChooseOfferTypeActivityCaller() {
				
				@Override
				public void chosen(OfferType type) {
					setChosenOfferType(type);
					startSubActivity(getSubChooseItemToTradeActivitySupplier());
				}
				
				@Override
				public void exitButtonClicked() {
					escapeKeyPressed();
				}
				
				@Override
				public void escapeKeyPressed() {
					playerCancel();
				}
				
				@Override
				public void linkChosen() {
					startSubActivity(getSubChooseOfferToLinkActivitySupplier());
				}
				
				@Override
				public void itemStackFromLowerSelected(ItemStack itemStack) {
					if (OfferManager.canItemStackBeTraded(itemStack)) {
						setChosenOfferType(OfferType.SELL);
						setSelectedItemToTrade(ItemDescription.getByItemStack(itemStack));
						setChosenAmount(ChooseOptionalOfferFiniteAmountAndPriceActivity.defaultAmount);
						setChosenPrice(ChooseOptionalOfferFiniteAmountAndPriceActivity.defaultPrice);
						startSubActivity(getSubChooseOfferAmountAndPriceActivitySupplier());
					} else {
						try {
							Locale.sendItemStackCanNotBeTraded(getPlayer().getPlayer(), itemStack);
						} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
						startSubActivity(getSubChooseOfferTypeActivity());
					}
				}
				
			}, ExitButton.MINIMIZE, CreateFiniteItemAmountBlockShopActivity.inventoriesUpperTitle);
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		return null;
		
	});
	
	private final CachedSupplier<? extends ItemStackSelectionActivity> subChooseItemToTradeActivitySupplier = new CachedSupplier<>(() -> {
		
		try {
			return new ItemStackSelectionActivity(getPlayer().getPlayer(), new ItemStackSelectionActivityCaller() {
				
				@Override
				public void selected(ItemStack itemStack, int pageLookingAt, boolean wasFromInventory, ClickType clickType, boolean mayBeDoubleClick) {
					if (OfferManager.canItemStackBeTraded(itemStack)) {
						setSelectedItemToTrade(ItemDescription.getByItemStack(itemStack));
						startSubActivity(getSubChooseOfferAmountAndPriceActivitySupplier());
					} else {
						try {
							Locale.sendItemStackCanNotBeTraded(getPlayer().getPlayer(), itemStack);
						} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
						startSubActivity(getSubChooseItemToTradeActivitySupplier());
					}
				}
				
				@Override
				public void exitButtonClicked() {
					startSubActivity(getSubChooseOfferTypeActivity());
				}
				
				@Override
				public void escapeKeyPressed() {
					playerCancel();
				}
				
			}, ExitButton.BACK, CreateFiniteItemAmountBlockShopActivity.inventoriesUpperTitle, () -> OfficialItemStackList.getWithoutDatalessAndNonAlwaysListedAndNonTradable(), true, true);
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		return null;
		
	});
	
	private final CachedSupplier<? extends ChooseOptionalOfferFiniteAmountAndPriceActivity> subChooseOfferAmountAndPriceActivitySupplier = new CachedSupplier<>(() -> {
		
		try {
			return new ChooseOptionalOfferFiniteAmountAndPriceActivity(getPlayer().getPlayer(), new ChooseOptionalOfferFiniteAmountAndPriceActivityCaller() {
				
				@SuppressWarnings("deprecation")
				@Override
				public void chosen(FiniteOfferAmount amount, Money price) {
					// The (not block shop specific) management variant of this is implemented in ManageFiniteItemAmountOfferActivityCaller.chosen
					// When called, the amount and price will be valid, as already verified by the calling ChooseFiniteAmountAndPriceInventory
					setChosenAmount(amount);
					setChosenPrice(price);
					if (!getBlockCoordinates().isChunkLoaded() || !getPlayer().getOptionalPlayer().map(player -> BlockShopManager.hasPermissionToCreateBlockShop(player, getBlockCoordinates().getBlockIfChunkIsLoaded().get())).orElse(false) || !BlockShopManager.isValidMaterial(getBlockCoordinates().getBlockIfChunkIsLoaded().get()) || !BlockShopManager.isEmptyAbove(getBlockCoordinates().getBlock().get())) {
						try {
							Locale.sendShopBlockChangedInvalid(getPlayer().getPlayer());
							startSubActivity(getSubChooseOfferAmountAndPriceActivitySupplier());
						} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
					} else {
						try {
							// Not sending link message now (since offers have to be created with a linked shop now anyway)
							switch (getChosenOfferType()) {
							case BUY:
								BlockShopManager.instance().createBuyOfferWithBlockShopAtBlockByPlayer(getPlayer().getPlayer(), getBlockCoordinates(), getSelectedItemToTrade(), getChosenAmount(), getChosenPrice(), true, false);
								break;
							case SELL:
								BlockShopManager.instance().createSellOfferWithBlockShopAtBlockByPlayer(getPlayer().getPlayer(), getBlockCoordinates(), getSelectedItemToTrade(), getChosenAmount(), getChosenPrice(), true, false);
								break;
							}
						} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
						try {
							end();
						} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
					}
				}
				
				@Override
				public void exitButtonClicked() {
					startSubActivity(getSubChooseItemToTradeActivitySupplier());
				}
				
				@Override
				public void escapeKeyPressed() {
					playerCancel();
				}
				
				@Override
				public void unlinkChosen() {}
				
				@Override
				public void unlinkAllChosen() {}
				
				@Override
				public void removeChosen() {}
				
				@Override
				public void offerWasRemovedInMeantime() {}
				
				@Override
				public void walkedAwayWhileEnteringAmount() {
					playerCancel();
				}
				
				@Override
				public void walkedAwayWhileEnteringPrice() {
					playerCancel();
				}
				
			}, CreateFiniteItemAmountBlockShopActivity.this.getLogger(), ExitButton.CANCEL, CreateFiniteItemAmountBlockShopActivity.inventoriesUpperTitle, CreateFiniteItemAmountBlockShopActivity.this.selectedItemToTrade, CreateFiniteItemAmountBlockShopActivity.this.chosenOfferType, () -> FiniteOfferAmount.ZERO, () -> Money.ZERO, () -> Optional.empty(), ChooseOptionalOfferFiniteAmountAndPriceInventory.offerCreationConfirmButtonLoreFunction, false, false, false);
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		return null;
		
	});
	
	private final CachedSupplier<? extends OwnOrOtherOfferSelectionActivity> subChooseOfferToLinkActivitySupplier = new CachedSupplier<>(() -> {
		try {
			return new OwnOrOtherOfferSelectionActivity(getPlayer().getPlayer(), new OwnOrOtherOfferSelectionActivityCaller() {
				
				@SuppressWarnings("deprecation")
				@Override
				public void selected(Offer offer, boolean selectedFromListOfOwnOffers, int offerIndex, int pageLookingAt, ClickType clickType, boolean mayBeDoubleClick) {
					setChosenOfferToLink(offer);
					if (!getBlockCoordinates().isChunkLoaded() || !getPlayer().getOptionalPlayer().map(player -> BlockShopManager.hasPermissionToCreateBlockShop(player, getBlockCoordinates().getBlockIfChunkIsLoaded().get())).orElse(false) || !BlockShopManager.isValidMaterial(getBlockCoordinates().getBlock().get()) || !BlockShopManager.isEmptyAbove(getBlockCoordinates().getBlock().get())) {
						try {
							Locale.sendShopBlockChangedInvalid(CreateFiniteItemAmountBlockShopActivity.this.getPlayer().getPlayer());
							startSubActivity(getSubChooseOfferToLinkActivitySupplier());
						} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
					} else {
						try {
							BlockShopManager.instance().linkOfferToBlockByPlayer(CreateFiniteItemAmountBlockShopActivity.this.getPlayer().getPlayer(), getBlockCoordinates(), (ItemOffer) getChosenOfferToLink());
						} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
						try {
							CreateFiniteItemAmountBlockShopActivity.this.end();
						} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
					}
				}
				
				@Override
				public void exitButtonClicked() {
					startSubActivity(getSubChooseOfferTypeActivity());
				}
				
				@Override
				public void escapeKeyPressed() {
					playerCancel();
				}
				
			}, CreateFiniteItemAmountBlockShopActivity.this.getLogger(), ExitButton.BACK, inventoriesUpperTitle, true, MartijnsShopsPermission.LINK_OTHERS.has(getPlayer()),
					Component.text("See all").color(NamedTextColor.GREEN).decorate(TextDecoration.BOLD),
//					FormattingUtils.formatMiniMessageWithDefinitions("<green><bold>See all</bold></green>"),
					new Component[] {Component.text("Link any offer as Moderator").color(NamedTextColor.GRAY)},
//					new Component[] {FormattingUtils.formatMiniMessageWithDefinitions("<gray>Link any offer as Moderator</gray>")},
					Component.text("See only yours").color(NamedTextColor.GREEN).decorate(TextDecoration.BOLD),
//					FormattingUtils.formatMiniMessageWithDefinitions("<green><bold>See only yours</bold></green>"),
					new Component[] {Component.text("Link one of your own offers").color(NamedTextColor.GRAY)}
//					new Component[] {FormattingUtils.formatMiniMessageWithDefinitions("<gray>Link one of your own offers</gray>")}
			);
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {
			return null;
		}
		
	});
	
	public CreateFiniteItemAmountBlockShopActivity(Player player, BlockCoordinates blockCoordinates, boolean wasStartedBySneaking) {
		super(player);
		this.logger = new Logger(BlockShopManager.logger, "Creation activity");
		this.blockCoordinates = blockCoordinates;
		this.wasStartedBySneaking = wasStartedBySneaking;
	}
	
	@Override
	public CachedSupplier<? extends Activity> getInitialActivity() {
		return subChooseOfferTypeActivity;
	}
	
	public void playerCancel() {
		try {
			Locale.sendShopCreationCancelled(getPlayer().getPlayer(), wasStartedBySneaking);
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		try {
			end();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
	}
	
	public void setChosenOfferType(OfferType chosenOfferType) {
		this.chosenOfferType = chosenOfferType;
		try {
			subChooseOfferAmountAndPriceActivitySupplier.getIfCached().setOfferType(chosenOfferType);
		} catch (@SuppressWarnings("unused") NotCachedException e) {}
	}
	
	public void setSelectedItemToTrade(ItemDescription selectedItemToTrade) {
		this.selectedItemToTrade = selectedItemToTrade;
		try {
			subChooseOfferAmountAndPriceActivitySupplier.getIfCached().setItemDescription(selectedItemToTrade);
		} catch (@SuppressWarnings("unused") NotCachedException e) {}
	}
	
	public void setChosenAmount(FiniteOfferAmount chosenAmount) {
		this.chosenAmount = chosenAmount;
		try {
			subChooseOfferAmountAndPriceActivitySupplier.getIfCached().setAmount(chosenAmount);
		} catch (@SuppressWarnings("unused") NotCachedException e) {}
	}
	
	public void setChosenPrice(Money chosenPrice) {
		this.chosenPrice = chosenPrice;
		try {
			subChooseOfferAmountAndPriceActivitySupplier.getIfCached().setPrice(chosenPrice);
		} catch (@SuppressWarnings("unused") NotCachedException e) {}
	}
	
	public void setChosenOfferToLink(Offer chosenOfferToLink) {
		this.chosenOfferToLink = chosenOfferToLink;
	}
	
}
