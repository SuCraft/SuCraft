package nl.martijnmuijsers.util.minecraft.world;

import java.util.Optional;

import org.bukkit.Location;
import org.bukkit.World;
import org.json.JSONObject;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode
public class LocationCoordinates {
	
	public final String worldName;
	public final double x, y, z;
	public final double yaw, pitch;
	
	private static final String worldNameDatabaseKey = "world_name";
	private static final String xDatabaseKey = "x";
	private static final String yDatabaseKey = "y";
	private static final String zDatabaseKey = "z";
	private static final String yawDatabaseKey = "yaw";
	private static final String pitchDatabaseKey = "pitch";
	
	public JSONObject toJSON() {
		JSONObject json = new JSONObject();
		json.put(worldNameDatabaseKey, worldName);
		json.put(xDatabaseKey, x);
		json.put(yDatabaseKey, y);
		json.put(zDatabaseKey, z);
		json.put(yawDatabaseKey, yaw);
		json.put(pitchDatabaseKey, pitch);
		return json;
	}
	
	public static LocationCoordinates fromJSON(JSONObject json) {
		return getByCoordinates(json.getString(worldNameDatabaseKey), json.getDouble(xDatabaseKey), json.getDouble(yDatabaseKey), json.getDouble(zDatabaseKey), json.getDouble(yawDatabaseKey), json.getDouble(pitchDatabaseKey));
	}
	
	public World getWorld() throws WorldDoesNotExistException {
		return WorldUtils.getWorldByName(worldName);
	}
	
	public Optional<World> getOptionalWorld() {
		try {
			return Optional.of(getWorld());
		} catch (@SuppressWarnings("unused") Exception e) {
			return Optional.empty();
		}
	}
	
	public Location getLocation() throws WorldDoesNotExistException {
		return new Location(getWorld(), x, y, z, (float) yaw, (float) pitch);
	}
	
	public Optional<Location> getOptionalLocation() {
		try {
			return Optional.of(getLocation());
		} catch (@SuppressWarnings("unused") Exception e) {
			return Optional.empty();
		}
	}
	
	public org.sucraft.common.location.LocationCoordinates getNew() {
		return org.sucraft.common.location.LocationCoordinates.Companion.get(worldName, x, y, z, yaw, pitch);
	}
	
	public static LocationCoordinates getByLocation(Location location) {
		if (location == null) {
			return null;
		}
		return new LocationCoordinates(location.getWorld().getName(), location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
	}
	
	public static LocationCoordinates getByCoordinates(String worldName, double x, double y, double z, double yaw, double pitch) {
		return new LocationCoordinates(worldName, x, y, z, yaw, pitch);
	}
	
	public static LocationCoordinates getByCoordinates(World world, double x, double y, double z, double yaw, double pitch) {
		return getByCoordinates(world.getName(), x, y, z, yaw, pitch);
	}
	
	public static LocationCoordinates getByCoordinates(String worldName, double x, double y, double z) {
		return new LocationCoordinates(worldName, x, y, z, 0, 0);
	}
	
	public static LocationCoordinates getByCoordinates(World world, double x, double y, double z) {
		return getByCoordinates(world.getName(), x, y, z);
	}
	
	@Override
	public String toString() {
		return "(" + worldName + ": " + x + ", " + y + ", " + z + " -> yaw = " + yaw + ", pitch = " + pitch + ")";
	}
	
}
