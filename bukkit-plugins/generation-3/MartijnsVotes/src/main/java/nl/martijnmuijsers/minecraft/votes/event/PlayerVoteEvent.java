package nl.martijnmuijsers.minecraft.votes.event;

import java.util.Map;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.jetbrains.annotations.NotNull;

import lombok.Getter;
import nl.martijnmuijsers.minecraft.votes.vote.VoteWebsite;

public class PlayerVoteEvent extends PlayerEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	public PlayerVoteEvent(@NotNull Player who, @NotNull Map<VoteWebsite, Integer> votes) {
		super(who);
		this.votes = votes;
	}
	
	@Getter
	private final @NotNull Map<VoteWebsite, Integer> votes;
	
	public int getNumberOfVotes() {
		return votes.size();
	}
	
}
