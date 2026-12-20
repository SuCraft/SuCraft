package nl.martijnmuijsers.minecraft.shops.locale;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import lombok.experimental.UtilityClass;
import nl.martijnmuijsers.minecraft.shops.command.CommandName;
import nl.martijnmuijsers.minecraft.shops.economy.Money;
import nl.martijnmuijsers.minecraft.shops.linkedshop.blockshop.BlockShop;
import nl.martijnmuijsers.minecraft.shops.offer.ItemOffer;
import nl.martijnmuijsers.minecraft.shops.offer.Offer;
import nl.martijnmuijsers.minecraft.shops.offer.OfferId;
import nl.martijnmuijsers.minecraft.shops.offer.OfferType;
import nl.martijnmuijsers.minecraft.shops.offer.amount.FiniteOfferAmount;
import nl.martijnmuijsers.minecraft.shops.offer.amount.ItemAmountOffer;
import nl.martijnmuijsers.minecraft.shops.offer.amount.OfferAmount;
import nl.martijnmuijsers.minecraft.shops.player.settings.PlayerSettingsManager;
import nl.martijnmuijsers.util.minecraft.item.ItemDescription;
import nl.martijnmuijsers.util.minecraft.item.StandardItemStackNameManager;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.PlayerNameUnknownException;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;
import nl.martijnmuijsers.util.string.StringUtils;

@UtilityClass
public final class Locale {
	
	// TODO make this all configurable
	
	private final String ITEMSTACK_CANNOT_BE_TRADED = ChatColor.RED
			+ "Sorry, that item can not be traded via shops.";
	private final String SELECT_BLOCK_TO_CREATE_SHOP = ChatColor.AQUA
			+ "Right-click where you want to create a shop.";
	private final String BLOCK_INVALID_FOR_SHOP = ChatColor.RED + "A shop cannot be created on that block type.";
	private final String ABOVE_BLOCK_NOT_EMPTY = ChatColor.RED + "The block above that block is not empty.";
	private final String NO_PERMISSION_FOR_SHOP_AT_BLOCK = ChatColor.RED + "You cannot create a shop here.";
	private final String SHOP_CREATION_CANCELLED = ChatColor.GRAY + "Shop creation cancelled.";
	private final String SHOP_CREATION_CANCELLED_TOGGLE_SNEAK_SHOPS = ChatColor.GRAY + "(Toggle creating shops by sneaking with " + "/" + CommandName.TOGGLE_SNEAK_SHOPS.name + ").";
	private final String SHOP_CREATION_SNEAK_SHOPS_SETTING_SET = ChatColor.GRAY + "Creating shops by sneaking is now " + ChatColor.WHITE + "%w" + ChatColor.GRAY + ".";
	private final String SHOP_USE_CANCELLED_WALKED_AWAY = ChatColor.GRAY + "(You walked away, shop interaction closed.)";
	private final String SHOP_MANAGE_CANCELLED_WALKED_AWAY = SHOP_USE_CANCELLED_WALKED_AWAY;
	private final String SELECTING_BLOCK_TO_CREATE_SHOP_CANCELLED = SHOP_CREATION_CANCELLED;
	private final String OFFER_SUCCESSFULLY_CREATED = ChatColor.GRAY + "Offer created:";
	private final String OFFER_SUCCESSFULLY_UPDATED = ChatColor.GRAY + "Offer updated:";
	private final String OFFER_REMOVED = ChatColor.RED + "The offer was removed.";
	private final String OFFER_SUCCESSFULLY_LINKED_TO_BLOCK = ChatColor.GREEN
			+ "%t offer is now linked to this block.";
	private final String BLOCK_SHOP_UNLINKED_OWN = ChatColor.GREEN + "Your offer was unlinked from the block.";
	private final String BLOCK_SHOP_UNLINKED_OTHER = ChatColor.GREEN + "The offer was unlinked from the block.";
	// This still calls them 'blocks' instead of 'linked shops' for easier understanding now
	private final String OFFER_COMPLETELY_UNLINKED_SINGLE = ChatColor.GREEN
			+ "The block linked to your offer has been unlinked.";
	// This still calls them 'blocks' instead of 'linked shops' for easier understanding now
	private final String OFFER_COMPLETELY_UNLINKED_MULTIPLE = ChatColor.GREEN
			+ "The %a blocks linked to your offer have been unlinked.";
	private final String OFFER_ALREADY_EXISTS_AT_BLOCK_COORDINATES = ChatColor.RED
			+ "A different offer was already linked to this block.";
	//private final String INPUT_CANCELLED = ChatColor.GRAY + "Input cancelled.";
	private final String INPUT_AMOUNT_HOW_TO_CANCEL = ChatColor.GRAY + "You can cancel setting a new amount by typing " + ChatColor.RED + "cancel"
			+ ChatColor.GRAY + ".";
	private final String INPUT_AMOUNT = ChatColor.WHITE + "Type the " + ChatColor.AQUA + ChatColor.BOLD
			+ "%a" + ChatColor.WHITE + " in " + ChatColor.BOLD + "chat" + ChatColor.WHITE + " and "
			+ ChatColor.BOLD + "press enter:";
	private final String INPUT_AMOUNT_MAX = ChatColor.WHITE + "Type the " + ChatColor.AQUA + ChatColor.BOLD
			+ "%a" + ChatColor.GRAY + " (max " + ChatColor.AQUA + "%m" + ChatColor.GRAY + ")" + ChatColor.WHITE + " in " + ChatColor.BOLD + "chat" + ChatColor.WHITE + " and "
			+ ChatColor.BOLD + "press enter:";
	private final String INPUT_AMOUNT_CRAZY_NUMBER = ChatColor.WHITE + "%i" + ChatColor.GRAY
			+ " is an insane number, are you trading atoms? " + INPUT_AMOUNT_HOW_TO_CANCEL;
	private final String INPUT_AMOUNT_NOT_AN_INTEGER = ChatColor.WHITE + "%i" + ChatColor.GRAY
			+ " is not an integer. " + INPUT_AMOUNT_HOW_TO_CANCEL;
	private final String INPUT_NEGATIVE = ChatColor.WHITE + "%i" + ChatColor.GRAY + " is a negative number. " + INPUT_AMOUNT_HOW_TO_CANCEL;
	private final String INPUT_AMOUNT_TOO_HIGH_GENERAL_MAX = ChatColor.WHITE + "%i" + ChatColor.GRAY
			+ " is too high. The maximum amount for an offer is " + ChatColor.AQUA + FiniteOfferAmount.MAX
			+ ChatColor.GRAY + ". " + INPUT_AMOUNT_HOW_TO_CANCEL;
	private final String INPUT_AMOUNT_TOO_HIGH_SPECIFIC_MAX = ChatColor.WHITE + "%i" + ChatColor.GRAY
			+ " is too high. The maximum amount you can enter is " + ChatColor.AQUA + "%m"
			+ ChatColor.GRAY + ". " + INPUT_AMOUNT_HOW_TO_CANCEL;
	private final String INPUT_PRICE_HOW_TO_CANCEL = ChatColor.GRAY + "You can cancel setting a new price by typing " + ChatColor.RED + "cancel"
			+ ChatColor.GRAY + ".";
	private final String INPUT_PRICE = ChatColor.WHITE + "Type the " + ChatColor.YELLOW + ChatColor.BOLD
			+ "new price" + ChatColor.WHITE + " in " + ChatColor.BOLD + "chat" + ChatColor.WHITE + " and "
			+ ChatColor.BOLD + "press enter:";
	private final String INPUT_PRICE_CRAZY_NUMBER = ChatColor.WHITE + "%i" + ChatColor.GRAY
			+ " is not a reasonable number. I don't know how you ever came up with that number but it must be some dark magic. " + INPUT_PRICE_HOW_TO_CANCEL;
	private final String INPUT_PRICE_NOT_A_NUMBER = ChatColor.WHITE + "%i" + ChatColor.GRAY
			+ " is not a number. " + INPUT_PRICE_HOW_TO_CANCEL;
	private final String INPUT_PRICE_TOO_HIGH = ChatColor.WHITE + "%i" + ChatColor.GRAY
			+ " is too high. The maximum price of an item is " + ChatColor.YELLOW + Money.MAX_OFFER_PRICE + ChatColor.GRAY
			+ ". " + INPUT_PRICE_HOW_TO_CANCEL;
	private final String INPUT_PRICE_TOO_PRECISE = ChatColor.WHITE + "%i" + ChatColor.GRAY
			+ " has more than two decimals. " + INPUT_PRICE_HOW_TO_CANCEL;
	private final String INPUT_PRICE_CONTAINS_COMMA = ChatColor.WHITE + "%i" + ChatColor.GRAY
			+ " contains a comma (\",\"). To avoid confusion, please use a dot (\".\") before decimals, like \"4.3\" or \"1.55\". " + INPUT_PRICE_HOW_TO_CANCEL;
	private final String SHOP_BLOCK_CHANGED_INVALID = ChatColor.RED
			+ "The block you clicked changed; you cannot create a shop on the current type.";
	private final String SHOP_BLOCK_INVALID = ChatColor.WHITE
			+ "You cannot create a shop on that type of block.";
	private final String COLLECTION_BOX_NO_MONEY_OR_ITEMS = ChatColor.DARK_AQUA
			+ "Your collection box is currently empty.";
	private final String COLLECTION_BOX_NO_MONEY = ChatColor.DARK_AQUA
			+ "There is no money in your collection box.";
	private final String COLLECTION_BOX_NO_ITEMS = ChatColor.DARK_AQUA
			+ "There are no items in your collection box.";
	private final String COLLECTED_MONEY_FROM_COLLECTION_BOX = ChatColor.GRAY + "You collected "
			+ ChatColor.WHITE + "%p" + ChatColor.GRAY + ", you now have " + ChatColor.WHITE + "%t"
			+ ChatColor.GRAY + ".";
	private final String COLLECTED_ITEMS_FROM_COLLECTION_BOX = ChatColor.DARK_AQUA + "You collected "
			+ ChatColor.AQUA + "%i" + ChatColor.DARK_AQUA + ".";
	private final String MONEY_ADDED_TO_COLLECTION_BOX = ChatColor.AQUA + "%p" + ChatColor.DARK_AQUA
			+ " %h been added to your collection box.";
	private final String MONEY_TAKEN_FROM_COLLECTION_BOX = ChatColor.AQUA + "%p" + ChatColor.DARK_AQUA
			+ " %h been taken from your collection box.";
	private final String ITEM_ADDED_TO_COLLECTION_BOX = ChatColor.AQUA + "%i" + ChatColor.DARK_AQUA
			+ " %h been added to your collection box.";
	private final String ITEM_TAKEN_FROM_COLLECTION_BOX = ChatColor.AQUA + "%i" + ChatColor.DARK_AQUA
			+ " %h been taken from your collection box.";
	private final String ITEM_DROPPED_NON_FIT = ChatColor.AQUA + "%i" + ChatColor.DARK_AQUA
			+ " %h been dropped since %t couldn't fit in your inventory.";
	private final String ITEM_ADDED_TO_INVENTORY = ChatColor.AQUA + "%i" + ChatColor.DARK_AQUA
			+ " %h been stored in your inventory.";
	private final String ITEM_TAKEN_FROM_INVENTORY = ChatColor.AQUA + "%i" + ChatColor.DARK_AQUA
			+ " %h been taken from your inventory.";
	private final String COLLECTION_BOX_HAS_MONEY_AND_ITEMS = ChatColor.DARK_AQUA
			+ "Your collection box has money and items for you to collect!";
	private final String COLLECTION_BOX_HAS_MONEY = ChatColor.DARK_AQUA
			+ "Your collection box has money for you to collect!";
	private final String COLLECTION_BOX_HAS_ITEMS = ChatColor.DARK_AQUA
			+ "Your collection box has items for you to collect!";
	private final String MONEY_TAKEN_OUT_TO_WALLET = ChatColor.GRAY + "You took out " + ChatColor.WHITE + "%p"
			+ ChatColor.GRAY + ", now you have " + ChatColor.WHITE + "%t" + ChatColor.GRAY + ".";
	private final String MONEY_ENTERED_FROM_WALLET = ChatColor.GRAY + "You put in " + ChatColor.WHITE + "%p"
			+ ChatColor.GRAY + ", now you have " + ChatColor.WHITE + "%t" + ChatColor.GRAY + ".";
	
	private final Set<PlayerIdentifier> onHold = new HashSet<>();
	private final Map<PlayerIdentifier, List<String>> heldMessages = new HashMap<>();
	
	public void hold(PlayerIdentifier playerIdentifier) {
		onHold.add(playerIdentifier);
	}
	
	public void unhold(PlayerIdentifier playerIdentifier) {
		onHold.remove(playerIdentifier);
	}
	
	public void sendHeldMessages(PlayerIdentifier playerIdentifier) {
		List<String> messages = heldMessages.get(playerIdentifier);
		try {
			Player player = playerIdentifier.getPlayer();
			if (messages != null) {
				for (String message : messages) {
					sendMessageUnheld(player, message);
				}
			}
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {
		}
		heldMessages.remove(playerIdentifier);
	}
	
	public void sendMessage(Player player, String message) {
		PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(player);
		if (onHold.contains(playerIdentifier)) {
			List<String> lines = heldMessages.get(playerIdentifier);
			if (lines == null) {
				lines = new ArrayList<>();
				heldMessages.put(playerIdentifier, lines);
			}
			lines.add(message);
			return;
		}
		player.sendMessage(message);
	}
	
	public void sendMessageUnheld(Player player, String message) {
		player.sendMessage(message);
	}
	
	public void sendOfferOneLineDescription(Player player, Offer offer) {
		sendMessage(player, /* ChatColor.DARK_GRAY + "- " + */offer.getOneLineDescription());
	}
	
	public void sendItemStackCanNotBeTraded(Player player, @SuppressWarnings("unused") ItemStack itemStack) {
		sendMessage(player, ITEMSTACK_CANNOT_BE_TRADED);
	}
	
	public void sendSelectBlockToCreateShop(Player player) {
		sendMessage(player, SELECT_BLOCK_TO_CREATE_SHOP);
	}
	
	public void sendBlockInvalidForShop(Player player) {
		sendMessage(player, BLOCK_INVALID_FOR_SHOP);
	}
	
	public void sendAboveBlockNotEmpty(Player player) {
		sendMessage(player, ABOVE_BLOCK_NOT_EMPTY);
	}
	
	public void sendNoPermissionForShopAtBlock(Player player) {
		sendMessage(player, NO_PERMISSION_FOR_SHOP_AT_BLOCK);
	}
	
	public void sendShopCreationCancelled(Player player, boolean wasStartedBySneaking) {
		sendMessage(player, SHOP_CREATION_CANCELLED);
		if (wasStartedBySneaking) {
			sendMessage(player, SHOP_CREATION_CANCELLED_TOGGLE_SNEAK_SHOPS);
		}
	}
	
	public void sendShopCreationSneakShopsEnabledSettingSet(Player player, boolean sneakShopsEnabled) {
		sendMessage(player, SHOP_CREATION_SNEAK_SHOPS_SETTING_SET.replace("%w", sneakShopsEnabled?"on":"off"));
	}
	
	public void sendShopUseCancelledWalkedAway(Player player) {
		sendMessage(player, SHOP_USE_CANCELLED_WALKED_AWAY);
	}
	
	public void sendShopManageCancelledWalkedAway(Player player) {
		sendMessage(player, SHOP_MANAGE_CANCELLED_WALKED_AWAY);
	}
	
	public void sendSelectingBlockToCreateShopCancelled(Player player) {
		sendMessage(player, SELECTING_BLOCK_TO_CREATE_SHOP_CANCELLED);
	}
	
	public void sendOfferSuccessfullyCreated(Player player, Offer offer) {
		sendMessage(player, OFFER_SUCCESSFULLY_CREATED);
		sendOfferOneLineDescription(player, offer);
	}
	
	public void sendOfferSuccessfullyCreatedRemotely(Player player, Offer offer) {
		sendOfferSuccessfullyCreated(player, offer);
	}
	
	public void sendOfferRemoved(Player player, @SuppressWarnings("unused") Offer offer) {
		sendMessage(player, OFFER_REMOVED);
	}
	
	public void sendOfferSuccessfullyLinkedToBlock(Player player, ItemOffer offer) {
		sendMessage(player, OFFER_SUCCESSFULLY_LINKED_TO_BLOCK.replace("%t", offer.getOwner().equals(PlayerIdentifier.getByPlayer(player))?"Your":"The"));
	}
	
	public void sendOfferSuccessfullyCreatedAndLinkedToBlock(Player player, ItemOffer offer) {
		sendOfferSuccessfullyCreated(player, offer);
		sendOfferSuccessfullyLinkedToBlock(player, offer);
	}
	
	public void sendOfferSuccessfullyUpdated(Player player, ItemOffer offer) {
		sendMessage(player, OFFER_SUCCESSFULLY_UPDATED);
		sendOfferOneLineDescription(player, offer);
	}
	
	public void sendOwnBlockShopUnlinked(Player player, @SuppressWarnings("unused") BlockShop blockShop) {
		sendMessage(player, BLOCK_SHOP_UNLINKED_OWN);
	}
	
	public void sendOtherBlockShopUnlinked(Player player, @SuppressWarnings("unused") BlockShop blockShop) {
		sendMessage(player, BLOCK_SHOP_UNLINKED_OTHER);
	}
	
	public void sendOfferCompletelyUnlinked(Player player, Offer offer) {
		int numberOfLinkedShops = offer.getLinkedShops().size();
		if (numberOfLinkedShops == 1) {
			sendMessage(player, OFFER_COMPLETELY_UNLINKED_SINGLE);
		} else {
			sendMessage(player, OFFER_COMPLETELY_UNLINKED_MULTIPLE.replace("%a", "" + numberOfLinkedShops));
		}
	}
	
	public void sendOfferAlreadyExistsAtBlockCoordinates(Player player) {
		sendMessage(player, OFFER_ALREADY_EXISTS_AT_BLOCK_COORDINATES);
	}
	
	/*public void sendInputCancelled(Player player) {
		sendMessage(player, INPUT_CANCELLED);
	}*/
	
	public void sendInputAmount(Player player, Supplier<Optional<FiniteOfferAmount>> maxAmountSupplier, String amountText) {
		Optional<FiniteOfferAmount> optionalMaxAmount = maxAmountSupplier.get();
		if (!optionalMaxAmount.isPresent()) {
			sendMessage(player, INPUT_AMOUNT.replace("%a", amountText));
		} else {
			sendMessage(player, INPUT_AMOUNT_MAX.replace("%a", amountText).replace("%m", optionalMaxAmount.get().toString()));
		}
	}
	
	public void sendInputAmountCrazyNumber(Player player, String input, @SuppressWarnings("unused") Supplier<Optional<FiniteOfferAmount>> maxAmountSupplier) {
		sendMessage(player, INPUT_AMOUNT_CRAZY_NUMBER.replace("%i", input));
	}
	
	public void sendInputAmountNotAnInteger(Player player, String input, @SuppressWarnings("unused") Supplier<Optional<FiniteOfferAmount>> maxAmountSupplier) {
		sendMessage(player, INPUT_AMOUNT_NOT_AN_INTEGER.replace("%i", input));
	}
	
	public void sendInputAmountNegative(Player player, String input, @SuppressWarnings("unused") Supplier<Optional<FiniteOfferAmount>> maxAmountSupplier) {
		sendMessage(player, INPUT_NEGATIVE.replace("%i", input));
	}
	
	public void sendInputAmountTooHigh(Player player, String input, Supplier<Optional<FiniteOfferAmount>> maxAmountSupplier) {
		Optional<FiniteOfferAmount> maxAmount = maxAmountSupplier.get();
		if (maxAmount.isPresent() && !maxAmount.get().equals(FiniteOfferAmount.MAX)) {
			sendMessage(player, INPUT_AMOUNT_TOO_HIGH_SPECIFIC_MAX.replace("%i", input).replace("%m", maxAmount.get().toString()));
		} else {
			sendMessage(player, INPUT_AMOUNT_TOO_HIGH_GENERAL_MAX.replace("%i", input));
		}
	}
	
	public void sendInputPrice(Player player) {
		sendMessage(player, INPUT_PRICE);
	}
	
	public void sendInputPriceCrazyNumber(Player player, String input) {
		sendMessage(player, INPUT_PRICE_CRAZY_NUMBER.replace("%i", input));
		sendInputPrice(player);
	}
	
	public void sendInputPriceNotANumber(Player player, String input) {
		sendMessage(player, INPUT_PRICE_NOT_A_NUMBER.replace("%i", input));
		sendInputPrice(player);
	}
	
	public void sendInputPriceNegative(Player player, String input) {
		sendMessage(player, INPUT_NEGATIVE.replace("%i", input));
		sendInputPrice(player);
	}
	
	public void sendInputPriceTooHigh(Player player, String input) {
		sendMessage(player, INPUT_PRICE_TOO_HIGH.replace("%i", input));
		sendInputPrice(player);
	}
	
	public void sendInputPriceTooPrecise(Player player, String input) {
		sendMessage(player, INPUT_PRICE_TOO_PRECISE.replace("%i", input));
		sendInputPrice(player);
	}
	
	public void sendInputPriceContainsComma(Player player, String input) {
		sendMessage(player, INPUT_PRICE_CONTAINS_COMMA.replace("%i", input));
		sendInputPrice(player);
	}
	
	public void sendShopBlockChangedInvalid(Player player) {
		sendMessage(player, SHOP_BLOCK_CHANGED_INVALID);
	}
	
	public void sendShopBlockInvalid(Player player) {
		sendMessage(player, SHOP_BLOCK_INVALID);
	}
	
	public void sendCollectionBoxNoMoneyOrItems(Player player) {
		sendMessage(player, COLLECTION_BOX_NO_MONEY_OR_ITEMS);
	}
	
	public void sendCollectionBoxNoMoney(Player player) {
		sendMessage(player, COLLECTION_BOX_NO_MONEY);
	}
	
	public void sendCollectionBoxNoItems(Player player) {
		sendMessage(player, COLLECTION_BOX_NO_ITEMS);
	}
	
	public void sendCollectedMoneyFromCollectionBox(Player player, Money money, Money newTotalMoney) {
		sendMessage(player, COLLECTED_MONEY_FROM_COLLECTION_BOX.replace("%p", money.toStringWithCurrency("" + ChatColor.GOLD))
				.replace("%t", newTotalMoney.toStringWithCurrency("" + ChatColor.GOLD)));
	}
	
	public void sendCollectedItemsFromCollectionBox(Player player, ItemDescription itemDescription, long amount) {
		sendMessage(player, COLLECTED_ITEMS_FROM_COLLECTION_BOX.replace("%i", amount + " " + itemDescription.toString()));
	}
	
	public void sendMoneyAddedToCollectionBox(Player player, Money money) {
		sendMessage(player, MONEY_ADDED_TO_COLLECTION_BOX.replace("%p", money.toStringWithCurrency()).replace("%h",
				(money.equals(Money.ONE)) ? "has" : "have"));
	}
	
	public void sendMoneyTakenFromCollectionBox(Player player, Money money) {
		sendMessage(player, MONEY_TAKEN_FROM_COLLECTION_BOX.replace("%p", money.toStringWithCurrency()).replace("%h",
				(money.equals(Money.ONE)) ? "has" : "have"));
	}
	
	public void sendItemAddedToCollectionBox(Player player, ItemDescription itemDescription, long amount) {
		sendMessage(player, ITEM_ADDED_TO_COLLECTION_BOX.replace("%i", amount + " " + itemDescription.toString())
				.replace("%h", (amount == 1) ? "has" : "have"));
	}
	
	public void sendItemTakenFromCollectionBox(Player player, ItemDescription itemDescription, long amount) {
		sendMessage(player, ITEM_TAKEN_FROM_COLLECTION_BOX.replace("%i", amount + " " + itemDescription.toString())
				.replace("%h", (amount == 1) ? "has" : "have"));
	}
	
	public void sendItemDroppedNonFit(Player player, ItemDescription itemDescription, long amount) {
		sendMessage(player, ITEM_DROPPED_NON_FIT.replace("%i", amount + " " + itemDescription.toString())
				.replace("%h", (amount == 1) ? "has" : "have").replace("%t", (amount == 1) ? "it" : "they"));
	}
	
	public void sendItemAddedToInventory(Player player, ItemDescription itemDescription, long amount) {
		sendMessage(player, ITEM_ADDED_TO_INVENTORY.replace("%i", amount + " " + itemDescription.toString())
				.replace("%h", (amount == 1) ? "has" : "have"));
	}
	
	public void sendItemTakenFromInventory(Player player, ItemDescription itemDescription, long amount) {
		sendMessage(player, ITEM_TAKEN_FROM_INVENTORY.replace("%i", amount + " " + itemDescription.toString())
				.replace("%h", (amount == 1) ? "has" : "have"));
	}
	
	public void sendCollectionBoxHasMoneyAndItems(Player player) {
		sendMessage(player, COLLECTION_BOX_HAS_MONEY_AND_ITEMS);
	}
	
	public void sendCollectionBoxHasMoney(Player player) {
		sendMessage(player, COLLECTION_BOX_HAS_MONEY);
	}
	
	public void sendCollectionBoxHasItems(Player player) {
		sendMessage(player, COLLECTION_BOX_HAS_ITEMS);
	}
	
	public void sendMoneyTakenOutToWallet(Player player, Money money, Money newTotalMoney) {
		sendMessage(player, MONEY_TAKEN_OUT_TO_WALLET.replace("%p", money.toStringWithCurrency("" + ChatColor.GOLD))
				.replace("%t", newTotalMoney.toStringWithCurrency("" + ChatColor.GOLD)));
	}
	
	public void sendMoneyEnteredFromWallet(Player player, Money money, Money newTotalMoney) {
		sendMessage(player, MONEY_ENTERED_FROM_WALLET.replace("%p", money.toStringWithCurrency("" + ChatColor.GOLD))
				.replace("%t", newTotalMoney.toStringWithCurrency("" + ChatColor.GOLD)));
	}
	
	public void sendHelp(Player player) {
		player.sendMessage(ChatColor.GRAY + "" + ChatColor.ITALIC + "Shop commands:");
		player.sendMessage(ChatColor.GREEN + "/" + CommandName.CREATE_SHOP.name + ChatColor.GRAY + " - " + ChatColor.WHITE + "Create a new shop");
		player.sendMessage(ChatColor.GOLD + "/" + CommandName.MANAGE_OFFERS.name + ChatColor.GRAY + " - " + ChatColor.WHITE + "Manage your offers");
		player.sendMessage(ChatColor.AQUA + "/" + CommandName.COLLECT_FROM_COLLECTION_BOX.name + ChatColor.GRAY + " - " + ChatColor.WHITE + "Collect from your collection box");
	}
	
	public String[] getItemOfferLore(ItemOffer offer, boolean includeItemDescription, boolean includeAmount, boolean includeTotalCostIfBuy, boolean includeOwnerName, boolean includeId) {
		if (offer instanceof ItemAmountOffer) {
			return getItemAmountOfferLore((ItemAmountOffer) offer, includeItemDescription, includeAmount, includeTotalCostIfBuy, includeOwnerName, includeId);
		}
		// Not implemented yet
		return new String[0];
	}
	
	public String[] getItemAmountOfferLore(ItemAmountOffer offer, boolean includeItemDescription, boolean includeAmount, boolean includeTotalCostIfBuy, boolean includeOwnerName, boolean includeId) {
		return getItemAmountOfferLore(offer.getType(), includeItemDescription ? Optional.of(offer.getItemDescription()) : Optional.empty(), includeAmount ? Optional.of(offer.getAmount()) : Optional.empty(), offer.getPrice(), includeTotalCostIfBuy, includeOwnerName ? Optional.of(offer.getOwner()) : Optional.empty(), includeId ? Optional.of(offer.getId()) : Optional.empty());
	}
	
	public String[] getItemAmountOfferLore(OfferType type, Optional<ItemDescription> optionalItemDescription, Optional<OfferAmount> amount, Money price, boolean includeTotalCostIfBuy, Optional<PlayerIdentifier> optionalOwner, Optional<OfferId> optionalOfferId) {
		if (optionalOfferId.isPresent()) {
			return Locale.getItemAmountOfferLore(type, optionalItemDescription, amount, price, includeTotalCostIfBuy, optionalOwner, optionalOfferId.get());
		}
		return Locale.getItemAmountOfferLore(type, optionalItemDescription, amount, price, includeTotalCostIfBuy, optionalOwner);
	}
	
	public String[] getItemAmountOfferLore(OfferType type, Optional<ItemDescription> optionalItemDescription, Optional<OfferAmount> amount, Money price, boolean includeTotalCostIfBuy, Optional<PlayerIdentifier> optionalOwner, OfferId id) {
		return StringUtils.concatenate(getItemAmountOfferLore(type, optionalItemDescription, amount, price, includeTotalCostIfBuy, optionalOwner), "", ChatColor.DARK_GRAY + id.toHashtagString());
	}
	
	public String[] getItemAmountOfferLore(OfferType type, Optional<ItemDescription> optionalItemDescription, Optional<OfferAmount> amount, Money price, boolean includeTotalCostIfBuy, Optional<PlayerIdentifier> optionalOwner) {
		String typeIdentifier = type.oneLineDescriptionTypeIdentifier;
		String typeLine = typeIdentifier;
		if (amount.isPresent()) {
			typeLine += " " + ((amount.get().compareTo(FiniteOfferAmount.ZERO) > 0) ? ChatColor.AQUA : ChatColor.RED) + amount.get().toPascalCaseString();
		}
		String[] lore = new String[] {typeLine};
		if (optionalItemDescription.isPresent()) {
			lore = StringUtils.concatenate(lore, ChatColor.GRAY + StandardItemStackNameManager.instance().getStandardName(optionalItemDescription.get()));
		}
		lore = StringUtils.concatenate(lore, ChatColor.GRAY + "for " + ChatColor.YELLOW + price.toStringWithPossiblyCurrency(ChatColor.GRAY) + ChatColor.GRAY + " each");
		if (includeTotalCostIfBuy && type == OfferType.BUY && amount.isPresent() && amount.get() instanceof FiniteOfferAmount) {
			Money totalWorth = price.multiplyUnsafeNonOfferPrice((FiniteOfferAmount) amount.get());
			lore = StringUtils.concatenate(lore, "", ChatColor.DARK_GRAY + "(Total cost " + ChatColor.GRAY + totalWorth.toStringWithPossiblyCurrency(ChatColor.DARK_GRAY) + ChatColor.DARK_GRAY + ")");
		}
		if (optionalOwner.isPresent()) {
			String ownerName;
			try {
				ownerName = PlayerSettingsManager.instance().getPlayerLastLoginNameOrOfflinePlayerName(optionalOwner.get());
			} catch (@SuppressWarnings("unused") PlayerNameUnknownException e) {
				ownerName = optionalOwner.get().getUUID().toString();
			}
			lore = StringUtils.concatenate(lore, "", ChatColor.GRAY + "By " + ChatColor.WHITE + ownerName);
		}
		return lore;
	}
	
	public String[] getUnclosedItemOfferLore(ItemOffer offer, boolean clearSellTypeIdentifier, boolean includeItemDescription, boolean includeAmount, boolean includeTotalCostIfBuy, boolean includeOwnerName, boolean includeOwnerAtType, boolean includeOwnerAtBottom, boolean includeId) {
		if (offer instanceof ItemAmountOffer) {
			return getUnclosedItemAmountOfferLore((ItemAmountOffer) offer, clearSellTypeIdentifier, includeItemDescription, includeAmount, includeTotalCostIfBuy, includeOwnerName, includeOwnerAtType, includeOwnerAtBottom, includeId);
		}
		// Not implemented yet
		return new String[0];
	}
	
	public String[] getUnclosedItemAmountOfferLore(ItemAmountOffer offer, boolean clearSellTypeIdentifier, boolean includeItemDescription, boolean includeAmount, boolean includeTotalCostIfBuy, boolean includeOwnerName, boolean includeOwnerAtType, boolean includeOwnerAtBottom, boolean includeId) {
		return getUnclosedItemAmountOfferLore(offer.getType(), clearSellTypeIdentifier, includeItemDescription ? Optional.of(offer.getItemDescription()) : Optional.empty(), includeAmount ? Optional.of(offer.getAmount()) : Optional.empty(), offer.getPrice(), includeTotalCostIfBuy, includeOwnerName ? Optional.of(offer.getOwner()) : Optional.empty(), includeOwnerAtType, includeOwnerAtBottom, includeId ? Optional.of(offer.getId()) : Optional.empty());
	}
	
	public static final String separatorLine = ChatColor.DARK_GRAY + "\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508\u2508";
	public static final String separatorPrefix = ChatColor.DARK_GRAY + "\u250a  ";
	public static final String indent = "  ";
	
	public String[] getUnclosedItemAmountOfferLore(OfferType type, boolean clearSellTypeIdentifier, Optional<ItemDescription> optionalItemDescription, Optional<OfferAmount> amount, Money price, boolean includeTotalCostIfBuy, Optional<PlayerIdentifier> optionalOwner, boolean includeOwnerAtType, boolean includeOwnerAtBottom, Optional<OfferId> optionalOfferId) {
		String[] lore = new String[0];
		String ownerName = null;
		if (optionalOwner.isPresent()) {
			try {
				ownerName = PlayerSettingsManager.instance().getPlayerLastLoginNameOrOfflinePlayerName(optionalOwner.get());
			} catch (@SuppressWarnings("unused") PlayerNameUnknownException e) {
				ownerName = optionalOwner.get().getUUID().toString();
			}
		}
		/*if (ownerName != null) {
			lore = StringUtils.concatenate(lore, separatorLine);
			lore = StringUtils.concatenate(lore, ChatColor.GRAY + ownerName + ChatColor.DARK_GRAY + "'s shop");
		}*/
		//String otherPrefix = "  ";
		lore = StringUtils.concatenate(lore, separatorLine);
		String typeIdentifierLine = type.oneLineDescriptionTypeIdentifierActive + " ";
		if (ownerName != null && includeOwnerAtType) {
			typeIdentifierLine = ChatColor.GRAY + ownerName + ChatColor.DARK_GRAY + " is " + typeIdentifierLine.toLowerCase();
		}
		if (type == OfferType.SELL && clearSellTypeIdentifier) {
			typeIdentifierLine = null;
		}
		if (typeIdentifierLine != null) {
			lore = StringUtils.concatenate(lore, typeIdentifierLine);
		}
		String typeLine = "";
		if (amount.isPresent()) {
			typeLine += ((amount.get().compareTo(FiniteOfferAmount.ZERO) > 0) ? ChatColor.AQUA : ChatColor.RED) + amount.get().toPascalCaseString();
		}
		if (optionalItemDescription.isPresent()) {
			typeLine += ChatColor.WHITE + " " + optionalItemDescription.get().toString();
		}
		/*if (ownerName != null) {
			lore = StringUtils.concatenate(lore, ChatColor.DARK_GRAY + ownerName + ":");
		}*/
		lore = StringUtils.concatenate(lore, typeLine);
		/*if (optionalItemDescription.isPresent()) {
			lore = StringUtils.concatenate(lore, ChatColor.GRAY + StandardItemStackNameManager.instance().getStandardName(optionalItemDescription.get()));
		}*/
		String priceLine = ChatColor.GRAY + "for " + ChatColor.YELLOW + price.toStringWithPossiblyCurrency(ChatColor.GRAY);
		if (amount.isPresent() && !(amount.get().equals(FiniteOfferAmount.ZERO) || amount.get().equals(FiniteOfferAmount.ONE))) {
			priceLine += ChatColor.DARK_GRAY + " (each)";
		}
		lore = StringUtils.concatenate(lore, priceLine);
		if (includeTotalCostIfBuy && type == OfferType.BUY && amount.isPresent() && amount.get() instanceof FiniteOfferAmount) {
			Money totalWorth = price.multiplyUnsafeNonOfferPrice((FiniteOfferAmount) amount.get());
			lore = StringUtils.concatenate(lore, "", ChatColor.DARK_GRAY + "(Total cost: " + ChatColor.GRAY + totalWorth.toStringWithPossiblyCurrency(ChatColor.DARK_GRAY) + ChatColor.DARK_GRAY + ")");
		}
		//lore = StringUtils.prefixAll(lore, separatorPrefix, line -> !line.equals(separatorLine)).toArray(String[]::new);
		lore = StringUtils.concatenate(lore, separatorLine);
		if (ownerName != null && includeOwnerAtBottom) {
			lore = StringUtils.concatenate(lore, ChatColor.GRAY + "By " + ChatColor.WHITE + ownerName);
		}
		if (optionalOfferId.isPresent()) {
			lore = StringUtils.concatenate(lore, ChatColor.DARK_GRAY + optionalOfferId.get().toHashtagString());
		}
		lore = StringUtils.concatenate(lore, true, separatorLine);
		//lore = StringUtils.prefixAll(lore, otherPrefix, line -> !(line.equals(separatorLine) || line.startsWith(separatorPrefix))).toArray(String[]::new);
		lore = StringUtils.prefixAll(lore, separatorPrefix, line -> !line.equals(separatorLine)).toArray(String[]::new);
		return lore;
	}
	
}
