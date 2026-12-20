package nl.martijnmuijsers.minecraft.shops.linkedshop.blockshop.displayitem;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ItemMergeEvent;

import nl.martijnmuijsers.minecraft.shops.main.MartijnsShopsPlugin;
import nl.martijnmuijsers.util.minecraft.log.Logger;

public class MergeListener implements Listener {
	
	final Logger logger;
	
	MergeListener(DisplayItemManager manager) {
		logger = new Logger(manager.logger, "Merge listener");
		logger.info(Logger.registeringEventsText);
		MartijnsShopsPlugin.instance().registerEvents(this);
	}
	
	@EventHandler(ignoreCancelled = true)
	public void onItemMerge(ItemMergeEvent event) {
		if (DisplayItemManager.instance().isDisplayItem(event.getEntity()) || DisplayItemManager.instance().isDisplayItem(event.getTarget())) {
			event.setCancelled(true);
		}
	}
	
}
