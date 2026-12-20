package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockPlaceEvent;
import org.jetbrains.annotations.NotNull;

import lombok.Value;

public class CustomPlayerFinishBeaconEventAdapter extends CustomEventAdapter<BlockPlaceEvent, CustomPlayerFinishBeaconEvent> {
	
	@Value
	public static class BeaconDescription {
		
		@NotNull Block beaconBlock;
		/**
		 * The number of layers will be 1-4 for beacons with finished layers, and 0 if the last placed block is the beacon block, without any complete layers below it
		 */
		int layers;
		int numberOfIronBlocks;
		int numberOfGoldBlocks;
		int numberOfEmeraldBlocks;
		int numberOfDiamondBlocks;
		int numberOfNetheriteBlocks;
		
		public static boolean isBeaconBlockType(Material type) {
			return type == Material.BEACON;
		}
		
		public static boolean isBeaconPyramidMineralBlockType(Material type) {
			switch (type) {
			case IRON_BLOCK:
			case GOLD_BLOCK:
			case EMERALD_BLOCK:
			case DIAMOND_BLOCK:
			case NETHERITE_BLOCK:
				return true;
			default:
				return false;
			}
		}
		
		public static @NotNull Optional<BeaconDescription> getByBeaconBlock(@NotNull Block block) {
			if (!isBeaconBlockType(block.getType())) {
				return Optional.empty();
			}
			int layers = 0;
			int numberOfIronBlocks = 0;
			int numberOfGoldBlocks = 0;
			int numberOfEmeraldBlocks = 0;
			int numberOfDiamondBlocks = 0;
			int numberOfNetheriteBlocks = 0;
			increaseLayers: for (int potentialLayer = 1; potentialLayer <= 4; potentialLayer++) {
				int numberOfIronBlocksInLayer = 0;
				int numberOfGoldBlocksInLayer = 0;
				int numberOfEmeraldBlocksInLayer = 0;
				int numberOfDiamondBlocksInLayer = 0;
				int numberOfNetheriteBlocksInLayer = 0;
				int dy = -potentialLayer;
				for (int dx = -potentialLayer; dx <= potentialLayer; dx++) {
					for (int dz = -potentialLayer; dz <= potentialLayer; dz++) {
						Block relativeBlock = block.getRelative(dx, dy, dz);
						Material relativeBlockType = relativeBlock.getType();
						if (!isBeaconPyramidMineralBlockType(relativeBlockType)) {
							break increaseLayers;
						}
						switch (relativeBlockType) {
						case IRON_BLOCK:
							numberOfIronBlocksInLayer++;
							break;
						case GOLD_BLOCK:
							numberOfGoldBlocksInLayer++;
							break;
						case EMERALD_BLOCK:
							numberOfEmeraldBlocksInLayer++;
							break;
						case DIAMOND_BLOCK:
							numberOfDiamondBlocksInLayer++;
							break;
						case NETHERITE_BLOCK:
							numberOfNetheriteBlocksInLayer++;
							break;
						default:
							break;
						}
					}
				}
				layers = potentialLayer;
				numberOfIronBlocks += numberOfIronBlocksInLayer;
				numberOfGoldBlocks += numberOfGoldBlocksInLayer;
				numberOfEmeraldBlocks += numberOfEmeraldBlocksInLayer;
				numberOfDiamondBlocks += numberOfDiamondBlocksInLayer;
				numberOfNetheriteBlocks += numberOfNetheriteBlocksInLayer;
			}
			return Optional.of(new BeaconDescription(block, layers, numberOfIronBlocks, numberOfGoldBlocks, numberOfEmeraldBlocks, numberOfDiamondBlocks, numberOfNetheriteBlocks));
		}
		
		public static @NotNull List<BeaconDescription> getByBeaconPyramidMineralBlock(@NotNull Block block) {
			if (!isBeaconPyramidMineralBlockType(block.getType())) {
				return Collections.emptyList();
			}
			List<BeaconDescription> beaconDescriptions = new ArrayList<>();
			for (int potentialLayer = 1; potentialLayer <= 4; potentialLayer++) {
				int dy = potentialLayer;
				for (int dx = -potentialLayer; dx <= potentialLayer; dx++) {
					for (int dz = -potentialLayer; dz <= potentialLayer; dz++) {
						Block relativeBlock = block.getRelative(dx, dy, dz);
						Optional<BeaconDescription> byBeaconBlock = getByBeaconBlock(relativeBlock);
						if (byBeaconBlock.isPresent() && byBeaconBlock.get().getLayers() >= potentialLayer) {
							beaconDescriptions.add(byBeaconBlock.get());
						}
					}
				}
			}
			return beaconDescriptions;
		}
		
		public static @NotNull List<BeaconDescription> getByBeaconBlockOrBeaconPyramidMineralBlock(@NotNull Block block) {
			Optional<BeaconDescription> byBeaconBlock = getByBeaconBlock(block);
			if (byBeaconBlock.isPresent()) {
				return Collections.singletonList(byBeaconBlock.get());
			}
			return getByBeaconPyramidMineralBlock(block);
		}
		
	}
	
	@Override
	public Class<CustomPlayerFinishBeaconEvent> getAdaptedEventType() {
		return CustomPlayerFinishBeaconEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(BlockPlaceEvent event) {
		for (BeaconDescription beaconDescription : BeaconDescription.getByBeaconBlockOrBeaconPyramidMineralBlock(event.getBlockPlaced())) {
			Bukkit.getPluginManager().callEvent(new CustomPlayerFinishBeaconEvent(event, beaconDescription));
		}
	}
	
}
