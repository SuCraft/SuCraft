package nl.martijnmuijsers.minecraft.achievements.main.runnable;

import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import lombok.RequiredArgsConstructor;
import lombok.Value;
import nl.martijnmuijsers.minecraft.achievements.achievement.AchievementDifficulty;

@Value@RequiredArgsConstructor
public class ConcreteVisualType implements VisualType {
	
	ConcreteVisualType(AchievementDifficulty difficulty) {
		this(difficulty.name().toLowerCase(), difficulty.getBaseMaterial(), difficulty);
	}
	
	@NotNull String lowerCaseName;
	@NotNull Material baseMaterial;
	@Nullable AchievementDifficulty difficulty;
	
}
