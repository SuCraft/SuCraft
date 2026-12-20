package nl.martijnmuijsers.minecraft.achievements.achievement;

import java.util.Optional;
import java.util.function.Supplier;

import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.entity.Firework;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.scheduler.BukkitRunnable;

import lombok.Value;
import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.util.minecraft.entity.HarmlessEntityManager;

@Value
public class AchievementCompletionFireworks {
	
	int amount;
	int delay;
	FireworkEffect[] effects;
	int power;
	
	public void fireAmount(Supplier<Optional<Location>> locationSupplier) {
		for (int i = 0; i < amount; i++) {
			fireOne(locationSupplier);
		}
	}
	
	public void fireOne(Supplier<Optional<Location>> locationSupplier) {
		Optional<Location> optionalLocation = locationSupplier.get();
		if (optionalLocation.isEmpty()) {
			return;
		}
		Location location = optionalLocation.get();
		location.getWorld().spawn(location, Firework.class, firework -> {
			FireworkMeta meta = firework.getFireworkMeta();
			meta.addEffects(effects);
			meta.setPower(power);
			firework.setFireworkMeta(meta);
			HarmlessEntityManager.instance().setHarmless(firework, true);
		});
	}
	
	public void schedule(Supplier<Optional<Location>> locationSupplier) {
		if (delay == 0) {
			fireAmount(locationSupplier);
			return;
		}
		new BukkitRunnable() {
			
			@Override
			public void run() {
				fireAmount(locationSupplier);
			}
			
		}.runTaskLater(MartijnsAchievementsPlugin.instance(), delay);
	}
	
}
