package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import java.util.Optional;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.world.PortalCreateEvent.CreateReason;
import org.bukkit.generator.structure.Structure;

import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomPlayerCreatePortalEvent;
import nl.martijnmuijsers.util.minecraft.world.StructureManager;
import nl.martijnmuijsers.util.minecraft.world.StructureManager.ChunkCoordinatesForStructures.ChunkCoordinatesSearchCenter;

public class AncientAwakeningAchievement extends CustomAchievement {
	
	public static final Structure[] portalStructuresToCheck = {
			Structure.RUINED_PORTAL,
			Structure.RUINED_PORTAL_DESERT,
			Structure.RUINED_PORTAL_JUNGLE,
			Structure.RUINED_PORTAL_MOUNTAIN,
			Structure.RUINED_PORTAL_NETHER,
			Structure.RUINED_PORTAL_OCEAN,
			Structure.RUINED_PORTAL_SWAMP
	};
	
	@Override
	public String getAchievementId() {
		return "ancient_awakening";
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onCustomPlayerCreatePortal(CustomPlayerCreatePortalEvent event) {
		Player player = event.getPlayer();
		if (!hasBeenCompletedBy(player)) {
			if (event.getReason() == CreateReason.FIRE) {
				boolean isInPortal = false;
				for (Structure portalStructure : portalStructuresToCheck) {
					if (StructureManager.instance().isInsideStructurePiece(ChunkCoordinatesSearchCenter.get(player), Optional.of(portalStructure))) {
						isInPortal = true;
						break;
					}
				}
				if (isInPortal) {
					markAsCompleted(player);
				}
			}
		}
	}
	
}
