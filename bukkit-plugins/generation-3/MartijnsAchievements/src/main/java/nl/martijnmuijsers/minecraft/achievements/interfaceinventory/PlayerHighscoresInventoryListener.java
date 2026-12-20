package nl.martijnmuijsers.minecraft.achievements.interfaceinventory;

import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.InterfaceWithExitButtonListener;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public interface PlayerHighscoresInventoryListener extends InterfaceWithExitButtonListener {
	
	public void onClickPlayer(PlayerIdentifier playerIdentifier);
	
}
