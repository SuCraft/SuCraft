package nl.martijnmuijsers.minecraft.shops.activity.useoffer;

import java.util.Optional;
import java.util.function.Supplier;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import nl.martijnmuijsers.minecraft.shops.activity.sub.chat.InputFiniteAmountActivity;
import nl.martijnmuijsers.minecraft.shops.activity.sub.chat.InputFiniteAmountActivityCaller;
import nl.martijnmuijsers.minecraft.shops.activity.sub.inventory.UseFiniteItemAmountOfferInventoryActivity;
import nl.martijnmuijsers.minecraft.shops.activity.sub.inventory.UseFiniteItemAmountOfferInventoryActivityCaller;
import nl.martijnmuijsers.minecraft.shops.economy.Money;
import nl.martijnmuijsers.minecraft.shops.interfaceinventory.offer.use.UseFiniteItemAmountOfferInventory;
import nl.martijnmuijsers.minecraft.shops.locale.Locale;
import nl.martijnmuijsers.minecraft.shops.offer.OfferManager;
import nl.martijnmuijsers.minecraft.shops.offer.OfferType;
import nl.martijnmuijsers.minecraft.shops.offer.amount.FiniteOfferAmount;
import nl.martijnmuijsers.minecraft.shops.offer.amount.ItemAmountOffer;
import nl.martijnmuijsers.minecraft.shops.util.item.MartijnsShopsInventoryUtils;
import nl.martijnmuijsers.minecraft.shops.util.sound.MartijnsShopsSound;
import nl.martijnmuijsers.util.function.cached.CachedSupplier;
import nl.martijnmuijsers.util.math.exception.CannotSubtractFromValueException;
import nl.martijnmuijsers.util.math.exception.NegativeValueException;
import nl.martijnmuijsers.util.minecraft.activity.Activity;
import nl.martijnmuijsers.util.minecraft.activity.abstr.CompositeActivity;
import nl.martijnmuijsers.util.minecraft.activity.sub.inventory.YesOrNoActivity;
import nl.martijnmuijsers.util.minecraft.activity.sub.inventory.YesOrNoActivityCaller;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventory;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.item.InventoryUtils;
import nl.martijnmuijsers.util.minecraft.item.ItemStackBuilder;
import nl.martijnmuijsers.util.minecraft.item.StandardItemStackNameManager;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;
import nl.martijnmuijsers.util.string.StringUtils;

@Getter
public class UseFiniteItemAmountOfferActivity extends CompositeActivity {
	
	private final UseFiniteItemAmountOfferActivityCaller caller;
	
	private final Logger logger;
	
	private ExitButton exitButton;
	private Component inventoryUpperTitle;
	private ItemAmountOffer offer;
	private Money price;
	private FiniteOfferAmount chosenAmount;
	private FiniteOfferAmount maxAmount;
	
	/**
	 * Called when normal use is confirmed or quick-use is used
	 * When called, the amount and price will be valid, as already verified by this UseFiniteItemAmountOfferActivity (or the UseFiniteItemAmountOfferInventory in case of quick-use)
	 */
	public void actuallyUse(FiniteOfferAmount amount) {
		if (!offer.exists()) {
			return;
		}
		try {
			Player player = this.getPlayer().getPlayer();
			// Subtract from offer amount (for buy shops: is the point where money gets taken from owner, for sell shops: is the point where items get taken from owner)
			try {
				offer.subtractFromAmount(amount.getAmount());
			} catch (NegativeValueException e) {
				e.printStackTrace();
			} catch (CannotSubtractFromValueException e) {
				e.printStackTrace();
			}
			Money money = offer.getPrice().multiplyUnsafeNonOfferPrice(amount);
			switch (offer.getType()) {
			case BUY:
			{
				// Give money to using player
				OfferManager.takeOrGiveMoneyToPlayerOrCollectionBox(this.getPlayer(), -money.getCents(), true, false, true);
				// Take items from using player
				OfferManager.takeOrGiveItemsToPlayerOrCollectionBox(this.getPlayer(), offer.getItemDescription(), amount.getAmount(), true, false, true);
				// Taking money from owner: already done by subtracting from offer amount
				// Give items to owner
				OfferManager.takeOrGiveItemsToPlayerOrCollectionBox(offer.getOwner(), offer.getItemDescription(), -amount.getAmount(), false, false, true);
				if (amount.getAmount() == 1) {
					MartijnsShopsSound.USE_BUY_ONE.play(player);
				} else {
					MartijnsShopsSound.USE_BUY_MULTIPLE.play(player);
				}
				try {
					logger.info(getPlayer().getPlayer().getName() + " sold " + amount.getAmount() + " " + offer.getItemDescription().toString() + " for " + offer.getPrice().toString() + " each to the BUY offer " + ChatColor.stripColor(offer.getId().toHashtagString()) + " owned by " + offer.getOwner().getNameOrUUIDString(false));
				} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
				break;
			}
			case SELL:
			{
				// Take money from using player
				OfferManager.takeOrGiveMoneyToPlayerOrCollectionBox(this.getPlayer(), money.getCents(), true, false, true);
				// Give items to using player
				MartijnsShopsInventoryUtils.addItemsToInventoryOrDrop(player, offer.getItemDescription(), amount.getAmount(), false, true);
				// Give money to owner
				OfferManager.takeOrGiveMoneyToPlayerOrCollectionBox(offer.getOwner(), -money.getCents(), false, false, true);
				// Taking items from owner: already done by subtracting from offer amount
				if (amount.getAmount() == 1) {
					MartijnsShopsSound.USE_SELL_ONE.play(player);
				} else {
					MartijnsShopsSound.USE_SELL_MULTIPLE.play(player);
				}
				try {
					logger.info(getPlayer().getPlayer().getName() + " bought " + amount.getAmount() + " " + offer.getItemDescription().toString() + " for " + offer.getPrice().toString() + " each from the SELL offer " + ChatColor.stripColor(offer.getId().toHashtagString()) + " owned by " + offer.getOwner().getNameOrUUIDString(false));
				} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
				break;
			}
			}
			// Don't forget to send a message to the owning player if online (and add to history marked as read), and otherwise add to history marked as unread
			caller.useExecuted(price, amount);
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		startSubActivity(subInventoryActivitySupplier);
	}
	
	protected final CachedSupplier<? extends UseFiniteItemAmountOfferInventoryActivity> subInventoryActivitySupplier = new CachedSupplier<>(() -> {
		
		try {
			return new UseFiniteItemAmountOfferInventoryActivity(getPlayer().getPlayer(), new UseFiniteItemAmountOfferInventoryActivityCaller() {
				
				@Override
				public void wishesToUseOne(@SuppressWarnings("hiding") Money price, @SuppressWarnings("hiding") FiniteOfferAmount maxAmount) {
					setChosenAmount(FiniteOfferAmount.ONE);
					setPrice(price);
					setMaxAmount(maxAmount);
					startSubActivity(subConfirmUseActivitySupplier);
				}
				
				@Override
				public void quickUse(@SuppressWarnings("hiding") Money price, @SuppressWarnings("hiding") FiniteOfferAmount maxAmount) {
					setPrice(price);
					setMaxAmount(maxAmount);
					actuallyUse(FiniteOfferAmount.ONE);
				}
				
				@Override
				public void wishesToUseCustomAmount(@SuppressWarnings("hiding") Money price, @SuppressWarnings("hiding") FiniteOfferAmount maxAmount) {
					setPrice(price);
					setMaxAmount(maxAmount);
					startSubActivity(subInputAmountActivitySupplier);
				}
				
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
				public void offerWasRemovedInMeantime() {
					try {
						end();
					} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
					getCaller().offerWasRemovedInMeantime();
				}
				
				@Override
				public void forceUnlinkChosen() {
					startSubActivity(subConfirmForceUnlinkActivitySupplier);
				}
				
			}, UseFiniteItemAmountOfferActivity.this.exitButton, UseFiniteItemAmountOfferActivity.this.inventoryUpperTitle, UseFiniteItemAmountOfferActivity.this.offer);
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		return null;
		
	});
	
	protected final CachedSupplier<? extends InputFiniteAmountActivity> subInputAmountActivitySupplier = new CachedSupplier<>(() -> {
		
		try {
			Supplier<Optional<FiniteOfferAmount>> maxAmountSupplier = () -> Optional.ofNullable(UseFiniteItemAmountOfferActivity.this.maxAmount);
			return new InputFiniteAmountActivity(getPlayer().getPlayer(), new InputFiniteAmountActivityCaller() {
				
				@Override
				public void amountInputted(FiniteOfferAmount amount) {
					if (amount.equals(FiniteOfferAmount.ZERO)) {
						cancelled();
						return;
					}
					/*if (amount.compareTo(maxAmount) > 0) {
						amount = maxAmount;
					}
					if (amount.compareTo(FiniteOfferAmount.ZERO) < 0) {
						amount = FiniteOfferAmount.ZERO;
					}*/
					setChosenAmount(amount);
					if (priceAndMaxAmountDidNotChange()) {
						startSubActivity(subConfirmUseActivitySupplier);
					} else {
						startSubActivity(subInventoryActivitySupplier);
					}
				}
				
				@Override
				public void cancelled() {
					startSubActivity(subInventoryActivitySupplier);
				}
				
				@Override
				public void walkedAway() {
					getCaller().walkedAwayWhileEnteringAmount();
				}
				
			}, maxAmountSupplier, () -> getPlayer().getOptionalPlayer().ifPresent(player -> Locale.sendInputAmount(player, maxAmountSupplier, "amount")));
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		return null;
		
	});
	
	protected final CachedSupplier<? extends YesOrNoActivity> subConfirmUseActivitySupplier = new CachedSupplier<>(() -> {
		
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
					if (priceAndMaxAmountDidNotChange()) {
						actuallyUse(getChosenAmount());
					} else {
						startSubActivity(subInventoryActivitySupplier);
					}
				}
				
				@Override
				public void noChosen() {
					startSubActivity(subInventoryActivitySupplier);
				}
				
			}, ExitButton.BACK, UseFiniteItemAmountOfferActivity.this.inventoryUpperTitle, UseFiniteItemAmountOfferActivity.this::getConfirmUseQuestionItemStack) {
				
				@Override
				protected InterfaceInventory getInventory() throws PlayerOfflineException {
					return new YesOrNoActivityInventory() {
						
						@Override
						public ItemStack getYesButtonItemStack() {
							ItemStack yesButtonItemStack = super.getYesButtonItemStack();
							Optional<String[]> droppedItemsLore = getItemsWillBeDroppedOnFloorLore();
							if (droppedItemsLore.isPresent()) {
								yesButtonItemStack = ItemStackBuilder.create(yesButtonItemStack).addLore("").addLoreWithPossibleSeparatorLine(droppedItemsLore.get()).build();
							}
							return yesButtonItemStack;
						}
						
					};
				}
				
			};
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		return null;
		
	});
	
	protected final CachedSupplier<? extends YesOrNoActivity> subConfirmForceUnlinkActivitySupplier = new CachedSupplier<>(() -> {
		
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
					getCaller().forceUnlinkChosen();
				}
				
				@Override
				public void noChosen() {
					startSubActivity(subInventoryActivitySupplier);
				}
				
			}, ExitButton.BACK, UseFiniteItemAmountOfferActivity.this.inventoryUpperTitle, UseFiniteItemAmountOfferActivity.this::getConfirmForceUnlinkQuestionItemStack);
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		return null;
		
	});
	
	protected Optional<String[]> getItemsWillBeDroppedOnFloorLore() {
		int amountCanBeAddedToInventory = 0;
		try {
			amountCanBeAddedToInventory = InventoryUtils.getAmountCanBeAddedToNonEquipmentSlots(getPlayer().getPlayer(), offer.getItemDescription());
		} catch (@SuppressWarnings("unused") Exception e) {}
		if (amountCanBeAddedToInventory >= chosenAmount.getAmount()) {
			return Optional.empty();
		}
		long amountCannotBeAddedToInventory = chosenAmount.getAmount()-amountCanBeAddedToInventory;
		return Optional.of(new String[] {ChatColor.RED + "Not enough inventory space: ", ChatColor.RED + "" + ChatColor.BOLD + amountCannotBeAddedToInventory + ChatColor.RED + " " + StandardItemStackNameManager.instance().getStandardName(offer.getItemDescription()) + " will be", ChatColor.RED + "dropped on the floor!"});
	}
	
	protected ItemStack getConfirmUseQuestionItemStack() {
		String[] lore = {""};
		//String[] lore = Locale.getItemAmountOfferLore(offer.getType(), Optional.empty(), Optional.empty(), price, false, Optional.empty(), UseFiniteItemAmountOfferInventory.getOptionalOfferIdForItemStackLore());
		lore = StringUtils.concatenate(lore, Locale.getUnclosedItemAmountOfferLore(offer.getType(), true, Optional.of(offer.getItemDescription()), Optional.of(offer.getAmount()), price, false, Optional.of(offer.getOwner()), true, false, UseFiniteItemAmountOfferInventory.getOptionalOfferIdForItemStackLore()));
		Money totalWorth = offer.getPrice().multiplyUnsafeNonOfferPrice(chosenAmount);
		String[] questionLore = {ChatColor.GRAY + "Are you sure you want to", /*offer.getPreferredChatColor()*/ChatColor.WHITE + /*"" + ChatColor.BOLD + */offer.getLowerCaseReverseUseWord() + ChatColor.AQUA + " " + chosenAmount.toString() + ChatColor.WHITE + " " + offer.getItemDescription().toString() + ChatColor.GRAY + (!chosenAmount.equals(FiniteOfferAmount.ONE) ? ", for a total of " : " for ") + ChatColor.WHITE + totalWorth.toStringWithPossiblyCurrency(ChatColor.GRAY) + ChatColor.GRAY + "?", ""};
		questionLore = StringUtils.prefixAll(questionLore, Locale.indent, line -> !line.isBlank()).toArray(String[]::new);
		ItemStackBuilder itemStackBuilder = ItemStackBuilder.createTypicalForInterfaceInventory(offer.getItemDescription().itemizeUnusable()).addLoreWithPossibleSeparatorLine(lore).addLoreWithPossibleSeparatorLine(questionLore);
		if (offer.getType().equals(OfferType.SELL)) {
			Money spendableMoney = Money.getNonOfferPrice(UseFiniteItemAmountOfferInventory.getPlayerSpendableMoney(getPlayer()));
			//String[] spendableMoneylore = {ChatColor.GRAY + "You have " + ((spendableMoney.compareTo(offer.getPrice())>=0)?ChatColor.WHITE:ChatColor.RED) + spendableMoney.toStringWithCurrency("" + ChatColor.GOLD)};
			String gcLine = ChatColor.GRAY + "You have " + ((spendableMoney.compareTo(offer.getPrice())>=0 || offer.getAmount().equals(FiniteOfferAmount.ZERO))?ChatColor.WHITE:ChatColor.RED) + spendableMoney.toStringWithCurrency("" + ChatColor.GOLD) + ChatColor.GRAY;
			itemStackBuilder.addLoreWithPossibleSeparatorLine(Locale.separatorLine, Locale.separatorPrefix + /*youHaveLine*/gcLine + ChatColor.GRAY, Locale.separatorLine);
			//itemStackBuilder.addLoreWithPossibleSeparatorLine(spendableMoneylore);
			Optional<String[]> droppedItemsLore = getItemsWillBeDroppedOnFloorLore();
			if (droppedItemsLore.isPresent()) {
				itemStackBuilder.addLoreWithPossibleSeparatorLine(StringUtils.prefixAll(droppedItemsLore.get(), Locale.indent, line -> !line.isBlank()));
			}
		}
		return itemStackBuilder.build();
	}
	
	protected ItemStack getConfirmForceUnlinkQuestionItemStack() {
		String[] lore = Locale.getItemAmountOfferLore(offer.getType(), Optional.empty(), Optional.of(offer.getAmount()), offer.getPrice(), false, Optional.empty(), UseFiniteItemAmountOfferInventory.getOptionalOfferIdForItemStackLore());
		return ItemStackBuilder.createTypicalForInterfaceInventory(offer.getItemDescription().itemizeUnusable()).addLoreWithPossibleSeparatorLine(lore).addLoreWithPossibleSeparatorLine(ChatColor.GREEN + "Are you sure you want to", ChatColor.DARK_GREEN + "" + ChatColor.BOLD + "force unlink" + ChatColor.GREEN + " this offer?").build();
	}
	
	public UseFiniteItemAmountOfferActivity(Player player, UseFiniteItemAmountOfferActivityCaller caller, Logger logger, ExitButton exitButton, Component inventoryUpperTitle, ItemAmountOffer offer) {
		super(player);
		this.caller = caller;
		this.logger = logger;
		this.exitButton = exitButton;
		this.inventoryUpperTitle = inventoryUpperTitle;
		this.offer = offer;
	}
	
	@Override
	public CachedSupplier<? extends Activity> getInitialActivity() {
		return subInventoryActivitySupplier;
	}
	
	public void setChosenAmount(FiniteOfferAmount chosenAmount) {
		this.chosenAmount = chosenAmount;
	}
	
	public void setMaxAmount(FiniteOfferAmount maxAmount) {
		this.maxAmount = maxAmount;
	}
	
	public void setPrice(Money price) {
		this.price = price;
	}
	
	boolean priceAndMaxAmountDidNotChange() {
		Money newPrice = offer.getPrice();
		FiniteOfferAmount newMaxAmount = UseFiniteItemAmountOfferInventory.getMaxAmount(getPlayer(), offer);
		if (newPrice.equals(price) && newMaxAmount.equals(maxAmount)) {
			return true;
		}
		setPrice(newPrice);
		setMaxAmount(newMaxAmount);
		return false;
	}
	
}
