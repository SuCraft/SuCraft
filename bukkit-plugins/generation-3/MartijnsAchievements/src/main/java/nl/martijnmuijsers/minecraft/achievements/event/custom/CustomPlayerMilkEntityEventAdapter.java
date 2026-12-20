package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.Optional;

import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;

public class CustomPlayerMilkEntityEventAdapter extends CustomEventAdapter<CustomPlayerInteractEntityEvent, CustomPlayerMilkEntityEvent> {

	@Override
	public Class<CustomPlayerMilkEntityEvent> getAdaptedEventType() {
		return CustomPlayerMilkEntityEvent.class;
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(CustomPlayerInteractEntityEvent event) {
		callAdapted(event);
	}

	@Override
	public Optional<CustomPlayerMilkEntityEvent> adapt(CustomPlayerInteractEntityEvent event) {
		Material usedItemType = event.getItem().getType();
		EntityType entityType = event.getEntity().getType();
		if (((entityType == EntityType.COW || entityType == EntityType.MOOSHROOM) && usedItemType == Material.BUCKET) || (entityType == EntityType.MOOSHROOM && usedItemType == Material.BOWL)) {
			return Optional.of(new CustomPlayerMilkEntityEvent(event));
		}
		return Optional.empty();
	}

}
