package nl.martijnmuijsers.util.minecraft.activity.sub.resource_pack;

import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerResourcePackStatusEvent.Status;

import nl.martijnmuijsers.util.minecraft.activity.Activity;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

public class SetResourcePackActivity extends Activity {
	
	protected final SetResourcePackActivityCaller caller;
	
	public SetResourcePackActivity(Player player, SetResourcePackActivityCaller caller) {
		super(player);
		this.caller = caller;
	}
	
	@Override
	public void start() throws PlayerOfflineException {
		Status status = getPlayer().getPlayer().getResourcePackStatus();
		if (status == Status.ACCEPTED || status == Status.SUCCESSFULLY_LOADED) {
			//System.out.println("Skipping set resource pack for " + player.getPlayer().getName() + " because status is " + status);
			caller.skipped();
			return;
		}
		
		// Edits due to general SuCraft resource pack
		if (status == Status.FAILED_DOWNLOAD) {
			caller.skipped();
			return;
		}
		if (status == Status.DECLINED) {
			ResourcePackActivityManager.instance().warnPlayerThatClickedNo(getPlayer().getPlayer());
			caller.skipped();
			return;
		}
		if (Boolean.TRUE) {
			caller.skipped();
			return;
		}
		
		// Now unused
//		ResourcePackActivityManager.instance().setLastResourcePackActivity(getPlayer(), this);
//		ResourcePackUtils.setDefaultResourcePack(getPlayer().getPlayer());
	}
	
	public void onSelect(Status status) {
		//System.out.println("Player " + player.getOptionalPlayer().map(Player::getName) + " selected resource pack status " + status);
		if (status == Status.DECLINED) {
			try {
				ResourcePackActivityManager.instance().warnPlayerThatClickedNo(getPlayer().getPlayer());
			} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		}
		caller.selected(status);
	}
	//
	@Override
	public void end() throws PlayerOfflineException {
		ResourcePackActivityManager.instance().removeLastResourcePackActivity(getPlayer());
	}
	
	@Override
	public void onParentActivityForceEnd() {}
	
}
