package nl.martijnmuijsers.minecraft.shops.activity.sub;

import java.util.List;
import java.util.function.Supplier;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import lombok.Getter;
import lombok.experimental.Accessors;
import net.kyori.adventure.text.Component;
import nl.martijnmuijsers.minecraft.shops.activity.sub.inventory.OfferSelectionActivity;
import nl.martijnmuijsers.minecraft.shops.offer.Offer;
import nl.martijnmuijsers.minecraft.shops.offer.OfferManager;
import nl.martijnmuijsers.minecraft.shops.player.permission.MartijnsShopsPermission;
import nl.martijnmuijsers.util.function.cached.CachedSupplier;
import nl.martijnmuijsers.util.minecraft.activity.Activity;
import nl.martijnmuijsers.util.minecraft.activity.abstr.CompositeActivity;
import nl.martijnmuijsers.util.minecraft.activity.abstr.inventory.ItemizedSelectionActivityCaller;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventory;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.item.ItemStackBuilder;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public class OwnOrOtherOfferSelectionActivity extends CompositeActivity {
	
	private final OwnOrOtherOfferSelectionActivityCaller caller;
	
	private final Logger logger;
	
	private ExitButton exitButton;
	private Component inventoryUpperTitle;
	@Accessors(fluent = true)
	private boolean startAtOwnOffers;
	@Accessors(fluent = true)
	private boolean canSwitchView;
	private Component switchToAllButtonItemStackDisplayName;
	private Component[] switchToAllButtonItemStackLore;
	private Component switchToOwnButtonItemStackDisplayName;
	private Component[] switchToOwnButtonItemStackLore;
	
	protected OfferSelectionActivity getSubOfferSelectionActivity(boolean ownOffers) throws PlayerOfflineException {
		Supplier<? extends List<? extends Offer>> offersSupplier;
		boolean seeOfferIds;
		ItemStackBuilder switchViewButtonItemStackBuilder = ItemStackBuilder.createUnusable(Material.LIME_TERRACOTTA);
		CachedSupplier<? extends Activity> switchToActivity;
		if (ownOffers) {
			offersSupplier = () -> OfferManager.instance().getOffersByOwner(getPlayer());
			seeOfferIds = MartijnsShopsPermission.SEE_OWN_OFFER_IDS.has(getPlayer());
			switchViewButtonItemStackBuilder.setDisplayNameComponent(switchToAllButtonItemStackDisplayName).setLoreComponent(switchToAllButtonItemStackLore);
			switchToActivity = subChooseFromOtherOffersActivity;
		} else {
			offersSupplier = () -> OfferManager.instance().getSortedOffers();
			seeOfferIds = MartijnsShopsPermission.SEE_OTHERS_OFFER_IDS.has(getPlayer());
			switchViewButtonItemStackBuilder.setDisplayNameComponent(switchToOwnButtonItemStackDisplayName).setLoreComponent(switchToOwnButtonItemStackLore);
			switchToActivity = subChooseFromOwnOffersActivity;
		}
		ItemStack switchViewButtonItemStack = switchViewButtonItemStackBuilder.build();
		return new OfferSelectionActivity(OwnOrOtherOfferSelectionActivity.this.getPlayer().getPlayer(), new ItemizedSelectionActivityCaller<Offer>() {
			
			@Override
			public void selected(Offer offer, int offerIndex, int pageLookingAt, ClickType clickType, boolean mayBeDoubleClick) {
				OwnOrOtherOfferSelectionActivity.this.getCaller().selected(offer, ownOffers, offerIndex, pageLookingAt, clickType, mayBeDoubleClick);
			}
			
			@Override
			public void exitButtonClicked() {
				OwnOrOtherOfferSelectionActivity.this.getCaller().exitButtonClicked();
			}
			
			@Override
			public void escapeKeyPressed() {
				OwnOrOtherOfferSelectionActivity.this.getCaller().escapeKeyPressed();
			}
			
		}, ExitButton.BACK, inventoryUpperTitle, offersSupplier, !ownOffers, seeOfferIds, true) {
			
			@Override
			protected InterfaceInventory getInventory() throws PlayerOfflineException {
				return new ItemizedSelectionActivityInventory() {
					
					protected static final int topBarSwitchViewButtonIndex = 8;
					
					@Override
					public void onTopBarClick(int index, ClickType clickType, boolean mayBeDoubleClick) {
						if (canSwitchView() && index == topBarSwitchViewButtonIndex) {
							startSubActivity(switchToActivity);
						}
						super.onTopBarClick(index, clickType, mayBeDoubleClick);
					}
					
					@Override
					public ItemStack getTopBarItemStack(int index) {
						if (canSwitchView() && index == topBarSwitchViewButtonIndex) {
							return switchViewButtonItemStack;
						}
						return super.getTopBarItemStack(index);
					}
					
				};
			}
			
		};
	}
	
	protected final CachedSupplier<? extends OfferSelectionActivity> subChooseFromOwnOffersActivity = new CachedSupplier<>(() -> {
		
		try {
			return getSubOfferSelectionActivity(true);
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		return null;
		
	});
	
	protected final CachedSupplier<? extends OfferSelectionActivity> subChooseFromOtherOffersActivity = new CachedSupplier<>(() -> {
		
		try {
			return getSubOfferSelectionActivity(false);
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		return null;
		
	});
	
	public OwnOrOtherOfferSelectionActivity(Player player, OwnOrOtherOfferSelectionActivityCaller caller, Logger logger, ExitButton exitButton, Component inventoryUpperTitle, boolean startAtOwnOffers, boolean canSwitchView, Component switchToAllButtonItemStackDisplayName, Component[] switchToAllButtonItemStackLore, Component switchToOwnButtonItemStackDisplayName, Component[] switchToOwnButtonItemStackLore) {
		super(player);
		this.caller = caller;
		this.logger = logger;
		this.exitButton = exitButton;
		this.inventoryUpperTitle = inventoryUpperTitle;
		this.startAtOwnOffers = startAtOwnOffers;
		this.canSwitchView = canSwitchView;
		this.switchToAllButtonItemStackDisplayName = switchToAllButtonItemStackDisplayName;
		this.switchToAllButtonItemStackLore = switchToAllButtonItemStackLore;
		this.switchToOwnButtonItemStackDisplayName = switchToOwnButtonItemStackDisplayName;
		this.switchToOwnButtonItemStackLore = switchToOwnButtonItemStackLore;
	}
	
	@Override
	public CachedSupplier<? extends Activity> getInitialActivity() {
		return startAtOwnOffers?subChooseFromOwnOffersActivity:subChooseFromOtherOffersActivity;
	}
	
}
