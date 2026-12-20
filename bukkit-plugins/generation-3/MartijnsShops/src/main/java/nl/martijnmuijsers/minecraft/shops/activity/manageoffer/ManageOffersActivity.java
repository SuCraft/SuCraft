package nl.martijnmuijsers.minecraft.shops.activity.manageoffer;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import nl.martijnmuijsers.minecraft.shops.activity.sub.ManageOptionalOfferActivity;
import nl.martijnmuijsers.minecraft.shops.activity.sub.OwnOrOtherOfferSelectionActivity;
import nl.martijnmuijsers.minecraft.shops.activity.sub.OwnOrOtherOfferSelectionActivityCaller;
import nl.martijnmuijsers.minecraft.shops.main.MartijnsShopsPlugin;
import nl.martijnmuijsers.minecraft.shops.offer.Offer;
import nl.martijnmuijsers.minecraft.shops.offer.amount.ItemAmountOffer;
import nl.martijnmuijsers.minecraft.shops.player.permission.MartijnsShopsPermission;
import nl.martijnmuijsers.util.function.cached.CachedSupplier;
import nl.martijnmuijsers.util.function.cached.NotCachedException;
import nl.martijnmuijsers.util.minecraft.activity.Activity;
import nl.martijnmuijsers.util.minecraft.activity.abstr.FinishableCompositeActivity;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public abstract class ManageOffersActivity extends FinishableCompositeActivity {
	
	private final Logger logger;
	
	private Component inventoriesUpperTitle;
	
	private Offer chosenOfferToManage;
	
	private final CachedSupplier<? extends OwnOrOtherOfferSelectionActivity> subChooseOfferToManageActivitySupplier = new CachedSupplier<>(() -> {
		
		try {
			return new OwnOrOtherOfferSelectionActivity(getPlayer().getPlayer(), new OwnOrOtherOfferSelectionActivityCaller() {
				
				@Override
				public void selected(Offer offer, boolean selectedFromListOfOwnOffers, int offerIndex, int pageLookingAt, ClickType clickType, boolean mayBeDoubleClick) {
					if (offer instanceof ItemAmountOffer) {
						setChosenOfferToManage(offer);
						startSubActivity(getSubManageOfferActivitySupplier());
					}
				}
				
				@Override
				public void exitButtonClicked() {
					escapeKeyPressed();
				}
				
				@Override
				public void escapeKeyPressed() {
					playerClose();
				}
				
			}, ManageOffersActivity.this.getLogger(), ExitButton.MINIMIZE, ManageOffersActivity.this.inventoriesUpperTitle, true, MartijnsShopsPermission.MANAGE_OTHERS.has(getPlayer()),
					Component.text("See all").color(NamedTextColor.GREEN).decorate(TextDecoration.BOLD),
//					FormattingUtils.formatMiniMessageWithDefinitions("<green><bold>See all</bold></green>"),
					new Component[] {Component.text("Manage any offer as Moderator").color(NamedTextColor.GRAY)},
//					new Component[] {FormattingUtils.formatMiniMessageWithDefinitions("<gray>Manage any offer as Moderator</gray>")},
					Component.text("See only yours").color(NamedTextColor.GREEN).decorate(TextDecoration.BOLD),
//					FormattingUtils.formatMiniMessageWithDefinitions("<green><bold>See only yours</bold></green"),
					new Component[] {Component.text("Manage one of your own offers").color(NamedTextColor.GRAY)}
//					new Component[] {FormattingUtils.formatMiniMessageWithDefinitions("<gray>Manage one of your own offers</gray>")}
			);
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		return null;
		
	});
	
	public class DefaultManageOfferActivityCaller implements ExecutingManageOptionalOfferActivityCaller {
		
		@Override
		public boolean isManagedViaLinkedShop() {
			return false;
		}
		
		@Override
		public void unlinkAllExecuted() {
			startSubActivity(getSubManageOfferActivitySupplier());
		}
		
		@Override
		public void removeExecuted() {
			startSubActivity(getSubChooseOfferToManageActivitySupplier());
		}
		
		@Override
		public Offer getOffer() {
			return ManageOffersActivity.this.getChosenOfferToManage();
		}
		
		@Override
		public PlayerIdentifier getPlayerIdentifier() {
			return ManageOffersActivity.this.getPlayer();
		}
		
		@Override
		public void exitButtonClicked() {
			startSubActivity(getSubChooseOfferToManageActivitySupplier());
		}
		
		@Override
		public void escapeKeyPressed() {
			playerClose();
		}
		
		@Override
		public void offerWasRemovedInMeantime() {
			exitButtonClicked();
		}
		
	}
	
	protected abstract CachedSupplier<? extends ManageOptionalOfferActivity> getSubManageOfferActivitySupplier();
	
	public ManageOffersActivity(Player player, Component inventoriesUpperTitle) {
		super(player);
		this.logger = new Logger(MartijnsShopsPlugin.instance(), "Player offers management activity");
		this.inventoriesUpperTitle = inventoriesUpperTitle;
	}
	
	@Override
	public CachedSupplier<? extends Activity> getInitialActivity() {
		return subChooseOfferToManageActivitySupplier;
	}
	
	public void playerClose() {
		try {
			end();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
	}
	
	public void setChosenOfferToManage(Offer chosenOfferToManage) {
		this.chosenOfferToManage = chosenOfferToManage;
		try {
			getSubManageOfferActivitySupplier().getIfCached().baseSettingsOnOffer(chosenOfferToManage);
		} catch (@SuppressWarnings("unused") NotCachedException e) {}
	}
	
}
