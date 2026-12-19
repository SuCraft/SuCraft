package nl.martijnmuijsers.minecraft.homes.home;

import java.util.Optional;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;
import org.json.JSONObject;
import org.sucraft.common.chunk.ChunkCoordinates;

import lombok.Getter;
import lombok.Setter;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.world.LocationCoordinates;
import nl.martijnmuijsers.util.minecraft.world.WorldDoesNotExistException;
import nl.martijnmuijsers.util.time.TimeUtils;

public class SetHomeSlot extends HomeSlot {
	
	static final String lastSetTimeDatabaseKey = "last_set_time";
	static final String nameDatabaseKey = "name";
	static final String locationCoordinatesDatabaseKey = "location";
	
	protected SetHomeSlot(PlayerIdentifier playerIdentifier, int number, long lastSetTime, Optional<String> name, LocationCoordinates locationCoordinates) {
		super(playerIdentifier, number);
		this.lastSetTime = lastSetTime;
		this.name = name;
		this.locationCoordinates = locationCoordinates;
	}
	
	/**
	 * The last time this home was set, as Unix epoch time
	 */
	@Getter@Setter
	protected long lastSetTime;
	@Getter@Setter
	protected @NotNull Optional<String> name;
	@Getter@Setter
	protected @NotNull LocationCoordinates locationCoordinates;
	
	public org.sucraft.common.location.LocationCoordinates getNewLocationCoordinates() {
		return this.locationCoordinates.getNew();
	}
	
	public ChunkCoordinates getChunk() {
		return getNewLocationCoordinates().getChunkCoordinates();
	}
	
	public boolean hasName() {
		return name.isPresent();
	}
	
	public @NotNull Location getLocation() throws WorldDoesNotExistException {
		return locationCoordinates.getLocation();
	}
	
	@Override
	public boolean isSet() {
		return true;
	}
	
	@Override
	public void set(@NotNull LocationCoordinates locationCoordinates) {
		setLocationCoordinates(locationCoordinates);
		this.lastSetTime = TimeUtils.getUnixEpochTime();
	}
	
	@Override
	public boolean canBeSetAccordingToDelayInterval() {
		return TimeUtils.getUnixEpochTime()-lastSetTime >= HomesManager.setDelayIntervalInSeconds;
	}
	
	@Override
	public @NotNull String getColoredName() {
		if (hasName()) {
			return ChatColor.WHITE + getName().get() + ChatColor.GRAY + " (" + ChatColor.WHITE + number + ChatColor.GRAY + ")";
		}
		return super.getColoredName();
	}
	
	@Override
	@NotNull JSONObject toJSON() {
		JSONObject json = super.toJSON();
		json.put(lastSetTimeDatabaseKey, lastSetTime);
		if (name.isPresent()) {
			json.put(nameDatabaseKey, name.get());
		}
		json.put(locationCoordinatesDatabaseKey, locationCoordinates.toJSON());
		return json;
	}
	
	static @NotNull SetHomeSlot fromJSON(JSONObject json, PlayerIdentifier playerIdentifier, int number) {
		long lastSetTime = json.getLong(lastSetTimeDatabaseKey);
		Optional<String> name = json.has(nameDatabaseKey)?Optional.of(json.getString(nameDatabaseKey)):Optional.empty();
		LocationCoordinates locationCoordinates = LocationCoordinates.fromJSON(json.getJSONObject(locationCoordinatesDatabaseKey));
		return new SetHomeSlot(playerIdentifier, number, lastSetTime, name, locationCoordinates);
	}
	
	@Override
	public String toString() {
		return number + name.map(presentName -> " (" + presentName + ")").orElse("") + " at " + locationCoordinates.toString();
	}
	
}
