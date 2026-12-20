package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.Raid;
import org.bukkit.World;
import org.bukkit.boss.DragonBattle;
import org.bukkit.entity.EnderDragon;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.util.minecraft.bukkit.SchedulerUtils;

public class HowDidSheGetHereAchievement extends CustomAchievement {
	
	public static final double maximumPlanarDistanceBetweenDragonAndRaidCenter = 40;
	public static final double maximumPlanarDistanceBetweenPlayerAndRaidCenter = 30;
	public static final long checkIntervalInTicks = 40;
	
	@Override
	public String getAchievementId() {
		return "how_did_she_get_here";
	}
	
	public HowDidSheGetHereAchievement() {
		super();
		SchedulerUtils.runTimerWhenPlayersAreOnline(MartijnsAchievementsPlugin.instance(), () -> {
			for (@NotNull World world : Bukkit.getWorlds()) {
				@NotNull List<@NotNull Player> players = world.getPlayers();
				if (!players.isEmpty()) {
					@NotNull List<@NotNull Raid> raids = world.getRaids();
					if (!raids.isEmpty()) {
						@Nullable DragonBattle dragonBattle = world.getEnderDragonBattle();
						if (dragonBattle != null) {
							@Nullable EnderDragon dragon = dragonBattle.getEnderDragon();
							if (dragon != null) {
								if (dragon.isValid() && !dragon.isDead()) {
									@NotNull Vector dragonPlanarVector = dragon.getLocation().toVector().clone();
									dragonPlanarVector = dragonPlanarVector.setY(0);
									for (@NotNull Raid raid : raids) {
										//System.out.println("For dragon at " + dragon.getLocation() + " and raid at " + raid.getLocation());
										@NotNull Vector raidPlanarVector = raid.getLocation().toVector().clone();
										raidPlanarVector = raidPlanarVector.setY(0);
										if (raidPlanarVector.distance(dragonPlanarVector) <= maximumPlanarDistanceBetweenDragonAndRaidCenter) {
											for (@NotNull Player player : world.getPlayers()) {
												@NotNull Vector playerPlanarVector = player.getLocation().toVector().clone();
												playerPlanarVector = playerPlanarVector.setY(0);
												if (playerPlanarVector.distance(raidPlanarVector) <= maximumPlanarDistanceBetweenPlayerAndRaidCenter) {
													markAsCompleted(player);
												}
											}
										}
									}
								}
							}
						}
					}
				}
			}
		}, checkIntervalInTicks);
	}
	
}
