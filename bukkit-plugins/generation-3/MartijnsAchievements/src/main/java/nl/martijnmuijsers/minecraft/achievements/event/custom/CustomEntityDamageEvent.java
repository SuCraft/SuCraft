package nl.martijnmuijsers.minecraft.achievements.event.custom;

import org.bukkit.entity.Damageable;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import lombok.EqualsAndHashCode;
import lombok.Value;
import lombok.experimental.NonFinal;

@Value@NonFinal
@EqualsAndHashCode(callSuper = true)
public class CustomEntityDamageEvent extends CustomEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	@NotNull EntityDamageEvent originalEvent;
	
	public @NotNull DamageCause getCause() {
		return getOriginalEvent().getCause();
	}
	
	public @Nullable Double getBeforeHealth() {
		Entity entity = originalEvent.getEntity();
		if (entity instanceof Damageable) {
			return ((Damageable) entity).getHealth();
		}
		return null;
	}
	
	public @Nullable Double getAfterHealth() {
		Double beforeHealth = getBeforeHealth();
		if (beforeHealth == null) {
			return null;
		}
		return beforeHealth-getHealthDifference();
	}
	
	public double getHealthDifference() {
		Entity entity = originalEvent.getEntity();
		double finalDamage = originalEvent.getFinalDamage();
		if (entity instanceof Damageable) {
			Damageable damageableEntity = (Damageable) entity;
			return Math.min(finalDamage, damageableEntity.getHealth());
		}
		return finalDamage;
	}
	
}
