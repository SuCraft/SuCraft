package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.Optional;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;

import io.papermc.paper.event.block.BellRingEvent;

public class CustomPlayerBellRingEventAdapter extends CustomEventAdapter<BellRingEvent, CustomPlayerBellRingEvent> {
	
	@Override
	public Class<CustomPlayerBellRingEvent> getAdaptedEventType() {
		return CustomPlayerBellRingEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(BellRingEvent event) {
		callAdapted(event);
	}
	
	@Override
	public Optional<CustomPlayerBellRingEvent> adapt(BellRingEvent event) {
		if (event.getEntity() instanceof Player) {
			return Optional.of(new CustomPlayerBellRingEvent(event));
		}
		return Optional.empty();
	}
	
}
