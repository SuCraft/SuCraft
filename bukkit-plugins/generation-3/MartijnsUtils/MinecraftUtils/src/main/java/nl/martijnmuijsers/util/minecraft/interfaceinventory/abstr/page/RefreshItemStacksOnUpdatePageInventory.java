package nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.page;

import java.util.List;
import java.util.stream.Collectors;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventoryListener;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.item.ItemStackBuilder;

@Getter
public abstract class RefreshItemStacksOnUpdatePageInventory extends EntiretyPageInventory {
	
	private List<ItemStack> itemStacks;
	private boolean areItemStacksCached = false;
	
	protected RefreshItemStacksOnUpdatePageInventory(Player player, Component upperTitle, ExitButton exitButton, boolean wrap, InterfaceInventoryListener... listeners) {
		this(player, upperTitle, exitButton, wrap, 1, listeners);
	}
	
	protected RefreshItemStacksOnUpdatePageInventory(Player player, Component upperTitle, ExitButton exitButton, boolean wrap, int initialPage, InterfaceInventoryListener... listeners) {
		super(player, upperTitle, exitButton, wrap, initialPage, listeners);
	}
	
	/**
	 * This method will be called continuously to get the contents of the pages, but the contents are in fact cached: they are updated when a data update is needed, in the updateData method
	 */
	@Override
	public List<ItemStack> getEntiretyContents() {
		return itemStacks;
	}
	
	@Override
	public void updateData() {
		if (!cacheItemStacksAfterOneUpdate() || !areItemStacksCached) {
			itemStacks = getUpdatedItemStacks().stream().map(itemStack -> itemStack == null ? null : ItemStackBuilder.createTypicalForInterfaceInventory(itemStack).build()).collect(Collectors.toList());
			if (cacheItemStacksAfterOneUpdate()) {
				areItemStacksCached = true;
			}
		}
		super.updateData();
	}
	
	public boolean cacheItemStacksAfterOneUpdate() {
		return false;
	}
	
	public void clearCachedItemStacks() {
		areItemStacksCached = false;
	}
	
	public abstract List<ItemStack> getUpdatedItemStacks();
	
}
