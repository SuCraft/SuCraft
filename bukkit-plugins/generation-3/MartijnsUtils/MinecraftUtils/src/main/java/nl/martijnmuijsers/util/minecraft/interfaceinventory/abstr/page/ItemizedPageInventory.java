package nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.page;

import java.util.List;
import java.util.stream.Collectors;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventoryListener;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;

@Getter
public abstract class ItemizedPageInventory<I> extends RefreshItemStacksOnUpdatePageInventory {
	
	private List<? extends I> itemizedObjects;
	private boolean areItemizedObjectsCached = false;
	private List<ItemStack> itemizedObjectItemStacks;
	private boolean areItemizedObjectItemStacksCached = false;
	
	protected ItemizedPageInventory(Player player, Component upperTitle, ExitButton exitButton, boolean wrap, InterfaceInventoryListener... listeners) {
		this(player, upperTitle, exitButton, wrap, 1, listeners);
	}
	
	protected ItemizedPageInventory(Player player, Component upperTitle, ExitButton exitButton, boolean wrap, int initialPage, InterfaceInventoryListener... listeners) {
		super(player, upperTitle, exitButton, wrap, initialPage, listeners);
	}
	
	@Override
	public List<ItemStack> getUpdatedItemStacks() {
		if (!cacheItemizedObjectsAfterOneUpdate() || !areItemizedObjectsCached) {
			itemizedObjects = getObjectsToItemize();
			if (cacheItemizedObjectsAfterOneUpdate()) {
				areItemizedObjectsCached = true;
			}
		}
		if (!cacheItemizedObjectItemStacksAfterOneUpdate() || !areItemizedObjectItemStacksCached) {
			itemizedObjectItemStacks = itemizedObjects.stream().map(this::itemizeObject).collect(Collectors.toList());
			if (cacheItemizedObjectItemStacksAfterOneUpdate()) {
				areItemizedObjectItemStacksCached = true;
			}
		}
		return itemizedObjectItemStacks;
	}
	
	public boolean cacheItemizedObjectsAfterOneUpdate() {
		return false;
	}
	
	public void clearCachedItemizedObjects() {
		areItemizedObjectsCached = false;
	}
	
	public boolean cacheItemizedObjectItemStacksAfterOneUpdate() {
		return false;
	}
	
	public void clearCachedItemizedObjectItemStacks() {
		areItemizedObjectItemStacksCached = false;
	}
	
	public abstract List<? extends I> getObjectsToItemize();
	
	public abstract ItemStack itemizeObject(I objectToItemize);
	
}
