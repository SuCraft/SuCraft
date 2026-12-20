package nl.martijnmuijsers.minecraft.shops.util.bukkit;

import java.util.function.Consumer;

import org.bukkit.entity.Player;

import lombok.experimental.UtilityClass;
import nl.martijnmuijsers.minecraft.shops.main.MartijnsShopsPlugin;
import nl.martijnmuijsers.util.minecraft.bukkit.SchedulerUtils;

@UtilityClass
public final class MartijnsShopsSchedulerUtils {
	
	public void runOnMainThread(Runnable runnable) {
		SchedulerUtils.runOnMainThread(MartijnsShopsPlugin.instance(), runnable);
	}
	
	public void runLaterForPlayerIfStillOnline(Player player, Consumer<Player> consumer, long delay) {
		SchedulerUtils.runLaterForPlayerIfStillOnline(MartijnsShopsPlugin.instance(), player, consumer, delay);
	}
	
}
