package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.Optional;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.util.minecraft.bukkit.SchedulerUtils;

@SuppressWarnings("deprecation")
public class CustomSyncPlayerChatEventAdapter extends CustomEventAdapter<AsyncPlayerChatEvent, CustomSyncPlayerChatEvent> {
	
	@Override
	public Class<CustomSyncPlayerChatEvent> getAdaptedEventType() {
		return CustomSyncPlayerChatEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(AsyncPlayerChatEvent event) {
		SchedulerUtils.runOnMainThread(MartijnsAchievementsPlugin.instance(), () -> callAdapted(event));
	}
	
	@Override
	public Optional<CustomSyncPlayerChatEvent> adapt(AsyncPlayerChatEvent event) {
		return Optional.of(new CustomSyncPlayerChatEvent(event));
	}
	
}
