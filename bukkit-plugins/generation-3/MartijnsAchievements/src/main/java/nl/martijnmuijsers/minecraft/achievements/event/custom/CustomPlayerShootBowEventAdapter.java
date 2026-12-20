package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.Optional;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityShootBowEvent;

public class CustomPlayerShootBowEventAdapter extends CustomEventAdapter<EntityShootBowEvent, CustomPlayerShootBowEvent> {
	
	@Override
	public Class<CustomPlayerShootBowEvent> getAdaptedEventType() {
		return CustomPlayerShootBowEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(EntityShootBowEvent event) {
		callAdapted(event);
	}
	
	@Override
	public Optional<CustomPlayerShootBowEvent> adapt(EntityShootBowEvent event) {
		LivingEntity entity = event.getEntity();
		if (entity instanceof Player) {
			return Optional.of(new CustomPlayerShootBowEvent(event));
		}
		return Optional.empty();
	}
	
}
