package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.Optional;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.inventory.Inventory;
import org.bukkit.loot.Lootable;

public class CustomPlayerLootableInventoryOpenEventAdapter extends CustomEventAdapter<CustomPlayerInventoryOpenEvent, CustomPlayerLootableInventoryOpenEvent> {
	
	@Override
	public Class<CustomPlayerLootableInventoryOpenEvent> getAdaptedEventType() {
		return CustomPlayerLootableInventoryOpenEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(CustomPlayerInventoryOpenEvent event) {
		callAdapted(event);
	}
	
	@Override
	public Optional<CustomPlayerLootableInventoryOpenEvent> adapt(CustomPlayerInventoryOpenEvent event) {
		Inventory inventory = event.getInventory();
		if (inventory instanceof Lootable) {
			return Optional.of(new CustomPlayerLootableInventoryOpenEvent(event));
		}
		return Optional.empty();
	}
	
}
