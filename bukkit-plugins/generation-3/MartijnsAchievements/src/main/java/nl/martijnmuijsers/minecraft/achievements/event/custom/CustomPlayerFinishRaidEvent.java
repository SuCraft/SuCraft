package nl.martijnmuijsers.minecraft.achievements.event.custom;

import org.bukkit.Raid;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.raid.RaidFinishEvent;
import org.jetbrains.annotations.NotNull;

import lombok.EqualsAndHashCode;
import lombok.Value;

@Value
@EqualsAndHashCode(callSuper = true)
public class CustomPlayerFinishRaidEvent extends CustomEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	@NotNull RaidFinishEvent originalEvent;
	@NotNull Player player;
	
	public @NotNull Raid getRaid() {
		return originalEvent.getRaid();
	}
	
	public int getBadOmenLevel() {
		return getRaid().getBadOmenLevel();
	}
	
	public int getTotalGroups() {
		return getRaid().getTotalGroups();
	}
	
	public int getTotalWaves() {
		return getRaid().getTotalWaves();
	}
	
	public @NotNull World getWorld() {
		return originalEvent.getWorld();
	}
	
}
