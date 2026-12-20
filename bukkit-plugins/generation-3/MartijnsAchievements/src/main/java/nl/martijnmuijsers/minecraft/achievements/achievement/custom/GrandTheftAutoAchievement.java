package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import org.bukkit.entity.Minecart;
import org.bukkit.entity.Player;
import org.bukkit.entity.Vehicle;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomEventManager;
import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomPlayerEnterVehicleEvent;
import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomPlayerPlaceVehicleEventAdapter;

public class GrandTheftAutoAchievement extends CustomAchievement {
	
	@Override
	public String getAchievementId() {
		return "grand_theft_auto";
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onCustomPlayerEnterVehicle(CustomPlayerEnterVehicleEvent event) {
		@NotNull Player player = event.getPlayer();
		if (!hasBeenCompletedBy(player)) {
			@NotNull Vehicle vehicle = event.getVehicle();
			if (vehicle instanceof Minecart) {
				@Nullable Player vehiclePlacer = CustomEventManager.instance().getGenerator(CustomPlayerPlaceVehicleEventAdapter.class).getVehiclePlacer(vehicle);
				if (vehiclePlacer != null && !vehiclePlacer.equals(player)) {
					markAsCompleted(player);
				}
			}
		}
	}
	
}
