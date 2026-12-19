package nl.martijnmuijsers.util.minecraft.activity.abstr.inventory;

import java.util.List;
import java.util.function.Supplier;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import lombok.Getter;
import lombok.Setter;
import net.kyori.adventure.text.Component;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventory;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.page.ItemizeableSelectionInventory;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.page.ItemizedSelectionInventoryListener;
import nl.martijnmuijsers.util.minecraft.item.Itemizeable;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public class ItemizeableSelectionActivity<I extends Itemizeable> extends InventoryWithExitButtonActivity implements ItemizedSelectionInventoryListener<I> {
	
	private final ItemizedSelectionActivityCaller<I> caller;
	
	private final Component inventoryUpperTitle;
	private final Supplier<? extends List<? extends I>> itemizeablesSupplier;
	private final boolean wrap;
	@Setter
	private int page;
	
	public ItemizeableSelectionActivity(Player player, ItemizedSelectionActivityCaller<I> caller, ExitButton exitButton, Component inventoryUpperTitle, Supplier<? extends List<? extends I>> itemizeablesSupplier, boolean wrap) {
		this(player, caller, exitButton, inventoryUpperTitle, itemizeablesSupplier, wrap, 1);
	}
	
	public ItemizeableSelectionActivity(Player player, ItemizedSelectionActivityCaller<I> caller, ExitButton exitButton, Component inventoryUpperTitle, Supplier<? extends List<? extends I>> itemizeablesSupplier, boolean wrap, int page) {
		super(player, caller, exitButton);
		this.caller = caller;
		this.inventoryUpperTitle = inventoryUpperTitle;
		this.itemizeablesSupplier = itemizeablesSupplier;
		this.wrap = wrap;
		this.page = page;
	}
	
	@Override
	public void onSelect(I itemizedObject, int itemizedObjectIndex, int pageLookingAt, ClickType clickType, boolean mayBeDoubleClick) {
		try {
			end();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		this.page = pageLookingAt;
		caller.selected(itemizedObject, itemizedObjectIndex, pageLookingAt, clickType, mayBeDoubleClick);
	}
	
	/**
	 * This class has been specifically de-anonymized to allow for extending a parent activity without duplicating this code
	 */
	public class ItemizeableSelectionActivityInventory extends ItemizeableSelectionInventory<I> {
		
		public ItemizeableSelectionActivityInventory() throws PlayerOfflineException {
			super(ItemizeableSelectionActivity.this.getPlayer().getPlayer(), ItemizeableSelectionActivity.this.getInventoryUpperTitle(), ItemizeableSelectionActivity.this.getExitButton(), ItemizeableSelectionActivity.this.isWrap(), ItemizeableSelectionActivity.this.getPage(), ItemizeableSelectionActivity.this);
		}
		
		/*protected ItemizeableSelectionActivityInventory(Player player, String upperTitle, ExitButton exitButton, boolean wrap, int initialPage, InterfaceInventoryListener... listeners) {
			super(player, upperTitle, exitButton, wrap, initialPage, listeners);
		}*/
		
		@Override
		public List<? extends I> getObjectsToItemize() {
			return ItemizeableSelectionActivity.this.getItemizeablesSupplier().get();
		}
		
	}
	
	@Override
	protected InterfaceInventory getInventory() throws PlayerOfflineException {
		return new ItemizeableSelectionActivityInventory();
	}
	
}
