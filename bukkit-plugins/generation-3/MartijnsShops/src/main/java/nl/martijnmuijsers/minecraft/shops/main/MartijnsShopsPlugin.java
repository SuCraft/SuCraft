package nl.martijnmuijsers.minecraft.shops.main;

import nl.martijnmuijsers.minecraft.shops.collectionbox.CollectionBoxManager;
import nl.martijnmuijsers.minecraft.shops.command.CommandManager;
import nl.martijnmuijsers.minecraft.shops.linkedshop.LinkedShopManager;
import nl.martijnmuijsers.minecraft.shops.linkedshop.blockshop.displayitem.DisplayItemManager;
import nl.martijnmuijsers.minecraft.shops.offer.OfferManager;
import nl.martijnmuijsers.minecraft.shops.player.settings.PlayerSettingsManager;
import nl.martijnmuijsers.util.minecraft.activity.ActivityManager;
import nl.martijnmuijsers.util.minecraft.activity.abstr.chat.ChatActivityManager;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventoryManager;
import nl.martijnmuijsers.util.minecraft.item.unusable.UnusableItemManager;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.plugin.TypicalPlugin;

public final class MartijnsShopsPlugin extends TypicalPlugin {
	
	private static MartijnsShopsPlugin instance;
	public static MartijnsShopsPlugin instance() {
		return instance;
	}
	
	@Override
	public void onPluginPreEnable() {
		instance = this;
	}
	
	@Override
	public void onPluginEnable() {
		logger.info(Logger.creatingManagersText);
		UnusableItemManager.instance();
		OfferManager.instance();
		InterfaceInventoryManager.instance();
		ActivityManager.instance();
		ChatActivityManager.instance();
		LinkedShopManager.instance();
		DisplayItemManager.instance();
		CollectionBoxManager.instance();
		//Can be used temporarily to check if items are missed after an update
		//OfficialItemStackList.listProblems();
	}
	
	@Override
	public void onPluginDisable() {
		DisplayItemManager.instance().removeAllDisplayItems();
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
	public PlayerSettingsManager getPlayerSettingsManager() {
		return PlayerSettingsManager.instance();
	}
	
}
