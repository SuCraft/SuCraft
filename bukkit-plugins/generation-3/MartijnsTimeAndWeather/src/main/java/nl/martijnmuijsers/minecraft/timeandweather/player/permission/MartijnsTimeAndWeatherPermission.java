package nl.martijnmuijsers.minecraft.timeandweather.player.permission;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import nl.martijnmuijsers.util.minecraft.player.permission.TypicalPermission;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum MartijnsTimeAndWeatherPermission implements TypicalPermission {
	
	TIME_COMMAND("martijnstimeandweather.command.time"),
	WEATHER_COMMAND("martijnstimeandweather.command.weather");
	
	@Getter
	private final String name;
	
}
