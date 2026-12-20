package nl.martijnmuijsers.minecraft.shops.linkedshop.blockshop.displayitem;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityCombustEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityExplodeEvent;

import nl.martijnmuijsers.minecraft.shops.main.MartijnsShopsPlugin;
import nl.martijnmuijsers.util.minecraft.log.Logger;

public class DamageListener implements Listener {
	
	final Logger logger;
	
	DamageListener(DisplayItemManager manager) {
		logger = new Logger(manager.logger, "Damage listener");
		logger.info(Logger.registeringEventsText);
		MartijnsShopsPlugin.instance().registerEvents(this);
	}
	
	@EventHandler(ignoreCancelled = true)
	public void onEntityDamage(EntityDamageEvent event) {
		Entity entity = event.getEntity();
		if (entity instanceof Item) {
			Item item = (Item) entity;
			if (DisplayItemManager.instance().isDisplayItem(item)) {
				//event.setCancelled(true);
				DisplayItemManager.instance().removeDisplayItemEntity(item);
			}
		}
	}
	
	@EventHandler(ignoreCancelled = true)
	public void onEntityCombust(EntityCombustEvent event) {
		Entity entity = event.getEntity();
		if (entity instanceof Item) {
			Item item = (Item) entity;
			if (DisplayItemManager.instance().isDisplayItem(item)) {
				//event.setCancelled(true);
				DisplayItemManager.instance().removeDisplayItemEntity(item);
			}
		}
	}
	
	@EventHandler(ignoreCancelled = true)
	public void onEntityExplode(EntityExplodeEvent event) {
		Entity entity = event.getEntity();
		if (entity instanceof Item) {
			Item item = (Item) entity;
			if (DisplayItemManager.instance().isDisplayItem(item)) {
				//event.setCancelled(true);
				DisplayItemManager.instance().removeDisplayItemEntity(item);
			}
		}
	}
	
}
