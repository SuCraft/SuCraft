package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.Optional;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.inventory.TradeSelectEvent;

public class CustomPlayerTradeSelectEventAdapter extends CustomEventAdapter<TradeSelectEvent, CustomPlayerTradeSelectEvent> {
	
	@Override
	public Class<CustomPlayerTradeSelectEvent> getAdaptedEventType() {
		return CustomPlayerTradeSelectEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(TradeSelectEvent event) {
		callAdapted(event);
	}
	
	@Override
	public Optional<CustomPlayerTradeSelectEvent> adapt(TradeSelectEvent event) {
		if (event.getWhoClicked() instanceof Player) {
			return Optional.of(new CustomPlayerTradeSelectEvent(event));
		}
		return Optional.empty();
	}
	
}
