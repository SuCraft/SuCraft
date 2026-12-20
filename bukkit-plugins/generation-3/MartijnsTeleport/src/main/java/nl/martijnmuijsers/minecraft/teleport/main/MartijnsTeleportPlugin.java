package nl.martijnmuijsers.minecraft.teleport.main;

import nl.martijnmuijsers.minecraft.teleport.blocktp.BlockingTeleportsReminderManager;
import nl.martijnmuijsers.minecraft.teleport.command.CommandManager;
import nl.martijnmuijsers.minecraft.teleport.player.settings.PlayerSettingsManager;
import nl.martijnmuijsers.minecraft.teleport.tplast.LastLogoutLocationManager;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.plugin.TypicalPlugin;

public class MartijnsTeleportPlugin extends TypicalPlugin {
	
	private static MartijnsTeleportPlugin instance = null;
	public static MartijnsTeleportPlugin instance() {
		return instance;
	}
	
	@Override
	public void onPluginPreEnable() {
		instance = this;
	}
	
	@Override
	public void onPluginEnable() {
		logger.info(Logger.creatingManagersText);
		LastLogoutLocationManager.instance();
		BlockingTeleportsReminderManager.instance();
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
