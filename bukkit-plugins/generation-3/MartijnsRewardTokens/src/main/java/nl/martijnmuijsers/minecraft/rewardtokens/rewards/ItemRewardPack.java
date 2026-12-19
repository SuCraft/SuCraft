package nl.martijnmuijsers.minecraft.rewardtokens.rewards;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import lombok.Getter;
import nl.martijnmuijsers.util.collection.CollectionUtils;
import nl.martijnmuijsers.util.minecraft.item.InventoryUtils;
import nl.martijnmuijsers.util.minecraft.item.ItemDescription;
import nl.martijnmuijsers.util.minecraft.item.StandardItemStackNameManager;

public class ItemRewardPack extends RewardPack {
	
	public ItemRewardPack(String name, int price, String description, ItemStack[][] contents, int repeats) {
		super(name, price, description);
		this.contents = contents;
		this.repeats = repeats;
	}
	
	@Getter
	protected final ItemStack[][] contents;
	@Getter
	protected final int repeats;
	
	@Override
	public void onBuy(Player player) {
		for (int iteration = 0; iteration < repeats; iteration++) {
			ItemStack[] chosenContent = CollectionUtils.pickRandom(contents);
			for (ItemStack chosenContentItemStack : chosenContent) {
				InventoryUtils.addItemsToInventoryOrDrop(player, ItemDescription.getByItemStack(chosenContentItemStack), chosenContentItemStack.getAmount());
				String itemName = StandardItemStackNameManager.instance().getStandardName(chosenContentItemStack);
				if (chosenContentItemStack.getAmount() == 1) {
					player.sendMessage("Got " + ChatColor.LIGHT_PURPLE + itemName);
				} else {
					player.sendMessage("Got " + ChatColor.LIGHT_PURPLE + chosenContentItemStack.getAmount() + " " + itemName);
				}
			}
		}
	}
	
}
