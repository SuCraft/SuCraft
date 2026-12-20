package nl.martijnmuijsers.minecraft.achievements.event.custom;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.jetbrains.annotations.NotNull;

import lombok.EqualsAndHashCode;
import lombok.Value;
import lombok.experimental.NonFinal;
import nl.martijnmuijsers.util.minecraft.event.ArrayHandlerList;

@Value@NonFinal
@EqualsAndHashCode(callSuper = true)
public class CustomPlayerDealDamageViaProjectileEvent extends CustomEntityDamageEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return new ArrayHandlerList(handlers, super.getHandlers());
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	public CustomPlayerDealDamageViaProjectileEvent(EntityDamageEvent originalEvent, Player player) {
		super(originalEvent);
		this.player = player;
	}
	
	@NotNull Player player;
	
	public @NotNull Entity getEntity() {
		return getOriginalEvent().getEntity();
	}
	
	public @NotNull Projectile getProjectile() {
		return (Projectile) ((EntityDamageByEntityEvent) getOriginalEvent()).getDamager();
	}
	
}
