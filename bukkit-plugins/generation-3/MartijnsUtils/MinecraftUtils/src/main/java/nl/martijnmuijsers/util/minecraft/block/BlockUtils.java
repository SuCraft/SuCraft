package nl.martijnmuijsers.util.minecraft.block;

import java.util.HashMap;
import java.util.Map;

import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;

import com.griefcraft.lwc.LWC;
import com.griefcraft.model.Protection;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldguard.LocalPlayer;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.flags.Flags;
import com.sk89q.worldguard.protection.flags.StateFlag.State;
import com.sk89q.worldguard.protection.managers.RegionManager;

import lombok.experimental.UtilityClass;

@UtilityClass
public class BlockUtils {
	
	public Map<String, String> getStates(Block block) {
		return getStates(block.getBlockData());
	}
	
	public Map<String, String> getStates(BlockState blockState) {
		return getStates(blockState.getBlockData());
	}
	
	public Map<String, String> getStates(BlockData blockData) {
		Map<String, String> states = new HashMap<>();
		parseStates: try {
			String dataString = blockData.getAsString();
			int openBracketIndex = dataString.indexOf('[');
			if (openBracketIndex != -1) {
				int closeBracketIndex = dataString.indexOf(']', openBracketIndex);
				if (closeBracketIndex != -1) {
					int subOpenBracketIndex = dataString.indexOf('[', openBracketIndex+1);
					if (subOpenBracketIndex != -1 && subOpenBracketIndex < closeBracketIndex) {
						break parseStates;
					}
					String[] split = dataString.substring(openBracketIndex+1, closeBracketIndex).split(",");
					for (String splitElement : split) {
						try {
							int equalsIndex = splitElement.indexOf('=');
							if (equalsIndex != -1) {
								String before = splitElement.substring(0, equalsIndex).trim();
								String after = splitElement.substring(equalsIndex+1).trim();
								if (!before.isEmpty() && !after.isEmpty()) {
									states.put(before, after);
								}
							}
						} catch (@SuppressWarnings("unused") Exception e) {}
					}
				}
			}
		} catch (@SuppressWarnings("unused") Exception e) {}
		return states;
	}
	
	public static boolean canAccessAccordingToLWC(Player player, Block block) {
		if (player.isOp()) {
			return true;
		}
		try {
			LWC lwc = LWC.getInstance();
			Protection protection = lwc.findProtection(block);
			if (protection == null) {
				return true;
			}
			if (protection.isOwner(player)) {
				return true;
			}
			//return lwc.canAccessProtection(player, block);
		} catch (@SuppressWarnings("unused") Exception e) {}
		return true;
	}
	
	public static boolean canAccessAccordingToWorldGuard(Player player, Block block) {
		if (player.isOp()) {
			return true;
		}
		try {
			WorldGuard worldGuard = WorldGuard.getInstance();
			RegionManager regionManager = worldGuard.getPlatform().getRegionContainer().get(BukkitAdapter.adapt(block.getWorld()));
			ApplicableRegionSet regions = regionManager.getApplicableRegions(BlockVector3.at(block.getX(), block.getY(), block.getZ()));
			LocalPlayer localPlayer = WorldGuardPlugin.inst().wrapPlayer(player);
			State state = regions.queryState(localPlayer, Flags.BUILD);
			if (state != null && state == State.DENY) {
				return false;
			}
			return true;
		} catch (@SuppressWarnings("unused") Exception e) {}
		return true;
	}
	
}
