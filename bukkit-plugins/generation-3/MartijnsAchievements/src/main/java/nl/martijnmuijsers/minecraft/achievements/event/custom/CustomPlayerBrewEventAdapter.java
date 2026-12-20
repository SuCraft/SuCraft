package nl.martijnmuijsers.minecraft.achievements.event.custom;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.BrewingStand;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.inventory.BrewEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.inventory.BrewerInventory;
import org.bukkit.inventory.Inventory;
import org.bukkit.scheduler.BukkitRunnable;

import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.util.minecraft.item.BrewingStandInventoryState;
import nl.martijnmuijsers.util.minecraft.persistent_data.PersistentDataUtils;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public class CustomPlayerBrewEventAdapter extends CustomEventAdapter<BrewEvent, CustomPlayerBrewEvent> {
	
	public final NamespacedKey lastBrewingStandViewerPersistentDataNamespacedKey = MartijnsAchievementsPlugin.instance().getNamespacedKey("last_brew_stand_viewer");
	
	@Override
	public Class<CustomPlayerBrewEvent> getAdaptedEventType() {
		return CustomPlayerBrewEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(BrewEvent event) {
		BrewerInventory inventory = event.getContents();
		BrewingStand brewingStand = inventory.getHolder();
		if (brewingStand != null) {
			BrewingStandInventoryState beforeInventoryState = new BrewingStandInventoryState(inventory);
			new BukkitRunnable() {
				
				@Override
				public void run() {
					//System.out.println("Hello again");
					if (brewingStand.isPlaced() && brewingStand.getBlock().getType().equals(Material.BREWING_STAND)) {
						//System.out.println("Success for " + brewingStand + " (" + brewingStand.getBlock() + ")");
						/*//System.out.println(brewingStand.getPersistentDataContainer().getKeys().stream().map(key -> {
							try {
								return brewingStand.getPersistentDataContainer().get(key, PersistentDataType.STRING);
							} catch (Exception e) {
								return "null";
							}
						}).collect(Collectors.toList()));*/
						BrewingStandInventoryState afterInventoryState = new BrewingStandInventoryState(inventory);
						Player lastBrewingStandViewer = PersistentDataUtils.getPlayerIdentifier(brewingStand, lastBrewingStandViewerPersistentDataNamespacedKey).flatMap(PlayerIdentifier::getOptionalPlayer).orElse(null);
						if (lastBrewingStandViewer != null) {
							//System.out.println("Got you: " + lastBrewingStandViewer.getName());
							CustomPlayerBrewEvent adaptedEvent = new CustomPlayerBrewEvent(event, lastBrewingStandViewer, beforeInventoryState, afterInventoryState);
							//System.out.println("Produced CustomPlayerBrewEvent event: " + adaptedEvent);
							Bukkit.getPluginManager().callEvent(adaptedEvent);
						}
					}
				}
				
			}.runTaskLater(MartijnsAchievementsPlugin.instance(), 1);
		}
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onInventoryOpen(InventoryOpenEvent event) {
		Inventory inventory = event.getInventory();
		if (inventory instanceof BrewerInventory) {
			BrewingStand brewingStand = ((BrewerInventory) inventory).getHolder();
			if (brewingStand != null) {
				//System.out.println("Not null");
				HumanEntity humanEntity = event.getPlayer();
				if (humanEntity instanceof Player) {
					//System.out.println("Set last of " + brewingStand + " (" + brewingStand.getBlock() + ") to " + humanEntity.getName());
					PersistentDataUtils.setPlayerIdentifier(brewingStand, lastBrewingStandViewerPersistentDataNamespacedKey, PlayerIdentifier.getByPlayer((Player) humanEntity));
					/*//System.out.println(brewingStand.getPersistentDataContainer().getKeys().stream().map(key -> {
						try {
							return brewingStand.getPersistentDataContainer().get(key, PersistentDataType.STRING);
						} catch (Exception e) {
							return "null";
						}
					}).collect(Collectors.toList()));*/
					brewingStand.update();
				}
			}
		}
	}
	
}
