package nl.martijnmuijsers.minecraft.protectnonblockthings.main;

import nl.martijnmuijsers.minecraft.protectnonblockthings.data.StoredInformationManager;
import nl.martijnmuijsers.minecraft.protectnonblockthings.entity.ArmorStandListener;
import nl.martijnmuijsers.minecraft.protectnonblockthings.entity.ContainerVehicleListener;
import nl.martijnmuijsers.minecraft.protectnonblockthings.entity.HangingListener;
import nl.martijnmuijsers.minecraft.protectnonblockthings.entity.ItemListener;
import nl.martijnmuijsers.minecraft.protectnonblockthings.entity.OwnableAnimalListener;
import nl.martijnmuijsers.minecraft.protectnonblockthings.entity.PlayerListener;
import nl.martijnmuijsers.minecraft.protectnonblockthings.entity.TridentListener;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.plugin.TypicalPlugin;

public class MartijnsProtectNonBlockThingsPlugin extends TypicalPlugin {
	
	private static MartijnsProtectNonBlockThingsPlugin instance = null;
	public static MartijnsProtectNonBlockThingsPlugin instance() {
		return instance;
	}
	
	@Override
	public void onPluginPreEnable() {
		instance = this;
	}
	
	@Override
	public void onPluginEnable() {
		logger.info(Logger.creatingManagersText);
		StoredInformationManager.instance();
		ArmorStandListener.instance();
		HangingListener.instance();
		ItemListener.instance();
		OwnableAnimalListener.instance();
		TridentListener.instance();
		PlayerListener.instance();
		ContainerVehicleListener.instance();
	}
	
	@Override
	public void onPluginDisable() {
		OwnableAnimalListener.instance().unregisterAsEntityTeleportBlocker();
	}
	
}
