package nl.martijnmuijsers.minecraft.shops.activity.manageoffer.linkedshops;

import org.bukkit.entity.Player;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import nl.martijnmuijsers.minecraft.shops.activity.manageoffer.ManageOffersActivity;
import nl.martijnmuijsers.minecraft.shops.linkedshop.LinkedShop;
import nl.martijnmuijsers.minecraft.shops.offer.Offer;
import nl.martijnmuijsers.util.function.cached.CachedSupplier;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public class ManageOffersLinkedShopsActivity extends ManageOffersActivity {
	
	private static final Component inventoriesUpperTitle = Component.text("Your shops");
	
	protected class DefaultManageOfferLinkedShopsActivityCaller extends DefaultManageOfferActivityCaller implements ExecutingManageOfferLinkedShopsActivityCaller {
		
		@Override
		public void specificUnlinkExecuted(LinkedShop linkedShop) {
			startSubActivity(getSubManageOfferActivitySupplier());
			/*if (!linkedShop.getOffer().getLinkedShops().isEmpty()) {
				startSubActivity(subManageOfferActivitySupplier);
				return;
			}
			startSubActivity(subChooseOfferToManageActivitySupplier);*/
		}
		
		@Override
		public Offer getOffer() {
			return ManageOffersLinkedShopsActivity.this.getChosenOfferToManage();
		}
		
	}
	
	@Getter
	private final CachedSupplier<? extends ManageOfferLinkedShopsActivity> subManageOfferActivitySupplier = new CachedSupplier<>(() -> {
		try {
			return new ManageOfferLinkedShopsActivity(getPlayer().getPlayer(), new DefaultManageOfferLinkedShopsActivityCaller(), ManageOffersLinkedShopsActivity.this.getLogger(), ExitButton.BACK, ManageOffersLinkedShopsActivity.inventoriesUpperTitle, ManageOffersLinkedShopsActivity.this.getChosenOfferToManage(), false, true, true);
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		return null;
		
	});
	
	public ManageOffersLinkedShopsActivity(Player player) {
		super(player, inventoriesUpperTitle);
	}
	
}
