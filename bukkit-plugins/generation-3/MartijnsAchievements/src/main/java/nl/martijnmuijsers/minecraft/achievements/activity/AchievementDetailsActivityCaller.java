package nl.martijnmuijsers.minecraft.achievements.activity;

import nl.martijnmuijsers.util.minecraft.activity.abstr.inventory.InventoryWithExitButtonActivityCaller;

public interface AchievementDetailsActivityCaller extends InventoryWithExitButtonActivityCaller {
	
	public void achievementClicked();
	
}