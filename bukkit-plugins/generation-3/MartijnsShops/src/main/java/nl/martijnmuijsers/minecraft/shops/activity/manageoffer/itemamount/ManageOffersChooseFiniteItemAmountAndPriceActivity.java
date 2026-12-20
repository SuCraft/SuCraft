package nl.martijnmuijsers.minecraft.shops.activity.manageoffer.itemamount;

import org.bukkit.entity.Player;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import nl.martijnmuijsers.minecraft.shops.activity.manageoffer.ManageOffersActivity;
import nl.martijnmuijsers.minecraft.shops.interfaceinventory.offer.itemamount.ChooseOptionalOfferFiniteAmountAndPriceInventory;
import nl.martijnmuijsers.minecraft.shops.offer.amount.ItemAmountOffer;
import nl.martijnmuijsers.util.function.cached.CachedSupplier;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public class ManageOffersChooseFiniteItemAmountAndPriceActivity extends ManageOffersActivity {
	
	private static final Component inventoriesUpperTitle = Component.text("Your offers");
	
	protected class DefaultManageOfferChooseFiniteItemAmountAndPriceActivityCaller extends DefaultManageOfferActivityCaller implements ExecutingManageOptionalOfferChooseFiniteAmountAndPriceActivityCaller {
		
		@Override
		public void validConfirmExecuted() {
			startSubActivity(getSubChooseOfferToManageActivitySupplier());
		}
		
		@Override
		public void invalidConfirmExecuted() {
			startSubActivity(getSubManageOfferActivitySupplier());
		}
		
		@Override
		public ItemAmountOffer getOffer() {
			return (ItemAmountOffer) ManageOffersChooseFiniteItemAmountAndPriceActivity.this.getChosenOfferToManage();
		}
		
		@Override
		public void walkedAwayWhileEnteringAmount() {
			// Since this is a remote activity, walking away has no effect now
		}
		
		@Override
		public void walkedAwayWhileEnteringPrice() {
			// Since this is a remote activity, walking away has no effect now
		}
		
	}
	
	@Getter
	private final CachedSupplier<? extends ManageFiniteItemAmountOfferChooseFiniteAmountAndPriceRemotelyActivity> subManageOfferActivitySupplier = new CachedSupplier<>(() -> {
		
		try {
			return new ManageFiniteItemAmountOfferChooseFiniteAmountAndPriceRemotelyActivity(getPlayer().getPlayer(), new DefaultManageOfferChooseFiniteItemAmountAndPriceActivityCaller(), ManageOffersChooseFiniteItemAmountAndPriceActivity.this.getLogger(), ExitButton.BACK, ManageOffersChooseFiniteItemAmountAndPriceActivity.inventoriesUpperTitle, (ItemAmountOffer) ManageOffersChooseFiniteItemAmountAndPriceActivity.this.getChosenOfferToManage(), ChooseOptionalOfferFiniteAmountAndPriceInventory.offerManagementConfirmButtonLoreFunction);
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		return null;
		
	});
	
	public ManageOffersChooseFiniteItemAmountAndPriceActivity(Player player) {
		super(player, inventoriesUpperTitle);
	}
	
}
