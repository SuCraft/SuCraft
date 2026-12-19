package nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.page;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventoryListener;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;

@Getter
public abstract class ItemizedSelectionInventory<I> extends ItemizedPageInventory<I> {
	
	protected ItemizedSelectionInventory(Player player, Component upperTitle, ExitButton exitButton, boolean wrap, InterfaceInventoryListener... listeners) {
		this(player, upperTitle, exitButton, wrap, 1, listeners);
	}
	
	protected ItemizedSelectionInventory(Player player, Component upperTitle, ExitButton exitButton, boolean wrap, int initialPage, InterfaceInventoryListener... listeners) {
		super(player, upperTitle, exitButton, wrap, initialPage, listeners);
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public void onClickEntiretyItem(int index, ClickType clickType, boolean mayBeDoubleClick) {
		applyToListeners(listener -> listener instanceof ItemizedSelectionInventoryListener, listener -> ((ItemizedSelectionInventoryListener<I>) listener).onSelect(getItemizedObjects().get(index), index, getPage(), clickType, mayBeDoubleClick));
	}
	
	@Override
	public void onClickLower(int slot, ClickType clickType, boolean mayBeDoubleClick) {}
	
}
