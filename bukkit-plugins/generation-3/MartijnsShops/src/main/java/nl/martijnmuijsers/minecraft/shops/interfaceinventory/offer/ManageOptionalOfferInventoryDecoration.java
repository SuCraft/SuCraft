package nl.martijnmuijsers.minecraft.shops.interfaceinventory.offer;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.kyori.adventure.text.JoinConfiguration;
import org.bukkit.Material;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import nl.martijnmuijsers.minecraft.shops.linkedshop.LinkedShop;
import nl.martijnmuijsers.minecraft.shops.offer.Offer;
import nl.martijnmuijsers.minecraft.shops.offer.OfferId;
import nl.martijnmuijsers.minecraft.shops.player.permission.MartijnsShopsPermission;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventoryListener;
import nl.martijnmuijsers.util.minecraft.item.ItemStackBuilder;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

public interface ManageOptionalOfferInventoryDecoration {

	public static final int topBarRemoveButtonIndex = 8;
	public static final ItemStack removeButtonItemStack = ItemStackBuilder.createUnusable(Material.RED_TERRACOTTA)
			.setDisplayNameComponent(
					Component.text("Remove").color(NamedTextColor.DARK_RED).decorate(TextDecoration.BOLD)
//					FormattingUtils.formatMiniMessageWithDefinitions("<dark_red><bold>Remove</bold></dark_red>")
					)
			.setLoreComponent(
					Component.text("Remove offer").color(NamedTextColor.GRAY)
//					FormattingUtils.formatMiniMessageWithDefinitions("Remove offer")
					)
			.build();
	public static final int topBarUnlinkAllButtonIndex = 7;
	public static final ItemStack unlinkAllButtonItemStack = ItemStackBuilder.createUnusable(Material.BLACK_TERRACOTTA)
			.setDisplayNameComponent(
					Component.text("Unlink all").color(NamedTextColor.DARK_GREEN).decorate(TextDecoration.BOLD)
//					FormattingUtils.formatMiniMessageWithDefinitions("<dark_green><bold>Unlink all</bold></dark_green>")
					)
			.build();
	public static final int topBarUnlinkButtonIndex = 6;
	public static final ItemStack unlinkButtonItemStack = ItemStackBuilder.createUnusable(Material.GREEN_TERRACOTTA)
			.setDisplayNameComponent(
					Component.text("Unlink").color(NamedTextColor.DARK_GREEN).decorate(TextDecoration.BOLD)
//					FormattingUtils.formatMiniMessageWithDefinitions("<dark_green><bold>Unlink</bold></dark_green>")
					)
			.setLoreComponent(
					Component.text("Unlink this shop").color(NamedTextColor.GRAY)
//					FormattingUtils.formatMiniMessageWithDefinitions("<gray>Unlink this shop</gray>")
					)
			.build();

	public static final int size = 45;

	public default ItemStack getUnlinkButtonItemStack() {
		return unlinkButtonItemStack;
	}

	public Supplier<? extends Optional<? extends Offer>> getOptionalOfferSupplier();
	public boolean isCanShowUnlinkButton();
	public boolean isCanShowUnlinkAllButton();
	public boolean isCanShowRemoveButton();
	public boolean isShowUnlinkButton();
	public boolean isShowUnlinkAllButton();
	public boolean isShowRemoveButton();
	public void setShowUnlinkButton(boolean showUnlinkButton);
	public void setShowUnlinkAllButton(boolean showUnlinkAllButton);
	public void setShowRemoveButton(boolean showRemoveButton);

	public default ItemStack getUnlinkAllButtonItemStack() {
		List<LinkedShop> linkedShops = getOptionalOfferSupplier().get().get().getLinkedShops();
		int numberOfLinkedShops = linkedShops.size();
		List<Component> loreLines = new ArrayList<>();
		// This still calls them 'blocks' instead of 'linked shops' for easier understanding now
		loreLines.add(
				Component.join(JoinConfiguration.separator(Component.empty()),
						Component.text("Unlink " + ((numberOfLinkedShops==1)?"":"all ")),
						Component.text(numberOfLinkedShops).color(NamedTextColor.WHITE),
						Component.text(" block" + ((numberOfLinkedShops==1)?"":"s") + ":")
						)
				.color(NamedTextColor.GRAY)
//				FormattingUtils.formatMiniMessageWithDefinitions("<gray>Unlink " + ((numberOfLinkedShops==1)?"":"all ") + "<white>" + numberOfLinkedShops + "</white> block" + ((numberOfLinkedShops==1)?"":"s") + ":</gray>")
				);
		for (LinkedShop linkedShop : linkedShops) {
			try {
				loreLines.add(
						Component.text("• " + linkedShop.getLocationLoreLine(getPlayer().getPlayer())).color(NamedTextColor.DARK_GRAY)
//						FormattingUtils.formatMiniMessageWithDefinitions("<dark_gray>• %location</dark_gray", "location", )
						);
			} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		}
		return ItemStackBuilder.createTypicalForInterfaceInventory(unlinkAllButtonItemStack).setLoreComponent(loreLines).build();
	}

	public void superOnTopBarClick(int index, ClickType clickType, boolean mayBeDoubleClick);

	public void applyToListeners(Function<InterfaceInventoryListener, Boolean> conditionFunction, Consumer<InterfaceInventoryListener> consumer);

    public default void onTopBarClickManageOptionalOfferInventoryDecoration(int index, ClickType clickType, boolean mayBeDoubleClick) {
		if (index == topBarUnlinkButtonIndex && isShowUnlinkButton()) {
			applyToListeners(listener -> listener instanceof ManageOptionalOfferInventoryListener, listener -> ((ManageOptionalOfferInventoryListener) listener).onClickUnlinkButton(getSettings()));
			return;
		}
		if (index == topBarUnlinkAllButtonIndex && isShowUnlinkAllButton()) {
			applyToListeners(listener -> listener instanceof ManageOptionalOfferInventoryListener, listener -> ((ManageOptionalOfferInventoryListener) listener).onClickUnlinkAllButton(getSettings()));
			return;
		}
		if (index == topBarRemoveButtonIndex && isShowRemoveButton()) {
			applyToListeners(listener -> listener instanceof ManageOptionalOfferInventoryListener, listener -> ((ManageOptionalOfferInventoryListener) listener).onClickRemoveButton(getSettings()));
			return;
		}
		superOnTopBarClick(index, clickType, mayBeDoubleClick);
	}

    public default void onTopBarClick(int index, ClickType clickType, boolean mayBeDoubleClick) {
        this.onTopBarClickManageOptionalOfferInventoryDecoration(index, clickType, mayBeDoubleClick);
    }

	public ItemStack superGetTopBarItemStack(int index);

    public default ItemStack getTopBarItemStackManageOptionalOfferInventoryDecoration(int index) {
		if (index == topBarUnlinkButtonIndex && isShowUnlinkButton()) {
			return getUnlinkButtonItemStack();
		}
		if (index == topBarUnlinkAllButtonIndex && isShowUnlinkAllButton()) {
			return getUnlinkAllButtonItemStack();
		}
		if (index == topBarRemoveButtonIndex && isShowRemoveButton()) {
			return removeButtonItemStack;
		}
		return superGetTopBarItemStack(index);
	}

    public default ItemStack getTopBarItemStack(int index) {
        return this.getTopBarItemStackManageOptionalOfferInventoryDecoration(index);
    }

	public void superUpdateData();

    public default void updateDataManageOptionalOfferInventoryDecoration() {
		setShowUnlinkButton(false);
		setShowUnlinkAllButton(false);
		setShowRemoveButton(false);
		Optional<? extends Offer> optionalOffer = getOptionalOfferSupplier().get();
		if (optionalOffer.isPresent()) {
			Offer offer = optionalOffer.get();
			setShowRemoveButton(isCanShowRemoveButton());
			if (!offer.getLinkedShops().isEmpty()) {
				setShowUnlinkButton(isCanShowUnlinkButton());
				setShowUnlinkAllButton(isCanShowUnlinkAllButton());
			}
		}
		superUpdateData();
	}

    public default void updateData() {
        this.updateDataManageOptionalOfferInventoryDecoration();
    }

    public PlayerIdentifier getPlayer();

	public default Optional<OfferId> getOptionalOfferIdForItemStackLore() {
		// Only show id when player has permission to see their own offer ids
		Optional<OfferId> optionalOfferId = Optional.empty();
		try {
			if (MartijnsShopsPermission.SEE_OWN_OFFER_IDS.has(getPlayer())) {
				optionalOfferId = getOptionalOfferSupplier().get().map(Offer::getId);
			}
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		return optionalOfferId;
	}

	public OfferManagementSettings getSettings();

}
