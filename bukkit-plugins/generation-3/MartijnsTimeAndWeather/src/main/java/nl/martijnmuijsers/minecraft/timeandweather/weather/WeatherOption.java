package nl.martijnmuijsers.minecraft.timeandweather.weather;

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
public enum WeatherOption implements EnvironmentOption<WeatherOption> {
	
	NO_PREFERENCE("No preference", null, NamedTextColor.WHITE),
	NATURAL_CYCLE("Normal sun/rain cycle", "Cycle", NamedTextColor.AQUA),
	ALWAYS_CLEAR("Sunny", "Sunny", NamedTextColor.YELLOW),
	ALWAYS_RAIN("Rain", "Rain", NamedTextColor.BLUE);
	
	@NotNull String displayText;
	@Nullable String shortDisplayText;
	@NotNull TextColor displayColor;
	
	@Override
	public String serialize() {
		return name();
	}
	
	public static @NotNull WeatherOption deserialize(String serial) {
		WeatherOption foundValue = null;
		try {
			foundValue = WeatherOption.valueOf(serial);
		} catch (@SuppressWarnings("unused") Exception e) {}
		if (foundValue == null) {
			foundValue = NO_PREFERENCE;
			WeatherManager.instance().logger.warning("WeatherOption.deserialize was given invalid serial '" + serial + "', reverting to default: " + foundValue.name());
		}
		return foundValue;
	}
	
	@Override
	public WeatherOption getNext() {
		int nextOrdinal = (ordinal() + 1) % values().length;
		return values()[nextOrdinal];
	}
	
}
