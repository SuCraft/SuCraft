package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.Optional;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityPotionEffectEvent.Action;

public class CustomPlayerAddPotionEffectEventAdapter extends CustomEventAdapter<CustomPlayerPotionEffectEvent, CustomPlayerAddPotionEffectEvent> {
	
	@Override
	public Class<CustomPlayerAddPotionEffectEvent> getAdaptedEventType() {
		return CustomPlayerAddPotionEffectEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(CustomPlayerPotionEffectEvent event) {
		callAdapted(event);
	}
	
	@Override
	public Optional<CustomPlayerAddPotionEffectEvent> adapt(CustomPlayerPotionEffectEvent event) {
		if (event.getAction().equals(Action.ADDED)) {
			return Optional.of(new CustomPlayerAddPotionEffectEvent(event));
		}
		return Optional.empty();
	}
	
}
