package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import org.bukkit.entity.EnderDragon;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.entity.EntityDeathEvent;

public class ExplosiveEndingAchievement extends CustomAchievement {
	
	public static final double maxDistanceToDragon = 125;
	
	@Override
	public String getAchievementId() {
		return "prex_explosive_ending";
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onEntityDeath(EntityDeathEvent event) {
		LivingEntity entity = event.getEntity();
		if (entity instanceof EnderDragon) {
			EntityDamageEvent lastDamageCause = entity.getLastDamageCause();
			if (lastDamageCause != null) {
				DamageCause damageCause = lastDamageCause.getCause();
				if (damageCause == DamageCause.ENTITY_EXPLOSION || damageCause == DamageCause.BLOCK_EXPLOSION) {
					for (Player player : entity.getWorld().getPlayers()) {
						try {
							if (!hasBeenCompletedBy(player)) {
								if (player.getLocation().distance(entity.getLocation()) <= maxDistanceToDragon) {
									markAsCompleted(player);
								}
							}
						} catch (@SuppressWarnings("unused") Exception e) {}
					}
				}
			}
		}
	}
	
}
