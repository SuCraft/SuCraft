package nl.martijnmuijsers.minecraft.warps.main;

import nl.martijnmuijsers.minecraft.warps.command.CommandManager;
import nl.martijnmuijsers.minecraft.warps.player.settings.PlayerSettingsManager;
import nl.martijnmuijsers.minecraft.warps.warp.WarpsManager;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.plugin.TypicalPlugin;

public class MartijnsWarpsPlugin extends TypicalPlugin {
	
	private static MartijnsWarpsPlugin instance = null;
	public static MartijnsWarpsPlugin instance() {
		return instance;
	}
	
	@Override
	public void onPluginPreEnable() {
		instance = this;
	}
	
	@Override
	public void onPluginEnable() {
		logger.info(Logger.creatingManagersText);
		WarpsManager.instance();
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
	public PlayerSettingsManager getPlayerSettingsManager() {
		return PlayerSettingsManager.instance();
	}
	
}
