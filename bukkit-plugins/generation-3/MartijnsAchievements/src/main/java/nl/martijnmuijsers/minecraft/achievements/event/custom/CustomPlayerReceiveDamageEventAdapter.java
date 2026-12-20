package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.Optional;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageByBlockEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;

public class CustomPlayerReceiveDamageEventAdapter extends CustomEventAdapter<EntityDamageEvent, CustomPlayerReceiveDamageEvent> {
	
	@Override
	public Class<CustomPlayerReceiveDamageEvent> getAdaptedEventType() {
		return CustomPlayerReceiveDamageEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(EntityDamageEvent event) {
		callAdapted(event);
	}
	
	@Override
	public Optional<CustomPlayerReceiveDamageEvent> adapt(EntityDamageEvent event) {
		Entity entity = event.getEntity();
		if (entity instanceof Player) {
			if (event instanceof EntityDamageByBlockEvent) {
				return Optional.of(new CustomPlayerReceiveDamageByBlockEvent((EntityDamageByBlockEvent) event));
			} else if (event instanceof EntityDamageByEntityEvent) {
				return Optional.of(new CustomPlayerReceiveDamageByEntityEvent((EntityDamageByEntityEvent) event));
			} else {
				return Optional.of(new CustomPlayerReceiveDamageEvent(event));
			}
		}
		return Optional.empty();
	}
	
}
