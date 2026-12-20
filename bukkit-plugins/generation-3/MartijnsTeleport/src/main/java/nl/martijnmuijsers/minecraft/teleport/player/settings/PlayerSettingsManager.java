package nl.martijnmuijsers.minecraft.teleport.player.settings;

import java.util.UUID;

import org.json.JSONObject;

import nl.martijnmuijsers.minecraft.teleport.main.MartijnsTeleportPlugin;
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
		super(MartijnsTeleportPlugin.instance());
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
