package nl.martijnmuijsers.util.minecraft.activity.abstr.inventory;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import lombok.Getter;
import lombok.Setter;
import net.kyori.adventure.text.Component;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventory;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.page.ItemizedSelectionInventory;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.page.ItemizedSelectionInventoryListener;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public class ItemizedSelectionActivity<I> extends InventoryWithExitButtonActivity implements ItemizedSelectionInventoryListener<I> {
	
	private final ItemizedSelectionActivityCaller<I> caller;
	
	private final Component inventoryUpperTitle;
	private final Supplier<? extends List<? extends I>> objectsToItemizeSupplier;
	private final Function<? super I, ItemStack> itemizeFunction;
	private final boolean wrap;
	@Setter
	private int page;
	
	public ItemizedSelectionActivity(Player player, ItemizedSelectionActivityCaller<I> caller, ExitButton exitButton, Component inventoryUpperTitle, Supplier<? extends List<? extends I>> objectsToItemizeSupplier, Function<? super I, ItemStack> itemizeFunction, boolean wrap) {
		this(player, caller, exitButton, inventoryUpperTitle, objectsToItemizeSupplier, itemizeFunction, wrap, 1);
	}
	
	public ItemizedSelectionActivity(Player player, ItemizedSelectionActivityCaller<I> caller, ExitButton exitButton, Component inventoryUpperTitle, Supplier<? extends List<? extends I>> objectsToItemizeSupplier, Function<? super I, ItemStack> itemizeFunction, boolean wrap, int page) {
		super(player, caller, exitButton);
		this.caller = caller;
		this.inventoryUpperTitle = inventoryUpperTitle;
		this.objectsToItemizeSupplier = objectsToItemizeSupplier;
		this.itemizeFunction = itemizeFunction;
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
	public class ItemizedSelectionActivityInventory extends ItemizedSelectionInventory<I> {
		
		public ItemizedSelectionActivityInventory() throws PlayerOfflineException {
			super(ItemizedSelectionActivity.this.getPlayer().getPlayer(), ItemizedSelectionActivity.this.getInventoryUpperTitle(), ItemizedSelectionActivity.this.getExitButton(), ItemizedSelectionActivity.this.isWrap(), ItemizedSelectionActivity.this.getPage(), ItemizedSelectionActivity.this);
		}
		
		@Override
		public List<? extends I> getObjectsToItemize() {
			return ItemizedSelectionActivity.this.getObjectsToItemizeSupplier().get();
		}
		
		@Override
		public boolean cacheItemStacksAfterOneUpdate() {
			return ItemizedSelectionActivity.this.cacheItemStacksAfterOneUpdate().orElse(super.cacheItemStacksAfterOneUpdate());
		}
		
		@Override
		public boolean cacheItemizedObjectsAfterOneUpdate() {
			return ItemizedSelectionActivity.this.cacheItemizedObjectsAfterOneUpdate().orElse(super.cacheItemizedObjectsAfterOneUpdate());
		}
		
		@Override
		public boolean cacheItemizedObjectItemStacksAfterOneUpdate() {
			return ItemizedSelectionActivity.this.cacheItemizedObjectItemStacksAfterOneUpdate().orElse(super.cacheItemizedObjectItemStacksAfterOneUpdate());
		}
		
		@Override
		public ItemStack itemizeObject(I objectToItemize) {
			return ItemizedSelectionActivity.this.getItemizeFunction().apply(objectToItemize);
		}
		
	}
	
	@Override
	protected InterfaceInventory getInventory() throws PlayerOfflineException {
		return new ItemizedSelectionActivityInventory();
	}
	
	public Optional<Boolean> cacheItemStacksAfterOneUpdate() {
		return Optional.empty();
	}
	
	public Optional<Boolean> cacheItemizedObjectsAfterOneUpdate() {
		return Optional.empty();
	}
	
	public Optional<Boolean> cacheItemizedObjectItemStacksAfterOneUpdate() {
		return Optional.empty();
	}
	
}
