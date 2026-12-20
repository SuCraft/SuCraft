package nl.martijnmuijsers.minecraft.timeandweather.command;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum CommandName {
	
	TIME("time"),
	WEATHER("weather");
	
	public final String name;
	
}
