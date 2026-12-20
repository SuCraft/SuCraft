package nl.martijnmuijsers.minecraft.achievements.event.custom;

import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.potion.PotionEffectType;

public class CustomPlayerBrewIndividualAddedEffectTypeEventAdapter extends CustomEventAdapter<CustomPlayerBrewIndividualResultEvent, CustomPlayerBrewIndividualAddedEffectTypeEvent> {
	
	@Override
	public Class<CustomPlayerBrewIndividualAddedEffectTypeEvent> getAdaptedEventType() {
		return CustomPlayerBrewIndividualAddedEffectTypeEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(CustomPlayerBrewIndividualResultEvent event) {
		for (PotionEffectType addedEffectType : event.getAddedPotionEffectTypes()) {
			CustomPlayerBrewIndividualAddedEffectTypeEvent adaptedEvent = new CustomPlayerBrewIndividualAddedEffectTypeEvent(event, addedEffectType);
			//System.out.println("Produced CustomPlayerBrewIndividualAddedEffectTypeEvent eventx: " + adaptedEvent);
			Bukkit.getPluginManager().callEvent(adaptedEvent);
		}
	}
	
}
