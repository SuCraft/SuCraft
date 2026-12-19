package nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button;

import java.util.List;
import java.util.function.BiConsumer;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventoryListener;

@Getter
public abstract class DynamicButtonsWithExitButtonInventory extends ExitButtonInventory {

	private BiConsumer<ClickType, Boolean>[] frameClickTypeConsumers;
	private ItemStack[] frameContents;
	
	@SuppressWarnings("unchecked")
	protected DynamicButtonsWithExitButtonInventory(Player player, Component upperTitle, ExitButton exitButton, int size, InterfaceInventoryListener... listeners) {
		super(player, upperTitle, exitButton, listeners);
		frameClickTypeConsumers = new BiConsumer[size];
		frameContents = new ItemStack[size];
	}
	
	@Override
	public void onClickFrame(int slot, ClickType clickType, boolean mayBeDoubleClick) {
		BiConsumer<ClickType, Boolean> clickTypeConsumer = frameClickTypeConsumers[slot];
		if (clickTypeConsumer != null) {
			clickTypeConsumer.accept(clickType, mayBeDoubleClick);
		}
	}
	
	@Override
	public void updateData() {
		for (RunnableStaticButton button : getButtons()) {
			int index = button.getIndex();
			frameClickTypeConsumers[index] = button.getClickTypeAndDoubleClickConsumer();
			frameContents[index] = button.itemizeUnusable();
		}
		super.updateData();
	}
	
	public abstract List<RunnableStaticButton> getButtons();
	
}
