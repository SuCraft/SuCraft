package nl.martijnmuijsers.minecraft.healing.main;

import nl.martijnmuijsers.minecraft.healing.entity.ProximityListener;
import nl.martijnmuijsers.util.minecraft.plugin.TypicalPlugin;

public class MartijnsHealingPlugin extends TypicalPlugin {
	
	private static MartijnsHealingPlugin instance = null;
	public static MartijnsHealingPlugin instance() {
		return instance;
	}
	
	@Override
	public void onPluginPreEnable() {
		instance = this;
	}
	
	@Override
	public void onPluginEnable() {
		logger.info("Creating listeners...");
		ProximityListener.instance();
	}
	
}
