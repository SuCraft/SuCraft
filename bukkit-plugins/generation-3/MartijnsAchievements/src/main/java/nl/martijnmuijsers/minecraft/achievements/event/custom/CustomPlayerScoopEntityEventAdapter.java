package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.ItemStack;

import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.util.minecraft.item.InventoryUtils;
import nl.martijnmuijsers.util.minecraft.item.ItemDescription;

public class CustomPlayerScoopEntityEventAdapter extends CustomEventAdapter<PlayerInteractEntityEvent, CustomPlayerScoopEntityEvent> {
	
	public static Map<EntityType, Material> entityScoopTypes;
	static {
		entityScoopTypes = new HashMap<>();
		entityScoopTypes.put(EntityType.AXOLOTL, Material.AXOLOTL_BUCKET);
		entityScoopTypes.put(EntityType.COD, Material.COD_BUCKET);
		entityScoopTypes.put(EntityType.PUFFERFISH, Material.PUFFERFISH_BUCKET);
		entityScoopTypes.put(EntityType.SALMON, Material.SALMON_BUCKET);
		entityScoopTypes.put(EntityType.TROPICAL_FISH, Material.TROPICAL_FISH_BUCKET);
	}
	
	@Override
	public Class<CustomPlayerScoopEntityEvent> getAdaptedEventType() {
		return CustomPlayerScoopEntityEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(PlayerInteractEntityEvent event) {
		//logger.debug(() -> event.getPlayer() + " interact entity (for entity scoop)");
		Entity entity = event.getRightClicked();
		EntityType entityType = entity.getType();
		Material expectedResultingItemType = entityScoopTypes.get(entityType);
		//logger.debug(() -> "chose resulting item type '" + expectedResultingItemType + "' from entity type '" + entityType + "'");
		if (expectedResultingItemType != null) {
			Player player = event.getPlayer();
			ItemStack usedItem = player.getInventory().getItem(event.getHand());
			//logger.debug(() -> "Used item is '" + usedItem + "'");
			if (usedItem.getType() == Material.BUCKET || usedItem.getType() == Material.WATER_BUCKET) {
				InventoryUtils.runForPlayerInventoryDifference(MartijnsAchievementsPlugin.instance(), player, (onlinePlayer, difference) -> {
					for (Entry<ItemDescription, Integer> differenceEntry : difference.getAmounts().entrySet()) {
						//logger.debug(() -> "Difference is '" + differenceEntry.getKey().itemize() + "' x " + differenceEntry.getValue());
						if (differenceEntry.getKey().getType().equals(expectedResultingItemType) && differenceEntry.getValue() > 0) {
							//logger.debug(() -> "We can call event");
							Bukkit.getPluginManager().callEvent(new CustomPlayerScoopEntityEvent(event, differenceEntry.getKey().itemize()));
							return;
						}
					}
				});
			}
		}
	}
	
}
