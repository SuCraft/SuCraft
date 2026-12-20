package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import org.bukkit.entity.Player;
import org.bukkit.entity.Sheep;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;

import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomEntityTargetPlayerEvent;
import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomEntityTargetPlayerEventAdapter;
import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomEventManager;

public class SheepleAchievement extends CustomAchievement {
	
	public static final int minimumSheepNeeded = 20;
	
	@Override
	public String getAchievementId() {
		return "sheeple";
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onCustomEntityTargetPlayer(CustomEntityTargetPlayerEvent event) {
		Player player = event.getPlayer();
		if (!hasBeenCompletedBy(player)) {
			if (CustomEventManager.instance().getGenerator(CustomEntityTargetPlayerEventAdapter.class).getTargetingEntities(player).stream().filter(entity -> entity instanceof Sheep).count() >= minimumSheepNeeded) {
				markAsCompleted(player);
			}
		}
	}
	
}
