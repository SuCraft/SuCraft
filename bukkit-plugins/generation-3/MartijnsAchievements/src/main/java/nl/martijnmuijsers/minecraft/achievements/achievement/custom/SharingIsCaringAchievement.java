package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;

import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomPlayerPickupItemEvent;

public class SharingIsCaringAchievement extends CustomAchievement {
	
	public static final double boatMaxSpeed = 8.0;
	
	@Override
	public String getAchievementId() {
		return "sharing_is_caring";
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onCustomPlayerPickupItem(CustomPlayerPickupItemEvent event) {
		UUID throwerUUID = event.getItem().getThrower();
		if (throwerUUID != null) {
			try {
				Player thrower = Bukkit.getPlayer(throwerUUID);
				if (thrower != null && thrower.isOnline()) {
					if (!hasBeenCompletedBy(thrower)) {
						if (event.getItem().getItemStack().getType().isEdible()) {
							if (!thrower.equals(event.getPlayer())) {
								markAsCompleted(thrower);
							}
						}
					}
				}
			} catch (@SuppressWarnings("unused") Exception e) {}
		}
	}
	
}
