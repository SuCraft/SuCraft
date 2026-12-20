package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.Optional;

import org.bukkit.entity.Player;
import org.bukkit.entity.Vehicle;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.vehicle.VehicleEnterEvent;

public class CustomPassengerEnterPlayerEventAdapter extends CustomEventAdapter<VehicleEnterEvent, CustomPassengerEnterPlayerEvent> {
	
	@Override
	public Class<CustomPassengerEnterPlayerEvent> getAdaptedEventType() {
		return CustomPassengerEnterPlayerEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(VehicleEnterEvent event) {
		callAdapted(event);
	}
	
	@Override
	public Optional<CustomPassengerEnterPlayerEvent> adapt(VehicleEnterEvent event) {
		Vehicle vehicle = event.getVehicle();
		if (vehicle instanceof Player) {
			return Optional.of(new CustomPassengerEnterPlayerEvent(event));
		}
		return Optional.empty();
	}
	
}
