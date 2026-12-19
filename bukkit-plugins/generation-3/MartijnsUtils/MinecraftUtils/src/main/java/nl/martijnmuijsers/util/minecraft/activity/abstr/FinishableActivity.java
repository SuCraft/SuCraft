package nl.martijnmuijsers.util.minecraft.activity.abstr;

import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

public interface FinishableActivity {
	
	public void start();
	
	public PlayerIdentifier getPlayer();
	
	public void forceEnd() throws PlayerOfflineException;
	
}
