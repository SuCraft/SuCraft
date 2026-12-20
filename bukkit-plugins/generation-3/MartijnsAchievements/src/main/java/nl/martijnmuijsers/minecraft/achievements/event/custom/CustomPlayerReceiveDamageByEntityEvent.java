package nl.martijnmuijsers.minecraft.achievements.event.custom;

import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.jetbrains.annotations.NotNull;

import lombok.EqualsAndHashCode;
import lombok.Value;
import nl.martijnmuijsers.util.minecraft.event.ArrayHandlerList;

@Value
@EqualsAndHashCode(callSuper = true)
public class CustomPlayerReceiveDamageByEntityEvent extends CustomPlayerReceiveDamageEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return new ArrayHandlerList(handlers, super.getHandlers());
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	public CustomPlayerReceiveDamageByEntityEvent(EntityDamageByEntityEvent originalEvent) {
		super(originalEvent);
	}
	
	@Override
	public @NotNull EntityDamageByEntityEvent getOriginalEvent() {
		return (EntityDamageByEntityEvent) super.getOriginalEvent();
	}
	
	public @NotNull Entity getDamager() {
		return getOriginalEvent().getDamager();
	}
	
}
