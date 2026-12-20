package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.Optional;

import org.bukkit.entity.Player;
import org.bukkit.entity.Vehicle;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.vehicle.VehicleExitEvent;

public class CustomPassengerExitPlayerEventAdapter extends CustomEventAdapter<VehicleExitEvent, CustomPassengerExitPlayerEvent> {
	
	@Override
	public Class<CustomPassengerExitPlayerEvent> getAdaptedEventType() {
		return CustomPassengerExitPlayerEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(VehicleExitEvent event) {
		callAdapted(event);
	}
	
	@Override
	public Optional<CustomPassengerExitPlayerEvent> adapt(VehicleExitEvent event) {
		Vehicle vehicle = event.getVehicle();
		if (vehicle instanceof Player) {
			return Optional.of(new CustomPassengerExitPlayerEvent(event));
		}
		return Optional.empty();
	}
	
}
