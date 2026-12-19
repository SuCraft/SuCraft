package nl.martijnmuijsers.util.minecraft.bukkit;

import java.util.function.Supplier;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.experimental.NonFinal;

@Value@RequiredArgsConstructor
public class SelfStartingTimer {
	
	@NotNull JavaPlugin plugin;
	@NotNull Runnable runnable;
	@NotNull Supplier<Boolean> shouldBeRunning;
	long interval;
	@NonFinal @Nullable BukkitTask task = null;
	
	public void startIfShouldBeRunning() {
		if (task != null) {
			return;
		}
		if (!shouldBeRunning.get()) {
			return;
		}
		task = Bukkit.getScheduler().runTaskTimer(plugin, this::run, 0, interval);
	}
	
	public void run() {
		if (!shouldBeRunning.get()) {
			if (task != null) {
				task.cancel();
				task = null;
			}
			return;
		}
		runnable.run();
	}
	
}
