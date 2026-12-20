package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.block.Biome;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.world.TimeSkipEvent;
import org.bukkit.scheduler.BukkitRunnable;

import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomPlayerToggleSwimEvent;
import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.util.minecraft.log.Logger;

public class MorningDipAchievement extends CustomAchievement {
	
	public static final long checkAllPlayersIntervalInTicks = 20*10; // Every 10 seconds
	
	public MorningDipAchievement() {
		super();
		logger.info(Logger.schedulingTasksText);
		new BukkitRunnable() {
			
			@Override
			public void run() {
				if (!Bukkit.getOnlinePlayers().isEmpty()) {
					for (World world : Bukkit.getWorlds()) {
						checkAllPlayersInWorld(world);
					}
				}
			}
			
		}.runTaskTimer(MartijnsAchievementsPlugin.instance(), checkAllPlayersIntervalInTicks, checkAllPlayersIntervalInTicks);
	}
	
	@Override
	public String getAchievementId() {
		return "morning_dip";
	}
	
	public boolean isSunrise(World world) {
		return world.getTime() >= 22820 || world.getTime() <= 150;
	}
	
	// TODO MUST POTENTIALLY BE UPDATED EVERY VERSION
	public boolean isInColdOrFrozenOcean(Player player) {
		Biome biome = player.getLocation().getBlock().getBiome();
		return
				biome == Biome.COLD_OCEAN
				||
				biome == Biome.DEEP_COLD_OCEAN
				||
				biome == Biome.FROZEN_OCEAN
				||
				biome == Biome.DEEP_FROZEN_OCEAN
		;
	}
	
	public void checkAllPlayersInWorld(World world) {
		if (isSunrise(world)) {
			for (Player player : world.getPlayers()) {
				if (!hasBeenCompletedBy(player)) {
					if (player.isSwimming()) {
						if (isInColdOrFrozenOcean(player)) {
							markAsCompleted(player);
						}
					}
				}
			}
		}
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onCustomPlayerToggleSwimEvent(CustomPlayerToggleSwimEvent event) {
		Player player = event.getPlayer();
		if (!hasBeenCompletedBy(player)) {
			if (event.isSwimming()) {
				if (isSunrise(player.getWorld())) {
					if (isInColdOrFrozenOcean(player)) {
						markAsCompleted(player);
					}
				}
			}
		}
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onTimeSkip(TimeSkipEvent event) {
		World world = event.getWorld();
		new BukkitRunnable() {
			
			@Override
			public void run() {
				checkAllPlayersInWorld(world);
			}
			
		}.runTaskLater(MartijnsAchievementsPlugin.instance(), 1);
	}
	
}
