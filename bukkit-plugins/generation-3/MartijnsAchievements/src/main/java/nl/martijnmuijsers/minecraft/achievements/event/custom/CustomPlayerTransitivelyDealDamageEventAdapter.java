package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.Optional;

import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageByBlockEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;

public class CustomPlayerTransitivelyDealDamageEventAdapter extends CustomEventAdapter<EntityDamageEvent, CustomPlayerTransitivelyDealDamageEvent> {
	
	@Override
	public Class<CustomPlayerTransitivelyDealDamageEvent> getAdaptedEventType() {
		return CustomPlayerTransitivelyDealDamageEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(EntityDamageEvent event) {
		callAdapted(event);
	}
	
	@Override
	public Optional<CustomPlayerTransitivelyDealDamageEvent> adapt(EntityDamageEvent event) {
		if (event instanceof EntityDamageByBlockEvent) {
			Optional<Player> transitiveDamager = getTransitiveDamager(((EntityDamageByBlockEvent) event).getDamager());
			if (transitiveDamager.isPresent()) {
				return Optional.of(new CustomPlayerTransitivelyDealDamageEvent(event, transitiveDamager.get()));
			}
		} else if (event instanceof EntityDamageByEntityEvent) {
			Optional<Player> transitiveDamager = getTransitiveDamager(((EntityDamageByEntityEvent) event).getDamager());
			if (transitiveDamager.isPresent()) {
				return Optional.of(new CustomPlayerTransitivelyDealDamageEvent(event, transitiveDamager.get()));
			}
		}
		return Optional.empty();
	}
	
	public Optional<Player> getTransitiveDamager(Object damager) {
		if (damager == null) {
			return Optional.empty();
		}
		if (damager instanceof Player) {
			return Optional.of((Player) damager);
		} else if (damager instanceof Projectile) {
			return getTransitiveDamager(((Projectile) damager).getShooter());
		}
		return Optional.empty();
	}
	
}
