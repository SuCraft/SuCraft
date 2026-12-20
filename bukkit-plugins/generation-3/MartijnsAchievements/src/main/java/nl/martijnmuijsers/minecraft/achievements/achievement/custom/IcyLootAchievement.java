package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import java.util.Optional;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.generator.structure.Structure;
import org.bukkit.inventory.BlockInventoryHolder;
import org.bukkit.inventory.Inventory;

import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomPlayerInventoryOpenEvent;
import nl.martijnmuijsers.util.minecraft.world.StructureManager;
import nl.martijnmuijsers.util.minecraft.world.StructureManager.ChunkCoordinatesForStructures.ChunkCoordinatesSearchCenter;

public class IcyLootAchievement extends CustomAchievement {
	
	@Override
	public String getAchievementId() {
		return "icy_loot";
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onCustomPlayerOpenInventory(CustomPlayerInventoryOpenEvent event) {
		Player player = event.getPlayer();
		if (!hasBeenCompletedBy(player)) {
			Inventory inventory = event.getInventory();
			if (inventory.getType() == InventoryType.CHEST) {
				if (inventory.getHolder() instanceof BlockInventoryHolder) {
					if (StructureManager.instance().isNearStructurePiece(ChunkCoordinatesSearchCenter.get(player), 24, Optional.of(Structure.IGLOO))) {
						markAsCompleted(player);
					}
				}
			}
		}
	}
	
}
