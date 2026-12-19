package nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventoryListener;

@Getter
public abstract class ExitButtonInventory extends TopBarInventory {
	
	private static final int topBarExitButtonIndex = 0;
	
	private ItemStack exitButtonItemStack;
	
	protected ExitButtonInventory(Player player, Component upperTitle, ExitButton exitButton, InterfaceInventoryListener... listeners) {
		super(player, upperTitle, listeners);
		this.exitButtonItemStack = exitButton.itemizeUnusable();
	}
	
	public void onExitButton(ClickType clickType, boolean mayBeDoubleClick) {
		applyToListeners(listener -> listener instanceof InterfaceWithExitButtonListener, listener -> ((InterfaceWithExitButtonListener) listener).onClickExitButton(clickType, mayBeDoubleClick));
	}
	
	@Override
	public void onTopBarClick(int index, ClickType clickType, boolean mayBeDoubleClick) {
		if (index == topBarExitButtonIndex) {
			onExitButton(clickType, mayBeDoubleClick);
			return;
		}
	}
	
	@Override
	public ItemStack getTopBarItemStack(int index) {
		if (index == topBarExitButtonIndex) {
			return getExitButtonItemStack();
		}
		return null;
	}
	
}
