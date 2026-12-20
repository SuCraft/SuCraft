package nl.martijnmuijsers.minecraft.achievements.activity;

import org.bukkit.entity.Player;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import nl.martijnmuijsers.minecraft.achievements.interfaceinventory.PlayerHighscoresInventory;
import nl.martijnmuijsers.minecraft.achievements.interfaceinventory.PlayerHighscoresInventoryListener;
import nl.martijnmuijsers.util.minecraft.activity.abstr.inventory.InventoryWithExitButtonActivity;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventory;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public class PlayerHighscoresActivity extends InventoryWithExitButtonActivity implements PlayerHighscoresInventoryListener {
	
	private final PlayerHighscoresActivityCaller caller;
	
	private final Component inventoryUpperTitle;
	
	public PlayerHighscoresActivity(Player player, PlayerHighscoresActivityCaller caller, ExitButton exitButton, Component inventoryUpperTitle) {
		super(player, caller, exitButton);
		this.caller = caller;
		this.inventoryUpperTitle = inventoryUpperTitle;
	}
	
	@Override
	public void onClickPlayer(PlayerIdentifier playerIdentifier) {
		try {
			end();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		caller.playerClicked(playerIdentifier);
	}
	
	/**
	 * This class has been specifically de-anonymized to allow for extending a parent activity without duplicating this code
	 */
	public class PlayerHighscoresActivityInventory extends PlayerHighscoresInventory {
		
		public PlayerHighscoresActivityInventory() throws PlayerOfflineException {
			super(PlayerHighscoresActivity.this.getPlayer().getPlayer(), PlayerHighscoresActivity.this.getInventoryUpperTitle(), PlayerHighscoresActivity.this.getExitButton(), PlayerHighscoresActivity.this);
		}
		
	}
	
	@Override
	protected InterfaceInventory getInventory() throws PlayerOfflineException {
		return new PlayerHighscoresActivityInventory();
	}
	
}
