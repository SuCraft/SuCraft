package nl.martijnmuijsers.minecraft.achievements.event.custom;

import org.bukkit.block.Block;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityDamageByBlockEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import lombok.EqualsAndHashCode;
import lombok.Value;
import nl.martijnmuijsers.util.minecraft.event.ArrayHandlerList;

@Value
@EqualsAndHashCode(callSuper = true)
public class CustomPlayerReceiveDamageByBlockEvent extends CustomPlayerReceiveDamageEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return new ArrayHandlerList(handlers, super.getHandlers());
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	public CustomPlayerReceiveDamageByBlockEvent(EntityDamageByBlockEvent originalEvent) {
		super(originalEvent);
	}
	
	@Override
	public @NotNull EntityDamageByBlockEvent getOriginalEvent() {
		return (EntityDamageByBlockEvent) super.getOriginalEvent();
	}
	
	public @Nullable Block getDamager() {
		return getOriginalEvent().getDamager();
	}
	
}
