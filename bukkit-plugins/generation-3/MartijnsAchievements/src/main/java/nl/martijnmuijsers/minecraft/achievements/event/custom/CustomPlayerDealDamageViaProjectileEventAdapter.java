package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.Optional;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.projectiles.ProjectileSource;

public class CustomPlayerDealDamageViaProjectileEventAdapter extends CustomEventAdapter<EntityDamageByEntityEvent, CustomPlayerDealDamageViaProjectileEvent> {
	
	@Override
	public Class<CustomPlayerDealDamageViaProjectileEvent> getAdaptedEventType() {
		return CustomPlayerDealDamageViaProjectileEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(EntityDamageByEntityEvent event) {
		callAdapted(event);
	}
	
	@Override
	public Optional<CustomPlayerDealDamageViaProjectileEvent> adapt(EntityDamageByEntityEvent event) {
		Entity damager = event.getDamager();
		if (damager instanceof Projectile) {
			ProjectileSource shooter = ((Projectile) damager).getShooter();
			if (shooter instanceof Player) {
				return Optional.of(new CustomPlayerDealDamageViaProjectileEvent(event, (Player) shooter));
			}
		}
		return Optional.empty();
	}
	
}
