package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import java.util.Map;

import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

public class MultipurposeMagicAchievement extends CustomAchievement {
	
	@Override
	public String getAchievementId() {
		return "multipurpose_magic";
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerItemHeldEvent(PlayerItemHeldEvent event) {
		Player player = event.getPlayer();
		if (!hasBeenCompletedBy(player)) {
			PlayerInventory inventory = player.getInventory();
			ItemStack newItem = inventory.getItem(event.getNewSlot());
			if (newItem != null) {
				if (!newItem.getType().isAir()) {
					Map<Enchantment, Integer> enchantments = newItem.getEnchantments();
					if (enchantments.size() >= 7) {
						markAsCompleted(player);
					}
				}
			}
		}
	}
	
}
