package nl.martijnmuijsers.util.minecraft.event;

import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.plugin.java.JavaPlugin;

import lombok.Getter;

abstract class PlayerQuitOrPresentAtPluginDisableEvent extends PlayerEvent {
	
	@Getter
	private final JavaPlugin plugin;
	
	public PlayerQuitOrPresentAtPluginDisableEvent(Player who, JavaPlugin plugin) {
		super(who);
		this.plugin = plugin;
	}
	
}
