package nl.martijnmuijsers.util.minecraft.activity.abstr.inventory;

import org.bukkit.entity.Player;

import lombok.Getter;
import nl.martijnmuijsers.util.minecraft.activity.Activity;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventory;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventoryListener;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventoryManager;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public abstract class InventoryActivity extends Activity implements InterfaceInventoryListener {
	
	private final InventoryActivityCaller caller;
	
	public InventoryActivity(Player player, InventoryActivityCaller caller) {
		super(player);
		this.caller = caller;
	}
	
	@Override
	public void start() throws PlayerOfflineException {
		getInventory().show();
	}
	
	@Override
	public void end() throws PlayerOfflineException {
		InterfaceInventoryManager.instance().planToCloseInterfaceInventory(getPlayer().getPlayer());
	}
	
	@Override
	public void onPressEscapeKey() {
		caller.escapeKeyPressed();
	}
	
	/**
	 * @throws PlayerOfflineException when the player is not online
	 */
	protected abstract InterfaceInventory getInventory() throws PlayerOfflineException;
	
	/**
	 * No communication necessary: inventory will be closed anyway - specific inventories could send a message by overriding this
	 */
	@Override
	public void onParentActivityForceEnd() {}
	
}
