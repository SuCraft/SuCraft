package nl.martijnmuijsers.util.minecraft.item.unusable;

import org.bukkit.Bukkit;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ItemMergeEvent;

import nl.martijnmuijsers.util.minecraft.log.Logger;

public class MergeListener implements Listener {
	
	final Logger logger;
	
	MergeListener(UnusableItemManager manager) {
		logger = new Logger(manager.logger, "Merge listener");
		logger.info(Logger.registeringEventsText);
		Bukkit.getPluginManager().registerEvents(this, manager.getBasePlugin());
	}
	
	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void onItemMerge(ItemMergeEvent event) {
		Item item = event.getEntity();
		if (UnusableItemManager.isUnusable(item.getItemStack())) {
			event.setCancelled(true);
		}
	}
	
}
