package nl.martijnmuijsers.util.minecraft.player;

import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.advancement.Advancement;
import org.bukkit.advancement.AdvancementProgress;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import lombok.experimental.UtilityClass;

@UtilityClass
public class AdvancementUtils {
	
	public @Nullable Advancement getByKey(String key) {
		return Bukkit.getAdvancement(NamespacedKey.minecraft(key));
	}
	
	public void award(@NotNull Advancement advancement, @NotNull Player player) {
		AdvancementProgress progress = player.getAdvancementProgress(advancement);
        for (@NotNull String criterion : progress.getRemainingCriteria()) {
        	progress.awardCriteria(criterion);
        }
	}
	
}
