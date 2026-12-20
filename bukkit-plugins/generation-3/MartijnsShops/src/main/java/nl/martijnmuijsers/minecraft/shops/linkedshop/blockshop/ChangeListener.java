package nl.martijnmuijsers.minecraft.shops.linkedshop.blockshop;

import java.util.HashSet;
import java.util.Set;

import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.FallingBlock;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockBurnEvent;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockFadeEvent;
import org.bukkit.event.block.BlockFertilizeEvent;
import org.bukkit.event.block.BlockFormEvent;
import org.bukkit.event.block.BlockFromToEvent;
import org.bukkit.event.block.BlockGrowEvent;
import org.bukkit.event.block.BlockIgniteEvent;
import org.bukkit.event.block.BlockMultiPlaceEvent;
import org.bukkit.event.block.BlockPhysicsEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.BlockSpreadEvent;
import org.bukkit.event.block.EntityBlockFormEvent;
import org.bukkit.event.block.LeavesDecayEvent;
import org.bukkit.event.block.MoistureChangeEvent;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.block.SpongeAbsorbEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityEnterBlockEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerHarvestBlockEvent;
import org.bukkit.event.world.PortalCreateEvent;
import org.bukkit.event.world.StructureGrowEvent;
import org.bukkit.inventory.ItemStack;

import nl.martijnmuijsers.minecraft.shops.main.MartijnsShopsPlugin;
import nl.martijnmuijsers.util.minecraft.log.Logger;

public class ChangeListener implements Listener {
	
	final Logger logger;
	
	ChangeListener(@SuppressWarnings("unused") BlockShopManager manager) {
		logger = new Logger(BlockShopManager.logger, "Change listener");
		logger.info(Logger.registeringEventsText);
		MartijnsShopsPlugin.instance().registerEvents(this);
	}
	
	@EventHandler(ignoreCancelled = true)
	public void onPortalCreate(PortalCreateEvent event) {
		for (BlockState block : event.getBlocks()) {
			if (BlockShopManager.instance().existsBlockShopAtBlockOrBelow(block.getBlock())) {
				event.setCancelled(true);
				break;
			}
		}
	}
	
	@EventHandler(ignoreCancelled = true)
	public void onStructureGrow(StructureGrowEvent event) {
		for (BlockState block : event.getBlocks()) {
			if (BlockShopManager.instance().existsBlockShopAtBlockOrBelow(block.getBlock())) {
				event.setCancelled(true);
				break;
			}
		}
		/*List<BlockState> blocksToRemove = new ArrayList<>();
		for (BlockState block : event.getBlocks()) {
			if (BlockShopManager.instance().existsBlockShopAtBlockOrBelow(block.getBlock())) {
				blocksToRemove.add(block);
			}
		}
		try {
			for (BlockState block : blocksToRemove) {
				event.getBlocks().remove(block);
			}
		} catch (Exception e) {
			event.setCancelled(true);
		}*/
	}
	
	@EventHandler(ignoreCancelled = true)
	public void onBlockBurn(BlockBurnEvent event) {
		if (BlockShopManager.instance().existsBlockShopAtBlockOrBelow(event.getBlock())) {
			event.setCancelled(true);
		}
	}
	
	@EventHandler(ignoreCancelled = true)
	public void onBlockDamage(BlockDamageEvent event) {
		if (BlockShopManager.instance().existsBlockShopAtBlock(event.getBlock())) {
			event.setCancelled(true);
		}
	}
	
	@EventHandler(ignoreCancelled = true)
	public void onBlockExplode(BlockExplodeEvent event) {
		if (BlockShopManager.instance().existsBlockShopAtBlock(event.getBlock())) {
			event.setCancelled(true);
		} else {
			Set<Block> blocksToRemoveFromBlockList = new HashSet<>();
			for (Block block : event.blockList()) {
				if (BlockShopManager.instance().existsBlockShopAtBlock(block)) {
					blocksToRemoveFromBlockList.add(block);
				}
			}
			for (Block blockToRemove : blocksToRemoveFromBlockList) {
				event.blockList().remove(blockToRemove);
			}
		}
	}
	
	@EventHandler(ignoreCancelled = true)
	public void onBlockFade(BlockFadeEvent event) {
		if (BlockShopManager.instance().existsBlockShopAtBlock(event.getBlock())) {
			event.setCancelled(true);
		}
	}
	
	@EventHandler(ignoreCancelled = true)
	public void onBlockFertilize(BlockFertilizeEvent event) {
		if (BlockShopManager.instance().existsBlockShopAtBlockOrBelow(event.getBlock())) {
			event.setCancelled(true);
		} else for (BlockState changedBlock : event.getBlocks()) {
			if (BlockShopManager.instance().existsBlockShopAtBlockOrBelow(changedBlock.getBlock())) {
				event.setCancelled(true);
				break;
			}
		}
	}
	
	@EventHandler(ignoreCancelled = true)
	public void onBlockFromTo(BlockFromToEvent event) {
		if (BlockShopManager.instance().existsBlockShopAtBlockOrBelow(event.getBlock())) {
			event.setCancelled(true);
		} else if (BlockShopManager.instance().existsBlockShopAtBlockOrBelow(event.getToBlock())) {
			event.setCancelled(true);
		}
	}
	
	@EventHandler(ignoreCancelled = true)
	public void onBlockGrow(BlockGrowEvent event) {
		if (BlockShopManager.instance().existsBlockShopAtBlockOrBelow(event.getBlock())) {
			event.setCancelled(true);
		} else if (BlockShopManager.instance().existsBlockShopAtBlockOrBelow(event.getNewState().getBlock())) {
			event.setCancelled(true);
		}
	}
	
	@EventHandler(ignoreCancelled = true)
	public void onBlockForm(BlockFormEvent event) {
		if (BlockShopManager.instance().existsBlockShopAtBlockOrBelow(event.getBlock())) {
			event.setCancelled(true);
		} else if (BlockShopManager.instance().existsBlockShopAtBlockOrBelow(event.getNewState().getBlock())) {
			event.setCancelled(true);
		}
	}
	
	@EventHandler(ignoreCancelled = true)
	public void onEntityBlockForm(EntityBlockFormEvent event) {
		if (BlockShopManager.instance().existsBlockShopAtBlockOrBelow(event.getBlock()) || BlockShopManager.instance().existsBlockShopAtBlockOrBelow(event.getNewState().getBlock())) {
			event.setCancelled(true);
		}
	}
	
	@EventHandler(ignoreCancelled = true)
	public void onBlockSpread(BlockSpreadEvent event) {
		if (BlockShopManager.instance().existsBlockShopAtBlockOrBelow(event.getBlock())) {
			event.setCancelled(true);
		} else if (BlockShopManager.instance().existsBlockShopAtBlockOrBelow(event.getNewState().getBlock())) {
			event.setCancelled(true);
		}
	}
	
	@EventHandler(ignoreCancelled = true)
	public void onBlockIgnite(BlockIgniteEvent event) {
		if (BlockShopManager.instance().existsBlockShopAtBlockOrBelow(event.getBlock())) {
			event.setCancelled(true);
		}
	}
	
	@EventHandler(ignoreCancelled = true)
	public void onBlockPhysics(BlockPhysicsEvent event) {
		if (BlockShopManager.instance().existsBlockShopAtBlockOrBelow(event.getBlock())) {
			event.setCancelled(true);
		} else if (BlockShopManager.instance().existsBlockShopAtBlockOrBelow(event.getSourceBlock())) {
			event.setCancelled(true);
		}
	}
	
	@EventHandler(ignoreCancelled = true)
	public void onBlockPistonRetract(BlockPistonRetractEvent event) {
		if (event.isSticky()) {
			if (BlockShopManager.instance().existsBlockShopAtBlockOrBelow(event.getBlock())) {
				event.setCancelled(true);
			} else if (BlockShopManager.instance().existsBlockShopAtBlockOrBelow(event.getBlock().getRelative(event.getDirection()).getRelative(event.getDirection()))) {
				event.setCancelled(true);
			} else for (Block block : event.getBlocks()) {
				if (BlockShopManager.instance().existsBlockShopAtBlockOrBelow(block)) {
					event.setCancelled(true);
					break;
				}
			}
		}
	}
	
	@EventHandler(ignoreCancelled = true)
	public void onBlockPistonExtend(BlockPistonExtendEvent event) {
		if (BlockShopManager.instance().existsBlockShopAtBlockOrBelow(event.getBlock())) {
			event.setCancelled(true);
		} else if (BlockShopManager.instance().existsBlockShopAtBlockOrBelow(event.getBlock().getRelative(event.getDirection()).getRelative(event.getDirection()))) {
			event.setCancelled(true);
		} else for (Block block : event.getBlocks()) {
			if (BlockShopManager.instance().existsBlockShopAtBlockOrBelow(block)) {
				event.setCancelled(true);
				break;
			}
		}
	}
	
	@EventHandler(ignoreCancelled = true)
	public void onBlockPlace(BlockPlaceEvent event) {
		if (BlockShopManager.instance().existsBlockShopAtBlockOrBelow(event.getBlock())) {
			event.setCancelled(true);
		}
	}
	
	@EventHandler(ignoreCancelled = true)
	public void onBlockMultiPlace(BlockMultiPlaceEvent event) {
		if (BlockShopManager.instance().existsBlockShopAtBlockOrBelow(event.getBlock())) {
			event.setCancelled(true);
		} else if (BlockShopManager.instance().existsBlockShopAtBlockOrBelow(event.getBlockReplacedState().getBlock())) {
			event.setCancelled(true);
		} else for (BlockState changedBlock : event.getReplacedBlockStates()) {
			if (BlockShopManager.instance().existsBlockShopAtBlockOrBelow(changedBlock.getBlock())) {
				event.setCancelled(true);
			}
		}
	}
	
	@EventHandler(ignoreCancelled = true)
	public void onLeavesDecay(LeavesDecayEvent event) {
		if (BlockShopManager.instance().existsBlockShopAtBlock(event.getBlock())) {
			event.setCancelled(true);
		}
	}
	
	@EventHandler(ignoreCancelled = true)
	public void onMoistureChange(MoistureChangeEvent event) {
		if (BlockShopManager.instance().existsBlockShopAtBlock(event.getBlock())) {
			event.setCancelled(true);
		}
	}
	
	@EventHandler(ignoreCancelled = true)
	public void onSignChange(SignChangeEvent event) {
		if (BlockShopManager.instance().existsBlockShopAtBlock(event.getBlock())) {
			event.setCancelled(true);
		}
	}
	
	@EventHandler(ignoreCancelled = true)
	public void onSpongeAbsorb(SpongeAbsorbEvent event) {
		if (BlockShopManager.instance().existsBlockShopAtBlock(event.getBlock())) {
			event.setCancelled(true);
		}
	}
	
	@EventHandler(ignoreCancelled = true)
	public void onBlockBreak(BlockBreakEvent event) {
		if (BlockShopManager.instance().existsBlockShopAtBlock(event.getBlock())) {
			event.setCancelled(true);
		}
	}
	
	@EventHandler(ignoreCancelled = true)
	public void onEntityExplode(EntityExplodeEvent event) {
		Set<Block> blocksToRemoveFromBlockList = new HashSet<>();
		for (Block block : event.blockList()) {
			if (BlockShopManager.instance().existsBlockShopAtBlock(block)) {
				blocksToRemoveFromBlockList.add(block);
			}
		}
		for (Block blockToRemove : blocksToRemoveFromBlockList) {
			event.blockList().remove(blockToRemove);
		}
	}
	
	@EventHandler(ignoreCancelled = true)
	public void onEntityEnterBlock(EntityEnterBlockEvent event) {
		if (BlockShopManager.instance().existsBlockShopAtBlockOrBelow(event.getBlock())) {
			event.setCancelled(true);
		}
	}
	
	@EventHandler(ignoreCancelled = true)
	public void onEntityChangeBlock(EntityChangeBlockEvent event) {
		if (BlockShopManager.instance().existsBlockShopAtBlockOrBelow(event.getBlock())) {
			event.setCancelled(true);
			if (event.getEntity() instanceof FallingBlock) {
				FallingBlock fallingBlock = (FallingBlock) event.getEntity();
				if (fallingBlock.getDropItem()) {
					fallingBlock.getWorld().dropItem(fallingBlock.getLocation().getBlock().getLocation().add(0.5, 3.5, 0.5), new ItemStack(fallingBlock.getBlockData().getMaterial()));
				}
				event.getEntity().remove();
			}
		}
	}
	
	@EventHandler(ignoreCancelled = true)
	public void onPlayerHarvestBlock(PlayerHarvestBlockEvent event) {
		if (BlockShopManager.instance().existsBlockShopAtBlockOrBelow(event.getHarvestedBlock())) {
			event.setCancelled(true);
		}
	}
	
}
