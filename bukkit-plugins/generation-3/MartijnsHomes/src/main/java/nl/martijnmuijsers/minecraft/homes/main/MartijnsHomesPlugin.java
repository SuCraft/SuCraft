package nl.martijnmuijsers.minecraft.homes.main;

import nl.martijnmuijsers.minecraft.homes.command.CommandManager;
import nl.martijnmuijsers.minecraft.homes.home.HomesManager;
import nl.martijnmuijsers.minecraft.homes.player.LoadOrUnloadRadiusOnJoinAndQuitListener;
import nl.martijnmuijsers.minecraft.homes.player.PlaceHomeRelatedBlockListener;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.plugin.TypicalPlugin;

public class MartijnsHomesPlugin extends TypicalPlugin {
	
	private static MartijnsHomesPlugin instance = null;
	public static MartijnsHomesPlugin instance() {
		return instance;
	}
	
	@Override
	public void onPluginPreEnable() {
		instance = this;
	}
	
	@Override
	public void onPluginEnable() {
		logger.info(Logger.creatingManagersText);
		HomesManager.instance();
		LoadOrUnloadRadiusOnJoinAndQuitListener.instance();
		PlaceHomeRelatedBlockListener.instance();
	}
	
	@Override
	public boolean usesDatabaseManager() {
		return true;
	}
	
	@Override
	public CommandManager getCommandManager() {
		return CommandManager.instance();
	}
	
}
