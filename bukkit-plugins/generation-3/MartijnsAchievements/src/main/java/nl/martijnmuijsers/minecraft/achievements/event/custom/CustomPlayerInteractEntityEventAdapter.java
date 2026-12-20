package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.Optional;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerInteractEntityEvent;

public class CustomPlayerInteractEntityEventAdapter extends CustomEventAdapter<PlayerInteractEntityEvent, CustomPlayerInteractEntityEvent> {
	
	@Override
	public Class<CustomPlayerInteractEntityEvent> getAdaptedEventType() {
		return CustomPlayerInteractEntityEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(PlayerInteractEntityEvent event) {
		callAdapted(event);
	}
	
	@Override
	public Optional<CustomPlayerInteractEntityEvent> adapt(PlayerInteractEntityEvent event) {
		return Optional.of(new CustomPlayerInteractEntityEvent(event));
	}
	
}
