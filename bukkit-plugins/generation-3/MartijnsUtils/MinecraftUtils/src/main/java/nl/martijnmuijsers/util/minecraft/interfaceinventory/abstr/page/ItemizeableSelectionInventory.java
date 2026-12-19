package nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.page;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventoryListener;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.item.Itemizeable;

@Getter
public abstract class ItemizeableSelectionInventory<I extends Itemizeable> extends ItemizedSelectionInventory<I> {
	
	protected ItemizeableSelectionInventory(Player player, Component upperTitle, ExitButton exitButton, boolean wrap, InterfaceInventoryListener... listeners) {
		this(player, upperTitle, exitButton, wrap, 1, listeners);
	}
	
	protected ItemizeableSelectionInventory(Player player, Component upperTitle, ExitButton exitButton, boolean wrap, int initialPage, InterfaceInventoryListener... listeners) {
		super(player, upperTitle, exitButton, wrap, initialPage, listeners);
	}
	
	@Override
	public ItemStack itemizeObject(I objectToItemize) {
		return objectToItemize.itemize();
	}
	
}
