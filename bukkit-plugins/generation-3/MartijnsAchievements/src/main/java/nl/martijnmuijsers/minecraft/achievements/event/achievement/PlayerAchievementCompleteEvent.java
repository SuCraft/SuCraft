package nl.martijnmuijsers.minecraft.achievements.event.achievement;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;

import nl.martijnmuijsers.minecraft.achievements.achievement.Achievement;

public class PlayerAchievementCompleteEvent extends PlayerAchievementEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	public PlayerAchievementCompleteEvent(Player who, Achievement achievement) {
		super(who, achievement);
	}
	
}
