package nl.martijnmuijsers.util.minecraft.item.unusable;

import org.bukkit.Bukkit;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDropItemEvent;
import org.bukkit.event.entity.ItemSpawnEvent;

import nl.martijnmuijsers.util.minecraft.log.Logger;

public class SpawnListener implements Listener {
	
	final Logger logger;
	
	SpawnListener(UnusableItemManager manager) {
		logger = new Logger(manager.logger, "Spawn listener");
		logger.info(Logger.registeringEventsText);
		Bukkit.getPluginManager().registerEvents(this, manager.getBasePlugin());
	}
	
	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void onItemSpawn(ItemSpawnEvent event) {
		Item item = event.getEntity();
		if (UnusableItemManager.isUnusable(item.getItemStack()) && !UnusableItemManager.instance().getDoNotRemoveItemBecauseOfPredicate(item) && !UnusableItemManager.instance().getDoNotRemoveNewlySpawnedItemBecauseOfPredicate(item)) {
			item.remove();
		}
	}
	
	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void onEntityDropItem(EntityDropItemEvent event) {
		Item item = event.getItemDrop();
		if (UnusableItemManager.isUnusable(item.getItemStack()) && !UnusableItemManager.instance().getDoNotRemoveItemBecauseOfPredicate(item) && !UnusableItemManager.instance().getDoNotRemoveNewlySpawnedItemBecauseOfPredicate(item)) {
				item.remove();
		}
	}
	
}
