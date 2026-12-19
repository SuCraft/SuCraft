package nl.martijnmuijsers.minecraft.portals.main;

import nl.martijnmuijsers.minecraft.portals.portal.PortalListener;
import nl.martijnmuijsers.minecraft.portals.world.WorldChangedListener;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.plugin.TypicalPlugin;

public class MartijnsPortalsPlugin extends TypicalPlugin {
	
	private static MartijnsPortalsPlugin instance = null;
	public static MartijnsPortalsPlugin instance() {
		return instance;
	}
	
	@Override
	public void onPluginPreEnable() {
		instance = this;
	}
	
	@Override
	public void onPluginEnable() {
		logger.info(Logger.creatingManagersText);
		PortalListener.instance();
		WorldChangedListener.instance();
		WorldChangedListener.instance();
	}
	
	@Override
	protected boolean usesDatabaseManager() {
		return true;
	}
	
}
