package nl.martijnmuijsers.minecraft.chat.main;

import com.comphenix.protocol.ProtocolManager;

import lombok.Getter;
import nl.martijnmuijsers.minecraft.chat.auth.AuthManager;
import nl.martijnmuijsers.minecraft.chat.chat.ChatManager;
import nl.martijnmuijsers.minecraft.chat.chat.JoinLeaveMessagesManager;
import nl.martijnmuijsers.minecraft.chat.chat.WelcomeMessageManager;
import nl.martijnmuijsers.minecraft.chat.command.CommandManager;
import nl.martijnmuijsers.minecraft.chat.mute.MuteManager;
import nl.martijnmuijsers.minecraft.chat.player.settings.PlayerSettingsManager;
import nl.martijnmuijsers.minecraft.chat.pm.PrivateMessageManager;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.plugin.TypicalPlugin;

public class MartijnsChatPlugin extends TypicalPlugin {
	
	private static MartijnsChatPlugin instance = null;
	public static MartijnsChatPlugin instance() {
		return instance;
	}
	
	@Override
	public void onPluginPreEnable() {
		instance = this;
	}
	
	@Override
	public void onPluginEnable() {
		// No longer needed, "Chat disabled in client options" problem was caused by ViaVersion/ViaBackwards all along, so no packet is catchable this way
		//logger.info("Hooking into ProtocolLib...");
		//protocolManager = ProtocolLibrary.getProtocolManager();
		//logger.info("Hooked into ProtocolLib version " + ProtocolLibrary.getPlugin().getDescription().getVersion());
		logger.info(Logger.creatingManagersText);
		AuthManager.instance();
		MuteManager.instance();
		PrivateMessageManager.instance();
		WelcomeMessageManager.instance();
		ChatManager.instance();
		JoinLeaveMessagesManager.instance();
		// No longer needed, "Chat disabled in client options" problem was caused by ViaVersion/ViaBackwards all along, so no packet is catchable this way
		//ChatDisabledInClientPacketListener.instance();
	}
	
	@Getter
	private ProtocolManager protocolManager;
	
	@Override
	public boolean usesDatabaseManager() {
		return true;
	}
	
	@Override
	public CommandManager getCommandManager() {
		return CommandManager.instance();
	}
	
	@Override
	public PlayerSettingsManager getPlayerSettingsManager() {
		return PlayerSettingsManager.instance();
	}
	
}
