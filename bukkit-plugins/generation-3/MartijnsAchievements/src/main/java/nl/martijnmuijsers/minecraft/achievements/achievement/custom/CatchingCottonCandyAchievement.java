package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import java.util.Optional;

import org.bukkit.DyeColor;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Sheep;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.PlayerLeashEntityEvent;
import org.bukkit.event.entity.SheepDyeWoolEvent;
import org.jetbrains.annotations.NotNull;

import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.util.minecraft.persistent_data.PersistentDataUtils;

public class CatchingCottonCandyAchievement extends CustomAchievement {
	
	public final NamespacedKey sheepOriginalColorPersistentDataNamespacedKey = MartijnsAchievementsPlugin.instance().getNamespacedKey("sheep_original_color");
	
	@Override
	public String getAchievementId() {
		return "catching_cotton_candy";
	}
	
	public @NotNull Optional<DyeColor> getOriginalColor(@NotNull Sheep sheep) {
		return PersistentDataUtils.getEnum(sheep, sheepOriginalColorPersistentDataNamespacedKey, DyeColor.class);
	}
	
	private void setOriginalColor(@NotNull Sheep sheep, @NotNull DyeColor color) {
		PersistentDataUtils.setEnum(sheep, sheepOriginalColorPersistentDataNamespacedKey, color);
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onSheepDyeWool(SheepDyeWoolEvent event) {
		@NotNull Sheep sheep = event.getEntity();
		if (getOriginalColor(sheep).isEmpty()) {
			@NotNull DyeColor color = sheep.getColor();
			if (color != null) {
				setOriginalColor(sheep, color);
			}
		}
	}
	
	@SuppressWarnings("deprecation")
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerLeashEntity(PlayerLeashEntityEvent event) {
		@NotNull Player player = event.getPlayer();
		if (!hasBeenCompletedBy(player)) {
			@NotNull Entity entity = event.getEntity();
			if (entity instanceof Sheep) {
				@NotNull Sheep sheep = (Sheep) entity;
				switch (sheep.getEntitySpawnReason()) {
				case DEFAULT:
				case CHUNK_GEN:
				case NATURAL:
					break;
				default:
					return;
				}
				if (sheep.getColor().equals(DyeColor.PINK)) {
					if (getOriginalColor(sheep).map(color -> color.equals(DyeColor.PINK)).orElse(true)) {
						markAsCompleted(player);
					}
				}
			}
		}
	}
	
}
