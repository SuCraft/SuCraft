package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.Optional;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityPotionEffectEvent;

public class CustomPlayerPotionEffectEventAdapter extends CustomEventAdapter<EntityPotionEffectEvent, CustomPlayerPotionEffectEvent> {
	
	@Override
	public Class<CustomPlayerPotionEffectEvent> getAdaptedEventType() {
		return CustomPlayerPotionEffectEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(EntityPotionEffectEvent event) {
		callAdapted(event);
	}
	
	@Override
	public Optional<CustomPlayerPotionEffectEvent> adapt(EntityPotionEffectEvent event) {
		Entity entity = event.getEntity();
		if (entity instanceof Player) {
			return Optional.of(new CustomPlayerPotionEffectEvent(event));
		}
		return Optional.empty();
	}
	
}
