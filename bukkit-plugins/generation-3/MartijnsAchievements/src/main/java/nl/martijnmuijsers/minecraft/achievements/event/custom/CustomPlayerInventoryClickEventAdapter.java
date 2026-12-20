package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.Optional;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCreativeEvent;

public class CustomPlayerInventoryClickEventAdapter extends CustomEventAdapter<InventoryClickEvent, CustomPlayerInventoryClickEvent> {
	
	@Override
	public Class<CustomPlayerInventoryClickEvent> getAdaptedEventType() {
		return CustomPlayerInventoryClickEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(InventoryClickEvent event) {
		callAdapted(event);
	}
	
	@Override
	public Optional<CustomPlayerInventoryClickEvent> adapt(InventoryClickEvent event) {
		if (event.getWhoClicked() instanceof Player) {
			if (event instanceof InventoryCreativeEvent) {
				return Optional.of(new CustomPlayerInventoryCreativeEvent((InventoryCreativeEvent) event));
			}
			return Optional.of(new CustomPlayerInventoryClickEvent(event));
		}
		return Optional.empty();
	}
	
}
