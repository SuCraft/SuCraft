package nl.martijnmuijsers.util.minecraft.world;

import java.util.HashMap;
import java.util.Map;

import org.bukkit.Chunk;
import org.bukkit.World;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.sucraft.common.chunk.ChunkCoordinates;

import lombok.experimental.UtilityClass;
import nl.martijnmuijsers.util.collection.Pair;

/**
 * When using this utility class, do not use the regular chunk ticket API since it will interfere with this stored count
 */
@UtilityClass
public class MultipleChunkTickets {
	
	private static Map<Pair<Plugin, ChunkCoordinates>, Integer> ticketCounts = new HashMap<>();
	
	public void incrementTicketCount(Plugin plugin, ChunkCoordinates chunkCoordinates) {
		World world = chunkCoordinates.getWorld();
		if (world == null) {
			return;
		}
		ticketCounts.compute(new Pair<>(plugin, chunkCoordinates), ($, existingTicketCount) -> {
			if (existingTicketCount == null || existingTicketCount <= 0) {
				world.addPluginChunkTicket(chunkCoordinates.getX(), chunkCoordinates.getZ(), plugin);
				return 1;
			}
			return existingTicketCount + 1;
		});
	}
	
	public void decrementTicketCount(Plugin plugin, ChunkCoordinates chunkCoordinates) {
		World world = chunkCoordinates.getWorld();
		if (world == null) {
			return;
		}
		ticketCounts.compute(new Pair<>(plugin, chunkCoordinates), ($, existingTicketCount) -> {
			if (existingTicketCount == null || existingTicketCount <= 1) {
				world.removePluginChunkTicket(chunkCoordinates.getX(), chunkCoordinates.getZ(), plugin);
				return null;
			}
			return existingTicketCount - 1;
		});
	}
	
	public void incrementTicketCount(Plugin plugin, String worldName, int chunkX, int chunkZ) {
		incrementTicketCount(plugin, ChunkCoordinates.Companion.get(worldName, chunkX, chunkZ));
	}
	
	public void decrementTicketCount(Plugin plugin, String worldName, int chunkX, int chunkZ) {
		decrementTicketCount(plugin, ChunkCoordinates.Companion.get(worldName, chunkX, chunkZ));
	}
	
	public void incrementTicketCount(Plugin plugin, World world, int chunkX, int chunkZ) {
		incrementTicketCount(plugin, world.getName(), chunkX, chunkZ);
	}
	
	public void decrementTicketCount(JavaPlugin plugin, World world, int chunkX, int chunkZ) {
		decrementTicketCount(plugin, world.getName(), chunkX, chunkZ);
	}
	
	public void incrementTicketCount(Plugin plugin, Chunk chunk) {
		incrementTicketCount(plugin, ChunkCoordinates.Companion.getCoordinates(chunk));
	}
	
	public void decrementTicketCount(Plugin plugin, Chunk chunk) {
		decrementTicketCount(plugin, ChunkCoordinates.Companion.getCoordinates(chunk));
	}
	
}
