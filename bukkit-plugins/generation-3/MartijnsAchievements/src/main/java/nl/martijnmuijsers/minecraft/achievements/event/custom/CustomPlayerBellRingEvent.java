package nl.martijnmuijsers.minecraft.achievements.event.custom;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

import io.papermc.paper.event.block.BellRingEvent;
import lombok.EqualsAndHashCode;
import lombok.Value;

@Value
@EqualsAndHashCode(callSuper = true)
public class CustomPlayerBellRingEvent extends CustomEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	@NotNull BellRingEvent originalEvent;
	
	public @NotNull Block getBlock() {
		return originalEvent.getBlock();
	}
	
	public @NotNull Player getPlayer() {
		return (Player) originalEvent.getEntity();
	}
	
}
