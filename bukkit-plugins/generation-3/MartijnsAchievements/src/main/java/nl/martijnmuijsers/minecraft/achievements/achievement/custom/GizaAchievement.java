package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import java.util.Optional;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.generator.structure.Structure;

import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomPlayerEnterStructureEvent;
import nl.martijnmuijsers.util.minecraft.world.StructureManager;
import nl.martijnmuijsers.util.minecraft.world.StructureManager.ChunkCoordinatesForStructures.ChunkCoordinatesSearchCenter;
import nl.martijnmuijsers.util.minecraft.world.StructureManager.MartijnsStructure;

public class GizaAchievement extends CustomAchievement {
	
	public static final double maxDistanceBetweenStructures = 30;
	public static final double maxStructureSearchDistance = maxDistanceBetweenStructures + 400;
	
	public static final Structure[] villageStructuresToCheck = {
			Structure.VILLAGE_DESERT,
			Structure.VILLAGE_PLAINS,
			Structure.VILLAGE_SAVANNA,
			Structure.VILLAGE_SNOWY,
			Structure.VILLAGE_TAIGA
	};
	
	@Override
	public String getAchievementId() {
		return "giza";
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onCustomPlayerEnterStructure(CustomPlayerEnterStructureEvent event) {
		Player player = event.getPlayer();
		if (!hasBeenCompletedBy(player)) {
			if (event.getStructureType().equals(Structure.VILLAGE_DESERT) || event.getStructureType().equals(Structure.VILLAGE_PLAINS) || event.getStructureType().equals(Structure.VILLAGE_SNOWY) || event.getStructureType().equals(Structure.VILLAGE_SAVANNA) || event.getStructureType().equals(Structure.VILLAGE_TAIGA) || event.getStructureType().equals(Structure.DESERT_PYRAMID)) {
				Optional<MartijnsStructure> village = Optional.empty();
				for (Structure villageStructure : villageStructuresToCheck) {
					if (village.isEmpty()) {
						village = StructureManager.instance().getClosestStructurePieceDefault(ChunkCoordinatesSearchCenter.get(player), maxStructureSearchDistance, Optional.of(villageStructure)).map(piece -> piece.getParent());
					}
				}
				if (village.isPresent()) {
					Optional<MartijnsStructure> desertPyramid = StructureManager.instance().getClosestStructurePieceDefault(ChunkCoordinatesSearchCenter.get(player), maxStructureSearchDistance, Optional.of(Structure.DESERT_PYRAMID)).map(piece -> piece.getParent());
					if (desertPyramid.isPresent()) {
						Optional<Double> optionalDistance = village.get().getDistancePiecewise(desertPyramid.get());
						if (optionalDistance.map(distance -> distance <= maxDistanceBetweenStructures).orElse(false)) {
							markAsCompleted(player);
						}
					}
				}
			}
		}
	}
	
}
