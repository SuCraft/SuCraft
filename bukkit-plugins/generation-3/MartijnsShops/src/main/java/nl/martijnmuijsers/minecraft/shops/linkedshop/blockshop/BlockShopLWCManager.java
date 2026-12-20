package nl.martijnmuijsers.minecraft.shops.linkedshop.blockshop;

import org.bukkit.block.Block;
import org.bukkit.event.player.PlayerInteractEvent;

import com.griefcraft.lwc.LWC;
import com.griefcraft.scripting.event.LWCProtectionInteractEvent;

import nl.martijnmuijsers.minecraft.shops.linkedshop.LinkedShopManager;
import nl.martijnmuijsers.minecraft.shops.main.MartijnsShopsPlugin;
import nl.martijnmuijsers.util.minecraft.log.Logger;

public class BlockShopLWCManager extends com.griefcraft.scripting.JavaModule {
	
	private static BlockShopLWCManager instance;
	public static BlockShopLWCManager instance() {
		if (instance == null) {
			instance = new BlockShopLWCManager();
		}
		return instance;
	}
	
	public static Logger logger;
	
	private BlockShopLWCManager() {
		super();
		logger = new Logger(LinkedShopManager.logger, "Block shops LWC hook");
		logger.info(Logger.initializingText);
		logger.info("Registering LWC module...");
		LWC.getInstance().getModuleLoader().registerModule(MartijnsShopsPlugin.instance(), this);
	}
	
	// Do not disallow clicking on shops at protected blocks
	@Override
	public void onProtectionInteract(LWCProtectionInteractEvent event) {
		PlayerInteractEvent interactEvent = event.getEvent();
		if (interactEvent != null) {
			Block block = interactEvent.getClickedBlock();
			if (block != null) {
				if (BlockShopManager.instance().existsBlockShopAtBlock(block)) {
					event.setResult(Result.ALLOW);
				}
			}
		}
    }
	
}
