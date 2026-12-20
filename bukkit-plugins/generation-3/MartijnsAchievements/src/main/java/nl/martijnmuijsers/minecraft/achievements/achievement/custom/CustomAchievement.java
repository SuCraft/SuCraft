package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import org.bukkit.entity.Player;
import org.bukkit.event.Listener;

import nl.martijnmuijsers.minecraft.achievements.achievement.player.PlayerAchievementsManager;
import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomEventManager;
import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.util.minecraft.log.Logger;

public abstract class CustomAchievement implements Listener {
	
	protected final Logger logger;
	
	protected CustomAchievement() {
		logger = new Logger(CustomEventManager.logger, "Custom achievement '" + getAchievementId() + "' listener");
		logger.info(Logger.initializingText);
		logger.info(Logger.registeringEventsText);
		MartijnsAchievementsPlugin.instance().registerEvents(this);
	}
	
	public abstract String getAchievementId();
	
	public boolean hasBeenCompletedBy(Player player) {
		return PlayerAchievementsManager.instance().getAchievementsListOrNew(player).hasCompleted(getAchievementId());
	}
	
	public void markAsCompleted(Player player) {
		PlayerAchievementsManager.instance().getAchievementsListOrNew(player).markAsCompleted(getAchievementId());
	}
	
}
