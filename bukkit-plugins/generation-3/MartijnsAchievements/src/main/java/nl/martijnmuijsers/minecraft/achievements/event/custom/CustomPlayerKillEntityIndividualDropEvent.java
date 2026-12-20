package nl.martijnmuijsers.minecraft.achievements.event.custom;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import lombok.EqualsAndHashCode;
import lombok.Value;

@Value
@EqualsAndHashCode(callSuper = true)
public class CustomPlayerKillEntityIndividualDropEvent extends CustomEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	@NotNull CustomPlayerKillEntityEvent originalEvent;
	int index;
	
	public @NotNull Player getPlayer() {
		return originalEvent.getPlayer();
	}
	
	public @NotNull LivingEntity getEntity() {
		return originalEvent.getEntity();
	}
	
	public @NotNull ItemStack getDrop() {
		return originalEvent.getOriginalEvent().getDrops().get(index);
	}
	
}
