package nl.martijnmuijsers.minecraft.achievements.event.custom;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.inventory.BrewEvent;
import org.jetbrains.annotations.NotNull;

import lombok.EqualsAndHashCode;
import lombok.Value;
import nl.martijnmuijsers.util.minecraft.item.BrewingStandInventoryState;

@Value
@EqualsAndHashCode(callSuper = true)
public class CustomPlayerBrewEvent extends CustomEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	@NotNull BrewEvent originalEvent;
	@NotNull Player player;
	@NotNull BrewingStandInventoryState beforeInventoryState, afterInventoryState;
	
}
