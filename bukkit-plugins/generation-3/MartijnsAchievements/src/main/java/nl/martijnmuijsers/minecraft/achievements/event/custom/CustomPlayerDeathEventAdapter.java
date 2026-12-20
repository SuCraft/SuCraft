package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.Optional;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDeathEvent;

public class CustomPlayerDeathEventAdapter extends CustomEventAdapter<EntityDeathEvent, CustomPlayerDeathEvent> {
	
	@Override
	public Class<CustomPlayerDeathEvent> getAdaptedEventType() {
		return CustomPlayerDeathEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(EntityDeathEvent event) {
		callAdapted(event);
	}
	
	@Override
	public Optional<CustomPlayerDeathEvent> adapt(EntityDeathEvent event) {
		Entity entity = event.getEntity();
		if (entity instanceof Player) {
			return Optional.of(new CustomPlayerDeathEvent(event));
		}
		return Optional.empty();
	}
	
}
