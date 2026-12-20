package nl.martijnmuijsers.minecraft.votes.main;

import nl.martijnmuijsers.minecraft.votes.command.CommandManager;
import nl.martijnmuijsers.minecraft.votes.vote.VoteProcessManager;
import nl.martijnmuijsers.minecraft.votes.vote.VotesManager;
import nl.martijnmuijsers.minecraft.votes.votifier.VotifierManager;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.plugin.TypicalPlugin;

public class MartijnsVotesPlugin extends TypicalPlugin {
	
	private static MartijnsVotesPlugin instance = null;
	public static MartijnsVotesPlugin instance() {
		return instance;
	}
	
	@Override
	public void onPluginPreEnable() {
		instance = this;
	}
	
	@Override
	public void onPluginEnable() {
		logger.info(Logger.creatingManagersText);
		VotesManager.instance();
		VoteProcessManager.instance();
		VotifierManager.instance();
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
