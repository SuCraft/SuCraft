package nl.martijnmuijsers.minecraft.nosnoworiceformation.block;

import org.bukkit.Material;
import org.bukkit.entity.Snowman;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockFormEvent;

import nl.martijnmuijsers.minecraft.nosnoworiceformation.main.MartijnsNoSnowOrIceFormationPlugin;
import nl.martijnmuijsers.util.minecraft.log.Logger;

public class SnowOrIceFormListener implements Listener {
	
	private static SnowOrIceFormListener instance;
	public static SnowOrIceFormListener instance() {
		if (instance == null) {
			instance = new SnowOrIceFormListener();
		}
		return instance;
	}
	
	public static final double snowmanCheckChance = 0.2;
	public static final boolean allowFromSnowmen = true;
	public static final double maxDistanceToSnowmanToAllow = 3;
	
	public static Logger logger;
	
	private SnowOrIceFormListener() {
		logger = new Logger(MartijnsNoSnowOrIceFormationPlugin.instance(), "Snow/ice form listener");
		logger.info(Logger.initializingText);
		logger.info(Logger.registeringEventsText);
		MartijnsNoSnowOrIceFormationPlugin.instance().registerEvents(this);
	}
	
	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void onBlockForm(BlockFormEvent event) {
		// TODO MUST POTENTIALLY BE UPDATED EVERY VERSION
		if (event.getNewState().getType().equals(Material.ICE) || event.getNewState().getType().equals(Material.SNOW) || event.getNewState().getType().equals(Material.SNOW_BLOCK) || event.getNewState().getType().equals(Material.POWDER_SNOW)) {
			boolean closeEnoughToSnowman = false;
			if (allowFromSnowmen && (snowmanCheckChance >= 1 || Math.random() < snowmanCheckChance)) {
				for (Snowman snowman : event.getBlock().getLocation().getNearbyEntitiesByType(Snowman.class, maxDistanceToSnowmanToAllow)) {
					if (snowman.getLocation().distance(event.getBlock().getLocation()) <= maxDistanceToSnowmanToAllow) {
						closeEnoughToSnowman = true;
						break;
					}
				}
			}
			if (!closeEnoughToSnowman) {
				event.setCancelled(true);
			}
		}
	}
	
}
