package nl.martijnmuijsers.minecraft.rewardtokens.main;

import nl.martijnmuijsers.minecraft.rewardtokens.command.CommandManager;
import nl.martijnmuijsers.minecraft.rewardtokens.rewards.RewardsManager;
import nl.martijnmuijsers.minecraft.rewardtokens.tokens.TokensManager;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.plugin.TypicalPlugin;

public class MartijnsRewardTokensPlugin extends TypicalPlugin {
	
	private static MartijnsRewardTokensPlugin instance = null;
	public static MartijnsRewardTokensPlugin instance() {
		return instance;
	}
	
	@Override
	public void onPluginPreEnable() {
		instance = this;
	}
	
	@Override
	public void onPluginEnable() {
		logger.info(Logger.creatingManagersText);
		RewardsManager.instance();
		TokensManager.instance();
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
