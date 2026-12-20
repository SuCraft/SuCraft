package nl.martijnmuijsers.minecraft.protectnonblockthings.entity;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;

import nl.martijnmuijsers.minecraft.protectnonblockthings.main.MartijnsProtectNonBlockThingsPlugin;
import nl.martijnmuijsers.util.minecraft.log.Logger;

public class PlayerListener implements Listener {
	
	private static PlayerListener instance;
	public static PlayerListener instance() {
		if (instance == null) {
			instance = new PlayerListener();
		}
		return instance;
	}
	
	public static Logger logger;
	
	private PlayerListener() {
		logger = new Logger(MartijnsProtectNonBlockThingsPlugin.instance(), "Player listener");
		logger.info(Logger.initializingText);
		logger.info(Logger.registeringEventsText);
		MartijnsProtectNonBlockThingsPlugin.instance().registerEvents(this);
	}
	
	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void onEntityDamage(EntityDamageEvent event) {
		Entity entity = event.getEntity();
		if (entity instanceof Player) {
			if (event.getCause() == DamageCause.CRAMMING) {
				event.setCancelled(true);
			}
		}
	}
	
}
