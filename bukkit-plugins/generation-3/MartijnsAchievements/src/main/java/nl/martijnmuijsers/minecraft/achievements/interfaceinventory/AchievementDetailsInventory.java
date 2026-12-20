package nl.martijnmuijsers.minecraft.achievements.interfaceinventory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import nl.martijnmuijsers.minecraft.achievements.achievement.Achievement;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventoryListener;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.DynamicButtonsWithExitButtonInventory;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.RunnableStaticButton;
import nl.martijnmuijsers.util.minecraft.item.ItemStackBuilder;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public class AchievementDetailsInventory extends DynamicButtonsWithExitButtonInventory {
	
	private static final int size = 45;
	
	private final Achievement achievement;
	
	public AchievementDetailsInventory(Player player, Component upperTitle, ExitButton exitButton, Achievement achievement, InterfaceInventoryListener... listeners) {
		super(player, upperTitle, exitButton, size, listeners);
		this.achievement = achievement;
	}
	
	@Override
	public List<RunnableStaticButton> getButtons() {
		List<RunnableStaticButton> buttons = new ArrayList<>();
		buttons.add(getAchievementButton());
		return buttons;
	}
	
	@Override
	public void onClickLower(int slot, ClickType clickType, boolean mayBeDoubleClick) {}
	
	public RunnableStaticButton getAchievementButton() {
		ItemStack itemStack;
		try {
			itemStack = achievement.getGUIItemStack(getPlayer().getPlayer(), Optional.empty());
			return new RunnableStaticButton(ItemStackBuilder.createTypicalForInterfaceInventory(itemStack).build(), 22, (clickType, mayBeDoubleClick) -> {
				applyToListeners(listener -> listener instanceof AchievementDetailsInventoryListener, listener -> ((AchievementDetailsInventoryListener) listener).onClickAchievement());
			});
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		return null;
	}
	
}
