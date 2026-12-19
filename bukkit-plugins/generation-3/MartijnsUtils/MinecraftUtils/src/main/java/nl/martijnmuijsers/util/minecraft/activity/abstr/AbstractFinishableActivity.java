package nl.martijnmuijsers.util.minecraft.activity.abstr;

import org.bukkit.entity.Player;

import lombok.Getter;
import nl.martijnmuijsers.util.minecraft.activity.Activity;
import nl.martijnmuijsers.util.minecraft.activity.ActivityManager;

@Getter
public abstract class AbstractFinishableActivity extends Activity implements FinishableActivity {
	
	private FinishableActivityCaller caller;
	
	public AbstractFinishableActivity(Player player) {
		this(player, ActivityManager.instance());
	}
	
	public AbstractFinishableActivity(Player player, FinishableActivityCaller caller) {
		super(player);
		this.caller = caller;
	}
	
	void finish() {
		caller.activityFinished(this);
	}
	
}
