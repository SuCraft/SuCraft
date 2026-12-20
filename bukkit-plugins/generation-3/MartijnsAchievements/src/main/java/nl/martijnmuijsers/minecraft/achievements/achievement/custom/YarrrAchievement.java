package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import java.util.function.Supplier;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Parrot;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.generator.structure.Structure;

import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomPlayerEnterStructureEvent;

public class YarrrAchievement extends CustomAchievement {
	
	public static final double maxDistanceBetweenStructures = 40;
	
	@Override
	public String getAchievementId() {
		return "yarrr";
	}
	
	@SuppressWarnings({ "unchecked", "deprecation" })
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onCustomPlayerEnterStructure(CustomPlayerEnterStructureEvent event) {
		Player player = event.getPlayer();
		if (!hasBeenCompletedBy(player)) {
			if (event.getStructureType().equals(Structure.SHIPWRECK) || event.getStructureType().equals(Structure.SHIPWRECK_BEACHED)) {
				for (Supplier<Entity> shoulderEntitySupplier : new Supplier[] {player::getShoulderEntityLeft, player::getShoulderEntityRight}) {
					try {
						Entity shoulderEntity = shoulderEntitySupplier.get();
						if (shoulderEntity != null) {
							if (shoulderEntity instanceof Parrot) {
								markAsCompleted(player);
								return;
							}
						}
					} catch (@SuppressWarnings("unused") Exception e) {}
				}
			}
		}
	}
	
}
