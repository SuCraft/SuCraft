package nl.martijnmuijsers.util.minecraft.activity.abstr.inventory;

import java.util.List;
import java.util.function.Supplier;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import net.kyori.adventure.text.Component;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventory;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.page.ItemStackSelectionInventory;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.page.ItemStackSelectionInventoryListener;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public class ItemStackSelectionActivity extends InventoryWithExitButtonActivity implements ItemStackSelectionInventoryListener {
	
	private final ItemStackSelectionActivityCaller caller;
	
	private final Component inventoryUpperTitle;
	private final Supplier<List<ItemStack>> itemStacksSupplier;
	@Accessors(fluent = true)
	private boolean canSelectFromPlayerInventory;
	private boolean wrap;
	@Setter
	private int page;
	
	public ItemStackSelectionActivity(Player player, ItemStackSelectionActivityCaller caller, ExitButton exitButton, Component inventoryUpperTitle, Supplier<List<ItemStack>> itemStacksSupplier, boolean canSelectFromPlayerInventory, boolean wrap) {
		this(player, caller, exitButton, inventoryUpperTitle, itemStacksSupplier, canSelectFromPlayerInventory, wrap, 1);
	}
	
	public ItemStackSelectionActivity(Player player, ItemStackSelectionActivityCaller caller, ExitButton exitButton, Component inventoryUpperTitle, Supplier<List<ItemStack>> itemStacksSupplier, boolean canSelectFromPlayerInventory, boolean wrap, int page) {
		super(player, caller, exitButton);
		this.caller = caller;
		this.inventoryUpperTitle = inventoryUpperTitle;
		this.itemStacksSupplier = itemStacksSupplier;
		this.canSelectFromPlayerInventory = canSelectFromPlayerInventory;
		this.wrap = wrap;
		this.page = page;
	}
	
	@Override
	public void onSelectItemStack(ItemStack itemStack, int pageLookingAt, boolean wasFromPlayerInventory, ClickType clickType, boolean mayBeDoubleClick) {
		try {
			end();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		this.page = pageLookingAt;
		caller.selected(itemStack, pageLookingAt, wasFromPlayerInventory, clickType, mayBeDoubleClick);
	}
	
	@Override
	protected InterfaceInventory getInventory() throws PlayerOfflineException {
		return new ItemStackSelectionInventory(getPlayer().getPlayer(), inventoryUpperTitle, getExitButton(), wrap, page, canSelectFromPlayerInventory, this) {
			
			@Override
			public List<? extends ItemStack> getObjectsToItemize() {
				return ItemStackSelectionActivity.this.getItemStacksSupplier().get();
			}
			
		};
	}
	
}
