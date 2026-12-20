package nl.martijnmuijsers.minecraft.achievements.event.custom;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Merchant;
import org.bukkit.inventory.MerchantInventory;
import org.bukkit.inventory.MerchantRecipe;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import lombok.EqualsAndHashCode;
import lombok.Value;
import nl.martijnmuijsers.util.minecraft.item.ItemDescription;

@Value
@EqualsAndHashCode(callSuper = true)
public class CustomPlayerTradeEvent extends CustomEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	@NotNull InventoryClickEvent originalEvent;
	@NotNull Merchant merchant;
	int timesTraded;
	@NotNull ItemDescription itemReceived;
	int itemReceivedAmount;
	@Nullable ItemDescription firstItemPaid;
	int firstItemPaidAmount;
	@Nullable ItemDescription secondItemPaid;
	int secondItemPaidAmount;
	
	public int getEmeraldsReceived() {
		if (itemReceived != null && itemReceived.getType() == Material.EMERALD) {
			return itemReceivedAmount;
		}
		return 0;
	}
	
	public int getEmeraldsPaid() {
		int emeraldsPaid = 0;
		if (firstItemPaid != null && firstItemPaid.getType() == Material.EMERALD) {
			emeraldsPaid += firstItemPaidAmount;
		}
		if (secondItemPaid != null && secondItemPaid.getType() == Material.EMERALD) {
			emeraldsPaid += secondItemPaidAmount;
		}
		return emeraldsPaid;
	}
	
	public @NotNull Player getPlayer() {
		return (Player) originalEvent.getWhoClicked();
	}
	
	public @NotNull MerchantInventory getInventory() {
		return (MerchantInventory) originalEvent.getInventory();
	}
	
	public @NotNull MerchantRecipe getRecipe() {
		return getInventory().getSelectedRecipe();
	}
	
	public @NotNull ItemStack getRecipeResult() {
		return getRecipe().getResult();
	}
	
}
