package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.Optional;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityBreedEvent;

import nl.martijnmuijsers.util.minecraft.entity.EntityUtils;

public class CustomPlayerLetEntitiesBreedEventAdapter extends CustomEventAdapter<EntityBreedEvent, CustomPlayerLetEntitiesBreedEvent> {
	
	public static final double maxDistanceToChildToBeSeenAsPotentialBreeder = 40;
	
	@Override
	public Class<CustomPlayerLetEntitiesBreedEvent> getAdaptedEventType() {
		return CustomPlayerLetEntitiesBreedEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(EntityBreedEvent event) {
		callAdapted(event);
	}
	
	@Override
	public Optional<CustomPlayerLetEntitiesBreedEvent> adapt(EntityBreedEvent event) {
		//System.out.println("Breed event with " + event.getMother().getType() + " + " + event.getFather().getType() + " -> " + event.getEntity().getType() + " by " + event.getBreeder() + " (otherwise " + EntityUtils.getClosestPlayer(event.getMother()) + ")");
		LivingEntity breeder = event.getBreeder();
		if (breeder instanceof Player) {
			//System.out.println("Breeder is player " + ((Player) breeder).getName());
			return Optional.of(new CustomPlayerLetEntitiesBreedEvent(event, (Player) breeder, true));
		}
		Optional<Player> optionalClosestPlayer = EntityUtils.getClosestPlayer(event.getMother());
		//System.out.println("Closest player is " + optionalClosestPlayer.map(Player::getName).orElse("<none>"));
		if (optionalClosestPlayer.isPresent()) {
			Player closestPlayer = optionalClosestPlayer.get();
			//System.out.println("Checking dist");
			if (closestPlayer.getLocation().distance(event.getMother().getLocation()) <= maxDistanceToChildToBeSeenAsPotentialBreeder || closestPlayer.getLocation().distance(event.getFather().getLocation()) <= maxDistanceToChildToBeSeenAsPotentialBreeder || closestPlayer.getLocation().distance(event.getEntity().getLocation()) <= maxDistanceToChildToBeSeenAsPotentialBreeder) {
				//System.out.println("Distance was close enough");
				//System.out.println("...ok");
				return Optional.of(new CustomPlayerLetEntitiesBreedEvent(event, closestPlayer, false));
			}
		}
		return Optional.empty();
	}
	
}
