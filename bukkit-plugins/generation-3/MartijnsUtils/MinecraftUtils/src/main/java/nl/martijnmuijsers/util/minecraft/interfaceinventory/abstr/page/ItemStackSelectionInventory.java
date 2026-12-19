package nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.page;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import lombok.Getter;
import lombok.experimental.Accessors;
import net.kyori.adventure.text.Component;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventoryListener;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public abstract class ItemStackSelectionInventory extends ItemizedSelectionInventory<ItemStack> {
	
	@Accessors(fluent = true)
	private final boolean canSelectFromPlayerInventory;
	
	protected ItemStackSelectionInventory(Player player, Component upperTitle, ExitButton exitButton, boolean wrap, boolean canSelectFromPlayerInventory, InterfaceInventoryListener... listeners) {
		this(player, upperTitle, exitButton, wrap, 1, canSelectFromPlayerInventory, listeners);
	}
	
	protected ItemStackSelectionInventory(Player player, Component upperTitle, ExitButton exitButton, boolean wrap, int initialPage, boolean canSelectFromPlayerInventory, InterfaceInventoryListener... listeners) {
		super(player, upperTitle, exitButton, wrap, initialPage, listeners);
		this.canSelectFromPlayerInventory = canSelectFromPlayerInventory;
	}
	
	@Override
	public ItemStack itemizeObject(ItemStack objectToItemize) {
		return objectToItemize;
	}
	
	@Override
	public void onClickLower(int slot, ClickType clickType, boolean mayBeDoubleClick) {
		if (canSelectFromPlayerInventory) {
			try {
				ItemStack stack = getPlayer().getPlayer().getInventory().getItem(slot);
				if (stack != null) {
					applyToListeners(listener -> listener instanceof ItemStackSelectionInventoryListener, listener -> ((ItemStackSelectionInventoryListener) listener).onSelectItemStack(stack, getPage(), true, clickType, mayBeDoubleClick));
				}
			} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		}
	}
	
}
