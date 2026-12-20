package nl.martijnmuijsers.minecraft.achievements.player;

import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public class PlayerDisplayNameManager {
	
	private static PlayerDisplayNameManager instance;
	public static PlayerDisplayNameManager instance() {
		if (instance == null) {
			instance = new PlayerDisplayNameManager();
		}
		return instance;
	}
	
	public static Logger logger;
	
	private PlayerDisplayNameManager() {
		logger = new Logger(MartijnsAchievementsPlugin.instance(), "Player display names");
		logger.info(Logger.initializingText);
	}
	
	/*public String getPreferredDisplayName(PlayerIdentifier playerIdentifier) {
		return getPreferredDisplayNameAndOfflinePlayer(playerIdentifier).first();
	}
	
	@SuppressWarnings("deprecation")
	public Pair<String, OfflinePlayer> getPreferredDisplayNameAndOfflinePlayer(PlayerIdentifier playerIdentifier) {
		String name;
		OfflinePlayer offlinePlayer;
		try {
			name = PlayerSettingsManager.instance().getPlayerLastLoginNameOrOfflinePlayerName(playerIdentifier);
			offlinePlayer = Bukkit.getOfflinePlayer(name);
		} catch (@SuppressWarnings("unused") PlayerNameUnknownException | NoClassDefFoundError e) {
			Pair<String, UUID> originalCasePlayerNameAndUUID = PlayerUtils.loadLowerCaseToOriginalCasePlayerNameAndUUIDMap().get(playerIdentifier.getOfflinePlayer().getName());
			if (originalCasePlayerNameAndUUID != null) {
				return new Pair<>(originalCasePlayerNameAndUUID.first(), Bukkit.getOfflinePlayer(originalCasePlayerNameAndUUID.second()));
			}
			name = playerIdentifier.getNameOrUUIDString(false);
			offlinePlayer = playerIdentifier.getOfflinePlayer();
		}
		return new Pair<>(name, offlinePlayer);
	}*/
	
	public String getPreferredDisplayName(PlayerIdentifier playerIdentifier) {
		return playerIdentifier.getNameOrUUIDString(false);
	}
	
}
