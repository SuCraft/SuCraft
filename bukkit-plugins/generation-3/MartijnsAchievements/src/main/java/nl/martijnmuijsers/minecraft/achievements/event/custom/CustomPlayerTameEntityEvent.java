package nl.martijnmuijsers.minecraft.achievements.event.custom;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityTameEvent;
import org.jetbrains.annotations.NotNull;

import lombok.EqualsAndHashCode;
import lombok.Value;

@Value
@EqualsAndHashCode(callSuper = true)
public class CustomPlayerTameEntityEvent extends CustomEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	@NotNull EntityTameEvent originalEvent;
	
	public @NotNull LivingEntity getEntity() {
		return originalEvent.getEntity();
	}
	
	public @NotNull Player getPlayer() {
		return (Player) originalEvent.getOwner();
	}
	
}
