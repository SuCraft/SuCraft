package nl.martijnmuijsers.minecraft.rewardtokens.tokens;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Optional;

import lombok.experimental.UtilityClass;
import nl.martijnmuijsers.util.io.FileUtils;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;


@UtilityClass
public class OldDataImporter {
	
	// To make sure this reader is active, copy the folder and rename it as follows: (the folder will be deleted afterwards)
	private final String PLUGIN_FOLDER = "plugins/RewardTokens_for_OldDataImporter";
	private final String DATA_FOLDER = PLUGIN_FOLDER+"/playerdata";
	//private final String WORLD_PLAYERDATA_FOLDER = "filmworld/playerdata";
	
	public boolean read(TokensManager tokensManager) {
		Logger logger = new Logger(TokensManager.logger, "Old data importer");
		File dataFolder = new File(DATA_FOLDER);
		if (!dataFolder.exists()) {
			logger.info(Logger.noOldDataToImportText);
			return false;
		}
		//Map<String, Pair<String, UUID>> lowerCaseToOriginalCaseNamesAndUUIDs = PlayerUtils.loadLowerCaseToOriginalCasePlayerNameAndUUIDMap(WORLD_PLAYERDATA_FOLDER);
		logger.info(Logger.importingOldDataText);
		for (File playerDataFile : dataFolder.listFiles()) {
			if (playerDataFile.getName().endsWith(".txt")) {
				String lowerCaseName = playerDataFile.getName().substring(0, playerDataFile.getName().length()-".txt".length());
				Optional<PlayerIdentifier> optionalPlayerIdentifier = PlayerIdentifier.getByCaseInsensitiveName(lowerCaseName, false);
				//Pair<String, UUID> originalCaseNameAndUUID = lowerCaseToOriginalCaseNamesAndUUIDs.get(lowerCaseName);
				if (optionalPlayerIdentifier.isEmpty()) {
					logger.warning("Could not import reward tokens of " + lowerCaseName + " because their name with original capitalization and UUID is unknown");
				} else {
					PlayerIdentifier playerIdentifier = optionalPlayerIdentifier.get();
					//String originalCaseName = originalCaseNameAndUUID.first();
					try {
						String tokensString = new String(Files.readAllBytes(Paths.get(playerDataFile.getPath())));
						double tokens = Double.parseDouble(tokensString)/720;
						//PlayerIdentifier playerIdentifier = PlayerIdentifier.getByUUID(originalCaseNameAndUUID.second());
						tokensManager.tokens.put(playerIdentifier, tokens);
						tokensManager.saveToDatabase(playerIdentifier);
						logger.info("Imported tokens of " + playerIdentifier.getNameOrUUIDString(false) + ": " + tokens);
					} catch (Exception e) {
						logger.warning("Could not import reward tokens of " + playerIdentifier.getNameOrUUIDString(false) + " because of an exception during the loading of their data file:");
						e.printStackTrace();
					}
				}
			}
		}
		try {
			FileUtils.deleteDirectoryAndContents(new File(PLUGIN_FOLDER));
		} catch (IOException e) {
			e.printStackTrace();
		}
		return true;
	}
	
}
