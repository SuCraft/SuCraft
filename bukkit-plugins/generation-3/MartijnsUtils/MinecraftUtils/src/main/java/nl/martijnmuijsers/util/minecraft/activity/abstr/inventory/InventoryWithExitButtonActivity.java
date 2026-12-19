package nl.martijnmuijsers.util.minecraft.activity.abstr.inventory;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import lombok.Getter;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.InterfaceWithExitButtonListener;

@Getter
public abstract class InventoryWithExitButtonActivity extends InventoryActivity implements InterfaceWithExitButtonListener {
	
	private final InventoryWithExitButtonActivityCaller caller;
	
	private final ExitButton exitButton;
	
	public InventoryWithExitButtonActivity(Player player, InventoryWithExitButtonActivityCaller caller, ExitButton exitButton) {
		super(player, caller);
		this.caller = caller;
		this.exitButton = exitButton;
	}
	
	@Override
	public void onClickExitButton(ClickType clickType, boolean mayBeDoubleClick) {
		caller.exitButtonClicked();
	}
	
}
