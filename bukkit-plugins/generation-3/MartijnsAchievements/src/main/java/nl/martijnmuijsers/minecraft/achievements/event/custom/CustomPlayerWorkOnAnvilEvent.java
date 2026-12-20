package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.Optional;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.BlockInventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import lombok.EqualsAndHashCode;
import lombok.Value;

@Value
@EqualsAndHashCode(callSuper = true)
public class CustomPlayerWorkOnAnvilEvent extends CustomEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	@NotNull InventoryClickEvent originalEvent;
	int amount;
	@NotNull ItemStack result;
	@Nullable ItemStack originalFirstItem;
	@Nullable ItemStack originalSecondItem;
	@Nullable String renameText;
	int repairCost;
	
	public @NotNull Player getPlayer() {
		return (Player) originalEvent.getWhoClicked();
	}
	
	public @Nullable Block getBlock() {
		return Optional.ofNullable(originalEvent.getInventory().getHolder()).flatMap(holder -> holder instanceof BlockInventoryHolder ? Optional.of(((BlockInventoryHolder) holder).getBlock()) : Optional.empty()).orElse(null);
	}
	
}
