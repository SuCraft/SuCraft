package nl.martijnmuijsers.minecraft.achievements.activity;

import nl.martijnmuijsers.minecraft.achievements.achievement.AchievementDifficulty;
import nl.martijnmuijsers.util.minecraft.activity.abstr.inventory.InventoryWithExitButtonActivityCaller;

public interface DifficultySelectionActivityCaller extends InventoryWithExitButtonActivityCaller {
	
	public void playerClicked(AchievementDifficulty dificulty);
	
}