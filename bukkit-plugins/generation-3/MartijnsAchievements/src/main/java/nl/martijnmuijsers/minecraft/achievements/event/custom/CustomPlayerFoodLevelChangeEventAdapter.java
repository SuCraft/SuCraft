package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.Optional;

import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.FoodLevelChangeEvent;

public class CustomPlayerFoodLevelChangeEventAdapter extends CustomEventAdapter<FoodLevelChangeEvent, CustomPlayerFoodLevelChangeEvent> {
	
	@Override
	public Class<CustomPlayerFoodLevelChangeEvent> getAdaptedEventType() {
		return CustomPlayerFoodLevelChangeEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(FoodLevelChangeEvent event) {
		callAdapted(event);
	}
	
	@Override
	public Optional<CustomPlayerFoodLevelChangeEvent> adapt(FoodLevelChangeEvent event) {
		HumanEntity entity = event.getEntity();
		if (entity instanceof Player) {
			return Optional.of(new CustomPlayerFoodLevelChangeEvent(event));
		}
		return Optional.empty();
	}
	
}
