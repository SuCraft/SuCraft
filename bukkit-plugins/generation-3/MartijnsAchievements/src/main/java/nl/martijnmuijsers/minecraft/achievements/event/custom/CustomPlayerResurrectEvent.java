package nl.martijnmuijsers.minecraft.achievements.event.custom;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.entity.EntityResurrectEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import lombok.EqualsAndHashCode;
import lombok.Value;

@Value
@EqualsAndHashCode(callSuper = true)
public class CustomPlayerResurrectEvent extends CustomEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	@NotNull EntityResurrectEvent originalEvent;
	
	public @Nullable DamageCause getCause() {
		EntityDamageEvent lastDamageCauseEvent = originalEvent.getEntity().getLastDamageCause();
		if (lastDamageCauseEvent == null) {
			return null;
		}
		return lastDamageCauseEvent.getCause();
	}
	
	public @NotNull Player getPlayer() {
		return (Player) originalEvent.getEntity();
	}
	
}
