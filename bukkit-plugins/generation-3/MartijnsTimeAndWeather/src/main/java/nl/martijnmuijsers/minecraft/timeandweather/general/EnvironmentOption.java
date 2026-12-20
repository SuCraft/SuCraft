package nl.martijnmuijsers.minecraft.timeandweather.general;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import net.kyori.adventure.text.format.TextColor;

public interface EnvironmentOption<O extends EnvironmentOption<O>> {
	
	public O getNext();
	
	public @NotNull String getDisplayText();
	
	/**
	 * Can be null if not to be display among the votes
	 */
	public @Nullable String getShortDisplayText();
	
	public @NotNull TextColor getDisplayColor();
	
	public String serialize();
	
}
