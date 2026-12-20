package nl.martijnmuijsers.minecraft.achievements.interfaceinventory;

import nl.martijnmuijsers.minecraft.achievements.achievement.AchievementDifficulty;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.InterfaceWithExitButtonListener;

public interface DifficultySelectionInventoryListener extends InterfaceWithExitButtonListener {
	
	public void onClickDifficulty(AchievementDifficulty difficulty);
	
}
