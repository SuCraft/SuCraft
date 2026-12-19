package nl.martijnmuijsers.util.minecraft.item.unusable;

import org.bukkit.Bukkit;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;

import nl.martijnmuijsers.util.minecraft.log.Logger;

public class MoveListener implements Listener {
	
	final Logger logger;
	
	MoveListener(UnusableItemManager manager) {
		logger = new Logger(manager.logger, "Move listener");
		logger.info(Logger.registeringEventsText);
		Bukkit.getPluginManager().registerEvents(this, manager.getBasePlugin());
	}
	
	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void onInventoryMoveItem(InventoryMoveItemEvent event) {
		if (UnusableItemManager.isUnusable(event.getItem())) {
			event.setCancelled(true);
			UnusableItemManager.removeAllUnusableItemsFromInventory(event.getSource());
			UnusableItemManager.removeAllUnusableItemsFromInventory(event.getDestination());
			UnusableItemManager.removeAllUnusableItemsFromInventory(event.getInitiator());
		}
	}
	
	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void onInventory(InventoryEvent event) {
		if (event.getInventory().getHolder() != null && UnusableItemManager.isUnusable(event.getView().getCursor())) {
			event.getView().setCursor(null);
		}
		for (HumanEntity humanEntity : event.getViewers()) {
			if (UnusableItemManager.removeAllUnusableItemsFromInventory(humanEntity.getInventory())) {
				if (humanEntity instanceof Player) {
					((Player) humanEntity).updateInventory();
				}
			}
		}
	}
	
}
