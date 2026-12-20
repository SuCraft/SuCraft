package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.Optional;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.inventory.InventoryOpenEvent;

public class CustomPlayerInventoryOpenEventAdapter extends CustomEventAdapter<InventoryOpenEvent, CustomPlayerInventoryOpenEvent> {
	
	@Override
	public Class<CustomPlayerInventoryOpenEvent> getAdaptedEventType() {
		return CustomPlayerInventoryOpenEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(InventoryOpenEvent event) {
		callAdapted(event);
	}
	
	@Override
	public Optional<CustomPlayerInventoryOpenEvent> adapt(InventoryOpenEvent event) {
		if (event.getPlayer() instanceof Player) {
			return Optional.of(new CustomPlayerInventoryOpenEvent(event));
		}
		return Optional.empty();
	}
	
}
