package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.Optional;

import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.generator.structure.Structure;
import org.jetbrains.annotations.Nullable;

public class CustomPlayerEnterVillageEventAdapter extends CustomEventAdapter<CustomPlayerEnterStructureEvent, CustomPlayerEnterVillageEvent> {
	
	public static final double maxDistanceToVillager = 125;
	
	@Override
	public Class<CustomPlayerEnterVillageEvent> getAdaptedEventType() {
		return CustomPlayerEnterVillageEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(CustomPlayerEnterStructureEvent event) {
		callAdapted(event);
	}
	
	@Override
	public Optional<CustomPlayerEnterVillageEvent> adapt(CustomPlayerEnterStructureEvent event) {
		if (event.getStructureType().equals(Structure.VILLAGE_DESERT) || event.getStructureType().equals(Structure.VILLAGE_PLAINS) || event.getStructureType().equals(Structure.VILLAGE_SAVANNA) || event.getStructureType().equals(Structure.VILLAGE_SNOWY) || event.getStructureType().equals(Structure.VILLAGE_TAIGA)) {
			@Nullable Villager closestVillager = null;
			double closestVillagerDistance = 0;
			for (Villager villager : event.getPlayer().getWorld().getEntitiesByClass(Villager.class)) {
				if (!villager.isDead() && villager.isValid()) {
					double distance = villager.getLocation().distance(event.getPlayer().getLocation());
					if (closestVillager == null || distance < closestVillagerDistance) {
						closestVillager = villager;
						closestVillagerDistance = distance;
					}
				}
			}
			if (closestVillager != null) {
				return Optional.of(new CustomPlayerEnterVillageEvent(event, closestVillager));
			}
		}
		return Optional.empty();
	}
	
}
