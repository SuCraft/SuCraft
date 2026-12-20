package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import org.bukkit.Location;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Boat;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.SpectralArrow;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;

import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomPlayerDealDamageViaProjectileEvent;
import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.util.collection.Wrapper;
import nl.martijnmuijsers.util.minecraft.bukkit.SchedulerUtils;

public class SailByShootingAchievement extends CustomAchievement {
	
	public static final double minSpeedToMatchBoatMaxSpeedInMetersPerSecond = 7.7;
	public static final double maxSpeedToMatchBoatMaxSpeedInMetersPerSecond = 9.1;
	
	@Override
	public String getAchievementId() {
		return "sailby_shooting";
	}
	
	/*
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerMove(PlayerMoveEvent event) {
		Player player = event.getPlayer();
		Location oldLocation = player.getLocation().clone();
		SchedulerUtils.runLaterForPlayerIfStillOnline(MartijnsAchievementsPlugin.instance(), player, onlinePlayer -> {
			Location newLocation = onlinePlayer.getLocation().clone();
			if (newLocation.getWorld().equals(oldLocation.getWorld())) {
				double distance = newLocation.distance(oldLocation);
				//System.out.println(distance*20);
			}
		}, 2);
	}
	
	@EventHandler(priority = EventPriority.MONITOR)
	public void onPlayerInteract(PlayerInteractEvent event) {
		Player player = event.getPlayer();
		{
			Location oldLocation = player.getLocation().clone();
			SchedulerUtils.runLaterForPlayerIfStillOnline(MartijnsAchievementsPlugin.instance(), player, onlinePlayer -> {
				Location newLocation = onlinePlayer.getLocation();
				if (newLocation.getWorld().equals(oldLocation.getWorld())) {
					double distance = newLocation.distance(oldLocation);
					//System.out.println("-> " + distance);
				}
			}, 2);
		}
	}
	*/
	
	private void checkSpeed(Player player, int tick1, int tick2) {
		Wrapper<Location> oldLocation = new Wrapper<>();
		if (tick1 == 0) {
			oldLocation.setValue(player.getLocation().clone());
		} else {
			SchedulerUtils.runLaterForPlayerIfStillOnline(MartijnsAchievementsPlugin.instance(), player, onlinePlayer -> {
				oldLocation.setValue(player.getLocation().clone());
			}, tick1);
		}
		SchedulerUtils.runLaterForPlayerIfStillOnline(MartijnsAchievementsPlugin.instance(), player, onlinePlayer -> {
			Location newLocation = onlinePlayer.getLocation();
			if (newLocation.getWorld().equals(oldLocation.getValue().getWorld())) {
				double distance = newLocation.distance(oldLocation.getValue());
				if (distance >= minSpeedToMatchBoatMaxSpeedInMetersPerSecond/20 && distance <= maxSpeedToMatchBoatMaxSpeedInMetersPerSecond/20) {
					markAsCompleted(player);
				}
			}
		}, tick2);
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onCustomPlayerDealDamageViaProjectile(CustomPlayerDealDamageViaProjectileEvent event) {
		Player player = event.getPlayer();
		if (!hasBeenCompletedBy(player)) {
			if (player.isInsideVehicle()) {
				Entity vehicle = player.getVehicle();
				if (vehicle instanceof Boat) {
					if (vehicle.isInWater()) {
						if (event.getProjectile() instanceof Arrow || event.getProjectile() instanceof SpectralArrow) {
							checkSpeed(player, 0, 2);
							checkSpeed(player, 1, 3);
						}
					}
				}
			}
		}
	}
	
}
