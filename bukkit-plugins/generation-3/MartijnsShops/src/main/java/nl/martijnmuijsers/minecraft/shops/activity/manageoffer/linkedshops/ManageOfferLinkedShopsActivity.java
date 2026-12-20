package nl.martijnmuijsers.minecraft.shops.activity.manageoffer.linkedshops;

import java.util.Optional;
import java.util.function.Supplier;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import nl.martijnmuijsers.minecraft.shops.activity.sub.ManageOptionalOfferActivity;
import nl.martijnmuijsers.minecraft.shops.activity.sub.inventory.ManageOfferLinkedShopsInventoryActivity;
import nl.martijnmuijsers.minecraft.shops.activity.sub.inventory.ManageOfferLinkedShopsInventoryActivityCaller;
import nl.martijnmuijsers.minecraft.shops.economy.Money;
import nl.martijnmuijsers.minecraft.shops.interfaceinventory.offer.linkedshops.ManageOfferLinkedShopsInventory;
import nl.martijnmuijsers.minecraft.shops.linkedshop.LinkedShop;
import nl.martijnmuijsers.minecraft.shops.offer.Offer;
import nl.martijnmuijsers.minecraft.shops.offer.amount.FiniteOfferAmount;
import nl.martijnmuijsers.util.function.cached.CachedSupplier;
import nl.martijnmuijsers.util.function.cached.NotCachedException;
import nl.martijnmuijsers.util.minecraft.activity.sub.inventory.YesOrNoActivity;
import nl.martijnmuijsers.util.minecraft.activity.sub.inventory.YesOrNoActivityCaller;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.item.ItemStackBuilder;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public class ManageOfferLinkedShopsActivity extends ManageOptionalOfferActivity {
	
	public static final FiniteOfferAmount defaultAmount = FiniteOfferAmount.ONE;
	public static final Money defaultPrice = Money.ONE;
	
	private final ManageOfferLinkedShopsActivityCaller caller;
	
	private Supplier<? extends Offer> offerSupplier;
	
	LinkedShop chosenLinkedShopToUnlink = null;
	
	@Override
	public void baseSettingsOnOffer(Offer offer) {
		super.baseSettingsOnOffer(offer);
	}
	
	protected class DefaultManageOfferLinkedShopsInventoryActivityCaller extends DefaultManageOptionalOfferInventoryActivityCaller implements ManageOfferLinkedShopsInventoryActivityCaller {
		
		@Override
		public void specificUnlinkChosen(LinkedShop linkedShop) {
			/*try {
				end();
			} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
			getCaller().specificUnlinkChosen(linkedShop);*/
			ManageOfferLinkedShopsActivity.this.chosenLinkedShopToUnlink = linkedShop;
			startSubActivity(subConfirmUnlinkSpecificActivitySupplier);
		}
		
	}
	
	@Getter
	protected final CachedSupplier<? extends ManageOfferLinkedShopsInventoryActivity> subOverviewActivitySupplier = new CachedSupplier<>(() -> {
		
		try {
			return new ManageOfferLinkedShopsInventoryActivity(getPlayer().getPlayer(), new DefaultManageOfferLinkedShopsInventoryActivityCaller(), ManageOfferLinkedShopsActivity.this.getExitButton(), ManageOfferLinkedShopsActivity.this.getInventoryUpperTitle(), ManageOfferLinkedShopsActivity.this.offerSupplier, ManageOfferLinkedShopsActivity.this.isCanShowUnlinkButton(), ManageOfferLinkedShopsActivity.this.isCanShowUnlinkAllButton(), ManageOfferLinkedShopsActivity.this.isCanShowRemoveButton());
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		return null;
		
	});
	
	protected final CachedSupplier<? extends YesOrNoActivity> subConfirmUnlinkSpecificActivitySupplier = new CachedSupplier<>(() -> {
		
		try {
			return new YesOrNoActivity(getPlayer().getPlayer(), new YesOrNoActivityCaller() {
				
				@Override
				public void exitButtonClicked() {
					noChosen();
				}
				
				@Override
				public void escapeKeyPressed() {
					try {
						end();
					} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
					getCaller().escapeKeyPressed();
				}
				
				@Override
				public void yesChosen() {
					try {
						end();
					} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
					getCaller().specificUnlinkChosen(ManageOfferLinkedShopsActivity.this.chosenLinkedShopToUnlink);
				}
				
				@Override
				public void noChosen() {
					startSubActivity(getSubOverviewActivitySupplier());
				}
				
			}, ExitButton.BACK, ManageOfferLinkedShopsActivity.this.getInventoryUpperTitle(), ManageOfferLinkedShopsActivity.this::getConfirmUnlinkSpecificQuestionItemStack);
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		return null;
		
	});
	
	protected ItemStack getConfirmUnlinkSpecificQuestionItemStack() {
		try {
			ItemStack itemizedLinkedShop = ManageOfferLinkedShopsInventory.itemizeLinkedShop(chosenLinkedShopToUnlink, getPlayer().getPlayer(), false);
			// This still calls them 'blocks' instead of 'linked shops' for easier understanding now
			return ItemStackBuilder.createTypicalForInterfaceInventory(itemizedLinkedShop).addLoreWithPossibleSeparatorLine(ChatColor.GREEN + "Are you sure you want to", ChatColor.DARK_GREEN + "" + ChatColor.BOLD + "unlink" + ChatColor.GREEN + " this block?").build();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		return null;
	}
	
	public ManageOfferLinkedShopsActivity(Player player, ManageOfferLinkedShopsActivityCaller caller, Logger logger, ExitButton exitButton, Component inventoryUpperTitle, Offer offer, boolean canShowUnlinkButton, boolean canShowUnlinkAllButton, boolean canShowRemoveButton) {
		super(player, caller, logger, exitButton, inventoryUpperTitle, () -> Optional.of(offer), canShowUnlinkButton, canShowUnlinkAllButton, canShowRemoveButton);
		this.caller = caller;
		this.offerSupplier = () -> offer;
	}
	
	@Override
	public void setOptionalOfferSupplier(Supplier<Optional<? extends Offer>> optionalOfferSupplier) {
		this.offerSupplier = () -> optionalOfferSupplier.get().get();
		try {
			subOverviewActivitySupplier.getIfCached().setOptionalOfferSupplier(optionalOfferSupplier);
		} catch (@SuppressWarnings("unused") NotCachedException e) {}
		super.setOptionalOfferSupplier(optionalOfferSupplier);
	}
	
}
