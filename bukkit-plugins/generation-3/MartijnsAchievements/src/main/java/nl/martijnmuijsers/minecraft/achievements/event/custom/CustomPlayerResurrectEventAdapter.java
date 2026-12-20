package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.Optional;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityResurrectEvent;

public class CustomPlayerResurrectEventAdapter extends CustomEventAdapter<EntityResurrectEvent, CustomPlayerResurrectEvent> {
	
	@Override
	public Class<CustomPlayerResurrectEvent> getAdaptedEventType() {
		return CustomPlayerResurrectEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(EntityResurrectEvent event) {
		callAdapted(event);
	}
	
	@Override
	public Optional<CustomPlayerResurrectEvent> adapt(EntityResurrectEvent event) {
		LivingEntity entity = event.getEntity();
		if (entity instanceof Player) {
			return Optional.of(new CustomPlayerResurrectEvent(event));
		}
		return Optional.empty();
	}
	
}
