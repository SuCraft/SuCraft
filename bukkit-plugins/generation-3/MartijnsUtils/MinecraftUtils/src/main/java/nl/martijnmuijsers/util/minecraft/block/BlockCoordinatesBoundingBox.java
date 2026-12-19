package nl.martijnmuijsers.util.minecraft.block;

import java.util.Collection;
import java.util.Optional;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.block.BlockFace;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.json.JSONObject;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode
public class BlockCoordinatesBoundingBox {
	
	public final String worldName;
	public final int minX, minY, minZ, maxX, maxY, maxZ;
	
	private static final String worldNameDatabaseKey = "world_name";
	private static final String minXDatabaseKey = "minx";
	private static final String minYDatabaseKey = "miny";
	private static final String minZDatabaseKey = "minz";
	private static final String maxXDatabaseKey = "maxx";
	private static final String maxYDatabaseKey = "maxy";
	private static final String maxZDatabaseKey = "maxz";
	
	public JSONObject toJSON() {
		JSONObject json = new JSONObject();
		json.put(worldNameDatabaseKey, worldName);
		json.put(minXDatabaseKey, minX);
		json.put(minYDatabaseKey, minY);
		json.put(minZDatabaseKey, minZ);
		json.put(maxXDatabaseKey, maxX);
		json.put(maxYDatabaseKey, maxY);
		json.put(maxZDatabaseKey, maxZ);
		return json;
	}
	
	public static @NotNull BlockCoordinatesBoundingBox fromJSON(JSONObject json) {
		return getByCoordinates(json.getString(worldNameDatabaseKey), json.getInt(minXDatabaseKey), json.getInt(minYDatabaseKey), json.getInt(minZDatabaseKey), json.getInt(maxXDatabaseKey), json.getInt(maxYDatabaseKey), json.getInt(maxZDatabaseKey));
	}
	
	public @NotNull Optional<World> getWorld() {
		try {
			return Optional.ofNullable(Bukkit.getWorld(worldName));
		} catch (@SuppressWarnings("unused") Exception e) {}
		return Optional.empty();
	}
	
	public static @NotNull BlockCoordinatesBoundingBox getByCoordinates(@NotNull String worldName, int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
		return new BlockCoordinatesBoundingBox(worldName, minX, minY, minZ, maxX, maxY, maxZ);
	}
	
	public static @NotNull BlockCoordinatesBoundingBox getByCoordinates(@NotNull World world, int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
		return getByCoordinates(world.getName(), minX, minY, minZ, maxX, maxY, maxZ);
	}
	
	public static @NotNull BlockCoordinatesBoundingBox getForSingleBlock(@NotNull BlockCoordinates blockCoordinates) {
		return getByCoordinates(blockCoordinates.worldName, blockCoordinates.x, blockCoordinates.y, blockCoordinates.z, blockCoordinates.x, blockCoordinates.y, blockCoordinates.z);
	}
	
	@Override
	public @NotNull String toString() {
		return "(" + worldName + ": " + minX + ", " + minY + ", " + minZ + " -> " + maxX + ", " + maxY + ", " + maxZ + ")";
	}
	
	public @NotNull BlockCoordinatesBoundingBox getRelative(BlockFace face) {
		return getRelative(face.getModX(), face.getModY(), face.getModZ());
	}
	
	public @NotNull BlockCoordinatesBoundingBox getRelative(int dx, int dy, int dz) {
		return getByCoordinates(worldName, minX + dx, minY + dy, minZ + dz, maxX + dx, maxY + dy, maxZ + dz);
	}
	
	public @NotNull BlockCoordinates getMinBlockCoordinates() {
		return BlockCoordinates.getByCoordinates(worldName, minX, minY, minZ);
	}
	
	public @NotNull BlockCoordinates getMaxBlockCoordinates() {
		return BlockCoordinates.getByCoordinates(worldName, maxX, maxY, maxZ);
	}
	
	public long getVolume() {
		return (maxX - minX + 1L) * (maxY - minY + 1L) * (maxZ - minZ + 1L);
	}
	
	public static @NotNull Optional<BlockCoordinatesBoundingBox> getHull(Collection<BlockCoordinates> blockCoordinates) {
		@Nullable BlockCoordinatesBoundingBox boundingBox = null;
		for (BlockCoordinates coordinates : blockCoordinates) {
			if (boundingBox == null) {
				boundingBox = BlockCoordinatesBoundingBox.getForSingleBlock(coordinates);
			} else {
				boundingBox = boundingBox.getExpandedContainingBlockCoordinates(coordinates);
			}
		}
		return Optional.ofNullable(boundingBox);
	}
	
	public @NotNull BlockCoordinatesBoundingBox getExpandedContainingBlockCoordinates(BlockCoordinates blockCoordinates) {
		return BlockCoordinatesBoundingBox.getByCoordinates(worldName, Math.min(minX, blockCoordinates.x), Math.min(minY, blockCoordinates.y), Math.min(minZ, blockCoordinates.z), Math.max(maxX, blockCoordinates.x), Math.max(maxY, blockCoordinates.y), Math.max(maxZ, blockCoordinates.z));
	}
	
	public @NotNull BlockCoordinatesBoundingBox getExpandedContainingBoundingBox(BlockCoordinatesBoundingBox boundingBox) {
		return getExpandedContainingBlockCoordinates(boundingBox.getMinBlockCoordinates()).getExpandedContainingBlockCoordinates(boundingBox.getMaxBlockCoordinates());
	}
	
}
