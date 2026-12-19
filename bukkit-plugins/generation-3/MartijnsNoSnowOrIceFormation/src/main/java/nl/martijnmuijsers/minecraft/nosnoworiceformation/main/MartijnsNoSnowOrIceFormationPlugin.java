package nl.martijnmuijsers.minecraft.nosnoworiceformation.main;

import nl.martijnmuijsers.minecraft.nosnoworiceformation.block.SnowOrIceFormListener;
import nl.martijnmuijsers.util.minecraft.plugin.TypicalPlugin;

public class MartijnsNoSnowOrIceFormationPlugin extends TypicalPlugin {
	
	private static MartijnsNoSnowOrIceFormationPlugin instance = null;
	public static MartijnsNoSnowOrIceFormationPlugin instance() {
		return instance;
	}
	
	@Override
	public void onPluginPreEnable() {
		instance = this;
	}
	
	@Override
	public void onPluginEnable() {
		logger.info("Creating listener...");
		SnowOrIceFormListener.instance();
	}
	
}
