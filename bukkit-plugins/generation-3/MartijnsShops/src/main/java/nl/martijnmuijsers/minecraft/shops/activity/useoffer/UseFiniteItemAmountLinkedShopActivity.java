package nl.martijnmuijsers.minecraft.shops.activity.useoffer;

import org.bukkit.entity.Player;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import nl.martijnmuijsers.minecraft.shops.economy.Money;
import nl.martijnmuijsers.minecraft.shops.linkedshop.LinkedShop;
import nl.martijnmuijsers.minecraft.shops.linkedshop.blockshop.BlockShop;
import nl.martijnmuijsers.minecraft.shops.linkedshop.blockshop.BlockShopManager;
import nl.martijnmuijsers.minecraft.shops.locale.Locale;
import nl.martijnmuijsers.minecraft.shops.main.MartijnsShopsPlugin;
import nl.martijnmuijsers.minecraft.shops.offer.amount.ItemAmountOffer;
import nl.martijnmuijsers.minecraft.shops.offer.amount.OfferAmount;
import nl.martijnmuijsers.minecraft.shops.player.settings.PlayerSettingsManager;
import nl.martijnmuijsers.minecraft.shops.util.sound.MartijnsShopsSound;
import nl.martijnmuijsers.util.function.cached.CachedSupplier;
import nl.martijnmuijsers.util.minecraft.activity.Activity;
import nl.martijnmuijsers.util.minecraft.activity.abstr.FinishableCompositeActivity;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerNameUnknownException;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public class UseFiniteItemAmountLinkedShopActivity extends FinishableCompositeActivity {
	
	private final Logger logger;
	
	private Component inventoriesUpperTitle;
	//(or custom name for donators: TODO)
	private LinkedShop linkedShop;
	
	private final CachedSupplier<? extends UseFiniteItemAmountOfferActivity> subUseOfferActivitySupplier = new CachedSupplier<>(() -> {
		
		try {
			return new UseFiniteItemAmountOfferActivity(getPlayer().getPlayer(), new UseLinkedShopUseFiniteItemAmountOfferActivityCaller() {
				
				@Override
				public void useExecuted(Money price, OfferAmount amount) {}
				
				@Override
				public LinkedShop getLinkedShop() {
					return UseFiniteItemAmountLinkedShopActivity.this.getLinkedShop();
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
						Locale.sendShopUseCancelledWalkedAway(getPlayer().getPlayer());
					} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
					playerClose();
				}
				
				@Override
				public void forceUnlinkChosen() {
					if (!getOffer().exists()) {
						return;
					}
					try {
						switch (getLinkedShop().getLinkedType()) {
						case BLOCK:
							BlockShopManager.instance().removeBlockShopByPlayer((BlockShop) getLinkedShop(), getPlayer().getPlayer());
							break;
						}
					} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
				}
				
			}, UseFiniteItemAmountLinkedShopActivity.this.getLogger(), ExitButton.MINIMIZE, UseFiniteItemAmountLinkedShopActivity.this.inventoriesUpperTitle, (ItemAmountOffer) UseFiniteItemAmountLinkedShopActivity.this.linkedShop.getOffer());
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {
			return null;
		}
		
	});
	
	/**
	 * Make sure to only use this for linked shops which have verified finite item amount offers
	 */
	public UseFiniteItemAmountLinkedShopActivity(Player player, LinkedShop linkedShop) {
		super(player);
		this.logger = new Logger(MartijnsShopsPlugin.instance(), "Linked shop use activity");
		this.linkedShop = linkedShop;
		try {
			String ownerName = PlayerSettingsManager.instance().getPlayerLastLoginNameOrOfflinePlayerName(linkedShop.getOffer().getOwner());
			String possessive = ownerName;
			if (ownerName.toLowerCase().trim().endsWith("s")) {
				possessive += "'";
			} else {
				possessive += "'s";
			}
			this.inventoriesUpperTitle = Component.text(possessive + " shop");
		} catch (@SuppressWarnings("unused") PlayerNameUnknownException e) {
			this.inventoriesUpperTitle = Component.text("Shop " + linkedShop.getOffer().getId().toHashtagString());
		}
	}
	
	@Override
	public CachedSupplier<? extends Activity> getInitialActivity() {
		return subUseOfferActivitySupplier;
	}
	
	public void playerClose() {
		try {
			MartijnsShopsSound.CLOSE_USE_LINKED_SHOP.play(getPlayer().getPlayer());
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		try {
			end();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
	}
	
	@Override
	public void start() {
		super.start();
		try {
			MartijnsShopsSound.OPEN_USE_LINKED_SHOP.play(getPlayer().getPlayer());
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
	}
	
}
