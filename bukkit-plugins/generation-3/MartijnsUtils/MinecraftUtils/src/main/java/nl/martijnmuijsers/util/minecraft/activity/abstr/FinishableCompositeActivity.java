package nl.martijnmuijsers.util.minecraft.activity.abstr;

import org.bukkit.entity.Player;

import lombok.Getter;
import nl.martijnmuijsers.util.minecraft.activity.ActivityManager;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public abstract class FinishableCompositeActivity extends CompositeActivity implements FinishableActivity {
	
	private final FinishableActivityCaller caller;
	
	public FinishableCompositeActivity(Player player) {
		this(player, ActivityManager.instance());
	}
	
	public FinishableCompositeActivity(Player player, FinishableActivityCaller caller) {
		super(player);
		this.caller = caller;
	}
	
	@Override
	public void end() throws PlayerOfflineException {
		super.end();
		caller.activityFinished(this);
	}
	
}
