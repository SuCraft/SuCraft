package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.Map.Entry;

import org.bukkit.Bukkit;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;

public class CustomPlayerEnchantItemIndividualAddedEnchantmentEventAdapter extends CustomEventAdapter<CustomPlayerEnchantItemEvent, CustomPlayerEnchantItemIndividualAddedEnchantmentEvent> {
	
	@Override
	public Class<CustomPlayerEnchantItemIndividualAddedEnchantmentEvent> getAdaptedEventType() {
		return CustomPlayerEnchantItemIndividualAddedEnchantmentEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(CustomPlayerEnchantItemEvent event) {
		for (Entry<Enchantment, Integer> addedEnchantmentAndLevel : event.getEnchantmentsAndLevels().entrySet()) {
			CustomPlayerEnchantItemIndividualAddedEnchantmentEvent adaptedEvent = new CustomPlayerEnchantItemIndividualAddedEnchantmentEvent(event, addedEnchantmentAndLevel.getKey(), addedEnchantmentAndLevel.getValue());
			Bukkit.getPluginManager().callEvent(adaptedEvent);
		}
	}
	
}
