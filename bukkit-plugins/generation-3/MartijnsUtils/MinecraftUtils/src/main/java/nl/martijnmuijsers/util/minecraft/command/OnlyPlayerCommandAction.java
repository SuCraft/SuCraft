package nl.martijnmuijsers.util.minecraft.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@FunctionalInterface
public interface OnlyPlayerCommandAction extends CommandAction {
	
	public void onPlayerCommand(Player player, Command command, String label, String[] arguments);
	
	@Override
	public default void onCommand(CommandSender sender, Command command, String label, String[] arguments) {
		if (sender instanceof Player) {
			onPlayerCommand((Player) sender, command, label, arguments);
			return;
		}
		TypicalCommandManager.sendOnlyPlayerCommandMessage(sender);
	}
	
}
