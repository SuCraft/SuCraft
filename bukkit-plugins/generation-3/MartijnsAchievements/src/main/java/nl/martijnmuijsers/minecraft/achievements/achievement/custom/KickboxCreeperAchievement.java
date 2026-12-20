package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.Creeper;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.jetbrains.annotations.NotNull;

import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomPlayerKillEntityEvent;
import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.util.minecraft.persistent_data.PersistentDataUtils;

public class KickboxCreeperAchievement extends CustomAchievement {
	
	@Override
	public String getAchievementId() {
		return "prex_kickbox_creeper";
	}
	
	private final @NotNull NamespacedKey nonFistHurtPersistentDataNamespacedKey = MartijnsAchievementsPlugin.instance().getNamespacedKey("creeper_hurt_by_non_fist");
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onEntityDamage(EntityDamageEvent event) {
		Entity entity = event.getEntity();
		if (entity instanceof Creeper) {
			if (!PersistentDataUtils.getTag(entity, nonFistHurtPersistentDataNamespacedKey)) {
				if (event instanceof EntityDamageByEntityEvent) {
					EntityDamageByEntityEvent damageByEntityEvent = (EntityDamageByEntityEvent) event;
					Entity damager = damageByEntityEvent.getDamager();
					if (damager instanceof Player) {
						if (event.getCause() == DamageCause.ENTITY_ATTACK) {
							Player player = (Player) damager;
							if (player.getInventory().getItemInMainHand().getType().isAir()) {
								return;
							}
						}
					}
				}
				PersistentDataUtils.setTag(entity, nonFistHurtPersistentDataNamespacedKey);
			}
		}
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onCustomPlayerKillEntity(CustomPlayerKillEntityEvent event) {
		Player player = event.getPlayer();
		if (!hasBeenCompletedBy(player)) {
			LivingEntity entity = event.getEntity();
			if (entity instanceof Creeper) {
				if (!PersistentDataUtils.getTag(entity, nonFistHurtPersistentDataNamespacedKey)) {
					markAsCompleted(player);
				}
			}
		}
	}
	
}
