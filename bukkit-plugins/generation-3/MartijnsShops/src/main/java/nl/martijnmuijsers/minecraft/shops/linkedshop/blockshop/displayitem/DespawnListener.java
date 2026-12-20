package nl.martijnmuijsers.minecraft.shops.linkedshop.blockshop.displayitem;

import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ItemDespawnEvent;

import nl.martijnmuijsers.minecraft.shops.main.MartijnsShopsPlugin;
import nl.martijnmuijsers.util.minecraft.log.Logger;

public class DespawnListener implements Listener {
	
	final Logger logger;
	
	DespawnListener(DisplayItemManager manager) {
		logger = new Logger(manager.logger, "Despawn listener");
		logger.info(Logger.registeringEventsText);
		MartijnsShopsPlugin.instance().registerEvents(this);
	}
	
	@EventHandler(ignoreCancelled = true)
	public void onItemDespawn(ItemDespawnEvent event) {
		Item item = event.getEntity();
		if (DisplayItemManager.instance().isDisplayItem(item)) {
			event.setCancelled(true);
		}
	}
	
}
