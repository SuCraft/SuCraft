package nl.martijnmuijsers.minecraft.achievements.event.custom;

import org.bukkit.block.Biome;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerMoveEvent;
import org.jetbrains.annotations.NotNull;

import lombok.EqualsAndHashCode;
import lombok.Value;

@Value
@EqualsAndHashCode(callSuper = true)
public class CustomPlayerEnterBiomeEvent extends CustomEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	@NotNull PlayerMoveEvent originalEvent;
	
	public @NotNull Player getPlayer() {
		return originalEvent.getPlayer();
	}
	
	public @NotNull Biome getOldBiome() {
		return originalEvent.getFrom().getBlock().getBiome();
	}
	
	public @NotNull Biome getNewBiome() {
		return originalEvent.getTo().getBlock().getBiome();
	}
	
}
