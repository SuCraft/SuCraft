package nl.martijnmuijsers.util.minecraft.activity.abstr;

import java.util.function.Supplier;

import org.bukkit.entity.Player;

import lombok.Getter;
import nl.martijnmuijsers.util.minecraft.activity.Activity;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public abstract class CompositeActivity extends Activity {
	
	private Activity currentActivity;
	
	public CompositeActivity(Player player) {
		super(player);
	}
	
	@Override
	public void start() {
		startSubActivity(getInitialActivity());
	}
	
	/** Do not use outside of subclasses of CompositeActivity **/
	public void startSubActivity(Supplier<? extends Activity> activitySupplier) {
		startSubActivity(activitySupplier.get());
	}
	
	/** Do not use outside of subclasses of CompositeActivity **/
	public void startSubActivity(Activity activity) {
		if (activity == null) {
			getLogger().warning(Logger.nullSubActivityText);
			return;
		}
		currentActivity = activity;
		try {
			currentActivity.start();
		} catch (PlayerOfflineException e) {
			getLogger().warning("Tried to start subactivity while player was offline: possible bug?");
			e.printStackTrace();
		}
	}
	
	protected abstract Supplier<? extends Activity> getInitialActivity();
	
	protected abstract Logger getLogger();
	
	@Override
	public void end() throws PlayerOfflineException {
		currentActivity.end();
	}
	
	public void forceEnd() throws PlayerOfflineException {
		currentActivity.onParentActivityForceEnd();
		end();
	}
	
	@Override
	public void onParentActivityForceEnd() {
		currentActivity.onParentActivityForceEnd();
	}
	
}
