package nl.martijnmuijsers.minecraft.shops.interfaceinventory.offer;

import java.util.Optional;
import java.util.function.Supplier;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import lombok.Getter;
import lombok.Setter;
import net.kyori.adventure.text.Component;
import nl.martijnmuijsers.minecraft.shops.offer.Offer;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventoryListener;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.DynamicButtonsWithExitButtonInventory;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;

@Getter
public abstract class ManageOptionalOfferDynamicButtonsWithExitButtonInventory extends DynamicButtonsWithExitButtonInventory implements ManageOptionalOfferInventoryDecoration {
	
	private final Supplier<? extends Optional<? extends Offer>> optionalOfferSupplier;
	private boolean canShowUnlinkButton;
	private boolean canShowUnlinkAllButton;
	private boolean canShowRemoveButton;
	@Setter
	private boolean showUnlinkButton;
	@Setter
	private boolean showUnlinkAllButton;
	@Setter
	private boolean showRemoveButton;
	
	public ManageOptionalOfferDynamicButtonsWithExitButtonInventory(Player player, Component upperTitle, ExitButton exitButton, Supplier<Optional<? extends Offer>> optionalOfferSupplier, boolean canShowUnlinkButton, boolean canShowUnlinkAllButton, boolean canShowRemoveButton, InterfaceInventoryListener... listeners) {
		super(player, upperTitle, exitButton, size, listeners);
		this.optionalOfferSupplier = optionalOfferSupplier;
		this.canShowUnlinkButton = canShowUnlinkButton;
		this.canShowUnlinkAllButton = canShowUnlinkAllButton;
		this.canShowRemoveButton = canShowRemoveButton;
	}
	
	@Override
	public void superOnTopBarClick(int index, ClickType clickType, boolean mayBeDoubleClick) {
		super.onTopBarClick(index, clickType, mayBeDoubleClick);
	}
	
	@Override
	public ItemStack superGetTopBarItemStack(int index) {
		return super.getTopBarItemStack(index);
	}
	
	@Override
	public void superUpdateData() {
		super.updateData();
	}
	
}
