package nl.martijnmuijsers.minecraft.achievements.event.custom;

import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;

public class CustomPlayerKillEntityIndividualDropEventAdapter extends CustomEventAdapter<CustomPlayerKillEntityEvent, CustomPlayerKillEntityIndividualDropEvent> {
	
	@Override
	public Class<CustomPlayerKillEntityIndividualDropEvent> getAdaptedEventType() {
		return CustomPlayerKillEntityIndividualDropEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(CustomPlayerKillEntityEvent event) {
		for (int dropIndex = 0; dropIndex < event.getOriginalEvent().getDrops().size(); dropIndex++) {
			if (event.getOriginalEvent().getDrops().get(dropIndex) != null) {
				CustomPlayerKillEntityIndividualDropEvent adaptedEvent = new CustomPlayerKillEntityIndividualDropEvent(event, dropIndex);
				Bukkit.getPluginManager().callEvent(adaptedEvent);
			}
		}
	}
	
}
