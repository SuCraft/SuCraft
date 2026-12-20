package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.Optional;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.vehicle.VehicleExitEvent;

public class CustomPlayerExitVehicleEventAdapter extends CustomEventAdapter<VehicleExitEvent, CustomPlayerExitVehicleEvent> {
	
	@Override
	public Class<CustomPlayerExitVehicleEvent> getAdaptedEventType() {
		return CustomPlayerExitVehicleEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(VehicleExitEvent event) {
		callAdapted(event);
	}
	
	@Override
	public Optional<CustomPlayerExitVehicleEvent> adapt(VehicleExitEvent event) {
		LivingEntity exited = event.getExited();
		if (exited instanceof Player) {
			return Optional.of(new CustomPlayerExitVehicleEvent(event));
		}
		return Optional.empty();
	}
	
}
