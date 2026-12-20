package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.Optional;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDeathEvent;

public class CustomPlayerKillEntityEventAdapter extends CustomEventAdapter<EntityDeathEvent, CustomPlayerKillEntityEvent> {
	
	@Override
	public Class<CustomPlayerKillEntityEvent> getAdaptedEventType() {
		return CustomPlayerKillEntityEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(EntityDeathEvent event) {
		callAdapted(event);
	}
	
	@Override
	public Optional<CustomPlayerKillEntityEvent> adapt(EntityDeathEvent event) {
		LivingEntity entity = event.getEntity();
		Player killer = entity.getKiller();
		if (killer != null) {
			return Optional.of(new CustomPlayerKillEntityEvent(event));
		}
		return Optional.empty();
	}
	
}
