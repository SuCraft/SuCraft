package nl.martijnmuijsers.minecraft.achievements.event.custom;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityDamageEvent;
import org.jetbrains.annotations.NotNull;

import lombok.EqualsAndHashCode;
import lombok.Value;
import lombok.experimental.NonFinal;
import nl.martijnmuijsers.util.minecraft.event.ArrayHandlerList;

@Value@NonFinal
@EqualsAndHashCode(callSuper = true)
public class CustomPlayerReceiveDamageEvent extends CustomEntityDamageEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return new ArrayHandlerList(handlers, super.getHandlers());
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	public CustomPlayerReceiveDamageEvent(EntityDamageEvent originalEvent) {
		super(originalEvent);
	}
	
	public @NotNull Player getPlayer() {
		return (Player) getOriginalEvent().getEntity();
	}
	
}
