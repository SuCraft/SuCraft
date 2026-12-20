package nl.martijnmuijsers.minecraft.achievements.activity;

import org.bukkit.entity.Player;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import nl.martijnmuijsers.minecraft.achievements.achievement.AchievementDifficulty;
import nl.martijnmuijsers.minecraft.achievements.interfaceinventory.DifficultySelectionInventory;
import nl.martijnmuijsers.minecraft.achievements.interfaceinventory.DifficultySelectionInventoryListener;
import nl.martijnmuijsers.util.minecraft.activity.abstr.inventory.InventoryWithExitButtonActivity;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventory;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public class DifficultySelectionActivity extends InventoryWithExitButtonActivity implements DifficultySelectionInventoryListener {
	
	private final DifficultySelectionActivityCaller caller;
	
	private final Component inventoryUpperTitle;
	
	public DifficultySelectionActivity(Player player, DifficultySelectionActivityCaller caller, ExitButton exitButton, Component inventoryUpperTitle) {
		super(player, caller, exitButton);
		this.caller = caller;
		this.inventoryUpperTitle = inventoryUpperTitle;
	}
	
	@Override
	public void onClickDifficulty(AchievementDifficulty difficulty) {
		try {
			end();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		caller.playerClicked(difficulty);
	}
	
	/**
	 * This class has been specifically de-anonymized to allow for extending a parent activity without duplicating this code
	 */
	public class DifficultySelectionActivityInventory extends DifficultySelectionInventory {
		
		public DifficultySelectionActivityInventory() throws PlayerOfflineException {
			super(DifficultySelectionActivity.this.getPlayer().getPlayer(), DifficultySelectionActivity.this.getInventoryUpperTitle(), DifficultySelectionActivity.this.getExitButton(), DifficultySelectionActivity.this);
		}
		
	}
	
	@Override
	protected InterfaceInventory getInventory() throws PlayerOfflineException {
		return new DifficultySelectionActivityInventory();
	}
	
}
