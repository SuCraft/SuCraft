package nl.martijnmuijsers.minecraft.shops.activity.sub;

import java.util.Optional;
import java.util.function.Supplier;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import net.md_5.bungee.api.ChatColor;
import nl.martijnmuijsers.minecraft.shops.activity.sub.inventory.ManageOptionalOfferInventoryActivity;
import nl.martijnmuijsers.minecraft.shops.activity.sub.inventory.ManageOptionalOfferInventoryActivityCaller;
import nl.martijnmuijsers.minecraft.shops.locale.Locale;
import nl.martijnmuijsers.minecraft.shops.offer.Offer;
import nl.martijnmuijsers.minecraft.shops.offer.OfferId;
import nl.martijnmuijsers.minecraft.shops.offer.amount.ItemAmountOffer;
import nl.martijnmuijsers.minecraft.shops.player.permission.MartijnsShopsPermission;
import nl.martijnmuijsers.util.function.cached.CachedSupplier;
import nl.martijnmuijsers.util.function.cached.NotCachedException;
import nl.martijnmuijsers.util.minecraft.activity.Activity;
import nl.martijnmuijsers.util.minecraft.activity.abstr.CompositeActivity;
import nl.martijnmuijsers.util.minecraft.activity.sub.inventory.YesOrNoActivity;
import nl.martijnmuijsers.util.minecraft.activity.sub.inventory.YesOrNoActivityCaller;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.item.ItemDescription;
import nl.martijnmuijsers.util.minecraft.item.ItemStackBuilder;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public abstract class ManageOptionalOfferActivity extends CompositeActivity {
	
	private final ManageOptionalOfferActivityCaller caller;
	
	private final Logger logger;
	
	private ExitButton exitButton;
	private Component inventoryUpperTitle;
	private Supplier<? extends Optional<? extends Offer>> optionalOfferSupplier;
	private boolean canShowUnlinkButton;
	private boolean canShowUnlinkAllButton;
	private boolean canShowRemoveButton;
	
	public void baseSettingsOnOffer(Offer offer) {
		setOptionalOfferSupplier(() -> Optional.of(offer));
	}
	
	public class DefaultManageOptionalOfferInventoryActivityCaller implements ManageOptionalOfferInventoryActivityCaller {
		
		@Override
		public void exitButtonClicked() {
			try {
				end();
			} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
			getCaller().exitButtonClicked();
		}
		
		@Override
		public void escapeKeyPressed() {
			try {
				end();
			} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
			getCaller().escapeKeyPressed();
		}
		
		@Override
		public void unlinkChosen() {
			/*try {
				end();
			} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
			getCaller().unlinkChosen();*/
			startSubActivity(subConfirmUnlinkActivitySupplier);
		}
		
		@Override
		public void unlinkAllChosen() {
			startSubActivity(subConfirmUnlinkAllActivitySupplier);
		}
		
		@Override
		public void removeChosen() {
			startSubActivity(subConfirmRemoveActivitySupplier);
		}
		
		@Override
		public void offerWasRemovedInMeantime() {
			try {
				end();
			} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
			getCaller().offerWasRemovedInMeantime();
		}
		
	}
	
	protected abstract CachedSupplier<? extends ManageOptionalOfferInventoryActivity> getSubOverviewActivitySupplier();
	
	protected final CachedSupplier<? extends YesOrNoActivity> subConfirmUnlinkActivitySupplier = new CachedSupplier<>(() -> {
		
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
					getCaller().unlinkChosen();
				}
				
				@Override
				public void noChosen() {
					startSubActivity(getSubOverviewActivitySupplier());
				}
				
			}, ExitButton.BACK, ManageOptionalOfferActivity.this.inventoryUpperTitle, ManageOptionalOfferActivity.this::getConfirmUnlinkQuestionItemStack);
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		return null;
		
	});
	
	protected final CachedSupplier<? extends YesOrNoActivity> subConfirmUnlinkAllActivitySupplier = new CachedSupplier<>(() -> {
		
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
					getCaller().unlinkAllChosen();
				}
				
				@Override
				public void noChosen() {
					startSubActivity(getSubOverviewActivitySupplier());
				}
				
			}, ExitButton.BACK, ManageOptionalOfferActivity.this.inventoryUpperTitle, ManageOptionalOfferActivity.this::getConfirmUnlinkAllQuestionItemStack);
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		return null;
		
	});
	
	protected final CachedSupplier<? extends YesOrNoActivity> subConfirmRemoveActivitySupplier = new CachedSupplier<>(() -> {
		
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
					getCaller().removeChosen();
				}
				
				@Override
				public void noChosen() {
					startSubActivity(getSubOverviewActivitySupplier());
				}
				
			}, ExitButton.BACK, ManageOptionalOfferActivity.this.inventoryUpperTitle, ManageOptionalOfferActivity.this::getConfirmRemoveQuestionItemStack);
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		return null;
		
	});
	
	protected Optional<OfferId> getOptionalOfferIdForItemStackLore() {
		// Only show id when player has permission to see their own offer ids
		Optional<OfferId> optionalOfferId = Optional.empty();
		try {
			if (MartijnsShopsPermission.SEE_OWN_OFFER_IDS.has(getPlayer())) {
				optionalOfferId = optionalOfferSupplier.get().map(Offer::getId);
			}
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		return optionalOfferId;
	}
	
	protected ItemStack getConfirmUnlinkQuestionItemStack() {
		Offer offer = optionalOfferSupplier.get().get();
		String[] lore = null;
		ItemDescription itemDescription = null;
		if (offer instanceof ItemAmountOffer) {
			ItemAmountOffer itemAmountOffer = (ItemAmountOffer) offer;
			lore = Locale.getItemAmountOfferLore(offer.getType(), Optional.empty(), Optional.of(itemAmountOffer.getAmount()), offer.getPrice(), true, Optional.empty(), getOptionalOfferIdForItemStackLore());
			itemDescription = itemAmountOffer.getItemDescription();
		} else {
			// Not implemented yet
			return null;
		}
		// This still calls them 'blocks' instead of 'linked shops' for easier understanding now
		return ItemStackBuilder.createTypicalForInterfaceInventory(itemDescription.itemizeUnusable()).addLoreWithPossibleSeparatorLine(lore).addLoreWithPossibleSeparatorLine(ChatColor.GREEN + "Are you sure you want to", ChatColor.DARK_GREEN + "" + ChatColor.BOLD + "unlink" + ChatColor.GREEN + " this block?").build();
	}
	
	protected ItemStack getConfirmUnlinkAllQuestionItemStack() {
		Offer offer = optionalOfferSupplier.get().get();
		String[] lore = null;
		ItemDescription itemDescription = null;
		if (offer instanceof ItemAmountOffer) {
			ItemAmountOffer itemAmountOffer = (ItemAmountOffer) offer;
			lore = Locale.getItemAmountOfferLore(offer.getType(), Optional.empty(), Optional.of(itemAmountOffer.getAmount()), offer.getPrice(), true, Optional.empty(), getOptionalOfferIdForItemStackLore());
			itemDescription = itemAmountOffer.getItemDescription();
		} else {
			// Not implemented yet
			return null;
		}
		int numberOfLinkedShops = optionalOfferSupplier.get().get().getLinkedShops().size();
		// This still calls them 'blocks' instead of 'linked shops' for easier understanding now
		return ItemStackBuilder.createTypicalForInterfaceInventory(itemDescription.itemizeUnusable()).addLoreWithPossibleSeparatorLine(lore).addLoreWithPossibleSeparatorLine(ChatColor.GREEN + "Are you sure you want to", ChatColor.DARK_GREEN + "" + ChatColor.BOLD + "unlink" + ChatColor.GREEN + " " + ((numberOfLinkedShops==1)?"":"all ") + numberOfLinkedShops + " block" + ((numberOfLinkedShops==1)?"":"s") + "?").build();
	}
	
	protected ItemStack getConfirmRemoveQuestionItemStack() {
		Offer offer = optionalOfferSupplier.get().get();
		String[] lore = null;
		ItemDescription itemDescription = null;
		if (offer instanceof ItemAmountOffer) {
			ItemAmountOffer itemAmountOffer = (ItemAmountOffer) offer;
			lore = Locale.getItemAmountOfferLore(offer.getType(), Optional.empty(), Optional.of(itemAmountOffer.getAmount()), offer.getPrice(), true, Optional.empty(), getOptionalOfferIdForItemStackLore());
			itemDescription = itemAmountOffer.getItemDescription();
		} else {
			// Not implemented yet
			return null;
		}
		return ItemStackBuilder.createTypicalForInterfaceInventory(itemDescription.itemizeUnusable()).addLoreWithPossibleSeparatorLine(lore).addLoreWithPossibleSeparatorLine(ChatColor.RED + "Are you sure you want to", ChatColor.DARK_RED + "" + ChatColor.BOLD + "remove" + ChatColor.RED + " this offer?").build();
	}
	
	public ManageOptionalOfferActivity(Player player, ManageOptionalOfferActivityCaller caller, Logger logger, ExitButton exitButton, Component inventoryUpperTitle, Supplier<Optional<? extends Offer>> optionalOfferSupplier, boolean canShowUnlinkButton, boolean canShowUnlinkAllButton, boolean canShowRemoveButton) {
		super(player);
		this.caller = caller;
		this.logger = logger;
		this.exitButton = exitButton;
		this.inventoryUpperTitle = inventoryUpperTitle;
		this.optionalOfferSupplier = optionalOfferSupplier;
		this.canShowUnlinkButton = canShowUnlinkButton;
		this.canShowUnlinkAllButton = canShowUnlinkAllButton;
		this.canShowRemoveButton = canShowRemoveButton;
	}
	
	@Override
	public CachedSupplier<? extends Activity> getInitialActivity() {
		return getSubOverviewActivitySupplier();
	}
	
	public void setOptionalOfferSupplier(Supplier<Optional<? extends Offer>> optionalOfferSupplier) {
		this.optionalOfferSupplier = optionalOfferSupplier;
		try {
			getSubOverviewActivitySupplier().getIfCached().setOptionalOfferSupplier(optionalOfferSupplier);
		} catch (@SuppressWarnings("unused") NotCachedException e) {}
	}
	
}
