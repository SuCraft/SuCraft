package nl.martijnmuijsers.minecraft.achievements.event.custom;

import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;

public class CustomPlayerBrewIndividualResultEventAdapter extends CustomEventAdapter<CustomPlayerBrewEvent, CustomPlayerBrewIndividualResultEvent> {
	
	@Override
	public Class<CustomPlayerBrewIndividualResultEvent> getAdaptedEventType() {
		return CustomPlayerBrewIndividualResultEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(CustomPlayerBrewEvent event) {
		for (int resultIndex = 0; resultIndex < event.getAfterInventoryState().getResults().size(); resultIndex++) {
			if (event.getBeforeInventoryState().getResults().get(resultIndex) != null || event.getAfterInventoryState().getResults().get(resultIndex) != null) {
				CustomPlayerBrewIndividualResultEvent adaptedEvent = new CustomPlayerBrewIndividualResultEvent(event, resultIndex);
				//System.out.println("Produced CustomPlayerBrewIndividualResultEvent event: " + adaptedEvent);
				Bukkit.getPluginManager().callEvent(adaptedEvent);
			}
		}
	}
	
}
