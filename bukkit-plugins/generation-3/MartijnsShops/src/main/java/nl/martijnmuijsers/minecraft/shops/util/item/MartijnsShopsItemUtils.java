package nl.martijnmuijsers.minecraft.shops.util.item;

import org.bukkit.entity.Player;

import lombok.experimental.UtilityClass;
import nl.martijnmuijsers.minecraft.shops.locale.Locale;
import nl.martijnmuijsers.util.minecraft.item.ItemDescription;
import nl.martijnmuijsers.util.minecraft.item.ItemUtils;

@UtilityClass
public final class MartijnsShopsItemUtils {
	
	public void dropItemsAtPlayer(Player player, ItemDescription itemDescription, long amount, boolean sendMessage) {
		ItemUtils.dropItemsAtPlayer(player, itemDescription, amount);
		if (sendMessage && amount > 0) {
			Locale.sendItemDroppedNonFit(player, itemDescription, amount);
		}
	}
	
}
