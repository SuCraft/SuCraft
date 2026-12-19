package nl.martijnmuijsers.util.minecraft.activity;

import org.bukkit.entity.Player;

import lombok.Getter;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public abstract class Activity {
	
	private final PlayerIdentifier player;
	
	public Activity(Player player) {
		this.player = PlayerIdentifier.getByPlayer(player);
	}
	
	/**
	 * Do not access this method outside of ActivityManager
	 * @throws PlayerOfflineException when the player is not online
	 */
	public abstract void start() throws PlayerOfflineException;
	
	/**
	 * @throws PlayerOfflineException when the player is not online
	 */
	public abstract void end() throws PlayerOfflineException;
	
	/**
	 * Can use this to communicate the closing to the player, from any level of activity that was active
	 */
	public abstract void onParentActivityForceEnd();
	
}
