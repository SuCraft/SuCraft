package nl.martijnmuijsers.minecraft.timeandweather.time;

import java.util.HashMap;
import java.util.Map;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.World.Environment;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import nl.martijnmuijsers.minecraft.timeandweather.general.EnvironmentChoiceType;
import nl.martijnmuijsers.minecraft.timeandweather.general.EnvironmentVoteKeeper;
import nl.martijnmuijsers.minecraft.timeandweather.main.MartijnsTimeAndWeatherPlugin;
import nl.martijnmuijsers.util.math.MathUtils;
import nl.martijnmuijsers.util.minecraft.bukkit.SchedulerUtils;
import nl.martijnmuijsers.util.minecraft.log.Logger;

public class TimeManager implements Listener {
	
	private static TimeManager instance;
	public static TimeManager instance() {
		if (instance == null) {
			instance = new TimeManager();
		}
		return instance;
	}
	
	final Logger logger;
	
	public static final int
	startOfFullDayTime = 700,
	endOfFullDayTime = 11300,
	startOfFullNightTime = 13900,
	endOfFullNightTime = 22100,
	timeFromEndOfFullDayToCutoff = 12000 - endOfFullDayTime,
	timeFromEndOfFullNightToCutoff = 24000 - endOfFullNightTime;
	
	public static final long updateInterval = 20L; // 1 second
	
	private Map<String, WorldStatus> statusPerWorldName = new HashMap<>();
	
	@RequiredArgsConstructor@ToString
	private static class WorldStatus {
		
		public StateOfTime stateOfTime = StateOfTime.DAY;
		public int lastSeenModTime = (startOfFullDayTime + endOfFullDayTime) / 2;
		public long ticksItHasBeenDayOrNight = 0;
		
	}
	
	public static enum StateOfTime {
		
		BECOMING_DAY,
		DAY,
		BECOMING_NIGHT,
		NIGHT;
		
		/**
		 * @param modTime An integer in the range [0, 23999] (inclusive)
		 */
		public static StateOfTime getForModTime(int modTime) {
			if (modTime < startOfFullDayTime) {
				return BECOMING_DAY;
			} else if (modTime < endOfFullDayTime) {
				return DAY;
			} else if (modTime < startOfFullNightTime) {
				return BECOMING_NIGHT;
			} else if (modTime < endOfFullNightTime) {
				return NIGHT;
			} else {
				return BECOMING_DAY;
			}
		}
		
	}
	
	@Getter
	private final @NotNull EnvironmentVoteKeeper<TimeOption> voteKeeper;
	
	private TimeManager() {
		logger = new Logger(MartijnsTimeAndWeatherPlugin.instance(), "Time");
		logger.info(Logger.initializingText);
		logger.info("Creating vote keeper...");
		this.voteKeeper = new EnvironmentVoteKeeper<>(EnvironmentChoiceType.TIME, TimeOption.class);
		logger.info(Logger.registeringEventsText);
		MartijnsTimeAndWeatherPlugin.instance().registerEvents(this);
		logger.info(Logger.schedulingTasksText);
		SchedulerUtils.runTimerWhenPlayersAreOnline(MartijnsTimeAndWeatherPlugin.instance(), this::update, updateInterval);
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerJoin(PlayerJoinEvent event) {
		Bukkit.getScheduler().runTaskLater(MartijnsTimeAndWeatherPlugin.instance(), () -> getVoteKeeper().updateVoteFromPlayerSettings(event.getPlayer()), 1L);
	}
	
	private void update() {
		//System.out.println("update");
		Map<String, Map<TimeOption, Integer>> votesPerOptionPerWorldName = voteKeeper.getVotesPerOptionPerWorldName();
		for (World world : Bukkit.getWorlds()) {
			if (world.getEnvironment() == Environment.NORMAL) {
				WorldStatus status = statusPerWorldName.get(world.getName());
				if (status == null) {
					status = new WorldStatus();
					statusPerWorldName.put(world.getName(), status);
				}
				long currentTime = world.getTime();
				int currentModTime = (int) MathUtils.positiveModLong(currentTime, 24000L);
				StateOfTime lastStateOfTime = status.stateOfTime;
				StateOfTime stateOfTime = StateOfTime.getForModTime(currentModTime);
				StateOfTime nextStateOfTime = stateOfTime; // Might be changed later
				Map<TimeOption, Integer> votesPerOption = votesPerOptionPerWorldName.get(world.getName());
				//System.out.println("world " + world.getName() + " " + status + " " + votesPerOption);
				int votesForDay = votesPerOption.get(TimeOption.ALWAYS_DAY) + votesPerOption.get(TimeOption.NATURAL_CYCLE);
				int votesForNight = votesPerOption.get(TimeOption.ALWAYS_NIGHT) + votesPerOption.get(TimeOption.NATURAL_CYCLE);
				if (votesForDay == 0 && votesForNight == 0) {
					votesForDay = 1;
					votesForNight = 1;
				}
				//System.out.println(votesForDay + " " + votesForNight);
				boolean mustBeMadeDayIfNotAlready = false;
				boolean mustBeMadeNightIfNotAlready = false;
				
				// Determine if it must be made day or night if not already based on the number of votes
				if (votesForDay == 0) {
					// Only votes for night: it must be made night if not already
					mustBeMadeNightIfNotAlready = true;
				} else if (votesForNight == 0) {
					// Only votes for day: it must be made day if not already
					mustBeMadeDayIfNotAlready = true;
				} else {
					// Determine if based on the relative number of votes we would (up to the end of the day/night based on the cutoff at 12000) have the currently active day/night be long enough if we just skipped forward to the other
					int intendedDayLength = 12000;
					int intendedNightLength = 12000;
					if (votesForDay > votesForNight) {
						intendedNightLength = (int) Math.ceil(intendedNightLength * (((double) votesForNight)/votesForDay));
					} else if (votesForDay < votesForNight) {
						intendedDayLength = (int) Math.ceil(intendedDayLength * (((double) votesForDay)/votesForNight));
					}
					if (lastStateOfTime == StateOfTime.DAY && stateOfTime == StateOfTime.DAY && status.ticksItHasBeenDayOrNight + timeFromEndOfFullDayToCutoff > intendedDayLength) {
						mustBeMadeNightIfNotAlready = true;
					} else if (lastStateOfTime == StateOfTime.NIGHT && stateOfTime == StateOfTime.NIGHT && status.ticksItHasBeenDayOrNight + timeFromEndOfFullNightToCutoff > intendedNightLength) {
						mustBeMadeDayIfNotAlready = true;
					}
				}
				
				//System.out.println(mustBeMadeDayIfNotAlready + " " + mustBeMadeNightIfNotAlready);
				
				// Determine any changes based on if it must be made day or night if not already
				@Nullable Integer newModTime = null;
				if (mustBeMadeDayIfNotAlready) {
					if (stateOfTime == StateOfTime.BECOMING_NIGHT) {
						if (lastStateOfTime == StateOfTime.DAY) {
							if (world.getPlayerCount() > 0) {
								logger.info("Because in '" + world.getName() + "' it must be made day if not already, and it just started becoming night, skipping time to the start of the next day");
							}
							newModTime = startOfFullDayTime;
							nextStateOfTime = StateOfTime.DAY;
						}
					} else if (stateOfTime == StateOfTime.NIGHT) {
						if (world.getPlayerCount() > 0) {
							logger.info("Because in '" + world.getName() + "' it must be made day if not already, and it is currently night, skipping time to the end of this night");
						}
						newModTime = endOfFullNightTime;
						nextStateOfTime = StateOfTime.BECOMING_DAY;
					}
				} else if (mustBeMadeNightIfNotAlready) {
					if (stateOfTime == StateOfTime.BECOMING_DAY) {
						if (lastStateOfTime == StateOfTime.NIGHT) {
							if (world.getPlayerCount() > 0) {
								logger.info("Because in '" + world.getName() + "' it must be made night if not already, and it just started becoming day, skipping time to the start of the next night");
							}
							newModTime = startOfFullNightTime;
							nextStateOfTime = StateOfTime.NIGHT;
						}
					} else if (stateOfTime == StateOfTime.DAY) {
						if (world.getPlayerCount() > 0) {
							logger.info("Because in '" + world.getName() + "' it must be made night if not already, and it is currently day, skipping time to the end of this day");
						}
						newModTime = endOfFullDayTime;
						nextStateOfTime = StateOfTime.BECOMING_NIGHT;
					}
				}
				
				// Apply the new time if present
				if (newModTime != null) {
					if (newModTime != currentModTime) {
						if (newModTime > currentModTime) {
							world.setFullTime(world.getFullTime() + newModTime - currentModTime);
						} else {
							world.setFullTime(world.getFullTime() + 24000 - (currentModTime - newModTime));
						}
					}
				}
				
				// Determine what mod time we ended up with now
				int nextSeenModTime = newModTime == null ? currentModTime : newModTime;
				
				//System.out.println(currentModTime + " " + newModTime + " " + nextSeenModTime);
				
				// Increase (or reset if day/night changed) the number of ticks it has been day or night (based on the cutoff at 12000) as stored in the status
				if ((status.lastSeenModTime < 12000) != (nextSeenModTime < 12000)) {
					status.ticksItHasBeenDayOrNight = updateInterval;
				} else {
					status.ticksItHasBeenDayOrNight += updateInterval;
				}
				
				// Update the information stored in the status
				status.lastSeenModTime = nextSeenModTime;
				status.stateOfTime = nextStateOfTime;
			}
		}
	}
	
}
