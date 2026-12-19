package nl.martijnmuijsers.util.minecraft.player.settings;

import java.util.Optional;
import java.util.function.Supplier;

import nl.martijnmuijsers.util.collection.OptionalOrDefaultWithSetAction;

public class Setting<T> extends OptionalOrDefaultWithSetAction<T> {
	
	protected Setting(Optional<T> optionalValue, Optional<Supplier<T>> optionalDefaultValueSupplier, TypicalPlayerSettings playerSettings) {
		super(optionalValue, optionalDefaultValueSupplier, playerSettings::saveToDatabase);
	}
	
	public static <T> Setting<T> of(T value, TypicalPlayerSettings playerSettings) {
		return new Setting<>(Optional.of(value), Optional.empty(), playerSettings);
	}
	
	public static <T> Setting<T> empty(T defaultValue, TypicalPlayerSettings playerSettings) {
		return empty(() -> defaultValue, playerSettings);
	}
	
	public static <T> Setting<T> empty(Supplier<T> defaultValueSupplier, TypicalPlayerSettings playerSettings) {
		return new Setting<>(Optional.empty(), Optional.of(defaultValueSupplier), playerSettings);
	}
	
}
