package nl.martijnmuijsers.util.minecraft.activity.sub.inventory;

import java.util.function.Supplier;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import nl.martijnmuijsers.util.minecraft.activity.abstr.inventory.InventoryWithExitButtonActivity;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventory;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.yesorno.YesOrNoInventory;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.yesorno.YesOrNoInventoryListener;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public class YesOrNoActivity extends InventoryWithExitButtonActivity implements YesOrNoInventoryListener {
	
	private final YesOrNoActivityCaller caller;
	
	private final Component inventoryUpperTitle;
	private final Supplier<ItemStack> questionItemStackSupplier;
	
	public YesOrNoActivity(Player player, YesOrNoActivityCaller caller, ExitButton exitButton, Component inventoryUpperTitle, Supplier<ItemStack> questionItemStackSupplier) {
		super(player, caller, exitButton);
		this.caller = caller;
		this.inventoryUpperTitle = inventoryUpperTitle;
		this.questionItemStackSupplier = questionItemStackSupplier;
	}
	
	@Override
	public void onClickYesButton() {
		try {
			end();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		caller.yesChosen();
	}
	
	@Override
	public void onClickNoButton() {
		try {
			end();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		caller.noChosen();
	}
	
	/**
	 * This class has been specifically de-anonymized to allow for extending a parent activity without duplicating this code
	 */
	public class YesOrNoActivityInventory extends YesOrNoInventory {
		
		public YesOrNoActivityInventory() throws PlayerOfflineException {
			super(YesOrNoActivity.this.getPlayer().getPlayer(), YesOrNoActivity.this.getInventoryUpperTitle(), YesOrNoActivity.this.getExitButton(), YesOrNoActivity.this.getQuestionItemStackSupplier()/*, validitySupplier*/, YesOrNoActivity.this);
		}
		
	}
	
	@Override
	protected InterfaceInventory getInventory() throws PlayerOfflineException {
		return new YesOrNoActivityInventory();
	}
	
}
