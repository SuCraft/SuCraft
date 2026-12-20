package nl.martijnmuijsers.minecraft.achievements.event.achievement;

import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerEvent;

import lombok.Getter;
import nl.martijnmuijsers.minecraft.achievements.achievement.Achievement;

public abstract class PlayerAchievementEvent extends PlayerEvent {
	
	@Getter
	protected final Achievement achievement;
	
	public PlayerAchievementEvent(Player who, Achievement achievement) {
		super(who);
		this.achievement = achievement;
	}
	
}
