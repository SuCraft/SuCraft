package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.Optional;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerMoveEvent;

public class CustomPlayerEnterBiomeEventAdapter extends CustomEventAdapter<PlayerMoveEvent, CustomPlayerEnterBiomeEvent> {
	
	@Override
	public Class<CustomPlayerEnterBiomeEvent> getAdaptedEventType() {
		return CustomPlayerEnterBiomeEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(PlayerMoveEvent event) {
		callAdapted(event);
	}
	
	@Override
	public Optional<CustomPlayerEnterBiomeEvent> adapt(PlayerMoveEvent event) {
		if (!event.getFrom().getBlock().getBiome().equals(event.getTo().getBlock().getBiome())) {
			return Optional.of(new CustomPlayerEnterBiomeEvent(event));
		}
		return Optional.empty();
	}
	
}
