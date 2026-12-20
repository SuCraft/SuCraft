package nl.martijnmuijsers.minecraft.trust.main;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import com.griefcraft.lwc.LWC;

import nl.martijnmuijsers.minecraft.trust.command.CommandManager;
import nl.martijnmuijsers.minecraft.trust.lwc.TrustedAccessLWCModule;
import nl.martijnmuijsers.minecraft.trust.lwc.TrustedRemovalLWCListener;
import nl.martijnmuijsers.minecraft.trust.trust.TrustListsManager;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.plugin.TypicalPlugin;

public class MartijnsTrustPlugin extends TypicalPlugin {
	
	private static MartijnsTrustPlugin instance = null;
	public static MartijnsTrustPlugin instance() {
		return instance;
	}
	
	@Override
	public void onPluginPreEnable() {
		instance = this;
	}
	
	@Override
	public void onPluginEnable() {
		logger.info(Logger.creatingManagersText);
		TrustListsManager.instance();
		TrustedAccessLWCModule.instance();
		TrustedRemovalLWCListener.instance();
	}
	
	@Override
	public void onPluginDisable() {
		try {
			LWC.getInstance().getModuleLoader().removeModules(this);
		} catch (@SuppressWarnings("unused") Exception e) {}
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
	public boolean usesPlayerHeadProcessing() {
		return true;
	}
	
	@Override
	public Collection<PlayerIdentifier> getPlayerHeadsToPreprocess() {
		Set<PlayerIdentifier> playerHeadsToPreprocess = new HashSet<>();
		for (Player player : Bukkit.getOnlinePlayers()) {
			TrustListsManager.instance().getPeopleList(player).getPeople().stream().map(settings -> settings.getPlayerIdentifier()).forEach(playerHeadsToPreprocess::add);
		}
		return playerHeadsToPreprocess;
	}
	
}
