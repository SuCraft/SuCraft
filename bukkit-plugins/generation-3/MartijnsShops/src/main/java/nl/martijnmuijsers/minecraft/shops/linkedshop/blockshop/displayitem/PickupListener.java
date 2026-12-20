package nl.martijnmuijsers.minecraft.shops.linkedshop.blockshop.displayitem;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryPickupItemEvent;
import org.bukkit.event.player.PlayerFishEvent;

import nl.martijnmuijsers.minecraft.shops.main.MartijnsShopsPlugin;
import nl.martijnmuijsers.util.minecraft.log.Logger;

public class PickupListener implements Listener {
	
	final Logger logger;
	
	PickupListener(DisplayItemManager manager) {
		logger = new Logger(manager.logger, "Pickup listener");
		logger.info(Logger.registeringEventsText);
		MartijnsShopsPlugin.instance().registerEvents(this);
	}
	
	@EventHandler(ignoreCancelled = true)
	public void onInventoryPickupItem(InventoryPickupItemEvent event) {
		Item item = event.getItem();
		if (DisplayItemManager.instance().isDisplayItem(item)) {
			event.setCancelled(true);
		}
	}
	
	@EventHandler(ignoreCancelled = true)
	public void onEntityPickupItem(EntityPickupItemEvent event) {
		Item item = event.getItem();
		if (DisplayItemManager.instance().isDisplayItem(item)) {
			event.setCancelled(true);
		}
	}
	
	@EventHandler(ignoreCancelled = true)
	public void onPlayerFish(PlayerFishEvent event) {
		Entity caughtEntity = event.getCaught();
		if (caughtEntity != null && caughtEntity instanceof Item) {
			Item item = (Item) caughtEntity;
			if (DisplayItemManager.instance().isDisplayItem(item)) {
				event.setCancelled(true);
			}
		}
	}
	
}
