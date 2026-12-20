package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.Optional;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityExplodeEvent;

import nl.martijnmuijsers.util.collection.Pair;
import nl.martijnmuijsers.util.minecraft.entity.EntityUtils;

public class CustomPlayerLetTNTExplodeEventAdapter extends CustomEventAdapter<EntityExplodeEvent, CustomPlayerLetTNTExplodeEvent> {
	
	@Override
	public Class<CustomPlayerLetTNTExplodeEvent> getAdaptedEventType() {
		return CustomPlayerLetTNTExplodeEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(EntityExplodeEvent event) {
		callAdapted(event);
	}
	
	@Override
	public Optional<CustomPlayerLetTNTExplodeEvent> adapt(EntityExplodeEvent event) {
		Entity entity = event.getEntity();
		if (entity instanceof TNTPrimed) {
			TNTPrimed tnt = (TNTPrimed) entity;
			Optional<Pair<Entity, Boolean>> tntSource = EntityUtils.getMostLikelyTNTSource(tnt);
			if (tntSource.isPresent() && tntSource.get().first() instanceof Player) {
				return Optional.of(new CustomPlayerLetTNTExplodeEvent(event, (Player) tntSource.get().first(), tntSource.get().second()));
			}
		}
		return Optional.empty();
	}
	
}
