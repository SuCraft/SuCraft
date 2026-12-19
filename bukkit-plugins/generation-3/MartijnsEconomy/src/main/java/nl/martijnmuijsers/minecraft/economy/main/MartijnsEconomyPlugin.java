package nl.martijnmuijsers.minecraft.economy.main;

import nl.martijnmuijsers.minecraft.economy.command.CommandManager;
import nl.martijnmuijsers.minecraft.economy.money.InitialPocketMoneyManager;
import nl.martijnmuijsers.minecraft.economy.money.MoneyManager;
import nl.martijnmuijsers.util.minecraft.command.TypicalCommandManager;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.plugin.TypicalPlugin;

public class MartijnsEconomyPlugin extends TypicalPlugin {
	
	private static MartijnsEconomyPlugin instance = null;
	public static MartijnsEconomyPlugin instance() {
		return instance;
	}
	
	@Override
	public void onPluginPreEnable() {
		instance = this;
	}
	
	@Override
	public void onPluginEnable() {
		logger.info(Logger.creatingManagersText);
		MoneyManager.instance();
		CommandManager.instance();
		InitialPocketMoneyManager.instance();
	}
	
	@Override
	public boolean usesDatabaseManager() {
		return true;
	}
	
	@Override
	public TypicalCommandManager getCommandManager() {
		return CommandManager.instance();
	}
	
}
