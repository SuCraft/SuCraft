package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import java.util.Optional;

import org.bukkit.entity.Player;
import org.bukkit.entity.Vex;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.generator.structure.Structure;

import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomPlayerKillEntityEvent;
import nl.martijnmuijsers.util.minecraft.world.StructureManager;
import nl.martijnmuijsers.util.minecraft.world.StructureManager.ChunkCoordinatesForStructures.ChunkCoordinatesSearchCenter;

public class PoltergeistAchievement extends CustomAchievement {
	
	@Override
	public String getAchievementId() {
		return "poltergeist";
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onCustomPlayerKillEntity(CustomPlayerKillEntityEvent event) {
		Player player = event.getPlayer();
		if (!hasBeenCompletedBy(player)) {
			if (event.getEntity() instanceof Vex) {
				if (StructureManager.instance().isInsideStructurePiece(ChunkCoordinatesSearchCenter.get(player), Optional.of(Structure.MANSION))) {
					markAsCompleted(player);
				}
			}
		}
	}
	
}
