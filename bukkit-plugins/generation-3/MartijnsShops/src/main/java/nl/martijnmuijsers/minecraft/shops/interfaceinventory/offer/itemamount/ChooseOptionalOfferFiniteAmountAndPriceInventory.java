package nl.martijnmuijsers.minecraft.shops.interfaceinventory.offer.itemamount;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import nl.martijnmuijsers.minecraft.shops.collectionbox.CollectionBoxManager;
import nl.martijnmuijsers.minecraft.shops.economy.Money;
import nl.martijnmuijsers.minecraft.shops.interfaceinventory.offer.ChooseOfferTypeInventory;
import nl.martijnmuijsers.minecraft.shops.interfaceinventory.offer.ManageOptionalOfferDynamicButtonsWithExitButtonInventory;
import nl.martijnmuijsers.minecraft.shops.interfaceinventory.offer.ManageOptionalOfferInventoryDecoration;
import nl.martijnmuijsers.minecraft.shops.locale.Locale;
import nl.martijnmuijsers.minecraft.shops.offer.OfferId;
import nl.martijnmuijsers.minecraft.shops.offer.OfferType;
import nl.martijnmuijsers.minecraft.shops.offer.amount.FiniteOfferAmount;
import nl.martijnmuijsers.minecraft.shops.offer.amount.ItemAmountOffer;
import nl.martijnmuijsers.minecraft.shops.offer.amount.OfferAmount;
import nl.martijnmuijsers.util.math.exception.CannotAddToValueException;
import nl.martijnmuijsers.util.math.exception.NegativeValueException;
import nl.martijnmuijsers.util.math.exception.ValueTooHighException;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventoryListener;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.RunnableStaticButton;
import nl.martijnmuijsers.util.minecraft.item.InventoryUtils;
import nl.martijnmuijsers.util.minecraft.item.ItemDescription;
import nl.martijnmuijsers.util.minecraft.item.ItemStackBuilder;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;
import nl.martijnmuijsers.util.string.StringUtils;

@Getter
public class ChooseOptionalOfferFiniteAmountAndPriceInventory extends ManageOptionalOfferDynamicButtonsWithExitButtonInventory implements ManageOptionalOfferInventoryDecoration {

	protected static final Component amountItemStackDisplayName = Component.text("Amount").color(NamedTextColor.WHITE).decorate(TextDecoration.BOLD);
	//FormattingUtils.formatMiniMessageWithDefinitions("<white><bold>Amount</bold></white>");
	protected static final Component priceItemStackDisplayName = Component.text("Price").color(NamedTextColor.WHITE).decorate(TextDecoration.BOLD);
	//FormattingUtils.formatMiniMessageWithDefinitions("<white><bold>Price</bold></white>");
	protected static final ItemStack amountIncreaseItemStack = ItemStackBuilder.createUnusable(Material.GREEN_TERRACOTTA).setDisplayNameComponent(amountItemStackDisplayName).build();
	protected static final ItemStack amountDecreaseItemStack = ItemStackBuilder.createUnusable(Material.RED_TERRACOTTA).setDisplayNameComponent(amountItemStackDisplayName).build();
	protected static final ItemStack priceIncreaseItemStack = ItemStackBuilder.createUnusable(Material.GREEN_TERRACOTTA).setDisplayNameComponent(priceItemStackDisplayName).build();
	protected static final ItemStack priceDecreaseItemStack = ItemStackBuilder.createUnusable(Material.RED_TERRACOTTA).setDisplayNameComponent(priceItemStackDisplayName).build();
	protected static final ItemStack customAmountItemStack = ItemStackBuilder.createUnusable(Material.CYAN_TERRACOTTA).setDisplayNameComponent(amountItemStackDisplayName).build();
	protected static final ItemStack customPriceItemStack = ItemStackBuilder.createUnusable(Material.CYAN_TERRACOTTA).setDisplayNameComponent(priceItemStackDisplayName).build();
	protected static final ItemStack confirmBuyItemStack = ItemStackBuilder.createTypicalForInterfaceInventory(ChooseOfferTypeInventory.buyItemStack).setDisplayNameComponent(
			Component.text("Confirm").color(OfferType.BUY.preferredTextColor).decorate(TextDecoration.BOLD)
//			FormattingUtils.formatMiniMessageWithDefinitions("<%color><bold>Confirm</bold></%color>", "color", "" + OfferType.BUY.preferredChatColor)
			).build();
	protected static final ItemStack confirmSellItemStack = ItemStackBuilder.createTypicalForInterfaceInventory(ChooseOfferTypeInventory.sellItemStack).setDisplayNameComponent(
			Component.text("Confirm").color(OfferType.SELL.preferredTextColor).decorate(TextDecoration.BOLD)
//			FormattingUtils.formatMiniMessageWithDefinitions("<%color><bold>Confirm</bold></%color>", "color", "" + OfferType.SELL.preferredChatColor)
			).build();
	protected static final long standardAmountIncrease = 1;
	protected static final long standardAmountDecrease = 1;
	protected static final Money standardPriceIncrease = Money.ONE_TENTH;
	protected static final Money standardPriceDecrease = Money.ONE_TENTH;
	protected static final Money fastPriceIncrease = Money.ONE;
	protected static final Money fastPriceDecrease = Money.ONE;
	protected static final String leftClickText = "Left";
	protected static final String rightClickText = "Right";
	protected static final String priceChangeAmountText = "Amount";
	protected static final String priceChangeTotalCostText = "Total cost";
	protected static final String priceChangeMaxAmountText = "Max amount";
	protected static final String[] buyingForHigherPriceMeansLowerAmountLore = new String[] {"", ChatColor.DARK_AQUA + "(Buying items for", ChatColor.DARK_AQUA + "a higher price", ChatColor.DARK_AQUA + "lowers the amount", ChatColor.DARK_AQUA + "you can buy)"};

	private final ItemDescription itemDescription;
	private final OfferType offerType;
	private final Supplier<FiniteOfferAmount> alreadyPresentAmountSupplier;
	private final Supplier<Money> alreadyPresentMoneySupplier;
	private FiniteOfferAmount originalAmount;
	private FiniteOfferAmount amount;
	private FiniteOfferAmount maxAmount;
	private Money originalPrice;
	private Money price;
	private Money totalWorth;
	private long currentStandardAmountIncrease;
	private long currentStandardAmountDecrease;
	private Money currentStandardPriceIncrease;
	private Money currentFastPriceIncrease;
	private Money currentStandardPriceDecrease;
	private Money currentFastPriceDecrease;
	private ConfirmButtonLoreFunction confirmButtonLoreFunction;
	private final Supplier<? extends Optional<? extends ItemAmountOffer>> optionalOfferSupplier;

	public ChooseOptionalOfferFiniteAmountAndPriceInventory(Player player, Component upperTitle, ExitButton exitButton, FiniteOfferAmount initialAmount, Money initialPrice, FiniteOfferAmount originalAmount, Money originalPrice, ItemDescription itemDescription, OfferType offerType, Supplier<FiniteOfferAmount> alreadyPresentAmountSupplier, Supplier<Money> alreadyPresentMoneySupplier, Supplier<? extends Optional<? extends ItemAmountOffer>> optionalOfferSupplier, ConfirmButtonLoreFunction confirmButtonLoreFunction, boolean canShowUnlinkButton, boolean canShowUnlinkAllButton, boolean canShowRemoveButton, InterfaceInventoryListener... listeners) {
		super(player, upperTitle, exitButton, () -> optionalOfferSupplier.get(), canShowUnlinkButton, canShowUnlinkAllButton, canShowRemoveButton, listeners);
		// Initial is just initial setting, such as default sell starts at amount 1
		this.amount = initialAmount;
		this.price = initialPrice;
		// Original is what existed before this: for updating: the offer values, and for creating: 0
		this.originalAmount = originalAmount;
		this.originalPrice = originalPrice;
		this.itemDescription = itemDescription;
		this.offerType = offerType;
		this.alreadyPresentAmountSupplier = alreadyPresentAmountSupplier;
		this.alreadyPresentMoneySupplier = alreadyPresentMoneySupplier;
		this.confirmButtonLoreFunction = confirmButtonLoreFunction;
		this.optionalOfferSupplier = optionalOfferSupplier;
	}

	@Override
	public List<RunnableStaticButton> getButtons() {
		List<RunnableStaticButton> buttons = new ArrayList<>();
		buttons.add(getAmountIncreaseButton());
		buttons.add(getAmountDecreaseButton());
		buttons.add(getCustomAmountButton());
		buttons.add(getPriceIncreaseButton());
		buttons.add(getPriceDecreaseButton());
		buttons.add(getCustomPriceButton());
		buttons.add(getItemDisplayButton());
		buttons.add(getConfirmButton());
		return buttons;
	}

	@Override
	public void onClickLower(int slot, ClickType clickType, boolean mayBeDoubleClick) {}

	public long getPlayerSpendableMoney() {
		return getPlayerSpendableMoney(getPlayer());
	}

	public static long getPlayerSpendableMoney(PlayerIdentifier player) {
		// Players can add money to shops straight from their collection box
		return CollectionBoxManager.instance().getPlayerSpendableMoneyFromWalletAndCollectionBox(player);
	}

	public long getPlayerSpendableItems() {
		return getPlayerSpendableItems(getPlayer(), itemDescription);
	}

	public static long getPlayerSpendableItems(PlayerIdentifier player, ItemDescription itemDescription) {
		// Players can add items to shops straight from their collection box
		return CollectionBoxManager.instance().getPlayerSpendableItemsFromInventoryAndCollectionBox(player, itemDescription);
	}

	@Override
	public void onTopBarClick(int index, ClickType clickType, boolean mayBeDoubleClick) {
		// Specific call to make sure the method from the decoration interface is used (which will then call the usual super method)
        this.onTopBarClickManageOptionalOfferInventoryDecoration(index, clickType, mayBeDoubleClick);
	}

	@Override
	public ItemStack getTopBarItemStack(int index) {
		// Specific call to make sure the method from the decoration interface is used (which will then call the usual super method)
        return this.getTopBarItemStackManageOptionalOfferInventoryDecoration(index);
	}

	@Override
	public void updateData() {
		Optional<? extends ItemAmountOffer> offer = optionalOfferSupplier.get();
		if (offer.isPresent()) {
			if (!offer.get().exists()) {
				applyToListeners(listener -> listener instanceof ChooseOptionalOfferFiniteAmountAndPriceInventoryListener, listener -> ((ChooseOptionalOfferFiniteAmountAndPriceInventoryListener) listener).onOfferRemovedWhileInterfaceOpen());
				return;
			}
		}
		OfferAmount alreadyPresentAmount = alreadyPresentAmountSupplier.get();
		switch (offerType) {
		case BUY:
		{
			long alreadyAvailableCents = alreadyPresentMoneySupplier.get().getCents();
			long spendableCents = getPlayerSpendableMoney();
			long availableCents = alreadyAvailableCents+spendableCents;
			// This has been changed: there is no longer a max price for BUY since instead of forcefully lowering the price, the amount can be set to 0: this prevents players accidentally confirming buying for less than intended
			/*OfferPrice maxPrice = OfferPrice.ZERO;
			try {
				maxPrice = OfferPrice.get(availableCents);
			} catch (NegativeValueException e) {} catch (ValueTooHighException e) {}*/
			Money maxPrice = Money.MAX_OFFER_PRICE;
			if (price.compareTo(maxPrice) > 0) {
				price = maxPrice;
			}
			if (price.compareTo(Money.ZERO) < 0) {
				price = Money.ZERO;
			}
			if (price.getCents() == 0) {
				maxAmount = FiniteOfferAmount.MAX;
			} else {
				maxAmount = FiniteOfferAmount.getClamped(availableCents/price.getCents());
			}
			if (amount.compareTo(maxAmount) > 0) {
				amount = maxAmount;
			}
			currentStandardAmountIncrease = 0;
			try {
				currentStandardAmountIncrease = Math.min(((FiniteOfferAmount) maxAmount.subtract(amount.getAmount()).first()).getAmount(), standardAmountIncrease);
			} catch (@SuppressWarnings("unused") NegativeValueException e) {}
			currentStandardPriceIncrease = Money.ZERO;
			try {
				currentStandardPriceIncrease = Money.min(maxPrice.subtractOfferPrice(price).first(), standardPriceIncrease);
			} catch (@SuppressWarnings("unused") NegativeValueException e) {}
			currentFastPriceIncrease = Money.ZERO;
			try {
				currentFastPriceIncrease = Money.min(maxPrice.subtractOfferPrice(price).first(), fastPriceIncrease);
			} catch (@SuppressWarnings("unused") NegativeValueException e) {}
			currentStandardPriceDecrease = Money.min(price, standardPriceDecrease);
			currentFastPriceDecrease = Money.min(price, fastPriceDecrease);
			break;
		}
		case SELL:
		{
			long spendableItems = getPlayerSpendableItems();
			try {
				maxAmount = (FiniteOfferAmount) alreadyPresentAmount.add(spendableItems).first();
			} catch (@SuppressWarnings("unused") NegativeValueException e) {} catch (@SuppressWarnings("unused") CannotAddToValueException e) {}
			if (amount.compareTo(maxAmount) > 0) {
				amount = maxAmount;
			}
			currentStandardAmountIncrease = 0;
			try {
				currentStandardAmountIncrease = Math.min(((FiniteOfferAmount) maxAmount.subtract(amount.getAmount()).first()).getAmount(), standardAmountIncrease);
			} catch (@SuppressWarnings("unused") NegativeValueException e) {}
			currentStandardAmountDecrease = Math.min(amount.getAmount(), standardAmountIncrease);
			currentStandardPriceIncrease = Money.ZERO;
			try {
				currentStandardPriceIncrease = Money.min(Money.MAX_OFFER_PRICE.subtractOfferPrice(price).first(), standardPriceIncrease);
			} catch (@SuppressWarnings("unused") NegativeValueException e) {}
			currentFastPriceIncrease = Money.ZERO;
			try {
				currentFastPriceIncrease = Money.min(Money.MAX_OFFER_PRICE.subtractOfferPrice(price).first(), fastPriceIncrease);
			} catch (@SuppressWarnings("unused") NegativeValueException e) {}
			currentStandardPriceDecrease = Money.min(price, standardPriceDecrease);
			currentFastPriceDecrease = Money.min(price, fastPriceDecrease);
			break;
		}
		}
		totalWorth = price.multiplyUnsafeNonOfferPrice(amount);
		// Specific call to make sure the method from the decoration interface is used (which will then call the usual super method)
        this.updateDataManageOptionalOfferInventoryDecoration();
	}

	public void standardIncreaseAmount() {
		try {
			amount = (FiniteOfferAmount) amount.add(standardAmountIncrease).first();
		} catch (@SuppressWarnings("unused") NegativeValueException e) {}
		try {
			update();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
	}

	public void allAmount() {
		amount = FiniteOfferAmount.MAX;
		try {
			update();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
	}

	public void standardDecreaseAmount() {
		try {
			amount = (FiniteOfferAmount) amount.subtract(standardAmountDecrease).first();
		} catch (@SuppressWarnings("unused") NegativeValueException e) {}
		try {
			update();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
	}

	public void zeroAmount() {
		amount = FiniteOfferAmount.ZERO;
		try {
			update();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
	}

	public void standardIncreasePrice() {
		try {
			price = price.addOfferPrice(standardPriceIncrease).first();
		} catch (@SuppressWarnings("unused") NegativeValueException e) {}
		try {
			update();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
	}

	public void fastIncreasePrice() {
		try {
			price = price.addOfferPrice(fastPriceIncrease).first();
		} catch (@SuppressWarnings("unused") NegativeValueException e) {}
		try {
			update();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
	}

	public void standardDecreasePrice() {
		try {
			price = price.subtractOfferPrice(standardPriceDecrease).first();
		} catch (@SuppressWarnings("unused") NegativeValueException e) {}
		try {
			update();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
	}

	public void fastDecreasePrice() {
		try {
			price = price.subtractOfferPrice(fastPriceDecrease).first();
		} catch (@SuppressWarnings("unused") NegativeValueException e) {}
		try {
			update();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
	}

	public RunnableStaticButton getAmountIncreaseButton() {
		String[] lore = {
				ChatColor.AQUA + amount.toPascalCaseString()
		};
		if (currentStandardAmountIncrease > 0) {
			lore = StringUtils.concatenate(lore, ChatColor.GRAY + leftClickText + ": + " + currentStandardAmountIncrease);
		}
		String allText = null;
		switch (offerType) {
		case BUY:
			allText = "Max";
			break;
		case SELL:
			allText = "All";
			break;
		}
		if (!maxAmount.equals(amount)) {
			lore = StringUtils.concatenate(lore, ChatColor.DARK_GRAY + rightClickText + ": " + allText + " (" + maxAmount.toPascalCaseString() + ")");
		} else {
			lore = StringUtils.concatenate(lore, ChatColor.DARK_GRAY + allText);
		}
		return new RunnableStaticButton(ItemStackBuilder.createTypicalForInterfaceInventory(amountIncreaseItemStack).setLore(lore).build(), 11, clickType -> {
			if (InventoryUtils.isRightClick(clickType)) {
				allAmount();
			} else if (InventoryUtils.isLeftClick(clickType)) {
				standardIncreaseAmount();
			}
		});
	}

	public RunnableStaticButton getAmountDecreaseButton() {
		String[] lore = {
				ChatColor.AQUA + amount.toPascalCaseString()
		};
		if (currentStandardAmountDecrease > 0) {
			lore = StringUtils.concatenate(lore, ChatColor.GRAY + leftClickText + ": - " + currentStandardAmountDecrease);
		}
		if (!amount.equals(FiniteOfferAmount.ZERO)) {
			lore = StringUtils.concatenate(lore, ChatColor.DARK_GRAY + rightClickText + ": 0");
		}
		return new RunnableStaticButton(ItemStackBuilder.createTypicalForInterfaceInventory(amountDecreaseItemStack).setLore(lore).build(), 29, clickType -> {
			if (InventoryUtils.isRightClick(clickType)) {
				zeroAmount();
			} else if (InventoryUtils.isLeftClick(clickType)) {
				standardDecreaseAmount();
			}
		});
	}

	public String getPriceChangeAmountLoreLine() {
		return ChatColor.DARK_AQUA + priceChangeAmountText + ": " + ChatColor.AQUA + amount.toString();
	}

	public String getPriceChangeTotalCostLoreLine() {
		return ChatColor.GRAY + priceChangeTotalCostText + ": " + ChatColor.WHITE + totalWorth.toStringWithCurrency("" + ChatColor.GOLD);
	}

	public String getPriceChangeMaxAmountLoreLine() {
		return ChatColor.DARK_AQUA + priceChangeMaxAmountText + ": " + ChatColor.AQUA + maxAmount.toString();
	}

	public String getPriceChangeSpendableMoneyLoreLine() {
		return ChatColor.GRAY + "You have " + ChatColor.WHITE + Money.getNonOfferPrice(getPlayerSpendableMoney()).toStringWithCurrency("" + ChatColor.GOLD);
	}

	public RunnableStaticButton getPriceIncreaseButton() {
		String[] lore = {
				ChatColor.YELLOW + "" + price.toStringWithPossiblyCurrency(ChatColor.WHITE)
		};
		if (currentStandardPriceIncrease.getCents() > 0) {
			lore = StringUtils.concatenate(lore, ChatColor.GRAY + leftClickText + ": + " + currentStandardPriceIncrease);
		} else {
			lore = StringUtils.concatenate(lore, ChatColor.DARK_GRAY + "Max");
		}
		if (currentFastPriceIncrease.getCents() > currentStandardPriceIncrease.getCents()) {
			lore = StringUtils.concatenate(lore, ChatColor.DARK_GRAY + rightClickText + ": + " + currentFastPriceIncrease);
		}
		if (offerType.equals(OfferType.BUY)) {
			lore = StringUtils.concatenate(lore, "", ChatColor.DARK_GRAY + "----------", "", getPriceChangeAmountLoreLine(), getPriceChangeTotalCostLoreLine(), "", getPriceChangeMaxAmountLoreLine(), getPriceChangeSpendableMoneyLoreLine());
			lore = StringUtils.concatenate(lore, buyingForHigherPriceMeansLowerAmountLore);
		}
		return new RunnableStaticButton(ItemStackBuilder.createTypicalForInterfaceInventory(priceIncreaseItemStack).setLore(lore).build(), 15, clickType -> {
			if (InventoryUtils.isRightClick(clickType)) {
				fastIncreasePrice();
			} else if (InventoryUtils.isLeftClick(clickType)) {
				standardIncreasePrice();
			}
		});
	}

	public RunnableStaticButton getPriceDecreaseButton() {
		String[] lore = {
				ChatColor.YELLOW + "" + price.toStringWithPossiblyCurrency(ChatColor.WHITE)
		};
		if (currentStandardPriceDecrease.getCents() > 0) {
			lore = StringUtils.concatenate(lore, ChatColor.GRAY + leftClickText + ": - " + currentStandardPriceDecrease);
		}
		if (currentFastPriceDecrease.getCents() > currentStandardPriceDecrease.getCents()) {
			lore = StringUtils.concatenate(lore, ChatColor.DARK_GRAY + rightClickText + ": - " + currentFastPriceDecrease);
		}
		if (offerType.equals(OfferType.BUY)) {
			lore = StringUtils.concatenate(lore, "", ChatColor.DARK_GRAY + "----------", "", getPriceChangeAmountLoreLine(), getPriceChangeTotalCostLoreLine(), "", getPriceChangeMaxAmountLoreLine(), getPriceChangeSpendableMoneyLoreLine());
		}
		return new RunnableStaticButton(ItemStackBuilder.createTypicalForInterfaceInventory(priceDecreaseItemStack).setLore(lore).build(), 33, clickType -> {
			if (InventoryUtils.isRightClick(clickType)) {
				fastDecreasePrice();
			} else if (InventoryUtils.isLeftClick(clickType)) {
				standardDecreasePrice();
			}
		});
	}

	public RunnableStaticButton getCustomAmountButton() {
		String[] lore = {
				ChatColor.GRAY + "Change " + ChatColor.AQUA + amount.toPascalCaseString() + ChatColor.GRAY + " manually"
		};
		return new RunnableStaticButton(ItemStackBuilder.createTypicalForInterfaceInventory(customAmountItemStack).setLore(lore).build(), 19, clickType -> applyToListeners(listener -> listener instanceof ChooseOptionalOfferFiniteAmountAndPriceInventoryListener, listener -> ((ChooseOptionalOfferFiniteAmountAndPriceInventoryListener) listener).onClickCustomAmountButton(amount, price, maxAmount)));
	}

	public RunnableStaticButton getCustomPriceButton() {
		String[] lore = {
				ChatColor.GRAY + "Change " + ChatColor.YELLOW + price.toStringWithPossiblyCurrency(ChatColor.GRAY) + ChatColor.GRAY + " manually"
		};
		if (offerType.equals(OfferType.BUY)) {
			lore = StringUtils.concatenate(lore, "", ChatColor.DARK_GRAY + "----------", "", getPriceChangeAmountLoreLine(), getPriceChangeTotalCostLoreLine(), "", getPriceChangeMaxAmountLoreLine(), getPriceChangeSpendableMoneyLoreLine());
			lore = StringUtils.concatenate(lore, buyingForHigherPriceMeansLowerAmountLore);
		}
		return new RunnableStaticButton(ItemStackBuilder.createTypicalForInterfaceInventory(customPriceItemStack).setLore(lore).build(), 25, clickType -> applyToListeners(listener -> listener instanceof ChooseOptionalOfferFiniteAmountAndPriceInventoryListener, listener -> ((ChooseOptionalOfferFiniteAmountAndPriceInventoryListener) listener).onClickCustomPriceButton(amount, price)));
	}

	public RunnableStaticButton getItemDisplayButton() {
		String[] lore = Locale.getItemAmountOfferLore(offerType, Optional.empty(), Optional.of(amount), price, true, Optional.empty(), getOptionalOfferIdForItemStackLore());
		return new RunnableStaticButton(ItemStackBuilder.createTypicalForInterfaceInventory(itemDescription.itemizeUnusable()).addLoreWithPossibleSeparatorLine(lore).build(), 13, clickType -> {});
	}

	/**
	 * Clicking this button will carry an update to make sure the amount and price are valid and unchanged since the last view update to the player
	 */
	public RunnableStaticButton getConfirmButton() {
		ItemStack confirmItemStack = null;
		switch (offerType) {
		case BUY:
			confirmItemStack = confirmBuyItemStack;
			break;
		case SELL:
			confirmItemStack = confirmSellItemStack;
			break;
		}
		// Never display offer id on confirm button
		String[] lore = confirmButtonLoreFunction.get(offerType, itemDescription, amount, price, originalAmount, originalPrice, Optional.empty());//, optionalOfferSupplier.get().map(Offer::getId));
		return new RunnableStaticButton(ItemStackBuilder.createTypicalForInterfaceInventory(confirmItemStack).setLore(lore).build(), 31, clickType -> {
			FiniteOfferAmount oldOfferAmount = amount;
			Money oldOfferPrice = price;
			try {
				update();
			} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
			if (oldOfferAmount.equals(amount) && oldOfferPrice.equals(price)) {
				// So at this time, the amount and price are valid (and haven't changed between the last display update of this inventory to the player, and the actual time of clicking the button)
				applyToListeners(listener -> listener instanceof ChooseOptionalOfferFiniteAmountAndPriceInventoryListener, listener -> ((ChooseOptionalOfferFiniteAmountAndPriceInventoryListener) listener).onClickConfirmButton(amount, price));
			}
		});
	}

	@FunctionalInterface
	public static interface ConfirmButtonLoreFunction {

		public String[] get(OfferType offerType, ItemDescription itemDescription, FiniteOfferAmount amount, Money price, FiniteOfferAmount originalAmount, Money originalPrice, Optional<OfferId> optionalOfferId);

	}

	public static ConfirmButtonLoreFunction getStandardOfferConfirmButtonLoreFunction(String intention, boolean includeChangeLore) {
		return (offerType, itemDescription, amount, price, originalAmount, originalPrice, optionalOfferId) -> {
			String[] lore = {
					ChatColor.GRAY + intention + ":",
					""
			};
			// At the moment not including the item description, even on the confirm button
			lore = StringUtils.concatenate(lore, Locale.getItemAmountOfferLore(offerType, Optional.empty(), Optional.of(amount), price, true, Optional.empty(), optionalOfferId));
			if (includeChangeLore) {
				lore = StringUtils.concatenate(lore, "");
				long amountNetIncrease = amount.getAmount()-originalAmount.getAmount();
				long priceCentsNetIncrease = price.getCents()-originalPrice.getCents();
				if (amountNetIncrease == 0 && priceCentsNetIncrease == 0) {
					lore = StringUtils.concatenate(lore, ChatColor.DARK_GRAY + "(No changes)");
				} else {
					if (amountNetIncrease != 0) {
						long amountAbsChange = Math.abs(amountNetIncrease);
						lore = StringUtils.concatenate(lore, ChatColor.GRAY + "Amount" + ChatColor.DARK_GRAY + ": " + ChatColor.AQUA + ((amountNetIncrease > 0)?"+ ":"- ") + amountAbsChange);
					}
					if (priceCentsNetIncrease != 0) {
						long priceCentsAbsChange = Math.abs(priceCentsNetIncrease);
						try {
							lore = StringUtils.concatenate(lore, ChatColor.GRAY + "Price" + ChatColor.DARK_GRAY + ": " + ChatColor.YELLOW + ((priceCentsNetIncrease > 0)?"+ ":"- ") + Money.getOfferPrice(priceCentsAbsChange).toStringWithCurrency("" + ChatColor.GRAY));
						} catch (NegativeValueException e) {
							e.printStackTrace();
						} catch (ValueTooHighException e) {
							e.printStackTrace();
						}
					}
					if (offerType.equals(OfferType.BUY)) {
						long totalWorthCents = amount.getAmount()*price.getCents();
						long alreadyPresentWorthCents = originalAmount.getAmount()*originalPrice.getCents();
						long totalWorthCentsNetIncrease = totalWorthCents-alreadyPresentWorthCents;
						if (totalWorthCentsNetIncrease != 0) {
							long totalWorthCentsAbsChange = Math.abs(totalWorthCentsNetIncrease);
							lore = StringUtils.concatenate(lore, ChatColor.GRAY + "Total cost" + ChatColor.DARK_GRAY + ": " + ChatColor.GRAY + ((totalWorthCentsNetIncrease > 0)?"+ ":"- ") + Money.getNonOfferPrice(totalWorthCentsAbsChange).toStringWithCurrency("" + ChatColor.DARK_GRAY));
						}
					}
				}
			}
			return lore;
			//return StringUtils.concatenate(lore, Locale.getItemAmountOfferLore(offerType, Optional.of(itemDescription), amount, price, optionalOfferId));
		};
	}

	public static ConfirmButtonLoreFunction offerCreationConfirmButtonLoreFunction = getStandardOfferConfirmButtonLoreFunction("Create offer", false);
	public static ConfirmButtonLoreFunction offerManagementConfirmButtonLoreFunction = getStandardOfferConfirmButtonLoreFunction("Update offer", true);

	@Override
	public ChooseOptionalOfferFiniteAmountAndPriceManagementSettings getSettings() {
		return new ChooseOptionalOfferFiniteAmountAndPriceManagementSettings(amount, price);
	}

}
