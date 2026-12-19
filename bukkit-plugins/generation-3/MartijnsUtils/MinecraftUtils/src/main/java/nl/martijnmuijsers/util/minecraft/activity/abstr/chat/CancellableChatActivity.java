package nl.martijnmuijsers.util.minecraft.activity.abstr.chat;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import lombok.Getter;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public abstract class CancellableChatActivity extends ChatActivity {
	
	public void sendInputCancelled() {
		try {
			getPlayer().getPlayer().sendMessage(ChatColor.GRAY + "Input cancelled.");
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
	}
	
	private final CancellableChatActivityCaller caller;
	
	public CancellableChatActivity(Player player, CancellableChatActivityCaller caller) {
		super(player, caller);
		this.caller = caller;
	}
	
	public boolean showCancelMessageOnForceEnd() {
		return true;
	}
	
	public boolean showCancelMessageOnManualCancel() {
		return true;
	}
	
	public boolean canBeManuallyCancelled() {
		return true;
	}
	
	@Override
	public void onChat(String message) {
		String lowerCaseMessage = message.toLowerCase();
		if (lowerCaseMessage.equals("cancel")) {
			if (showCancelMessageOnManualCancel()) {
				sendInputCancelled();
			}
			end();
			caller.cancelled();
			return;
		}
		onNonCancelChat(message);
	}
	
	public abstract void onNonCancelChat(String message);
	
	@Override
	public void forceEnd() throws PlayerOfflineException {
		if (showCancelMessageOnForceEnd()) {
			sendInputCancelled();
		}
		super.forceEnd();
	}
	
	@Override
	public void onParentActivityForceEnd() {
		if (showCancelMessageOnForceEnd()) {
			sendInputCancelled();
		}
	}
	
}
