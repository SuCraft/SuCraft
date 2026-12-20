package nl.martijnmuijsers.minecraft.achievements.event.achievement;

import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;

import lombok.Getter;
import lombok.Setter;
import nl.martijnmuijsers.minecraft.achievements.achievement.Achievement;

public class PlayerAchievementCompleteAnnouncementEvent extends PlayerAchievementEvent implements Cancellable {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	@Getter@Setter
    private boolean cancelled = false;
	
	public PlayerAchievementCompleteAnnouncementEvent(Player who, Achievement achievement) {
		super(who, achievement);
	}
	
}
