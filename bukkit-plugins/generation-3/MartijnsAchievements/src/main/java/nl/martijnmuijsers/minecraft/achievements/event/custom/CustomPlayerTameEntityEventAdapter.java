package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.Optional;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityTameEvent;

public class CustomPlayerTameEntityEventAdapter extends CustomEventAdapter<EntityTameEvent, CustomPlayerTameEntityEvent> {
	
	@Override
	public Class<CustomPlayerTameEntityEvent> getAdaptedEventType() {
		return CustomPlayerTameEntityEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(EntityTameEvent event) {
		callAdapted(event);
	}
	
	@Override
	public Optional<CustomPlayerTameEntityEvent> adapt(EntityTameEvent event) {
		if (event.getOwner() instanceof Player) {
			return Optional.of(new CustomPlayerTameEntityEvent(event));
		}
		return Optional.empty();
	}
	
}
