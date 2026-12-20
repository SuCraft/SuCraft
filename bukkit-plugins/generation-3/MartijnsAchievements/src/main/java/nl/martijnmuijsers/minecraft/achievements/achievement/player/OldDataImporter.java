package nl.martijnmuijsers.minecraft.achievements.achievement.player;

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

@UtilityClass
public class OldDataImporter {
	
	// To make sure this reader is active, copy the folder and rename it as follows: (the folder will be deleted afterwards)
	private final String PLUGIN_FOLDER = "plugins/AchievementsHiscores_for_achievements_OldDataImporter";
	
	private PlayerAchievementsManager playerAchievementsManager;
	//private Map<String, Pair<String, UUID>> lowerCaseToOriginalCasePlayerNameAndUUIDMap;
	private Set<PlayerIdentifier> modifiedPlayerIdentifiers = new HashSet<>();
	
	private void addOldCompletion(String lowerCasePlayerName, String originalAchievementId, Optional<String> knownPlayerName) {
		/*if (lowerCaseToOriginalCasePlayerNameAndUUIDMap == null) {
			lowerCaseToOriginalCasePlayerNameAndUUIDMap = PlayerUtils.loadLowerCaseToOriginalCasePlayerNameAndUUIDMap();
		}*/
		PlayerIdentifier playerIdentifier = PlayerIdentifier.getByCaseInsensitiveName(knownPlayerName.orElse(lowerCasePlayerName), false).get();
		/*
		PlayerIdentifier playerIdentifier;
		Pair<String, UUID> originalCasePlayerNameAndUUID = lowerCaseToOriginalCasePlayerNameAndUUIDMap.get(lowerCasePlayerName);
		if (originalCasePlayerNameAndUUID == null) {
			playerIdentifier = PlayerIdentifier.getByOfflinePlayer(Bukkit.getOfflinePlayer(knownPlayerName.orElse(lowerCasePlayerName)));
		} else {
			playerIdentifier = PlayerIdentifier.getByUUID(originalCasePlayerNameAndUUID.second());
		}*/
		String prexAchievementId = "prex_"+originalAchievementId.toLowerCase();
		if (playerAchievementsManager.getAchievementsListOrNew(playerIdentifier).markAsCompleted(prexAchievementId, false, AchievementCompletionInformation.createWithoutInformation(prexAchievementId))) {
			modifiedPlayerIdentifiers.add(playerIdentifier);
		}
	}
	
	private void processAchievementCompletionLine(String lowerCasePlayerName, String untrimmedLine, Optional<String> knownPlayerName) {
		String line = untrimmedLine.trim();
		if (!line.isEmpty() && !line.startsWith("#")) {
			int colonIndex = line.indexOf(':');
			if (colonIndex != -1) {
				String achievementId = line.substring(0, colonIndex);
				String completedString = line.substring(colonIndex+1);
				boolean completed = Boolean.parseBoolean(completedString);
				if (completed) {
					addOldCompletion(lowerCasePlayerName, achievementId, knownPlayerName);
				}
			}
		}
	}
	
	public boolean read(@SuppressWarnings("hiding") PlayerAchievementsManager playerAchievementsManager) {
		OldDataImporter.playerAchievementsManager = playerAchievementsManager;
		Logger logger = new Logger(PlayerAchievementsManager.logger, "Old data importer");
		File pluginFolder = new File(PLUGIN_FOLDER);
		if (!pluginFolder.exists()) {
			logger.info(Logger.noOldDataToImportText);
			return false;
		}
		logger.info(Logger.importingOldDataText);
		File dataFolder = new File(pluginFolder.getPath()+"/data");
		if (dataFolder.exists()) {
			for (File file : dataFolder.listFiles()) {
				if (file.isDirectory()) {
					String lowerCasePlayerName = file.getName();
					Optional<String> knownPlayerName = Optional.empty();
					File subPlayerNameFile = new File(file.getPath()+"/player_name.txt");
					if (subPlayerNameFile.exists()) {
						try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(subPlayerNameFile)))) {
							String line;
							while ((line = reader.readLine()) != null) {
								line = line.trim();
								if (!line.isEmpty()) {
									knownPlayerName = Optional.of(line);
									break;
								}
							}
						} catch (IOException e) {
							logger.warning("Unexpected exception while reading EGGS-format player name file '" + subPlayerNameFile.getPath() + "':");
							e.printStackTrace();
						}
					}
					File subAchievementsFile = new File(file.getPath()+"/achievements.txt");
					if (subAchievementsFile.exists()) {
						try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(subAchievementsFile)))) {
							String line;
							while ((line = reader.readLine()) != null) {
								processAchievementCompletionLine(lowerCasePlayerName, line, knownPlayerName);
							}
						} catch (IOException e) {
							logger.warning("Unexpected exception while reading EGGS-format achievements file '" + subAchievementsFile.getPath() + "':");
							e.printStackTrace();
						}
					}
				} else {
					if (file.getName().endsWith(".txt")) {
						String lowerCasePlayerName = file.getName().substring(0, file.getName().length()-4);
						Optional<String> knownPlayerName = Optional.empty();
						List<String> achievementCompletionLines = new ArrayList<>();
						try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file)))) {
							String line;
							boolean inAchievements = false;
							boolean nextIsPlayerName = false;
							while ((line = reader.readLine()) != null) {
								if (nextIsPlayerName) {
									nextIsPlayerName = false;
									if (!line.trim().startsWith("&")) {
										if (!line.trim().isEmpty()) {
											knownPlayerName = Optional.of(line);
											continue;
										}
									}
								}
								if (line.trim().equalsIgnoreCase("&&& ACHIEVEMENTS")) {
									inAchievements = true;
								} else if (line.trim().startsWith("&")) {
									inAchievements = false;
									if (line.trim().equalsIgnoreCase("&&& PLAYER_NAME")) {
										nextIsPlayerName = true;
									}
								} else if (inAchievements) {
									achievementCompletionLines.add(line);
								}
							}
						} catch (IOException e) {
							logger.warning("Unexpected exception while reading BACON-format file '" + file.getPath() + "':");
							e.printStackTrace();
						}
						for (String line : achievementCompletionLines) {
							processAchievementCompletionLine(lowerCasePlayerName, line, knownPlayerName);
						}
					}
				}
			}
		}
		for (PlayerIdentifier modifiedPlayerIdentifier : modifiedPlayerIdentifiers) {
			PlayerAchievementsList achievementsList = playerAchievementsManager.getAchievementsListOrNew(modifiedPlayerIdentifier);
			playerAchievementsManager.saveToDatabase(achievementsList);
			logger.info("Imported old achievements of " + modifiedPlayerIdentifier.getNameOrUUIDString(false) + ": " + achievementsList.getCompletedAchievementIds().size());
		}
		try {
			FileUtils.deleteDirectoryAndContents(pluginFolder);
		} catch (IOException e) {
			e.printStackTrace();
		}
		return true;
	}
	
}
