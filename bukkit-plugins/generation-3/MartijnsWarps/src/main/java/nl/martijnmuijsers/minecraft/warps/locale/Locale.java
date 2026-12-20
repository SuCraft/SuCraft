package nl.martijnmuijsers.minecraft.warps.locale;

import org.bukkit.entity.Player;

import lombok.experimental.UtilityClass;
import net.md_5.bungee.api.ChatColor;
import nl.martijnmuijsers.minecraft.warps.warp.Warp;

@UtilityClass
public class Locale {
	
	public void sendNoWarpExists(Player player, String name) {
		player.sendMessage(ChatColor.GRAY + "There is no warp called " + ChatColor.WHITE + name + ChatColor.GRAY + ".");
	}
	
	public void sendWarpCreated(Player player, Warp warp) {
		player.sendMessage(ChatColor.WHITE + warp.getId() + ChatColor.GRAY + " has been created.");
	}
	
	public void sendWarpUpdated(Player player, Warp warp) {
		player.sendMessage(ChatColor.WHITE + warp.getDisplayName().orElse("(no name)") + ChatColor.GRAY + " (" + ChatColor.WHITE + warp.getId() + ChatColor.GRAY + ") has been updated.");
	}
	
	public void warnIfWarpIsIncomplete(Player player, Warp warp) {
		if (warp.isIncomplete()) {
			player.sendMessage(ChatColor.RED + "Warning: the warp is incomplete!");
		}
	}
	
}
