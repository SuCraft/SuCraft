package nl.martijnmuijsers.minecraft.achievements.event.custom;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.raid.RaidFinishEvent;

public class CustomPlayerFinishRaidEventAdapter extends CustomEventAdapter<RaidFinishEvent, CustomPlayerFinishRaidEvent> {
	
	@Override
	public Class<CustomPlayerFinishRaidEvent> getAdaptedEventType() {
		return CustomPlayerFinishRaidEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(RaidFinishEvent event) {
		for (Player winner : event.getWinners()) {
			Bukkit.getPluginManager().callEvent(new CustomPlayerFinishRaidEvent(event, winner));
		}
	}
	
}
