package nl.martijnmuijsers.minecraft.achievements.event.custom;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityPotionEffectEvent.Cause;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;

import lombok.EqualsAndHashCode;
import lombok.Value;

@Value
@EqualsAndHashCode(callSuper = true)
public class CustomPlayerAddPotionEffectEvent extends CustomEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	@NotNull CustomPlayerPotionEffectEvent originalEvent;
	
	public @NotNull Cause getCause() {
		return originalEvent.getCause();
	}
	
	public @NotNull PotionEffectType getModifiedType() {
		return originalEvent.getModifiedType();
	}
	
	public @NotNull Player getPlayer() {
		return originalEvent.getPlayer();
	}
	
}
