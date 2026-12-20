package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import java.util.Map.Entry;

import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomPlayerChangeEquipmentEvent;
import nl.martijnmuijsers.util.minecraft.item.EntityEquipmentState;

public class PlotArmorAchievement extends CustomAchievement {

	@Override
	public String getAchievementId() {
		return "plot_armor";
	}

	public static boolean isPlotArmorItem(@Nullable ItemStack itemStack) {
		if (itemStack == null) {
			return false;
		}
		switch (itemStack.getType()) {
		case NETHERITE_HELMET:
		case NETHERITE_CHESTPLATE:
		case NETHERITE_LEGGINGS:
		case NETHERITE_BOOTS:
			break;
		default:
			return false;
		}
		boolean hasProtection = false;
		boolean hasThorns = false;
		boolean hasUnbreaking = false;
		boolean hasMending = false;
		for (Entry<Enchantment, Integer> enchantmentEntry : itemStack.getEnchantments().entrySet()) {
			if (enchantmentEntry.getKey().equals(Enchantment.PROTECTION) && enchantmentEntry.getValue() >= 4) {
				hasProtection = true;
			}
			if (enchantmentEntry.getKey().equals(Enchantment.THORNS) && enchantmentEntry.getValue() >= 3) {
				hasThorns = true;
			}
			if (enchantmentEntry.getKey().equals(Enchantment.UNBREAKING) && enchantmentEntry.getValue() >= 3) {
				hasUnbreaking = true;
			}
			if (enchantmentEntry.getKey().equals(Enchantment.MENDING)) {
				hasMending = true;
			}
		}
		return hasProtection && hasThorns && hasUnbreaking && hasMending;
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onCustomPlayerChangeEquipment(CustomPlayerChangeEquipmentEvent event) {
		Player player = event.getPlayer();
		if (!hasBeenCompletedBy(player)) {
			EntityEquipmentState state = event.getAfterEquipmentState();
			for (@Nullable ItemStack itemStack : new ItemStack[] {state.getHelmet(), state.getChestplate(), state.getLeggings(), state.getBoots()}) {
				if (!isPlotArmorItem(itemStack)) {
					return;
				}
			}
			markAsCompleted(player);
		}
	}

}
