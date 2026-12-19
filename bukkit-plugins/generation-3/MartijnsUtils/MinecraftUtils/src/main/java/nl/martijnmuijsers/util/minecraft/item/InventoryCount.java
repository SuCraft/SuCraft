package nl.martijnmuijsers.util.minecraft.item;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@EqualsAndHashCode
public class InventoryCount {
	
	public static InventoryCount get(Inventory inventory) {
		return get(inventory.getContents());
	}
	
	public static InventoryCount get(ItemStack[] contents) {
		Map<ItemDescription, Integer> amounts = new HashMap<>();
		for (int i = 0; i < contents.length; i++) {
			if (contents[i] != null && !contents[i].getType().equals(Material.AIR)) {
				ItemDescription itemDescription = ItemDescription.getByItemStack(contents[i]);
				Integer amount = amounts.get(itemDescription);
				if (amount == null) {
					amount = 0;
				}
				amount += contents[i].getAmount();
				if (amount != 0) {
					amounts.put(itemDescription, amount);
				} else {
					amounts.remove(itemDescription);
				}
			}
		}
		return new InventoryCount(amounts);
	}
	
	@Getter
	private final Map<ItemDescription, Integer> amounts;
	
	public int getAmount(ItemStack item) {
		ItemDescription itemDescription = ItemDescription.getByItemStack(item);
		return getAmount(itemDescription);
	}
	
	public int getAmount(ItemDescription item) {
		Integer amount = amounts.get(item);
		if (amount == null) {
			return 0;
		}
		return amount;
	}
	
	public InventoryCount subtract(InventoryCount count) {
		Set<ItemDescription> items = new HashSet<>();
		items.addAll(this.amounts.keySet());
		items.addAll(count.amounts.keySet());
		@SuppressWarnings("hiding")
		Map<ItemDescription, Integer> amounts = new HashMap<>();
		for (ItemDescription item : items) {
			int amount = getAmount(item)-count.getAmount(item);
			if (amount != 0) {
				amounts.put(item, amount);
			}
		}
		return new InventoryCount(amounts);
	}
	
	@Override
	public String toString() {
		StringBuilder stringBuilder = new StringBuilder("");
		for (Entry<ItemDescription, Integer> differenceEntry : getAmounts().entrySet()) {
			if (stringBuilder.length() > 0) {
				stringBuilder.append('\n');
			}
			stringBuilder.append(differenceEntry.getKey() + " -> " + differenceEntry.getValue());
		}
		return stringBuilder.toString();
	}
	
}
