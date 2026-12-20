package nl.martijnmuijsers.minecraft.shops.command;

import nl.martijnmuijsers.minecraft.shops.activity.collectionbox.CollectionBoxActivity;
import nl.martijnmuijsers.minecraft.shops.activity.manageoffer.linkedshops.ManageOffersLinkedShopsActivity;
import nl.martijnmuijsers.minecraft.shops.linkedshop.blockshop.BlockShopManager;
import nl.martijnmuijsers.minecraft.shops.locale.Locale;
import nl.martijnmuijsers.minecraft.shops.main.MartijnsShopsPlugin;
import nl.martijnmuijsers.minecraft.shops.player.settings.PlayerSettingsManager;
import nl.martijnmuijsers.util.minecraft.activity.ActivityManager;
import nl.martijnmuijsers.util.minecraft.command.TabCompletion;
import nl.martijnmuijsers.util.minecraft.command.TypicalCommand;
import nl.martijnmuijsers.util.minecraft.command.TypicalCommandManager;

public class CommandManager extends TypicalCommandManager {
	
	private static CommandManager instance;
	public static CommandManager instance() {
		if (instance == null) {
			instance = new CommandManager();
		}
		return instance;
	}
	
	private CommandManager() {
		super(MartijnsShopsPlugin.instance());
	}
	
	public static final TypicalCommand[] commands = {
			
			TypicalCommand.createOnlyPlayer(CommandName.MANAGE_OFFERS.name, (player, command, label, arguments) -> {
				ActivityManager.instance().startActivity(new ManageOffersLinkedShopsActivity(player));
			}, TabCompletion.EMPTY),
			
			TypicalCommand.createOnlyPlayer(CommandName.CREATE_SHOP.name, (player, command, label, arguments) -> {
				BlockShopManager.instance().startSelectingBlockToCreateShop(player);
			}, TabCompletion.EMPTY),
			
			TypicalCommand.createOnlyPlayer(CommandName.HELP.name, (player, command, label, arguments) -> {
				Locale.sendHelp(player);
			}, TabCompletion.EMPTY),
			
			TypicalCommand.createOnlyPlayer(CommandName.COLLECT_FROM_COLLECTION_BOX.name, (player, command, label, arguments) -> {
				ActivityManager.instance().startActivity(new CollectionBoxActivity(player));
			}, TabCompletion.EMPTY),
			
			TypicalCommand.createOnlyPlayer(CommandName.TOGGLE_SNEAK_SHOPS.name, (player, command, label, arguments) -> {
				PlayerSettingsManager.instance().toggleSneakShopsEnabledByPlayer(player);
			}, TabCompletion.EMPTY)
			
	};
	
	@Override
	public TypicalCommand[] getCommands() {
		return commands;
	}
	
}
