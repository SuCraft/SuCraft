package nl.martijnmuijsers.minecraft.achievements.event.custom;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityBreedEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import lombok.EqualsAndHashCode;
import lombok.Value;

@Value
@EqualsAndHashCode(callSuper = true)
public class CustomPlayerLetEntitiesBreedEvent extends CustomEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	@NotNull EntityBreedEvent originalEvent;
	@NotNull Player player;
	boolean playerCertainlyBreeder;
	
	public int getExperience() {
		return originalEvent.getExperience();
	}
	
	public @Nullable ItemStack getBredWithItem() {
		return originalEvent.getBredWith();
	}
	
	public @NotNull LivingEntity getMother() {
		return originalEvent.getMother();
	}
	
	public @NotNull LivingEntity getFather() {
		return originalEvent.getFather();
	}
	
	public @NotNull LivingEntity getChild() {
		return originalEvent.getEntity();
	}
	
}
