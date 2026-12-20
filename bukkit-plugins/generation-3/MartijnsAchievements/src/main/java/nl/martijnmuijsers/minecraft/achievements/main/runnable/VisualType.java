package nl.martijnmuijsers.minecraft.achievements.main.runnable;

import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import nl.martijnmuijsers.minecraft.achievements.achievement.AchievementDifficulty;

public interface VisualType {
	
	public @NotNull String getLowerCaseName();
	
	public @NotNull Material getBaseMaterial();
	
	public @Nullable AchievementDifficulty getDifficulty();
	
}
