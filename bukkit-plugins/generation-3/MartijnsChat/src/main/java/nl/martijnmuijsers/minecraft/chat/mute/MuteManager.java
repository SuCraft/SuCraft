package nl.martijnmuijsers.minecraft.chat.mute;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import nl.martijnmuijsers.minecraft.chat.locale.Locale;
import nl.martijnmuijsers.minecraft.chat.main.MartijnsChatPlugin;
import nl.martijnmuijsers.minecraft.chat.player.settings.PlayerSettingsManager;
import nl.martijnmuijsers.util.minecraft.log.Logger;

public class MuteManager {
	
	private static MuteManager instance;
	public static MuteManager instance() {
		if (instance == null) {
			instance = new MuteManager();
		}
		return instance;
	}
	
	final Logger logger;
	
	private MuteManager() {
		logger = new Logger(MartijnsChatPlugin.instance(), "Mutes");
		logger.info(Logger.initializingText);
	}
	
	public boolean isMuted(CommandSender sender) {
		if (!(sender instanceof Player)) {
			return false;
		}
		return PlayerSettingsManager.instance().getPlayerSettings((Player) sender).getMuted().get();
	}
	
	public void setMuted(Player player, boolean muted) {
		PlayerSettingsManager.instance().getPlayerSettings(player).getMuted().set(muted);
	}
	
	public boolean isMutedIfSoSendMessage(CommandSender sender) {
		boolean muted = isMuted(sender);
		if (muted) {
			Locale.sendYouAreMuted((Player) sender);
		}
		return muted;
	}
	
}
