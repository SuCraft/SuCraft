package nl.martijnmuijsers.util.minecraft.wrapper.main;

import nl.martijnmuijsers.util.minecraft.entity.HarmlessEntityManager;
import nl.martijnmuijsers.util.minecraft.plugin.TypicalPlugin;

public class MartijnsUtilsWrapperPlugin extends TypicalPlugin {
	
	private static MartijnsUtilsWrapperPlugin instance = null;
	public static MartijnsUtilsWrapperPlugin instance() {
		return instance;
	}
	
	@Override
	public void onPluginPreEnable() {
		instance = this;
	}
	
	@Override
	public void onPluginEnable() {
		HarmlessEntityManager.instance();
	}
	
}
