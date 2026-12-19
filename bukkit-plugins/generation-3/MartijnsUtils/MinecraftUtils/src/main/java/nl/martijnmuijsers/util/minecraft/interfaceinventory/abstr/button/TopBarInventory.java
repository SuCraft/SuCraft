package nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventory;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventoryListener;

@Getter
public abstract class TopBarInventory extends InterfaceInventory {
	
	private ItemStack[] upperContents;
	
	protected TopBarInventory(Player player, Component upperTitle, InterfaceInventoryListener... listeners) {
		super(player, upperTitle, listeners);
	}
	
	@Override
	public void onClickUpper(int slot, ClickType clickType, boolean mayBeDoubleClick) {
		if (slot >= 9) {
			onClickFrame(slot-9, clickType, mayBeDoubleClick);
		}
		onTopBarClick(slot, clickType, mayBeDoubleClick);
	}
	
	@Override
	public void updateData() {
		ItemStack[] frameContents = getFrameContents();
		upperContents = new ItemStack[frameContents.length+9];
		getUpperContents();
		for (int i = 0; i < frameContents.length; i++) {
			upperContents[i+9] = frameContents[i];
		}
		for (int i = 0; i < 9; i++) {
			upperContents[i] = getTopBarItemStack(i);
		}
		super.updateData();
	}
	
	public abstract void onClickFrame(int slot, ClickType clickType, boolean mayBeDoubleClick);
	
	public abstract ItemStack[] getFrameContents();
	
	public abstract void onTopBarClick(int index, ClickType clickType, boolean mayBeDoubleClick);
	
	public abstract ItemStack getTopBarItemStack(int index);
	
}
