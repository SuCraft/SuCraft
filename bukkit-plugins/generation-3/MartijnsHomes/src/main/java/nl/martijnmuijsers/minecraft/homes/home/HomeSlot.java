package nl.martijnmuijsers.minecraft.homes.home;

import org.bukkit.ChatColor;
import org.jetbrains.annotations.NotNull;
import org.json.JSONObject;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.world.LocationCoordinates;

@EqualsAndHashCode
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class HomeSlot {
	
	static final String numberDatabaseKey = "number";
	static final String setDatabaseKey = "set";
	
	@Getter
	protected final @NotNull PlayerIdentifier playerIdentifier;
	@Getter
	protected final int number;
	
	public abstract boolean isSet();
	
	public abstract void set(@NotNull LocationCoordinates locationCoordinates);
	
	public abstract boolean canBeSetAccordingToDelayInterval();
	
	public @NotNull String getColoredName() {
		return (isSet() ? ChatColor.WHITE + "" + number : ChatColor.GRAY + "" + number + ChatColor.DARK_GRAY + " (empty)");
	}
	
	@NotNull JSONObject toJSON() {
		JSONObject json = new JSONObject();
		json.put(numberDatabaseKey, number);
		json.put(setDatabaseKey, isSet());
		return json;
	}
	
	static @NotNull HomeSlot fromJSON(JSONObject json, PlayerIdentifier playerIdentifier) {
		int number = json.getInt(numberDatabaseKey);
		boolean set = json.getBoolean(setDatabaseKey);
		if (set) {
			return SetHomeSlot.fromJSON(json, playerIdentifier, number);
		}
		return UnsetHomeSlot.fromJSON(json, playerIdentifier, number);
	}
	
}
