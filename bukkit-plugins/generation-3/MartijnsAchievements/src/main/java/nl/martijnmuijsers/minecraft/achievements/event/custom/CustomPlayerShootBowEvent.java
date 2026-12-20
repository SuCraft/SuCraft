package nl.martijnmuijsers.minecraft.achievements.event.custom;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import lombok.EqualsAndHashCode;
import lombok.Value;

@Value
@EqualsAndHashCode(callSuper = true)
public class CustomPlayerShootBowEvent extends CustomEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	@NotNull EntityShootBowEvent originalEvent;
	
	public @NotNull Player getPlayer() {
		return (Player) originalEvent.getEntity();
	}
	
	public @NotNull ItemStack getBowItem() {
		return getPlayer().getInventory().getItem(originalEvent.getHand());
	}
	
	public @Nullable ItemStack getArrowItem() {
		return originalEvent.getConsumable();
	}
	
	public @NotNull Entity getProjectile() {
		return originalEvent.getProjectile();
	}
	
}
