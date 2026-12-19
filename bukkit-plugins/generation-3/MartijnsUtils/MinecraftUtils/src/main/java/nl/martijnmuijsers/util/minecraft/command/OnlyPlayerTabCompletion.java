package nl.martijnmuijsers.util.minecraft.command;

import java.util.List;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@FunctionalInterface
public interface OnlyPlayerTabCompletion extends TabCompletion {
	
	public List<String> onPlayerTabComplete(Player player, Command command, String label, String[] arguments);
	
	@Override
	public default List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] arguments) {
		if (sender instanceof Player) {
			return onPlayerTabComplete((Player) sender, command, alias, arguments);
		}
		return null;
	}
	
}
