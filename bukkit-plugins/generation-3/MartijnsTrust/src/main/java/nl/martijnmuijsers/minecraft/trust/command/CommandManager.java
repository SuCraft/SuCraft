package nl.martijnmuijsers.minecraft.trust.command;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import net.md_5.bungee.api.ChatColor;
import nl.martijnmuijsers.minecraft.trust.activity.TrustGUIActivity;
import nl.martijnmuijsers.minecraft.trust.main.MartijnsTrustPlugin;
import nl.martijnmuijsers.minecraft.trust.trust.TrustListsManager;
import nl.martijnmuijsers.util.minecraft.activity.ActivityManager;
import nl.martijnmuijsers.util.minecraft.command.TabCompletion;
import nl.martijnmuijsers.util.minecraft.command.TypicalCommand;
import nl.martijnmuijsers.util.minecraft.command.TypicalCommandManager;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public class CommandManager extends TypicalCommandManager {
	
	private static CommandManager instance;
	public static CommandManager instance() {
		if (instance == null) {
			instance = new CommandManager();
		}
		return instance;
	}
	
	private CommandManager() {
		super(MartijnsTrustPlugin.instance());
	}
	
	public static final TypicalCommand[] commands = {
			
			TypicalCommand.createOnlyPlayer(CommandName.TRUST.name, (player, command, label, arguments) -> {
				TrustGUIActivity potentialGUIActivityToOpen = new TrustGUIActivity(player);
				if (arguments.length > 0) {
					String name = arguments[0];
					Optional<PlayerIdentifier> optionalFoundPlayer = findPlayerElseSendNotFoundOrOnline(player, name, false, false);
					/*if (optionalFoundPlayer.isEmpty() || !foundPlayer.exists()) {
						player.sendMessage(ChatColor.GRAY + "Player name " + ChatColor.WHITE + name + ChatColor.GRAY + " not found. Are you sure you spelled the name right?");
						return;
					}*/
					if (optionalFoundPlayer.isEmpty()) {
						return;
					}
					PlayerIdentifier foundPlayer = optionalFoundPlayer.get();
					if (foundPlayer.represents(player)) {
						player.sendMessage(ChatColor.GRAY + "https://i.imgur.com/BGFbJhf.jpeg");
						return;
					}
					TrustListsManager.instance().getPeopleList(PlayerIdentifier.getByPlayer(player)).getSettingsForPersonOrEmptyIfNotPresent(foundPlayer, true);
					potentialGUIActivityToOpen.setChosenPlayerIdentifierToManage(foundPlayer);
				}
				ActivityManager.instance().startActivity(potentialGUIActivityToOpen);
			}, (sender, command, alias, arguments) -> {
				if (arguments.length <= 1) {
					List<String> completions = new ArrayList<>();
					completions.addAll(TabCompletion.ONLINE_PLAYERS_EXCEPT_SELF.onTabComplete(sender, command, alias, arguments));
					completions.addAll(TrustListsManager.instance().getPeopleList(sender).getPeople().stream().flatMap(person -> person.getPlayerIdentifier().getName(false).stream()).collect(Collectors.toList()));
					return completions;
				}
				return Collections.emptyList();
			})
			
	};
	
	@Override
	public TypicalCommand[] getCommands() {
		return commands;
	}
	
}
