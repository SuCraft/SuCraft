package nl.martijnmuijsers.minecraft.achievements.main;

import nl.martijnmuijsers.minecraft.achievements.achievement.AchievementManager;
import nl.martijnmuijsers.minecraft.achievements.achievement.AchievementParser;
import nl.martijnmuijsers.minecraft.achievements.achievement.custom.CustomAchievementManager;
import nl.martijnmuijsers.minecraft.achievements.command.CommandManager;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.RetrievalParser;
import nl.martijnmuijsers.minecraft.achievements.event.EveryEventListener;
import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomEventManager;
import nl.martijnmuijsers.minecraft.achievements.player.PlayerDisplayNameManager;
import nl.martijnmuijsers.minecraft.achievements.player.PlayerJoinTimeManager;
import nl.martijnmuijsers.minecraft.achievements.stat.StatManager;
import nl.martijnmuijsers.minecraft.achievements.stat.ad_hoc.AdHocStatManager;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.plugin.TypicalPlugin;
import nl.martijnmuijsers.util.minecraft.world.StructureManager;

public class MartijnsAchievementsPlugin extends TypicalPlugin {
	
	private static MartijnsAchievementsPlugin instance = null;
	public static MartijnsAchievementsPlugin instance() {
		return instance;
	}
	
	@Override
	public void onPluginPreEnable() {
		instance = this;
	}
	
	@Override
	public void onPluginEnable() {
		logger.info(Logger.creatingManagersText);
		CustomEventManager.instance();
		StatManager.instance();
		AdHocStatManager.instance();
		EveryEventListener.instance();
		AchievementParser.instance();
		RetrievalParser.instance();
		AchievementManager.instance();
		PlayerJoinTimeManager.instance();
		PlayerDisplayNameManager.instance();
		logger.info("Loading achievements...");
		AchievementManager.instance().loadFromConfiguration();
		CustomAchievementManager.instance();
		StructureManager.instance();
	}
	
	@Override
	public boolean usesDatabaseManager() {
		return true;
	}
	
	@Override
	public CommandManager getCommandManager() {
		return CommandManager.instance();
	}
	
	@Override
	public boolean fireJoinAndQuitEventsAtEnableAndDisable() {
		return true;
	}
	
}
