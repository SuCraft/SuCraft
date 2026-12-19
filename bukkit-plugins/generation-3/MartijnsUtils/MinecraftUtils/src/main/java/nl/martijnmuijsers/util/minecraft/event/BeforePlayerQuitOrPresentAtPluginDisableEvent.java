package nl.martijnmuijsers.util.minecraft.event;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.java.JavaPlugin;

public class BeforePlayerQuitOrPresentAtPluginDisableEvent extends PlayerQuitOrPresentAtPluginDisableEvent {

	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	public BeforePlayerQuitOrPresentAtPluginDisableEvent(Player who, JavaPlugin plugin) {
		super(who, plugin);
	}
	
}
