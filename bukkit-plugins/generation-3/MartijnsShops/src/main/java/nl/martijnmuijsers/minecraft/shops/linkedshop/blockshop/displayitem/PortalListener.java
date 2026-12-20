package nl.martijnmuijsers.minecraft.shops.linkedshop.blockshop.displayitem;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPortalEvent;

import nl.martijnmuijsers.minecraft.shops.main.MartijnsShopsPlugin;
import nl.martijnmuijsers.util.minecraft.log.Logger;

public class PortalListener implements Listener {
	
	final Logger logger;
	
	PortalListener(DisplayItemManager manager) {
		logger = new Logger(manager.logger, "Portal listener");
		logger.info(Logger.registeringEventsText);
		MartijnsShopsPlugin.instance().registerEvents(this);
	}
	
	@EventHandler(ignoreCancelled = true)
	public void onEntityPortal(EntityPortalEvent event) {
		Entity entity = event.getEntity();
		if (entity instanceof Item) {
			Item item = (Item) entity;
			if (DisplayItemManager.instance().isDisplayItem(item)) {
				event.setCancelled(true);
			}
		}
	}
	
}
