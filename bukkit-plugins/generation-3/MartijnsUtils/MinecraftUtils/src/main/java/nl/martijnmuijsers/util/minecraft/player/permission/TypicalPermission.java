package nl.martijnmuijsers.util.minecraft.player.permission;

import org.bukkit.command.CommandSender;

import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

public interface TypicalPermission {
	
	public String getName();
	
	public default boolean has(PlayerIdentifier player) throws PlayerOfflineException {
		return has(player.getPlayer());
	}
	
	/*
	public default boolean has(Player player) {
		return player.hasPermission(getName());
	}
	*/
	
	public default boolean has(CommandSender sender) {
		/*
		if (sender instanceof Player) {
			return has((Player) sender);
		}
		return true;
		*/
		return sender.hasPermission(getName());
	}
	
}
