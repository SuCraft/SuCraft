package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;

import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomPlayerKillEntityEvent;

public class ChaoticEvilAchievement extends CustomAchievement {
	
	@Override
	public String getAchievementId() {
		return "chaotic_evil";
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onCustomPlayerKillEntity(CustomPlayerKillEntityEvent event) {
		Player player = event.getPlayer();
		if (!hasBeenCompletedBy(player)) {
			Entity entity = event.getEntity();
			if (entity.getType() == EntityType.VILLAGER) {
				if (entity instanceof Villager) {
					Villager villager = (Villager) entity;
					HumanEntity trader = villager.getTrader();
					if (trader != null && trader instanceof Player) {
						if (!player.equals(trader)) {
							markAsCompleted(player);
						}
					}
				}
			}
		}
	}
	
}
