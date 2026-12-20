package nl.martijnmuijsers.minecraft.queries.main;

import nl.martijnmuijsers.minecraft.queries.server.ServerManager;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.plugin.TypicalPlugin;

public class MartijnsQueriesPlugin extends TypicalPlugin {
	
	private static MartijnsQueriesPlugin instance = null;
	public static MartijnsQueriesPlugin instance() {
		return instance;
	}
	
	@Override
	public void onPluginPreEnable() {
		instance = this;
		ServerManager.isInMinecraftServerInstance = true;
	}
	
	@Override
	public void onPluginEnable() {
		logger.info(Logger.creatingManagersText);
		ServerManager.instance().startHTTPServer();
	}
	
	@Override
	public void onPluginDisable() {
		ServerManager.instance().stopHTTPServer();
	}
	
}
