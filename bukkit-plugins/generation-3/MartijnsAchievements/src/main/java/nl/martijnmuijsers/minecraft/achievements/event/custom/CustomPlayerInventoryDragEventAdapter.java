package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.Optional;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.inventory.InventoryDragEvent;

public class CustomPlayerInventoryDragEventAdapter extends CustomEventAdapter<InventoryDragEvent, CustomPlayerInventoryDragEvent> {
	
	@Override
	public Class<CustomPlayerInventoryDragEvent> getAdaptedEventType() {
		return CustomPlayerInventoryDragEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(InventoryDragEvent event) {
		callAdapted(event);
	}
	
	@Override
	public Optional<CustomPlayerInventoryDragEvent> adapt(InventoryDragEvent event) {
		if (event.getWhoClicked() instanceof Player) {
			return Optional.of(new CustomPlayerInventoryDragEvent(event));
		}
		return Optional.empty();
	}
	
}
