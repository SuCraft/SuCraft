package nl.martijnmuijsers.minecraft.achievements.event.custom;

// import java.util.ArrayList;
// import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
// import java.util.stream.Collectors;

// import org.bukkit.Bukkit;
// import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerMoveEvent;
// import org.bukkit.scheduler.BukkitRunnable;

import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.util.minecraft.event.AfterPlayerQuitOrPresentAtPluginDisableEvent;
// import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
// import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;
// import nl.martijnmuijsers.util.minecraft.world.StructureManager;
// import nl.martijnmuijsers.util.minecraft.world.StructureManager.ChunkCoordinatesForStructures.ChunkCoordinatesSearchCenter;
import nl.martijnmuijsers.util.minecraft.world.StructureManager.MartijnsStructure;
import nl.martijnmuijsers.util.minecraft.world.StructureManager.MartijnsStructurePiece;

public class CustomPlayerEnterLeaveStructureEventAdapter extends CustomEventAdapter<PlayerMoveEvent, CustomPlayerEnterStructureEvent> {

	public static final long checkStructureIntervalInTicks = 20*1; // 1 seconds

	@Override
	public Class<CustomPlayerEnterStructureEvent> getAdaptedEventType() {
		return CustomPlayerEnterStructureEvent.class;
	}

	Set<PlayerIdentifier> playersThatMovedRecently = new HashSet<>();
	Map<PlayerIdentifier, List<MartijnsStructurePiece>> structurePieceListAtLastCheck = new HashMap<>();
	Map<PlayerIdentifier, Set<MartijnsStructurePiece>> structurePieceSetAtLastCheck = new HashMap<>();
	Map<PlayerIdentifier, List<MartijnsStructure>> structureListAtLastCheck = new HashMap<>();
	Map<PlayerIdentifier, Set<MartijnsStructure>> structureSetAtLastCheck = new HashMap<>();

	public CustomPlayerEnterLeaveStructureEventAdapter() {
		super();
		// logger.info(Logger.schedulingTasksText);
		// new BukkitRunnable() {
		//
		// 	@Override
		// 	public void run() {
		// 		for (PlayerIdentifier playerIdentifier : playersThatMovedRecently) {
		// 			try {
		//
		// 				Player player = playerIdentifier.getPlayer();
		//
		// 				List<MartijnsStructurePiece> oldStructurePieceList = structurePieceListAtLastCheck.getOrDefault(playerIdentifier, Collections.emptyList());
		// 				Set<MartijnsStructurePiece> oldStructurePieceSet = structurePieceSetAtLastCheck.getOrDefault(playerIdentifier, Collections.emptySet());
		// 				List<MartijnsStructure> oldStructureList = structureListAtLastCheck.getOrDefault(playerIdentifier, Collections.emptyList());
		// 				Set<MartijnsStructure> oldStructureSet = structureSetAtLastCheck.getOrDefault(playerIdentifier, Collections.emptySet());
		//
		// 				List<MartijnsStructurePiece> newStructurePieceList = StructureManager.instance().getStructurePiecesThatCenterIsInsideOf(ChunkCoordinatesSearchCenter.get(player));
		// 				Set<MartijnsStructurePiece> newStructurePieceSet = new HashSet<>(newStructurePieceList);
		// 				Set<MartijnsStructure> newStructureSet = newStructurePieceList.stream().map(MartijnsStructurePiece::getParent).collect(Collectors.toSet());
		// 				List<MartijnsStructure> newStructureList = new ArrayList<>(newStructureSet);
		//
		// 				for (MartijnsStructure structure : oldStructureList) {
		// 					if (!newStructureSet.contains(structure)) {
		// 						if (player.isOp()) {
		// 							player.sendMessage("Leave structure: " + structure.getType().getKey());
		// 						}
		// 						Bukkit.getPluginManager().callEvent(new CustomPlayerLeaveStructureEvent(player, structure));
		// 					}
		// 				}
		//
		// 				for (MartijnsStructure structure : newStructureList) {
		// 					if (!oldStructureSet.contains(structure)) {
		// 						if (player.isOp()) {
		// 							player.sendMessage("Enter structure: " + structure.getType().getKey());
		// 						}
		// 						Bukkit.getPluginManager().callEvent(new CustomPlayerEnterStructureEvent(player, structure));
		// 					}
		// 				}
        //
		//
		// 				for (MartijnsStructurePiece structurePiece : oldStructurePieceList) {
		// 					if (!newStructurePieceSet.contains(structurePiece)) {
		// 						if (player.isOp()) {
		// 							player.sendMessage("Leave structure piece: " + structurePiece.getParent().getType().getKey() + " / " + structurePiece.getName().orElse("<no name>"));
		// 						}
		// 						Bukkit.getPluginManager().callEvent(new CustomPlayerLeaveStructurePieceEvent(player, structurePiece));
		// 					}
		// 				}
		//
		// 				for (MartijnsStructurePiece structurePiece : newStructurePieceList) {
		// 					if (!oldStructurePieceSet.contains(structurePiece)) {
		// 						if (player.isOp()) {
		// 							player.sendMessage("Enter structure piece: " + structurePiece.getParent().getType().getKey() + " / " + structurePiece.getName().orElse("<no name>"));
		// 							//logger.info("Martijn entered " + structurePiece.getParent().getType().getName() + " / " + structurePiece.getName().orElse("<no name>") + ":");
		// 							//logger.info(structurePiece.getFullNBTString().orElse("<no NBT string>"));
		// 						}
		// 						Bukkit.getPluginManager().callEvent(new CustomPlayerEnterStructurePieceEvent(player, structurePiece));
		// 					}
		// 				}
		//
		// 				structurePieceListAtLastCheck.put(playerIdentifier, newStructurePieceList);
		// 				structurePieceSetAtLastCheck.put(playerIdentifier, newStructurePieceSet);
		// 				structureListAtLastCheck.put(playerIdentifier, newStructureList);
		// 				structureSetAtLastCheck.put(playerIdentifier, newStructureSet);
		//
		// 			} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		// 		}
		// 		playersThatMovedRecently.clear();
		// 	}
		//
		// }.runTaskTimer(MartijnsAchievementsPlugin.instance(), checkStructureIntervalInTicks, checkStructureIntervalInTicks);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerQuit(AfterPlayerQuitOrPresentAtPluginDisableEvent event) {
		if (event.getPlugin().equals(MartijnsAchievementsPlugin.instance())) {

			PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(event.getPlayer());

			playersThatMovedRecently.remove(playerIdentifier);

			structurePieceListAtLastCheck.remove(playerIdentifier);
			structurePieceSetAtLastCheck.remove(playerIdentifier);
			structureListAtLastCheck.remove(playerIdentifier);
			structureSetAtLastCheck.remove(playerIdentifier);

		}
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(PlayerMoveEvent event) {
		playersThatMovedRecently.add(PlayerIdentifier.getByPlayer(event.getPlayer()));
	}

}
