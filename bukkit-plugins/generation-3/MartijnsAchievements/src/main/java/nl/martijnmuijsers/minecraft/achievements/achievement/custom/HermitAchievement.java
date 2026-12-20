package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import java.util.Optional;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import nl.martijnmuijsers.minecraft.homes.event.PlayerSetHomeEvent;
import nl.martijnmuijsers.minecraft.homes.event.PlayerTeleportToHomeEvent;
import nl.martijnmuijsers.minecraft.warps.warp.Warp;
import nl.martijnmuijsers.minecraft.warps.warp.WarpsManager;
import nl.martijnmuijsers.util.minecraft.world.WorldDoesNotExistException;

public class HermitAchievement extends CustomAchievement {
	
	public static final double minDistance = 1000;
	
	@Override
	public String getAchievementId() {
		return "hermit";
	}
	
	private boolean checkLocation(@NotNull Player player, @NotNull Location location) {
		Optional<Warp> optionalClosestWarp = WarpsManager.instance().getClosestWarp(location, WarpsManager.instance().getVisibleWarps(player));
		if (optionalClosestWarp.isPresent()) {
			Warp closestWarp = optionalClosestWarp.get();
			try {
				Location warpLocation = closestWarp.getLocation().getLocation();
				if (warpLocation.getWorld().equals(location.getWorld())) {
					if (warpLocation.distance(location) < minDistance) {
						return false;
					}
				}
			} catch (@SuppressWarnings("unused") WorldDoesNotExistException e) {
				return false;
			}
		}
		markAsCompleted(player);
		return true;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerSetHome(PlayerSetHomeEvent event) {
		Player player = event.getPlayer();
		if (!hasBeenCompletedBy(player)) {
			for (@Nullable Location location : new Location[] {event.getOldLocation(), event.getNewLocation()}) {
				if (location != null) {
					if (checkLocation(player, location)) {
						return;
					}
				}
			}
		}
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerTeleportToHome(PlayerTeleportToHomeEvent event) {
		Player player = event.getPlayer();
		if (!hasBeenCompletedBy(player)) {
			try {
				checkLocation(player, event.getHome().getLocation());
			} catch (@SuppressWarnings("unused") WorldDoesNotExistException e) {}
		}
	}
	
}
