package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.List;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import lombok.EqualsAndHashCode;
import lombok.Value;

@Value
@EqualsAndHashCode(callSuper = true)
public class CustomPlayerLetTNTExplodeEvent extends CustomEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	@NotNull EntityExplodeEvent originalEvent;
	@NotNull Player player;
	boolean playerCertainlySource;
	
	public @NotNull TNTPrimed getTNTEntity() {
		return (TNTPrimed) originalEvent.getEntity();
	}
	
	public @Nullable List<Block> getAffectedBlocks() {
		return originalEvent.blockList();
	}
	
}
