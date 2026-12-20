package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.Optional;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.world.PortalCreateEvent;

public class CustomPlayerCreatePortalEventAdapter extends CustomEventAdapter<PortalCreateEvent, CustomPlayerCreatePortalEvent> {
	
	@Override
	public Class<CustomPlayerCreatePortalEvent> getAdaptedEventType() {
		return CustomPlayerCreatePortalEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(PortalCreateEvent event) {
		callAdapted(event);
	}
	
	@Override
	public Optional<CustomPlayerCreatePortalEvent> adapt(PortalCreateEvent event) {
		Entity entity = event.getEntity();
		if (entity instanceof Player) {
			return Optional.of(new CustomPlayerCreatePortalEvent(event));
		}
		return Optional.empty();
	}
	
}
