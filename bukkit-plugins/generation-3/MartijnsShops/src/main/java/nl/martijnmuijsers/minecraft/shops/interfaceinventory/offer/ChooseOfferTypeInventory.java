package nl.martijnmuijsers.minecraft.shops.interfaceinventory.offer;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import nl.martijnmuijsers.minecraft.shops.offer.OfferManager;
import nl.martijnmuijsers.minecraft.shops.offer.OfferType;
import nl.martijnmuijsers.minecraft.shops.player.permission.MartijnsShopsPermission;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventoryListener;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.DynamicButtonsWithExitButtonInventory;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.RunnableStaticButton;
import nl.martijnmuijsers.util.minecraft.item.ItemStackBuilder;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public class ChooseOfferTypeInventory extends DynamicButtonsWithExitButtonInventory {
	
	public static final ItemStack buyItemStack = ItemStackBuilder.createUnusable(Material.LIGHT_BLUE_TERRACOTTA)
			.setDisplayNameComponent(
					Component.text(OfferType.BUY.capitalizedUseWord).color(OfferType.BUY.preferredTextColor).decorate(TextDecoration.BOLD)
					)
//			FormattingUtils.formatMiniMessageWithDefinitions("<%color><bold>%word</bold></%color>", "color", "" + OfferType.BUY.preferredChatColor.name().toLowerCase(), "word", OfferType.BUY.capitalizedUseWord))
			/*.setLore(ChatColor.GRAY + "Reverse money to buy something""Buy something you don't have")*/
			.build();
	public static final ItemStack sellItemStack = ItemStackBuilder.createUnusable(Material.YELLOW_TERRACOTTA)
			.setDisplayNameComponent(
					Component.text(OfferType.SELL.capitalizedUseWord).color(OfferType.SELL.preferredTextColor).decorate(TextDecoration.BOLD)
					)
//			FormattingUtils.formatMiniMessageWithDefinitions("<%color><bold>%word</bold></%color>", "color", "" + OfferType.SELL.preferredChatColor.name().toLowerCase(), "word", OfferType.SELL.capitalizedUseWord))
			/*.setLore(ChatColor.GRAY + "Sell an item you have")*/
			.build();
	static final ItemStack linkItemStack = ItemStackBuilder.createUnusable(Material.LIME_TERRACOTTA)
			.setDisplayNameComponent(
					Component.text("Link").color(NamedTextColor.GREEN).decorate(TextDecoration.BOLD)
					)
//			FormattingUtils.formatMiniMessageWithDefinitions("<green><bold>Link</bold></green>"))
			.setLoreComponent(
					Component.text("Link an existing offer to this block").color(NamedTextColor.GRAY)
					)
//			.setLoreComponent(FormattingUtils.formatMiniMessageWithDefinitions("<gray>Link an existing offer to this block</gray>"))
			.build();
	
	static final Function<InterfaceInventoryListener, Boolean> listenerCondition = listener -> listener instanceof ChooseOfferTypeInventoryListener;
	static final Consumer<InterfaceInventoryListener> buyListenerConsumer = getListenerConsumer(OfferType.BUY);
	static final Consumer<InterfaceInventoryListener> sellListenerConsumer = getListenerConsumer(OfferType.SELL);
	static final Consumer<InterfaceInventoryListener> linkListenerConsumer = listener -> ((ChooseOfferTypeInventoryListener) listener).onLink();
	
	protected static final int size = 45;
	
	public ChooseOfferTypeInventory(Player player, Component upperTitle, ExitButton exitButton, InterfaceInventoryListener... listeners) {
		super(player, upperTitle, exitButton, size, listeners);
	}
	
	@Override
	public void onClickLower(int slot, ClickType clickType, boolean mayBeDoubleClick) {
		try {
			ItemStack stack = getPlayer().getPlayer().getInventory().getItem(slot);
			if (stack != null) {
				applyToListeners(listener -> listener instanceof ChooseOfferTypeInventoryListener, listener -> ((ChooseOfferTypeInventoryListener) listener).onSelectItemStackFromLower(stack));
			}
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
	}
	
	static Consumer<InterfaceInventoryListener> getListenerConsumer(OfferType offerType) {
		return listener -> ((ChooseOfferTypeInventoryListener) listener).onChoose(offerType);
	}
	
	@Override
	public List<RunnableStaticButton> getButtons() {
		List<RunnableStaticButton> buttons = new ArrayList<>();
		buttons.add(new RunnableStaticButton(buyItemStack, getBuyButtonIndex(), clickType -> applyToListeners(listenerCondition, buyListenerConsumer)));
		buttons.add(new RunnableStaticButton(sellItemStack, getSellButtonIndex(), clickType -> applyToListeners(listenerCondition, sellListenerConsumer)));
		if (displayLinkButton()) {
			buttons.add(new RunnableStaticButton(linkItemStack, getLinkButtonIndex(), clickType -> applyToListeners(listenerCondition, linkListenerConsumer)));
		}
		return buttons;
	}
	
	public int getBuyButtonIndex() {
		return 11;
	}
	
	public int getSellButtonIndex() {
		return 15;
	}
	
	public int getLinkButtonIndex() {
		return 31;
	}
	
	public boolean displayLinkButton() {
		try {
			if (MartijnsShopsPermission.LINK_OTHERS.has(getPlayer()) && !OfferManager.instance().getOffers().isEmpty()) {
				return true;
			}
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		return !OfferManager.instance().getOffersByOwner(getPlayer()).isEmpty();
	}
	
}
