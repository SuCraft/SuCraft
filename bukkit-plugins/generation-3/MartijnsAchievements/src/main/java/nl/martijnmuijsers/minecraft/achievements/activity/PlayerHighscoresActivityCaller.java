package nl.martijnmuijsers.minecraft.achievements.activity;

import nl.martijnmuijsers.util.minecraft.activity.abstr.inventory.InventoryWithExitButtonActivityCaller;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public interface PlayerHighscoresActivityCaller extends InventoryWithExitButtonActivityCaller {
	
	public void playerClicked(PlayerIdentifier playerIdentifier);
	
}