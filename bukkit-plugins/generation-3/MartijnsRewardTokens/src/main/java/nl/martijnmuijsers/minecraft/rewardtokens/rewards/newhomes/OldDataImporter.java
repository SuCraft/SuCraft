package nl.martijnmuijsers.minecraft.rewardtokens.rewards.newhomes;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Optional;

import lombok.experimental.UtilityClass;
import nl.martijnmuijsers.util.io.FileUtils;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;


@UtilityClass
public class OldDataImporter {
	
	// To make sure this reader is active, copy the folder and rename it as follows: (the folder will be deleted afterwards)
	private final String HOMES_FOLDER = "homes_for_RewardTokens_OldDataImporter";
	private final String HOMES_FILE = HOMES_FOLDER+"/homes.txt";
	//private final String WORLD_PLAYERDATA_FOLDER = "filmworld/playerdata";
	
	public boolean read(BuyingHomesManager buyingHomesManager) {
		Logger logger = new Logger(BuyingHomesManager.logger, "Old data importer");
		File dataFolder = new File(HOMES_FOLDER);
		if (!dataFolder.exists()) {
			logger.info(Logger.noOldDataToImportText);
			return false;
		}
		//Map<String, Pair<String, UUID>> lowerCaseToOriginalCaseNamesAndUUIDs = PlayerUtils.loadLowerCaseToOriginalCasePlayerNameAndUUIDMap(WORLD_PLAYERDATA_FOLDER);
		logger.info(Logger.importingOldDataText);
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(HOMES_FILE)))) {
			String line;
			while ((line = reader.readLine()) != null) {
				String[] split = line.split("\\=");
				if (split.length >= 2) {
					String lowerCaseName = split[0];
					Optional<PlayerIdentifier> optionalPlayerIdentifier = PlayerIdentifier.getByCaseInsensitiveName(lowerCaseName, false);
					//Pair<String, UUID> originalCaseNameAndUUID = lowerCaseToOriginalCaseNamesAndUUIDs.get(lowerCaseName);
					if (optionalPlayerIdentifier.isEmpty()) {
						logger.warning("Could not import homes bought of " + lowerCaseName + " because their name with original capitalization and UUID is unknown");
					} else {
						PlayerIdentifier playerIdentifier = optionalPlayerIdentifier.get();
						//String originalCaseName = originalCaseNameAndUUID.first();
						split = split[1].split("\\:");
						if (split.length >= 3) {
							try {
								int homesBought = Integer.parseInt(split[2].trim());
								//PlayerIdentifier playerIdentifier = PlayerIdentifier.getByUUID(originalCaseNameAndUUID.second());
								buyingHomesManager.boughtHomes.put(playerIdentifier, homesBought);
								buyingHomesManager.saveToDatabase(playerIdentifier);
								logger.info("Imported bought homes amount of " + playerIdentifier.getNameOrUUIDString(false) + ": " + homesBought);
							} catch (Exception e) {
								logger.warning("Could not import bought homes amount of " + playerIdentifier.getNameOrUUIDString(false) + " because of an exception during the loading of their data:");
								e.printStackTrace();
							}
						}
					}
				}
			}
		} catch (IOException e) {
			logger.warning("Could not import bought homes amounts because of an exception during the reading of the data:");
			e.printStackTrace();
		}
		try {
			FileUtils.deleteDirectoryAndContents(new File(HOMES_FOLDER));
		} catch (IOException e) {
			e.printStackTrace();
		}
		return true;
	}
	
}
