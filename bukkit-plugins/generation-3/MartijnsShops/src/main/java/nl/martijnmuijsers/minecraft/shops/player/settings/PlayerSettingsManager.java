package nl.martijnmuijsers.minecraft.shops.player.settings;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.json.JSONObject;

import nl.martijnmuijsers.minecraft.shops.locale.Locale;
import nl.martijnmuijsers.minecraft.shops.main.MartijnsShopsPlugin;
import nl.martijnmuijsers.util.minecraft.player.NoSuchPlayerException;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.PlayerNameUnknownException;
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
		super(MartijnsShopsPlugin.instance());
	}
	
	private Map<String, UUID> playerUUIDsByLowerCaseLastLoginName;
	public Map<String, UUID> getPlayerUUIDsByLowerCaseLastLoginName() {
		if (playerUUIDsByLowerCaseLastLoginName == null) {
			playerUUIDsByLowerCaseLastLoginName = new HashMap<>();
		}
		return playerUUIDsByLowerCaseLastLoginName;
	}
	
	public void toggleSneakShopsEnabledByPlayer(Player player) {
		setSneakShopsEnabledByPlayer(player, !getPlayerSettings(player).getSneakShopsEnabled().get());
	}
	
	public void setSneakShopsEnabledByPlayer(Player player, boolean sneakShopsEnabled) {
		getPlayerSettings(player).getSneakShopsEnabled().set(sneakShopsEnabled);
		Locale.sendShopCreationSneakShopsEnabledSettingSet(player, sneakShopsEnabled);
	}
	
	/**
	 * @throws PlayerNameUnknownException if the name of the player is unknown
	 */
	public String getPlayerLastLoginName(PlayerIdentifier playerIdentifier) throws PlayerNameUnknownException {
		return getPlayerLastLoginNameByUUID(playerIdentifier.getUUID());
	}
	
	/**
	 * @throws PlayerNameUnknownException if the name of the player is unknown
	 */
	public String getPlayerLastLoginNameByUUID(UUID uuid) throws PlayerNameUnknownException {
		PlayerSettings playerSettings = getPlayerSettingsByUUID().get(uuid);
		if (playerSettings == null || playerSettings.getLastLoginName() == null) {
			throw new PlayerNameUnknownException();
		}
		return playerSettings.getLastLoginName();
	}
	
	/**
	 * @return The last known login name of the player, or the OfflinePlayer name as a fallback
	 * @throws PlayerNameUnknownException if the name of the player is unknown
	 */
	public String getPlayerLastLoginNameOrOfflinePlayerName(PlayerIdentifier playerIdentifier) throws PlayerNameUnknownException {
		return getPlayerLastLoginNameOrOfflinePlayerNameByUUID(playerIdentifier.getUUID());
	}
	
	/**
	 * @return The last known login name of the player, or the OfflinePlayer name as a fallback
	 * @throws PlayerNameUnknownException if the name of the player is unknown
	 */
	public String getPlayerLastLoginNameOrOfflinePlayerNameByUUID(UUID uuid) throws PlayerNameUnknownException {
		try {
			return getPlayerLastLoginNameByUUID(uuid);
		} catch (@SuppressWarnings("unused") PlayerNameUnknownException e) {}
		String offlinePlayerName = Bukkit.getOfflinePlayer(uuid).getName();
		if (offlinePlayerName == null) {
			throw new PlayerNameUnknownException();
		}
		return offlinePlayerName;
	}
	
	/**
	 * @throws NoSuchPlayerException if no player with that name can be found
	 */
	public UUID getPlayerUUIDByLastLoginName(String name) throws NoSuchPlayerException {
		return getPlayerUUIDByLowerCaseLastLoginName(name.toLowerCase());
	}
	
	/**
	 * @throws NoSuchPlayerException if no player with that name can be found
	 */
	public UUID getPlayerUUIDByLowerCaseLastLoginName(String lowerCaseName) throws NoSuchPlayerException {
		UUID uuid = getPlayerUUIDsByLowerCaseLastLoginName().get(lowerCaseName);
		if (uuid == null) {
			throw new NoSuchPlayerException();
		}
		return uuid;
	}
	
	@Override
	protected PlayerSettings fromJSON(JSONObject json) {
		return PlayerSettings.fromJSON(json);
	}
	
	@Override
	protected PlayerSettings construct(UUID uuid) {
		return new PlayerSettings(uuid);
	}
	
	@Override
	protected boolean adaptOnJoin(PlayerSettings playerSettings, Player player) {
		String playerName = player.getName();
		boolean mustSaveToDatabase = false;
		if (playerSettings.lastLoginName == null || !playerSettings.lastLoginName.equals(playerName)) {
			playerSettings.lastLoginName = playerName;
			mustSaveToDatabase = true;
		}
		getPlayerUUIDsByLowerCaseLastLoginName().put(playerName.toLowerCase(), player.getUniqueId());
		return mustSaveToDatabase;
	}
	
	@Override
	protected void onReadFromDatabase(PlayerSettings playerSettings) {
		getPlayerUUIDsByLowerCaseLastLoginName().put(playerSettings.lastLoginName.toLowerCase(), playerSettings.getPlayerUUID());
	}
	
}
