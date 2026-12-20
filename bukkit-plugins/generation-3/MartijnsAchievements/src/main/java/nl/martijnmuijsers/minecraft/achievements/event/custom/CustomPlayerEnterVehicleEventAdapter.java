package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.Optional;

import org.bukkit.advancement.Advancement;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Strider;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.vehicle.VehicleEnterEvent;

import nl.martijnmuijsers.util.minecraft.player.AdvancementUtils;

public class CustomPlayerEnterVehicleEventAdapter extends CustomEventAdapter<VehicleEnterEvent, CustomPlayerEnterVehicleEvent> {
	
	private static final Advancement thisBoatHasLegsAdvancement = AdvancementUtils.getByKey("nether/ride_strider");
	
	@Override
	public Class<CustomPlayerEnterVehicleEvent> getAdaptedEventType() {
		return CustomPlayerEnterVehicleEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(VehicleEnterEvent event) {
		callAdapted(event);
	}
	
	@Override
	public Optional<CustomPlayerEnterVehicleEvent> adapt(VehicleEnterEvent event) {
		Entity entered = event.getEntered();
		if (entered instanceof Player) {
			if (event.getVehicle() instanceof Strider) {
				AdvancementUtils.award(thisBoatHasLegsAdvancement, (Player) entered);
			}
			return Optional.of(new CustomPlayerEnterVehicleEvent(event));
		}
		return Optional.empty();
	}
	
}
