package nl.martijnmuijsers.util.minecraft.item.unusable;

import org.bukkit.Bukkit;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryPickupItemEvent;

import nl.martijnmuijsers.util.minecraft.log.Logger;

public class PickupListener implements Listener {
	
	final Logger logger;
	
	PickupListener(UnusableItemManager manager) {
		logger = new Logger(manager.logger, "Pickup listener");
		logger.info(Logger.registeringEventsText);
		Bukkit.getPluginManager().registerEvents(this, manager.getBasePlugin());
	}
	
	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void onInventoryPickupItem(InventoryPickupItemEvent event) {
		Item item = event.getItem();
		if (UnusableItemManager.isUnusable(item.getItemStack())) {
			event.setCancelled(true);
		}
	}
	
	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void onEntityPickupItem(EntityPickupItemEvent event) {
		Item item = event.getItem();
		if (UnusableItemManager.isUnusable(item.getItemStack())) {
			event.setCancelled(true);
		}
	}
	
}
