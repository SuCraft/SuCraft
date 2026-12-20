package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.Optional;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityToggleSwimEvent;

public class CustomPlayerToggleSwimEventAdapter extends CustomEventAdapter<EntityToggleSwimEvent, CustomPlayerToggleSwimEvent> {
	
	@Override
	public Class<CustomPlayerToggleSwimEvent> getAdaptedEventType() {
		return CustomPlayerToggleSwimEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(EntityToggleSwimEvent event) {
		callAdapted(event);
	}
	
	@Override
	public Optional<CustomPlayerToggleSwimEvent> adapt(EntityToggleSwimEvent event) {
		Entity entity = event.getEntity();
		if (entity instanceof Player) {
			return Optional.of(new CustomPlayerToggleSwimEvent(event));
		}
		return Optional.empty();
	}
	
}
