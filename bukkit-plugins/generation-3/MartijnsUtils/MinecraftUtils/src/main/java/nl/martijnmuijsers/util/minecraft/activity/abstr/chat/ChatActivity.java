package nl.martijnmuijsers.util.minecraft.activity.abstr.chat;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import lombok.Getter;
import nl.martijnmuijsers.util.minecraft.activity.Activity;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public abstract class ChatActivity extends Activity {
	
	public static final double maxMoveDistance = 5;
	
	private final ChatActivityCaller caller;
	
	private Location initialLocation;
	
	public ChatActivity(Player player, ChatActivityCaller caller) {
		super(player);
		this.caller = caller;
	}
	
	@Override
	public void start() throws PlayerOfflineException {
		this.initialLocation = getPlayer().getPlayer().getLocation();
		ChatActivityManager.instance().startActivity(this);
	}
	
	@SuppressWarnings("unused")
	public void forceEnd() throws PlayerOfflineException {
		end();
	}
	
	@Override
	public void end() {
		ChatActivityManager.instance().activityFinished(this);
	}
	
	public abstract void onChat(String message);
	
	public void onMove(Location newLocation) {
		if (!newLocation.getWorld().equals(initialLocation.getWorld()) || newLocation.distance(initialLocation) > maxMoveDistance) {
			end();
			caller.walkedAway();
		}
	}
	
}
