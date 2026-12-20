package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.Optional;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.inventory.InventoryCloseEvent;

public class CustomPlayerInventoryCloseEventAdapter extends CustomEventAdapter<InventoryCloseEvent, CustomPlayerInventoryCloseEvent> {
	
	@Override
	public Class<CustomPlayerInventoryCloseEvent> getAdaptedEventType() {
		return CustomPlayerInventoryCloseEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(InventoryCloseEvent event) {
		callAdapted(event);
	}
	
	@Override
	public Optional<CustomPlayerInventoryCloseEvent> adapt(InventoryCloseEvent event) {
		if (event.getPlayer() instanceof Player) {
			return Optional.of(new CustomPlayerInventoryCloseEvent(event));
		}
		return Optional.empty();
	}
	
}
