package nl.martijnmuijsers.minecraft.homes.home;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import lombok.experimental.UtilityClass;
import nl.martijnmuijsers.util.io.FileUtils;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.world.LocationCoordinates;


@UtilityClass
public class OldDataImporter {
	
	// To make sure this reader is active, copy the folder and rename it as follows: (the folder will be deleted afterwards)
	private final String HOMES_FOLDER = "homes_for_Homes_OldDataImporter";
	private final String HOMES_FILE = HOMES_FOLDER+"/homes.txt";
	//private final String WORLD_PLAYERDATA_FOLDER = "filmworld/playerdata";
	
	public boolean read(HomesManager homesManager) {
		Logger logger = new Logger(HomesManager.logger, "Old data importer");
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
						logger.warning("Could not import homes of " + lowerCaseName + " because their name with original capitalization and UUID is unknown");
					} else {
						PlayerIdentifier playerIdentifier = optionalPlayerIdentifier.get();
						//String originalCaseName = originalCaseNameAndUUID.first();
						split = split[1].split("\\:");
						if (split.length >= 3) {
							int homesLimit = 0;
							try {
								homesLimit = Integer.parseInt(split[1].trim());
							} catch (Exception e) {
								logger.warning("Could not import homes of " + playerIdentifier.getNameOrUUIDString(false) + " because of an exception during the parsing of their homes limit:");
								e.printStackTrace();
							}
							if (homesLimit > 0) {
								//PlayerIdentifier playerIdentifier = PlayerIdentifier.getByUUID(originalCaseNameAndUUID.second());
								List<HomeSlot> slots = new ArrayList<>();
								for (int i = 0; i < homesLimit; i++) {
									slots.add(null);
								}
								Set<String> foundNames = new HashSet<>();
								for (int i = 3; i < split.length; i+=8) {
									int homeNumber = 0;
									try {
										homeNumber = Integer.parseInt(split[i]);
										double x = Double.parseDouble(split[i+1]);
										double y = Double.parseDouble(split[i+2]);
										double z = Double.parseDouble(split[i+3]);
										double yaw = Double.parseDouble(split[i+4]);
										double pitch = Double.parseDouble(split[i+5]);
										String worldName = split[i+6];
										String name = split[i+7];
										// If the name is a number, remove it (it's not a real name - just the number, or an invalid name anyway)
										try {
											Integer.parseInt(name.trim());
											name = null;
										} catch (@SuppressWarnings("unused") NumberFormatException e) {}
										// Remove duplicate names
										if (name != null && foundNames.contains(name)) {
											name = null;
										}
										if (name != null) {
											foundNames.add(name);
										}
										slots.set(homeNumber-1, new SetHomeSlot(playerIdentifier, homeNumber, 0, Optional.ofNullable(name), LocationCoordinates.getByCoordinates(worldName, x, y, z, yaw, pitch)));
									} catch (@SuppressWarnings("unused") Exception e) {
										logger.warning("Could not import home of " + playerIdentifier.getNameOrUUIDString(false) + " because of an exception during the parsing of that home (" + homeNumber + "):");
									}
								}
								for (int i = 0; i < slots.size(); i++) {
									if (slots.get(i) == null) {
										slots.set(i, new UnsetHomeSlot(playerIdentifier, i+1));
									}
								}
								PlayerHomesList playerHomesList = new PlayerHomesList(playerIdentifier, slots, new ArrayList<>());
								homesManager.homesLists.put(playerIdentifier, playerHomesList);
								homesManager.saveToDatabase(playerHomesList);
								logger.info("Imported homes of " + playerIdentifier.getNameOrUUIDString(false) + ": " + playerHomesList.getNumberOfSlots());
							}
						}
					}
				}
			}
		} catch (IOException e) {
			logger.warning("Could not import homes because of an exception during the reading of the data:");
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
