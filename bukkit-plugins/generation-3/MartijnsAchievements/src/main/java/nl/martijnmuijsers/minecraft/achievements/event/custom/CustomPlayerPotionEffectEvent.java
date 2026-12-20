package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.Optional;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.event.entity.EntityPotionEffectEvent.Action;
import org.bukkit.event.entity.EntityPotionEffectEvent.Cause;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import lombok.EqualsAndHashCode;
import lombok.Value;

@Value
@EqualsAndHashCode(callSuper = true)
public class CustomPlayerPotionEffectEvent extends CustomEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	@NotNull EntityPotionEffectEvent originalEvent;
	
	public @NotNull Cause getCause() {
		return originalEvent.getCause();
	}
	
	public @NotNull Action getAction() {
		return originalEvent.getAction();
	}
	
	public @NotNull PotionEffectType getModifiedType() {
		return originalEvent.getModifiedType();
	}
	
	public @NotNull Player getPlayer() {
		return (Player) originalEvent.getEntity();
	}
	
	public @Nullable PotionEffect getOldEffect() {
		return originalEvent.getOldEffect();
	}
	
	public @Nullable PotionEffect getNewEffect() {
		return originalEvent.getNewEffect();
	}
	
	public Optional<Integer> getOldAmplifier() {
		return Optional.ofNullable(getOldEffect()).map(PotionEffect::getAmplifier);
	}
	
	public Optional<Integer> getNewAmplifier() {
		return Optional.ofNullable(getNewEffect()).map(PotionEffect::getAmplifier);
	}
	
}
