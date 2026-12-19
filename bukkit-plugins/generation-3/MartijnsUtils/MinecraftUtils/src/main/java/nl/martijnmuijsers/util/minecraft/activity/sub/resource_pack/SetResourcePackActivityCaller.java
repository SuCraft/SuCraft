package nl.martijnmuijsers.util.minecraft.activity.sub.resource_pack;

import org.bukkit.event.player.PlayerResourcePackStatusEvent.Status;

public interface SetResourcePackActivityCaller {
	
	public void selected(Status status);
	
	public void skipped();
	
}
