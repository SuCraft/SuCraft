package nl.martijnmuijsers.minecraft.timeandweather.main;

import nl.martijnmuijsers.minecraft.timeandweather.command.CommandManager;
import nl.martijnmuijsers.minecraft.timeandweather.command.HintCommandAfterChatManager;
import nl.martijnmuijsers.minecraft.timeandweather.player.settings.PlayerSettingsManager;
import nl.martijnmuijsers.minecraft.timeandweather.time.TimeManager;
import nl.martijnmuijsers.minecraft.timeandweather.weather.ChanceOfThunderManager;
import nl.martijnmuijsers.minecraft.timeandweather.weather.WeatherManager;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.plugin.TypicalPlugin;

public class MartijnsTimeAndWeatherPlugin extends TypicalPlugin {
	
	private static MartijnsTimeAndWeatherPlugin instance = null;
	public static MartijnsTimeAndWeatherPlugin instance() {
		return instance;
	}
	
	@Override
	public void onPluginPreEnable() {
		instance = this;
	}
	
	@Override
	public void onPluginEnable() {
		logger.info(Logger.creatingManagersText);
		TimeManager.instance();
		WeatherManager.instance();
		ChanceOfThunderManager.instance();
		HintCommandAfterChatManager.instance();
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
