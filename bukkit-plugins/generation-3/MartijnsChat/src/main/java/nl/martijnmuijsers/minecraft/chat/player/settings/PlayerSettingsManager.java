package nl.martijnmuijsers.minecraft.chat.player.settings;

import java.util.UUID;

import org.bukkit.entity.Player;
import org.json.JSONObject;

import nl.martijnmuijsers.minecraft.chat.chat.ChatManager;
import nl.martijnmuijsers.minecraft.chat.locale.Locale;
import nl.martijnmuijsers.minecraft.chat.main.MartijnsChatPlugin;
import nl.martijnmuijsers.util.minecraft.player.settings.TypicalPlayerSettingsManager;

public final class PlayerSettingsManager extends TypicalPlayerSettingsManager<PlayerSettings> {
	
	private static PlayerSettingsManager instance;
	public static PlayerSettingsManager instance() {
		if (instance == null) {
			instance = new PlayerSettingsManager();
		}
		return instance;
	}
	
	private PlayerSettingsManager() {
		super(MartijnsChatPlugin.instance());
	}
	
	public void toggleShowModeratorIconByPlayer(Player player) {
		setShowModeratorIconByPlayer(player, !getPlayerSettings(player).getShowModeratorIcon().get());
	}
	
	public void setShowModeratorIconByPlayer(Player player, boolean showModeratorIcon) {
		getPlayerSettings(player).getShowModeratorIcon().set(showModeratorIcon);
		Locale.sendShowModeratorIconSettingSet(player, showModeratorIcon);
		ChatManager.instance().updateDisplayName(player);
	}
	
	public void toggleShowDonatorIconByPlayer(Player player) {
		setShowDonatorIconByPlayer(player, !getPlayerSettings(player).getShowDonatorIcon().get());
	}
	
	public void setShowDonatorIconByPlayer(Player player, boolean showDonatorIcon) {
		getPlayerSettings(player).getShowDonatorIcon().set(showDonatorIcon);
		Locale.sendShowDonatorIconSettingSet(player, showDonatorIcon);
		ChatManager.instance().updateDisplayName(player);
	}
	
	public void toggleShowCreatorIconByPlayer(Player player) {
		setShowCreatorIconByPlayer(player, !getPlayerSettings(player).getShowCreatorIcon().get());
	}
	
	public void setShowCreatorIconByPlayer(Player player, boolean showCreatorIcon) {
		getPlayerSettings(player).getShowCreatorIcon().set(showCreatorIcon);
		Locale.sendShowCreatorIconSettingSet(player, showCreatorIcon);
		ChatManager.instance().updateDisplayName(player);
	}
	
	@Override
	protected PlayerSettings fromJSON(JSONObject json) {
		return PlayerSettings.fromJSON(json);
	}
	
	@Override
	protected PlayerSettings construct(UUID uuid) {
		return new PlayerSettings(uuid);
	}
	
}
