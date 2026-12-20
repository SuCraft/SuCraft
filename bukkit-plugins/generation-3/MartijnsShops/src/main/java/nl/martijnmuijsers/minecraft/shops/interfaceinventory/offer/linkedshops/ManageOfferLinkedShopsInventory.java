package nl.martijnmuijsers.minecraft.shops.interfaceinventory.offer.linkedshops;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import net.kyori.adventure.text.Component;
import net.md_5.bungee.api.ChatColor;
import nl.martijnmuijsers.minecraft.shops.interfaceinventory.offer.ManageOptionalOfferInventoryDecoration;
import nl.martijnmuijsers.minecraft.shops.interfaceinventory.offer.ManageOptionalOfferItemizedSelectionInventory;
import nl.martijnmuijsers.minecraft.shops.interfaceinventory.offer.OfferManagementSettings;
import nl.martijnmuijsers.minecraft.shops.linkedshop.LinkedShop;
import nl.martijnmuijsers.minecraft.shops.linkedshop.LinkedShopManager;
import nl.martijnmuijsers.minecraft.shops.linkedshop.blockshop.BlockShop;
import nl.martijnmuijsers.minecraft.shops.offer.Offer;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventoryListener;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.item.ItemStackBuilder;
import nl.martijnmuijsers.util.minecraft.item.ItemUtils;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

public class ManageOfferLinkedShopsInventory extends ManageOptionalOfferItemizedSelectionInventory<LinkedShop> implements ManageOptionalOfferInventoryDecoration {

	protected final Supplier<? extends Offer> offerSupplier;

	public ManageOfferLinkedShopsInventory(Player player, Component upperTitle, ExitButton exitButton, Supplier<? extends Offer> offerSupplier, int initialPage, boolean canShowUnlinkButton, boolean canShowUnlinkAllButton, boolean canShowRemoveButton, InterfaceInventoryListener... listeners) {
		super(player, upperTitle, exitButton, () -> Optional.of(offerSupplier.get()), true, initialPage, canShowUnlinkButton, canShowUnlinkAllButton, canShowRemoveButton, listeners);
		this.offerSupplier = offerSupplier;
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
		Offer offer = offerSupplier.get();
		if (!offer.exists()) {
			applyToListeners(listener -> listener instanceof ManageOfferLinkedShopsInventoryListener, listener -> ((ManageOfferLinkedShopsInventoryListener) listener).onOfferRemovedWhileInterfaceOpen());
			return;
		}
		// Specific call to make sure the method from the decoration interface is used (which will then call the usual super method)
		this.updateDataManageOptionalOfferInventoryDecoration();
	}

	@Override
	public OfferManagementSettings getSettings() {
		return new OfferManagementSettings() {};
	}

	@Override
	public List<? extends LinkedShop> getObjectsToItemize() {
		return LinkedShopManager.instance().getLinkedShopsByOffer(offerSupplier.get());
	}

	@Override
	public ItemStack itemizeObject(LinkedShop objectToItemize) {
		try {
			return itemizeLinkedShop(objectToItemize, getPlayer().getPlayer(), true);
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		return null;
	}

	public static ItemStack itemizeLinkedShop(@NotNull LinkedShop linkedShop, @Nullable Player playerForLocationLore, boolean addClickOptions) {
		ItemStackBuilder itemStackBuilder;
		switch (linkedShop.getLinkedType()) {
		case BLOCK:
		{
			BlockShop blockShop = (BlockShop) linkedShop;
			Optional<Material> optionalBlockType = blockShop.getBlockTypeCachedOrIfChunkIsLoaded();
			if (optionalBlockType.isPresent()) {
				Material blockType = ItemUtils.getMaterialItemVersion(optionalBlockType.get());
				if (blockType.isItem()) {
					itemStackBuilder = ItemStackBuilder.create(blockType);
					break;
				}
			}
			itemStackBuilder = ItemStackBuilder.create(Material.PAPER);
			break;
		}
		default:
		{
			// Not implemented yet
			return null;
		}
		}
		if (playerForLocationLore != null) {
			itemStackBuilder.addLoreWithPossibleSeparatorLine(linkedShop.getLocationLoreLine(playerForLocationLore));
		}
		if (addClickOptions) {
			itemStackBuilder.addLoreWithPossibleSeparatorLine(ChatColor.DARK_GREEN + "Right-click to unlink");
		}
		return itemStackBuilder.build();
	}

}
