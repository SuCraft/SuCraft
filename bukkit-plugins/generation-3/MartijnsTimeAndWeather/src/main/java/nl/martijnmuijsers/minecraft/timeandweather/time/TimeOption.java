package nl.martijnmuijsers.minecraft.timeandweather.time;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import nl.martijnmuijsers.minecraft.timeandweather.general.EnvironmentOption;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)@RequiredArgsConstructor@Getter
public enum TimeOption implements EnvironmentOption<TimeOption> {
	
	NO_PREFERENCE("No preference", null, NamedTextColor.WHITE),
	NATURAL_CYCLE("Normal day/night cycle", "Cycle", NamedTextColor.AQUA),
	ALWAYS_DAY("Day", "Day", NamedTextColor.YELLOW),
	ALWAYS_NIGHT("Night", "Night", NamedTextColor.BLUE);
	
	@NotNull String displayText;
	@Nullable String shortDisplayText;
	@NotNull TextColor displayColor;
	
	@Override
	public String serialize() {
		return name();
	}
	
	public static @NotNull TimeOption deserialize(String serial) {
		TimeOption foundValue = null;
		try {
			foundValue = TimeOption.valueOf(serial);
		} catch (@SuppressWarnings("unused") Exception e) {}
		if (foundValue == null) {
			foundValue = NO_PREFERENCE;
			TimeManager.instance().logger.warning("TimeOption.deserialize was given invalid serial '" + serial + "', reverting to default: " + foundValue.name());
		}
		return foundValue;
	}
	
	@Override
	public TimeOption getNext() {
		int nextOrdinal = (ordinal() + 1) % values().length;
		return values()[nextOrdinal];
	}
	
}
