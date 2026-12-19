package nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.page;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventoryListener;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.DynamicButtonsWithExitButtonInventory;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.RunnableStaticButton;
import nl.martijnmuijsers.util.minecraft.item.ItemStackBuilder;

@Getter
public abstract class PageInventory extends DynamicButtonsWithExitButtonInventory {
	
	private static final ItemStack previousPageItemStack = ItemStackBuilder.createUnusable(Material.PAPER).setDisplayNameComponent(
			Component.text("Previous").color(NamedTextColor.WHITE).decorate(TextDecoration.BOLD)
			.append(
					Component.text(" page").color(NamedTextColor.GRAY)
					)
			)
			.build();
	private static final ItemStack nextPageItemStack = ItemStackBuilder.createUnusable(Material.PAPER).setDisplayNameComponent(
			Component.text("Next").color(NamedTextColor.WHITE).decorate(TextDecoration.BOLD)
			.append(
					Component.text(" page").color(NamedTextColor.GRAY)
					)
			)
			.build();
	
	protected PageInventory(Player player, Component upperTitle, ExitButton exitButton, int size, InterfaceInventoryListener... listeners) {
		super(player, upperTitle, exitButton, size, listeners);
	}
	
	@Override
	public ItemStack[] getFrameContents() {
		ItemStack[] contentContents = getContentContents();
		ItemStack[] contents = new ItemStack[contentContents.length+9];
		for (int i = 0; i < contentContents.length; i++) {
			contents[i] = contentContents[i];
		}
		contents[contentContents.length] = getPreviousPageItemStack();
		contents[contentContents.length+8] = getNextPageItemStack();
		return contents;
	}
	
	@Override
	public List<RunnableStaticButton> getButtons() {
		return new ArrayList<>();
	}
	
	@Override
	public void onClickFrame(int slot, ClickType clickType, boolean mayBeDoubleClick) {
		int size = getFrameContents().length;
		if (slot == size-1) {
			if (isNextPageButtonVisible()) {
				onNextPageButton(clickType, mayBeDoubleClick);
			}
		} else if (slot == size-9) {
			if (isPreviousPageButtonVisible()) {
				onPreviousPageButton(clickType, mayBeDoubleClick);
			}
		} else if (slot < size-9) {
			onClickContent(slot, clickType, mayBeDoubleClick);
		} else {
			super.onClickFrame(slot, clickType, mayBeDoubleClick);
		}
	}
	
	public ItemStack getPreviousPageItemStack() {
		if (isPreviousPageButtonVisible()) {
			return previousPageItemStack;
		}
		return null;
	}
	
	public ItemStack getNextPageItemStack() {
		if (isNextPageButtonVisible()) {
			return nextPageItemStack;
		}
		return null;
	}
	
	public abstract void onClickContent(int slot, ClickType clickType, boolean mayBeDoubleClick);
	
	public abstract void onNextPageButton(ClickType clickType, boolean mayBeDoubleCLick);
	
	public abstract boolean isNextPageButtonVisible();
	
	public abstract void onPreviousPageButton(ClickType clickType, boolean mayBeDoubleClick);
	
	public abstract boolean isPreviousPageButtonVisible();
	
	public abstract ItemStack[] getContentContents();
	
}
