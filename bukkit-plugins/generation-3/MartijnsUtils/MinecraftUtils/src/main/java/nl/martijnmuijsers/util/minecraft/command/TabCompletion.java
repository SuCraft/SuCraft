package nl.martijnmuijsers.util.minecraft.command;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@FunctionalInterface
public interface TabCompletion {
	
	public static final TabCompletion DEFAULT = (sender, command, alias, arguments) -> null;
	public static final TabCompletion EMPTY = (sender, command, alias, arguments) -> Collections.emptyList();
	public static final TabCompletion ONLINE_PLAYERS = (sender, command, alias, arguments) -> {
		List<String> completions = new ArrayList<>();
		for (Player player : Bukkit.getOnlinePlayers()) {
			if (!(sender instanceof Player && !((Player) sender).canSee(player))) {
				completions.add(player.getName());
			}
		}
		return completions;
	};
	public static final TabCompletion ONLINE_PLAYERS_EXCEPT_SELF = (sender, command, alias, arguments) -> {
		List<String> completions = new ArrayList<>();
		for (Player player : Bukkit.getOnlinePlayers()) {
			if (!(sender instanceof Player && (!((Player) sender).canSee(player) || ((Player) sender).equals(player)))) {
				completions.add(player.getName());
			}
		}
		return completions;
	};
	public static final TabCompletion ONLINE_PLAYERS_EXCEPT_SELF_WITH_CONSOLE = (sender, command, alias, arguments) -> {
		List<String> completions = new ArrayList<>(ONLINE_PLAYERS_EXCEPT_SELF.onTabComplete(sender, command, alias, arguments));
		completions.add("Console");
		return completions;
	}; 
	
	/**
	 * @return null to use the default tab completion
	 */
	public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] arguments);
	
}
