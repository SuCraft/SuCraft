package nl.martijnmuijsers.util.minecraft.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;

@FunctionalInterface
public interface CommandAction {
	
	public void onCommand(CommandSender sender, Command command, String label, String[] arguments);
	
}
