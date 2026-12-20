package nl.martijnmuijsers.minecraft.shops.activity.manageoffer.itemamount;

import org.bukkit.entity.Player;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import nl.martijnmuijsers.minecraft.shops.activity.sub.ChooseOptionalOfferFiniteAmountAndPriceActivity;
import nl.martijnmuijsers.minecraft.shops.interfaceinventory.offer.itemamount.ChooseOptionalOfferFiniteAmountAndPriceInventory;
import nl.martijnmuijsers.minecraft.shops.linkedshop.LinkedShop;
import nl.martijnmuijsers.minecraft.shops.locale.Locale;
import nl.martijnmuijsers.minecraft.shops.main.MartijnsShopsPlugin;
import nl.martijnmuijsers.minecraft.shops.offer.amount.ItemAmountOffer;
import nl.martijnmuijsers.minecraft.shops.util.sound.MartijnsShopsSound;
import nl.martijnmuijsers.util.function.cached.CachedSupplier;
import nl.martijnmuijsers.util.minecraft.activity.Activity;
import nl.martijnmuijsers.util.minecraft.activity.abstr.FinishableCompositeActivity;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public class ManageFiniteItemAmountLinkedShopChooseFiniteAmountAndPriceActivity extends FinishableCompositeActivity {
	
	private final Logger logger;
	
	private Component inventoriesUpperTitle = Component.text("Manage shop");
	private LinkedShop linkedShop;
	
	private final CachedSupplier<? extends ChooseOptionalOfferFiniteAmountAndPriceActivity> subManageOfferActivitySupplier = new CachedSupplier<>(() -> {
		
		try {
			return new ChooseOptionalOfferFiniteAmountAndPriceActivity(getPlayer().getPlayer(), new ExecutingManageLinkedShopChooseFiniteAmountAndPriceActivityCaller() {
				
				@Override
				public void unlinkAllExecuted() {
					playerClose();
				}
				
				@Override
				public void removeExecuted() {
					playerClose();
				}
				
				@Override
				public void validConfirmExecuted() {
					playerClose();
				}
				
				@Override
				public void invalidConfirmExecuted() {
					startSubActivity(getSubManageOfferActivitySupplier());
				}
				
				@Override
				public void unlinkExecuted() {
					playerClose();
				}
				
				@Override
				public PlayerIdentifier getPlayerIdentifier() {
					return ManageFiniteItemAmountLinkedShopChooseFiniteAmountAndPriceActivity.this.getPlayer();
				}
				
				@Override
				public LinkedShop getLinkedShop() {
					return ManageFiniteItemAmountLinkedShopChooseFiniteAmountAndPriceActivity.this.getLinkedShop();
				}
				
				@Override
				public void exitButtonClicked() {
					escapeKeyPressed();
				}
				
				@Override
				public void escapeKeyPressed() {
					playerClose();
				}
				
				@Override
				public void offerWasRemovedInMeantime() {
					exitButtonClicked();
				}
				
				@Override
				public void walkedAwayWhileEnteringAmount() {
					try {
						Locale.sendShopManageCancelledWalkedAway(getPlayer().getPlayer());
					} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
					playerClose();
				}
				
				@Override
				public void walkedAwayWhileEnteringPrice() {
					walkedAwayWhileEnteringAmount();
				}
				
			}, ManageFiniteItemAmountLinkedShopChooseFiniteAmountAndPriceActivity.this.getLogger(), ExitButton.MINIMIZE, ManageFiniteItemAmountLinkedShopChooseFiniteAmountAndPriceActivity.this.inventoriesUpperTitle, (ItemAmountOffer) ManageFiniteItemAmountLinkedShopChooseFiniteAmountAndPriceActivity.this.linkedShop.getOffer(), ChooseOptionalOfferFiniteAmountAndPriceInventory.offerManagementConfirmButtonLoreFunction, true, true, true);
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {
			return null;
		}
		
	});
	
	/**
	 * Make sure to only use this for linked shops which have verified finite item amount offers
	 */
	public ManageFiniteItemAmountLinkedShopChooseFiniteAmountAndPriceActivity(Player player, LinkedShop linkedShop) {
		super(player);
		this.logger = new Logger(MartijnsShopsPlugin.instance(), "Linked shop management activity");
		//this.inventoriesUpperTitle = "Shop " + linkedShop.getOffer().getId().toHashtagString();
		this.linkedShop = linkedShop;
	}
	
	@Override
	public CachedSupplier<? extends Activity> getInitialActivity() {
		return subManageOfferActivitySupplier;
	}
	
	public void playerClose() {
		try {
			end();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
	}
	
	@Override
	public void start() {
		super.start();
		try {
			MartijnsShopsSound.OPEN_MANAGE_LINKED_SHOP.play(getPlayer().getPlayer());
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
	}
	
}
