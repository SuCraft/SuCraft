package nl.martijnmuijsers.minecraft.timeandweather.weather;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.World.Environment;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.weather.WeatherChangeEvent;

import nl.martijnmuijsers.minecraft.timeandweather.main.MartijnsTimeAndWeatherPlugin;
import nl.martijnmuijsers.util.minecraft.log.Logger;

public class ChanceOfThunderManager implements Listener {

	private static ChanceOfThunderManager instance;
	public static ChanceOfThunderManager instance() {
		if (instance == null) {
			instance = new ChanceOfThunderManager();
		}
		return instance;
	}
	
	final Logger logger;
	
	public static final double chanceOfThunderWhenRainStartsWithoutThunder = 0.3;
	
	private ChanceOfThunderManager() {
		logger = new Logger(MartijnsTimeAndWeatherPlugin.instance(), "Chance of thunder");
		logger.info(Logger.initializingText);
		logger.info("Registering events...");
		MartijnsTimeAndWeatherPlugin.instance().registerEvents(this);
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onWeatherChange(WeatherChangeEvent event) {
		World world = event.getWorld();
		if (world.getEnvironment() == Environment.NORMAL) {
			Bukkit.getScheduler().runTaskLater(MartijnsTimeAndWeatherPlugin.instance(), () -> {
				if (world.hasStorm()) {
					if (!world.isThundering()) {
						if (Math.random() < chanceOfThunderWhenRainStartsWithoutThunder) {
							if (world.getPlayerCount() > 0) {
								logger.info("After weather in '" + world.getName() + "' changed to rain, added thunder for " + world.getWeatherDuration()/20 + " seconds");
							}
							world.setThundering(true);
							world.setThunderDuration(world.getWeatherDuration());
						}
					} else {
						if (world.getPlayerCount() > 0) {
							logger.info("After weather in '" + world.getName() + "' changed to rain, it was already thundering");
						}
					}
				}
			}, 1L);
		}
	}
	
}
