package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.Map.Entry;

import org.bukkit.Bukkit;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;

public class CustomPlayerWorkOnAnvilIndividualEnchantmentEventAdapter extends CustomEventAdapter<CustomPlayerWorkOnAnvilEvent, CustomPlayerWorkOnAnvilIndividualEnchantmentEvent> {
	
	@Override
	public Class<CustomPlayerWorkOnAnvilIndividualEnchantmentEvent> getAdaptedEventType() {
		return CustomPlayerWorkOnAnvilIndividualEnchantmentEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(CustomPlayerWorkOnAnvilEvent event) {
		ItemStack result = event.getResult();
		for (Entry<Enchantment, Integer> enchantmentAndLevel : result.getEnchantments().entrySet()) {
			CustomPlayerWorkOnAnvilIndividualEnchantmentEvent adaptedEvent = new CustomPlayerWorkOnAnvilIndividualEnchantmentEvent(event, enchantmentAndLevel.getKey());
			//System.out.println("Calling individual for " + event.getResult() + " / " + enchantmentAndLevel.getKey());
			//System.out.println(event.getAmount());
			//System.out.println(adaptedEvent.getOriginalFirstItem());
			//System.out.println(adaptedEvent.getOriginalSecondItem());
			//System.out.println(adaptedEvent.getPlayer());
			//System.out.println(adaptedEvent.getResult());
			Bukkit.getPluginManager().callEvent(adaptedEvent);
		}
		if (result.hasItemMeta()) {
			ItemMeta itemMeta = result.getItemMeta();
			if (itemMeta instanceof EnchantmentStorageMeta) {
				EnchantmentStorageMeta enchantmentStorageMeta = (EnchantmentStorageMeta) itemMeta;
				for (Entry<Enchantment, Integer> enchantmentAndLevel : enchantmentStorageMeta.getStoredEnchants().entrySet()) {
					CustomPlayerWorkOnAnvilIndividualEnchantmentEvent adaptedEvent = new CustomPlayerWorkOnAnvilIndividualEnchantmentEvent(event, enchantmentAndLevel.getKey());
					Bukkit.getPluginManager().callEvent(adaptedEvent);
				}
			}
		}
	}
	
}
