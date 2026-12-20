package nl.martijnmuijsers.minecraft.shops.interfaceinventory.offer.use;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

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
import nl.martijnmuijsers.minecraft.shops.locale.Locale;
import nl.martijnmuijsers.minecraft.shops.offer.OfferId;
import nl.martijnmuijsers.minecraft.shops.offer.OfferType;
import nl.martijnmuijsers.minecraft.shops.offer.amount.FiniteOfferAmount;
import nl.martijnmuijsers.minecraft.shops.offer.amount.ItemAmountOffer;
import nl.martijnmuijsers.minecraft.shops.player.permission.MartijnsShopsPermission;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventoryListener;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.DynamicButtonsWithExitButtonInventory;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.RunnableStaticButton;
import nl.martijnmuijsers.util.minecraft.item.ItemDescription;
import nl.martijnmuijsers.util.minecraft.item.ItemStackBuilder;
import nl.martijnmuijsers.util.minecraft.item.StandardItemStackNameManager;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;
import nl.martijnmuijsers.util.string.StringUtils;

@Getter
public class UseFiniteItemAmountOfferInventory extends DynamicButtonsWithExitButtonInventory {
	
	protected static final int topBarForceUnlinkButtonIndex = 8;
	protected static final ItemStack forceUnlinkButtonItemStack = ItemStackBuilder.createUnusable(Material.GREEN_TERRACOTTA)
			.setDisplayNameComponent(
					Component.text("Force unlink").color(NamedTextColor.DARK_GREEN).decorate(TextDecoration.BOLD)
//					FormattingUtils.formatMiniMessageWithDefinitions("<dark_green><bold>Force unlink</bold></dark_green>")
					)
			.setLoreComponent(
					Component.text("Unlink this shop as Moderator").color(NamedTextColor.GRAY)
//					FormattingUtils.formatMiniMessageWithDefinitions("<gray>Unlink this shop as Moderator</gray>")
					)
			.build();
	
	protected static final int size = 45;
	
	private final ItemAmountOffer offer;
	// price is saved to see if it changed since last inventory view update (so players are not surprised in any way by changes made to the offer while using it)
	private Money price;
	private FiniteOfferAmount maxAmount;
	private boolean showForceUnlinkButton;
	
	public UseFiniteItemAmountOfferInventory(Player player, Component upperTitle, ExitButton exitButton, ItemAmountOffer offer, InterfaceInventoryListener... listeners) {
		super(player, upperTitle, exitButton, size, listeners);
		this.offer = offer;
		this.showForceUnlinkButton = MartijnsShopsPermission.UNLINK_OTHERS.has(player);
	}
	
	@Override
	public List<RunnableStaticButton> getButtons() {
		List<RunnableStaticButton> buttons = new ArrayList<>();
		buttons.add(getItemDisplayButton());
		return buttons;
	}
	
	@Override
	public void onClickLower(int slot, ClickType clickType, boolean mayBeDoubleClick) {}
	
	public ItemStack getForceUnlinkButtonItemStack() {
		return forceUnlinkButtonItemStack;
	}
	
	@Override
	public void onTopBarClick(int index, ClickType clickType, boolean mayBeDoubleClick) {
		if (index == topBarForceUnlinkButtonIndex && showForceUnlinkButton) {
			applyToListeners(listener -> listener instanceof UseFiniteItemAmountOfferInventoryListener, listener -> ((UseFiniteItemAmountOfferInventoryListener) listener).onClickForceUnlinkButton());
			return;
		}
		super.onTopBarClick(index, clickType, mayBeDoubleClick);
	}
	
	@Override
	public ItemStack getTopBarItemStack(int index) {
		if (index == topBarForceUnlinkButtonIndex && showForceUnlinkButton) {
			return getForceUnlinkButtonItemStack();
		}
		return super.getTopBarItemStack(index);
	}
	
	public long getPlayerSpendableMoney() {
		return getPlayerSpendableMoney(getPlayer());
	}
	
	public static long getPlayerSpendableMoney(PlayerIdentifier player) {
		// Players can use money at shops straight from their collection box
		return CollectionBoxManager.instance().getPlayerSpendableMoneyFromWalletAndCollectionBox(player);
	}
	
	public long getPlayerSpendableItems() {
		return getPlayerSpendableItems(getPlayer(), offer.getItemDescription());
	}
	
	public static long getPlayerSpendableItems(PlayerIdentifier player, ItemDescription itemDescription) {
		// Players can use items at shops straight from their collection box
		return CollectionBoxManager.instance().getPlayerSpendableItemsFromInventoryAndCollectionBox(player, itemDescription);
	}
	
	public static FiniteOfferAmount getMaxAmount(PlayerIdentifier playerIdentifier, ItemAmountOffer offer) {
		FiniteOfferAmount maxAmount = FiniteOfferAmount.ZERO;
		switch (offer.getType()) {
		case SELL:
		{
			long spendableCents = getPlayerSpendableMoney(playerIdentifier);
			long maxAmountBuyableByPlayer;
			if (offer.getPrice().getCents() == 0) {
				maxAmountBuyableByPlayer = Long.MAX_VALUE;
			} else {
				maxAmountBuyableByPlayer = spendableCents/offer.getPrice().getCents();
			}
			maxAmount = FiniteOfferAmount.getClamped(Math.min(maxAmountBuyableByPlayer, ((FiniteOfferAmount) offer.getAmount()).getAmount()));
			break;
		}
		case BUY:
		{
			long spendableItems = getPlayerSpendableItems(playerIdentifier, offer.getItemDescription());
			maxAmount = FiniteOfferAmount.getClamped(Math.min(spendableItems, ((FiniteOfferAmount) offer.getAmount()).getAmount()));
			break;
		}
		}
		return maxAmount;
	}
	
	public boolean canUseOne() {
		return maxAmount.compareTo(FiniteOfferAmount.ZERO) > 0;
	}
	
	public boolean canUseMoreThanOne() {
		return maxAmount.compareTo(FiniteOfferAmount.ONE) > 0;
	}
	
	@Override
	public void updateData() {
		if (!offer.exists()) {
			applyToListeners(listener -> listener instanceof UseFiniteItemAmountOfferInventoryListener, listener -> ((UseFiniteItemAmountOfferInventoryListener) listener).onOfferRemovedWhileInterfaceOpen());
			return;
		}
		price = offer.getPrice();
		maxAmount = getMaxAmount(getPlayer(), offer);
		super.updateData();
	}
	
	public static Optional<OfferId> getOptionalOfferIdForItemStackLore() {
		// Never display offer id when being used
		return Optional.empty();
	}
	
	@SuppressWarnings({ "incomplete-switch", "unused" })
	public RunnableStaticButton getItemDisplayButton() {
		String[] lore = {""};
		//String[] lore = Locale.getItemAmountOfferLore(offer.getType(), Optional.empty(), Optional.of(offer.getAmount()), price, false, Optional.empty(), getOptionalOfferIdForItemStackLore());
		lore = StringUtils.concatenate(lore, Locale.getUnclosedItemAmountOfferLore(offer.getType(), true, Optional.of(offer.getItemDescription()), Optional.of(offer.getAmount()), price, false, Optional.of(offer.getOwner()), true, false, getOptionalOfferIdForItemStackLore()));
		Money spendableMoney = Money.getNonOfferPrice(getPlayerSpendableMoney());
		String gcLine = ChatColor.GRAY + "You have " + ((spendableMoney.compareTo(offer.getPrice())>=0 || offer.getAmount().equals(FiniteOfferAmount.ZERO))?ChatColor.WHITE:ChatColor.RED) + spendableMoney.toStringWithCurrency("" + ChatColor.GOLD) + ChatColor.GRAY;
		String youHaveLine = null;
		if (!offer.getAmount().equals(FiniteOfferAmount.ZERO)) {
			switch (offer.getType()) {
			case BUY:
			{
				long spendableItems = getPlayerSpendableItems();
				youHaveLine = ChatColor.GRAY + "You have " + ((spendableItems>0)?ChatColor.AQUA:ChatColor.RED) + spendableItems + ChatColor.WHITE + " " + StandardItemStackNameManager.instance().getStandardName(offer.getItemDescription()) + ChatColor.GRAY + " to " + offer.getType().lowerCaseReverseUseWord;
				break;
			}
			case SELL:
			{
				youHaveLine = gcLine;
				break;
			}
			}
		}
		if (youHaveLine != null && offer.getType() == OfferType.BUY) {
			lore = StringUtils.concatenate(lore, "", youHaveLine + (canUseOne() ? ChatColor.GRAY + ":" : ChatColor.GRAY + "."));
		}
		String usePrefix = Locale.indent;
		String useWord = offer.getLowerCaseReverseUseWord();
		if (canUseOne()) {
			lore = StringUtils.concatenate(lore, "", usePrefix + /*ChatColor.DARK_GRAY + "► " + */ChatColor.WHITE + "Left" + ChatColor.GRAY + ": " + ChatColor.GRAY + useWord + "!"/* + (!offer.getAmount().equals(FiniteOfferAmount.ONE) ? ChatColor.AQUA + " 1" : "")*/);
			if (canUseMoreThanOne()) {
				lore = StringUtils.concatenate(lore, usePrefix + /*ChatColor.DARK_GRAY + /*"► " + */ChatColor.WHITE + "Right" + ChatColor.GRAY + ": " + ChatColor.GRAY + useWord + ChatColor./*AQUA*/GRAY + " multiple" + ChatColor.GRAY + " (type in chat)" + ChatColor.GRAY + "!");
			}
			String quickUseName = ChatColor.GRAY + "quick-" + useWord + "!";//ChatColor.GRAY + useWord + " without confirmation";//ChatColor.GRAY + "quick-" + useWord;
			String quickUseNote = ChatColor.DARK_GRAY + " (Without confirmation)";//usePrefix + ChatColor.DARK_GRAY + " (No confirmation)"/*"(No confirmation, no refunds)"*/;
			lore = StringUtils.concatenate(lore, "", usePrefix + /*ChatColor.DARK_GRAY + /*"► " */ChatColor.WHITE + "Shift-left" + ChatColor.GRAY + ": " + quickUseName/* + (!offer.getAmount().equals(FiniteOfferAmount.ONE) ? ChatColor.AQUA + " 1" : "")*/);
			if (quickUseNote != null) {
				lore = StringUtils.concatenate(lore, usePrefix + quickUseNote);
			}
		} else {
			if (offer.getAmount().equals(FiniteOfferAmount.ZERO)) {
				lore = StringUtils.concatenate(lore, "", usePrefix + ChatColor.RED + "Out of stock");
			}
		}
		lore = StringUtils.concatenate(lore, "");
		/*if (youHaveLine != null && offer.getType() == OfferType.SELL) {
			lore = StringUtils.concatenate(lore, ChatColor.GRAY + "(" + youHaveLine + ChatColor.GRAY + ")");
		}*/
		if (gcLine != null/* && offer.getType() == OfferType.SELL*/) {
			lore = StringUtils.concatenate(lore, Locale.separatorLine, Locale.separatorPrefix + /*youHaveLine*/gcLine + ChatColor.GRAY, Locale.separatorLine);
		}
		return new RunnableStaticButton(ItemStackBuilder.createTypicalForInterfaceInventory(offer.getItemDescription().itemizeUnusable()).addLoreWithPossibleSeparatorLine(lore).build(), 22, (clickType, mayBeDoubleClick) -> {
			// For some inexplicable reason, this check seems to be unnecessary here
			//if (!mayBeDoubleClick) {
				FiniteOfferAmount oldMaxAmount = maxAmount;
				Money oldPrice = price;
				try {
					update();
				} catch (PlayerOfflineException e) {}
				if (oldMaxAmount.equals(maxAmount) && oldPrice.equals(price)) {
					// So at this time, the max amount and price are valid (and haven't changed between the last display update of this inventory to the player, and the actual time of clicking the button)
					switch (clickType) {
					case LEFT:
					{
						if (canUseOne()) {
							applyToListeners(listener -> listener instanceof UseFiniteItemAmountOfferInventoryListener, listener -> ((UseFiniteItemAmountOfferInventoryListener) listener).onLeftClickToUse(price, maxAmount));
						}
						break;
					}
					case RIGHT:
					{
						if (canUseMoreThanOne()) {
							applyToListeners(listener -> listener instanceof UseFiniteItemAmountOfferInventoryListener, listener -> ((UseFiniteItemAmountOfferInventoryListener) listener).onRightToClickToEnterCustomAmount(price, maxAmount));
						}
						break;
					}
					case SHIFT_LEFT:
					{
						if (canUseOne()) {
							applyToListeners(listener -> listener instanceof UseFiniteItemAmountOfferInventoryListener, listener -> ((UseFiniteItemAmountOfferInventoryListener) listener).onShiftLeftClickToQuickUse(price, maxAmount));
						}
						break;
					}
					}
				}
			//}
		});
	}
	
}
