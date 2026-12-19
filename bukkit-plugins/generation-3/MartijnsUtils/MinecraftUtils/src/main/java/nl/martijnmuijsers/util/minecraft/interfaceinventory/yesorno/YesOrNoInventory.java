package nl.martijnmuijsers.util.minecraft.interfaceinventory.yesorno;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.DynamicButtonsWithExitButtonInventory;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.RunnableStaticButton;
import nl.martijnmuijsers.util.minecraft.item.ItemStackBuilder;

@Getter
public class YesOrNoInventory extends DynamicButtonsWithExitButtonInventory {
	
	private static final ItemStack yesButtonItemStack = ItemStackBuilder.createUnusable(Material.GREEN_TERRACOTTA)
			.setDisplayNameComponent(
					Component.text("Yes").color(NamedTextColor.GREEN).decorate(TextDecoration.BOLD)
					)
			.build();
	private static final ItemStack noButtonItemStack = ItemStackBuilder.createUnusable(Material.RED_TERRACOTTA)
			.setDisplayNameComponent(
					Component.text("No").color(NamedTextColor.RED).decorate(TextDecoration.BOLD)
					)
			.build();
	
	private static final int size = 45;
	
	private final Supplier<ItemStack> questionItemStackSupplier;
	private ItemStack questionItemStack;
	
	public YesOrNoInventory(Player player, Component upperTitle, ExitButton exitButton, Supplier<ItemStack> questionItemStackSupplier, YesOrNoInventoryListener... listeners) {
		super(player, upperTitle, exitButton, size, listeners);
		this.questionItemStackSupplier = questionItemStackSupplier;
	}
	
	@Override
	public List<RunnableStaticButton> getButtons() {
		List<RunnableStaticButton> buttons = new ArrayList<>();
		buttons.add(getYesButton());
		buttons.add(getNoButton());
		buttons.add(getQuestionButton());
		return buttons;
	}
	
	@Override
	public void onClickLower(int slot, ClickType clickType, boolean mayBeDoubleClick) {}
	
	@Override
	public void updateData() {
		questionItemStack = questionItemStackSupplier.get();
		super.updateData();
	}
	
	public ItemStack getYesButtonItemStack() {
		return yesButtonItemStack;
	}
	
	public RunnableStaticButton getYesButton() {
		return new RunnableStaticButton(getYesButtonItemStack(), 29, clickType -> {
			applyToListeners(listener -> listener instanceof YesOrNoInventoryListener, listener -> ((YesOrNoInventoryListener) listener).onClickYesButton());
		});
	}
	
	public ItemStack getNoButtonItemStack() {
		return noButtonItemStack;
	}
	
	public RunnableStaticButton getNoButton() {
		return new RunnableStaticButton(getNoButtonItemStack(), 33, clickType -> {
			applyToListeners(listener -> listener instanceof YesOrNoInventoryListener, listener -> ((YesOrNoInventoryListener) listener).onClickNoButton());
		});
	}
	
	public RunnableStaticButton getQuestionButton() {
		return new RunnableStaticButton(questionItemStack, 13, clickType -> {});
	}
	
}
