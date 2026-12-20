package nl.martijnmuijsers.minecraft.shops.collectionbox;

import org.bukkit.inventory.ItemStack;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.ChatColor;
import nl.martijnmuijsers.util.minecraft.item.ItemDescription;
import nl.martijnmuijsers.util.minecraft.item.ItemStackBuilder;
import nl.martijnmuijsers.util.minecraft.item.Itemizeable;
import nl.martijnmuijsers.util.string.StringUtils;

/**
 * This is only used as a type to be selected in the collection box inventory interface: it redirects any actual changes
 */
@RequiredArgsConstructor
public class CollectionBoxItemSlot implements Itemizeable {
	
	private final CollectionBox collectionBox;
	@Getter
	private final ItemDescription itemDescription;
	
	@Override
	public ItemStack itemize() {
		long amount = collectionBox.getItemAmount(itemDescription);
		String[] lore = {};
		if (amount > 0) {
			lore = StringUtils.concatenate(lore, ChatColor.WHITE + "Left" + ChatColor.GRAY + ": " + ChatColor.DARK_AQUA + "collect " + ChatColor.AQUA + "all" + ChatColor.DARK_AQUA + " (" + ChatColor.AQUA + amount + ChatColor.DARK_AQUA + ")");
			if (amount > 1) {
				lore = StringUtils.concatenate(lore, ChatColor.WHITE + "Right" + ChatColor.GRAY + ": " + ChatColor.DARK_AQUA + "collect " + ChatColor.AQUA + "amount");
			}
			lore = StringUtils.concatenate(lore, "", ChatColor.DARK_GRAY + "(Hold " + ChatColor.GRAY + "shift" + ChatColor.DARK_GRAY + " to drop items that", ChatColor.DARK_GRAY + "do not fit in your inventory)");
		}
		return ItemStackBuilder.create(itemDescription.itemize()).addLoreWithPossibleSeparatorLine(lore).build();
	}
	
}
