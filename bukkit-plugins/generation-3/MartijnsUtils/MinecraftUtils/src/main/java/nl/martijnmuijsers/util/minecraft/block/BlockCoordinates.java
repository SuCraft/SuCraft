package nl.martijnmuijsers.util.minecraft.block;

import java.util.Optional;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.json.JSONObject;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;

/**
 * @deprecated Replaced by SuCraft-Core
 */
@Deprecated
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode
public class BlockCoordinates implements Comparable<BlockCoordinates> {
	
	public final String worldName;
	public final int x, y, z;
	
	private static final String worldNameDatabaseKey = "world_name";
	private static final String xDatabaseKey = "x";
	private static final String yDatabaseKey = "y";
	private static final String zDatabaseKey = "z";
	
	public JSONObject toJSON() {
		JSONObject json = new JSONObject();
		json.put(worldNameDatabaseKey, worldName);
		json.put(xDatabaseKey, x);
		json.put(yDatabaseKey, y);
		json.put(zDatabaseKey, z);
		return json;
	}
	
	public static @NotNull BlockCoordinates fromJSON(JSONObject json) {
		return getByCoordinates(json.getString(worldNameDatabaseKey), json.getInt(xDatabaseKey), json.getInt(yDatabaseKey), json.getInt(zDatabaseKey));
	}
	
	public @NotNull Optional<World> getWorld() {
		try {
			return Optional.ofNullable(Bukkit.getWorld(worldName));
		} catch (@SuppressWarnings("unused") Exception e) {}
		return Optional.empty();
	}
	
	/**
	 * Deprecated because this loads the chunk, when possibly unintended
	 */
	@Deprecated
	public @NotNull Optional<Block> getBlock() {
		return getWorld().map(world -> world.getBlockAt(x, y, z));
	}
	
	public @NotNull Optional<Block> getBlockIfChunkIsLoaded() {
		return isChunkLoaded() ? getBlock() : Optional.empty();
	}
	
	public static @Nullable BlockCoordinates getByBlock(@Nullable Block block) {
		if (block == null) {
			return null;
		}
		return new BlockCoordinates(block.getWorld().getName(), block.getX(), block.getY(), block.getZ());
	}
	
	public static @NotNull BlockCoordinates getByCoordinates(@NotNull String worldName, int x, int y, int z) {
		return new BlockCoordinates(worldName, x, y, z);
	}
	
	public static @NotNull BlockCoordinates getByCoordinates(@NotNull World world, int x, int y, int z) {
		return getByCoordinates(world.getName(), x, y, z);
	}
	
	@Override
	public @NotNull String toString() {
		return "(" + worldName + ": " + x + ", " + y + ", " + z + ")";
	}
	
	@Override
	public int compareTo(@NotNull BlockCoordinates o) {
		int worldCompare = worldName.compareTo(o.worldName);
		if (worldCompare != 0) {
			return worldCompare;
		}
		int xCompare = Integer.compare(x, o.x);
		if (xCompare != 0) {
			return xCompare;
		}
		int yCompare = Integer.compare(y, o.y);
		if (yCompare != 0) {
			return yCompare;
		}
		return Integer.compare(z, o.z);
	}
	
	public BlockCoordinates getRelative(BlockFace face) {
		return getRelative(face.getModX(), face.getModY(), face.getModZ());
	}
	
	public BlockCoordinates getRelative(int dx, int dy, int dz) {
		return getByCoordinates(worldName, x+dx, y+dy, z+dz);
	}
	
	public double distanceSquared(BlockCoordinates o) {
		if (!o.worldName.equals(worldName)) {
			throw new IllegalArgumentException("Tried to get block distance between blocks in different worlds");
		}
		double dx = x-o.x;
		double dy = y-o.y;
		double dz = z-o.z;
		return dx*dx*+dy*dy+dz*dz;
	}
	
	public double distance(BlockCoordinates o) {
		return Math.sqrt(distanceSquared(o));
	}
	
	public boolean isChunkLoaded() {
		return getWorld().map(world -> world.isChunkLoaded(getChunkX(), getChunkZ())).orElse(false);
	}
	
	public int getChunkX() {
		return x >> 4;// / 16;
	}
	
	public int getChunkZ() {
		return z >> 4;// / 16;
	}
	
	public Optional<Location> getLocation() {
		return getWorld().map(world -> new Location(world, x, y, z));
	}
	
}
