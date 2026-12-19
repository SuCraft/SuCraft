package nl.martijnmuijsers.util.minecraft.activity.abstr.chat;

import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public interface InputPlayerNameActivityCaller extends CancellableChatActivityCaller {
	
	public void playerInputted(PlayerIdentifier playerIdentifier);
	
}
