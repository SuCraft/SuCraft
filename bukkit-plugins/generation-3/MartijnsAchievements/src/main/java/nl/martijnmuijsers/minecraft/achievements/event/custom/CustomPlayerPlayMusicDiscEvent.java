package nl.martijnmuijsers.minecraft.achievements.event.custom;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import lombok.EqualsAndHashCode;
import lombok.Value;

@Value
@EqualsAndHashCode(callSuper = true)
public class CustomPlayerPlayMusicDiscEvent extends CustomEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	@NotNull PlayerInteractEvent originalEvent;
	
	public @NotNull Block getJukeboxBlock() {
		return originalEvent.getClickedBlock();
	}
	
	public @NotNull Player getPlayer() {
		return originalEvent.getPlayer();
	}
	
	public @NotNull ItemStack getMusicDiscItem() {
		return originalEvent.getItem();
	}
	
}
