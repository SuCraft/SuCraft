package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import java.util.Optional;

import org.bukkit.advancement.Advancement;
import org.bukkit.block.DoubleChest;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.generator.structure.Structure;
import org.bukkit.inventory.BlockInventoryHolder;
import org.bukkit.inventory.Inventory;

import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomPlayerInventoryOpenEvent;
import nl.martijnmuijsers.util.minecraft.player.AdvancementUtils;
import nl.martijnmuijsers.util.minecraft.world.StructureManager;
import nl.martijnmuijsers.util.minecraft.world.StructureManager.ChunkCoordinatesForStructures.ChunkCoordinatesSearchCenter;

public class TreasureHunterAchievement extends CustomAchievement {
	
	private static final Advancement warPigsAdvancement = AdvancementUtils.getByKey("nether/loot_bastion");
	
	@Override
	public String getAchievementId() {
		return "treasure_hunter";
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onCustomPlayerOpenInventory(CustomPlayerInventoryOpenEvent event) {
		Player player = event.getPlayer();
		if (!hasBeenCompletedBy(player)) {
			Inventory inventory = event.getInventory();
			if (inventory.getType() == InventoryType.CHEST) {
				if (inventory.getHolder() instanceof BlockInventoryHolder) {
					if (StructureManager.instance().isInsideStructurePiece(ChunkCoordinatesSearchCenter.get(player), Optional.of(Structure.BURIED_TREASURE))) {
						markAsCompleted(player);
					}
				}
				if (inventory.getHolder() instanceof BlockInventoryHolder || inventory.getHolder() instanceof DoubleChest) {
					if (StructureManager.instance().isInsideStructurePiece(ChunkCoordinatesSearchCenter.get(player), Optional.of(Structure.BASTION_REMNANT))) {
						AdvancementUtils.award(warPigsAdvancement, player);
					}
				}
			}
		}
	}
	
}
