package nl.martijnmuijsers.minecraft.achievements.activity;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import lombok.Getter;
import lombok.Setter;
import net.kyori.adventure.text.Component;
import nl.martijnmuijsers.minecraft.achievements.achievement.Achievement;
import nl.martijnmuijsers.minecraft.achievements.event.achievement.PlayerOpenAchievementDetailsInGUIEvent;
import nl.martijnmuijsers.minecraft.achievements.interfaceinventory.AchievementDetailsInventory;
import nl.martijnmuijsers.minecraft.achievements.interfaceinventory.AchievementDetailsInventoryListener;
import nl.martijnmuijsers.util.minecraft.activity.abstr.inventory.InventoryWithExitButtonActivity;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventory;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public class AchievementDetailsActivity extends InventoryWithExitButtonActivity implements AchievementDetailsInventoryListener {
	
	private final AchievementDetailsActivityCaller caller;
	
	private final Component inventoryUpperTitle;
	@Setter
	private Achievement achievement;
	
	public AchievementDetailsActivity(Player player, AchievementDetailsActivityCaller caller, ExitButton exitButton, Component inventoryUpperTitle, Achievement achievement) {
		super(player, caller, exitButton);
		this.caller = caller;
		this.inventoryUpperTitle = inventoryUpperTitle;
		this.achievement = achievement;
	}
	
	@Override
	public void onClickAchievement() {
		try {
			end();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		caller.achievementClicked();
	}
	
	@Override
	protected InterfaceInventory getInventory() throws PlayerOfflineException {
		return new AchievementDetailsInventory(getPlayer().getPlayer(), inventoryUpperTitle, getExitButton(), achievement, this);
	}
	
	@Override
	public void start() throws PlayerOfflineException {
		try {
			Bukkit.getPluginManager().callEvent(new PlayerOpenAchievementDetailsInGUIEvent(getPlayer().getPlayer(), achievement));
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		super.start();
	}
	
}
