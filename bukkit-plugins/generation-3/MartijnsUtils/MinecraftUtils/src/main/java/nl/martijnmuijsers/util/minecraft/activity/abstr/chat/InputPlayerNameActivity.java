package nl.martijnmuijsers.util.minecraft.activity.abstr.chat;

import java.util.Optional;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import lombok.Getter;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public class InputPlayerNameActivity extends CancellableChatActivity {
	
	private final InputPlayerNameActivityCaller caller;
	
	private final boolean mustBeOnline;
	private final boolean mustBeOther;
	private final String inputMessage;
	private final String canCancelMessage;
	
	public InputPlayerNameActivity(Player player, InputPlayerNameActivityCaller caller, boolean mustBeOnline, boolean mustBeOther, String inputMessage, String canCancelMessage) {
		super(player, caller);
		this.caller = caller;
		this.mustBeOnline = mustBeOnline;
		this.mustBeOther = mustBeOther;
		this.inputMessage = inputMessage;
		this.canCancelMessage = canCancelMessage;
	}
	
	@Override
	public void start() throws PlayerOfflineException {
		super.start();
		getPlayer().getPlayer().sendMessage(inputMessage);
	}
	
	@Override
	public void onNonCancelChat(String message) {
		if (message.indexOf(' ') != -1) {
			try {
				getPlayer().getPlayer().sendMessage(ChatColor.WHITE + message + ChatColor.GRAY + " is not a valid player name. " + canCancelMessage);
			} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		} else {
			Optional<PlayerIdentifier> optionalFoundPlayer = PlayerIdentifier.getByCaseInsensitiveName(message, true);
			if (optionalFoundPlayer.isEmpty()) {
				try {
					getPlayer().getPlayer().sendMessage(ChatColor.WHITE + message + ChatColor.GRAY + " is not a player. Are you sure you spelled the name right? " + canCancelMessage);
				} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
			} else {
				PlayerIdentifier inputtedPlayerIdentifier = optionalFoundPlayer.get();
				if (!inputtedPlayerIdentifier.isOnline() && mustBeOnline) {
					try {
						getPlayer().getPlayer().sendMessage(ChatColor.WHITE + inputtedPlayerIdentifier.getNameOrUUIDString(false) + ChatColor.GRAY + " is not online. " + canCancelMessage);
					} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
				} else {
					if (inputtedPlayerIdentifier.equals(getPlayer()) && mustBeOther) {
						try {
							getPlayer().getPlayer().sendMessage(ChatColor.GRAY + "That is your own name! " + canCancelMessage);
						} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
					} else {
						end();
						caller.playerInputted(inputtedPlayerIdentifier);
						return;
					}
				}
			}
			/*OfflinePlayer offlinePlayer = null;
			try {
				offlinePlayer = Bukkit.getOfflinePlayer(message);
			} catch (@SuppressWarnings("unused") Exception e) {}
			if (offlinePlayer == null || !(offlinePlayer.hasPlayedBefore() || offlinePlayer.isOnline())) {
				try {
					getPlayer().getPlayer().sendMessage(ChatColor.WHITE + ((offlinePlayer == null || offlinePlayer.getName() == null) ? message : offlinePlayer.getName()) + ChatColor.GRAY + " is not a player. Are you sure you spelled the name right? " + canCancelMessage);
				} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
			} else {
				if (!offlinePlayer.isOnline() && mustBeOnline) {
					try {
						getPlayer().getPlayer().sendMessage(ChatColor.WHITE + (offlinePlayer.getName() == null ? message : offlinePlayer.getName()) + ChatColor.GRAY + " is not online. " + canCancelMessage);
					} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
				} else {
					PlayerIdentifier inputtedPlayerIdentifier = PlayerIdentifier.getByOfflinePlayer(offlinePlayer);
					if (inputtedPlayerIdentifier.equals(getPlayer()) && mustBeOther) {
						try {
							getPlayer().getPlayer().sendMessage(ChatColor.GRAY + "That is your own name! " + canCancelMessage);
						} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
					} else {
						caller.playerInputted(inputtedPlayerIdentifier);
						return;
					}
				}
			}*/
		}
		try {
			getPlayer().getPlayer().sendMessage(inputMessage);
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
	}
	
}
