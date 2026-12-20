package nl.martijnmuijsers.minecraft.timeandweather.weather;

import java.util.Map;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.World.Environment;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.weather.WeatherChangeEvent;
import org.jetbrains.annotations.NotNull;

import lombok.Getter;
import nl.martijnmuijsers.minecraft.timeandweather.general.EnvironmentChoiceType;
import nl.martijnmuijsers.minecraft.timeandweather.general.EnvironmentVoteKeeper;
import nl.martijnmuijsers.minecraft.timeandweather.main.MartijnsTimeAndWeatherPlugin;
import nl.martijnmuijsers.util.collection.Pair;
import nl.martijnmuijsers.util.minecraft.bukkit.SchedulerUtils;
import nl.martijnmuijsers.util.minecraft.log.Logger;

public class WeatherManager implements Listener {
	
	private static WeatherManager instance;
	public static WeatherManager instance() {
		if (instance == null) {
			instance = new WeatherManager();
		}
		return instance;
	}
	
	final Logger logger;
	
	public static final int minRainTicks = 20 * 60 * 5; // 5 minutes
	public static final int maxRainTicks = 20 * 60 * 15; // 15 minutes
	
	public static final int defaultMinClearTicks = minRainTicks * 7; // 35 minutes
	public static final int defaultMaxClearTicks = maxRainTicks * 7; // 105 minutes
	
	public static final long updatePeriodicallyInterval = 20L; // 1 second
	public static final int updatePeriodicallyKeepWeatherGoingDuration = 20 * 10; // 10 seconds
	
	@Getter
	private final @NotNull EnvironmentVoteKeeper<WeatherOption> voteKeeper;
	
	private WeatherManager() {
		logger = new Logger(MartijnsTimeAndWeatherPlugin.instance(), "Weather");
		logger.info(Logger.initializingText);
		logger.info("Creating vote keeper...");
		this.voteKeeper = new EnvironmentVoteKeeper<>(EnvironmentChoiceType.WEATHER, WeatherOption.class);
		logger.info(Logger.registeringEventsText);
		MartijnsTimeAndWeatherPlugin.instance().registerEvents(this);
		logger.info(Logger.schedulingTasksText);
		SchedulerUtils.runTimerWhenPlayersAreOnline(MartijnsTimeAndWeatherPlugin.instance(), this::updatePeriodically, updatePeriodicallyInterval);
	}
	
	@SuppressWarnings("static-method")
	private Pair<Integer, Integer> getVotesForClearAndRain(World world, Map<String, Map<WeatherOption, Integer>> votesPerOptionPerWorldName) {
		Map<WeatherOption, Integer> votesPerOption = votesPerOptionPerWorldName.get(world.getName());
		int votesForClear = votesPerOption.get(WeatherOption.ALWAYS_CLEAR) + votesPerOption.get(WeatherOption.NATURAL_CYCLE);
		int votesForRain = votesPerOption.get(WeatherOption.ALWAYS_RAIN) + votesPerOption.get(WeatherOption.NATURAL_CYCLE);
		if (votesForClear == 0 && votesForRain == 0) {
			votesForClear = 1;
			votesForRain = 1;
		}
		return new Pair<>(votesForClear, votesForRain);
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerJoin(PlayerJoinEvent event) {
		Bukkit.getScheduler().runTaskLater(MartijnsTimeAndWeatherPlugin.instance(), () -> getVoteKeeper().updateVoteFromPlayerSettings(event.getPlayer()), 1L);
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onWeatherChange(WeatherChangeEvent event) {
		World world = event.getWorld();
		if (world.getEnvironment() == Environment.NORMAL) {
			Bukkit.getScheduler().runTaskLater(MartijnsTimeAndWeatherPlugin.instance(), () -> {
				Map<String, Map<WeatherOption, Integer>> votesPerOptionPerWorldName = voteKeeper.getVotesPerOptionPerWorldName();
				Pair<Integer, Integer> votesForClearAndRain = getVotesForClearAndRain(world, votesPerOptionPerWorldName);
				int votesForClear = votesForClearAndRain.first();
				int votesForRain = votesForClearAndRain.second();
				boolean isRaining = world.hasStorm();
				if ((isRaining && votesForRain == 0) || (!isRaining && votesForClear == 0)) {
					int newWeatherDuration = 1;
					world.setWeatherDuration(newWeatherDuration);
					if (world.getPlayerCount() > 0) {
						logger.info("The weather in '" + world.getName() + "' changed to " + (isRaining ? "rain" : "clear") + " but there are no votes for that weather: set duration to " + newWeatherDuration/20 + " seconds");
					}
					return;
				}
				if (isRaining) {
					int newWeatherDuration = minRainTicks + (int) Math.round(Math.random() * (maxRainTicks - minRainTicks));
					world.setWeatherDuration(newWeatherDuration);
					if (world.getPlayerCount() > 0) {
						logger.info("The weather in '" + world.getName() + "' changed to rain: set duration to " + newWeatherDuration/20 + " seconds");
					}
					return;
				}
				int minClearTicks;
				int maxClearTicks;
				if (votesForClear > votesForRain) {
					double factor = ((double) votesForClear) / votesForRain;
					double factorAddedPart = factor - 1;
					double newFactorAddedPart = factorAddedPart / 3;
					double newFactor = 1 + newFactorAddedPart;
					minClearTicks = (int) Math.round(newFactor * defaultMinClearTicks);
					maxClearTicks = (int) Math.round(newFactor * defaultMaxClearTicks);
				} else if (votesForClear < votesForRain) {
					double factor = ((double) votesForClear) / votesForRain;
					minClearTicks = (int) Math.round(factor * defaultMinClearTicks);
					maxClearTicks = (int) Math.round(factor * defaultMaxClearTicks);
				} else {
					minClearTicks = defaultMinClearTicks;
					maxClearTicks = defaultMaxClearTicks;
				}
				if (minClearTicks < minRainTicks) {
					minClearTicks = minRainTicks;
				}
				if (maxClearTicks < maxRainTicks) {
					maxClearTicks = maxRainTicks;
				}
				int newWeatherDuration = minClearTicks + (int) Math.round(Math.random() * (maxClearTicks - minClearTicks));
				world.setWeatherDuration(newWeatherDuration);
				if (world.getPlayerCount() > 0) {
					logger.info("The weather in '" + world.getName() + "' changed to clear: set duration to " + newWeatherDuration/20 + " seconds");
				}
			}, 1L);
		}
	}
	
	public void updatePeriodically() {
		Map<String, Map<WeatherOption, Integer>> votesPerOptionPerWorldName = voteKeeper.getVotesPerOptionPerWorldName();
		for (World world : Bukkit.getWorlds()) {
			if (world.getEnvironment() == Environment.NORMAL) {
				Pair<Integer, Integer> votesForClearAndRain = getVotesForClearAndRain(world, votesPerOptionPerWorldName);
				int votesForClear = votesForClearAndRain.first();
				int votesForRain = votesForClearAndRain.second();
				boolean isRaining = world.hasStorm();
				// Immediately start or stop the rain if there are no more votes for the current situation
				if ((isRaining && votesForRain == 0) || (!isRaining && votesForClear == 0)) {
					if (world.getPlayerCount() > 0) {
						logger.info("Switching the weather in '" + world.getName() + "' from " + (isRaining ? "rain" : "clear") + " to " + (!isRaining ? "rain" : "clear") + " because there were no more votes for the current weather");
					}
					if (isRaining) {
						world.setThundering(false);
					}
					world.setStorm(!isRaining);
					return;
				}
				// Keep the current weather going if there are no votes for the alternative situation
				if ((isRaining && votesForClear == 0) || (!isRaining && votesForRain == 0)) {
					if (world.getWeatherDuration() < updatePeriodicallyKeepWeatherGoingDuration) {
						world.setWeatherDuration(updatePeriodicallyKeepWeatherGoingDuration);
					}
				}
			}
		}
	}
	
}
