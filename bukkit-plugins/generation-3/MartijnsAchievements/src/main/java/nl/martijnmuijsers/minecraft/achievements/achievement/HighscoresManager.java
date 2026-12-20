package nl.martijnmuijsers.minecraft.achievements.achievement;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.TreeSet;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.inventory.Inventory;
import org.bukkit.scheduler.BukkitRunnable;

import nl.martijnmuijsers.minecraft.achievements.achievement.player.PlayerAchievementsList;
import nl.martijnmuijsers.minecraft.achievements.achievement.player.PlayerAchievementsManager;
import nl.martijnmuijsers.minecraft.achievements.interfaceinventory.PlayerHighscoresInventory;
import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.util.collection.Pair;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventory;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.RunnableStaticButton;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public class HighscoresManager {
	
	private static HighscoresManager instance;
	public static HighscoresManager instance() {
		if (instance == null) {
			instance = new HighscoresManager();
		}
		return instance;
	}
	
	private static final long preprocessHighscoresInventoryInterval = 5*60*20;
	private static final boolean preprocessHighscoresInventoryLogToConsole = false;
	
	public static Logger logger;
	
	private HighscoresManager() {
		logger = new Logger(AchievementManager.logger, "Highscores");
		logger.info(Logger.initializingText);
		logger.info(Logger.schedulingTasksText);
		// Compute from time to time so as to prevent having to wait long the first time a player requests the highscores inventory
		new BukkitRunnable() {
			
			@Override
			public void run() {
				if (preprocessHighscoresInventoryLogToConsole) {
					logger.info("Simulating highscores inventory...");
				}
				long startTime = System.currentTimeMillis();
				// Simulate opening the highscores inventory this way (parameters are arbitrary, but set to avoid any obvious problems) to make sure all necessary preprocessing is done (it seems mostly the loading of the custom skins from the Mojang servers is slow to do for so many heads at once)
				PlayerHighscoresInventory simulatedInventory = new PlayerHighscoresInventory(null, InterfaceInventory.simulationUpperTitle, ExitButton.values()[0]);
				simulatedInventory.updateData();
				List<RunnableStaticButton> buttons = simulatedInventory.getButtons();
				Inventory fakeInventory = Bukkit.createInventory(null, 6*9);
				for (int i = 0; i < buttons.size(); i++) {
					fakeInventory.setItem(i, buttons.get(i).getItemStack());
				}
				fakeInventory.clear();
				long endTime = System.currentTimeMillis();
				if (preprocessHighscoresInventoryLogToConsole) {
					logger.info("Finished simulating highscores inventory (took " + (endTime-startTime) + " ms)");
				}
				/*getTopPlayers(PlayerHighscoresInventory.numberOfPlayers);
				PlayerUtils.loadLowerCaseToOriginalCasePlayerNameAndUUIDMap();
				PlayerCustomSkinManager.instance().getPlayerNameOfCustomSkinOrCached(PlayerIdentifier.getByUUID(UUID.fromString("0c17d615-c22f-3363-b9a4-e7b1e2561a74"))); // Dummy id: should be someone that has a custom skin so it forces the plugin to do the necessary preprocessing; currently using UUID of Martijn (assuming skin of Infima is set)*/
			}
			
		}.runTaskTimerAsynchronously(MartijnsAchievementsPlugin.instance(), 1, preprocessHighscoresInventoryInterval);
	}
	
	//TODO perhaps optimize this so it doesn't get computed every time!
	/**
	 * @param optionalIncludedPlayer If a player identifier is provided here, the highscores will be calculated to at least include this player: but only the regular amount will be returned if the given player does not appear in the highscores at all
	 */
	public List<PlayerIdentifier> getTopPlayers(int amount, Optional<PlayerIdentifier> optionalIncludedPlayer) {
		TreeSet<Pair<PlayerIdentifier, Integer>> topPlayers = new TreeSet<>(Pair.comparator(PlayerIdentifier::compareTo, (numberOfAchievements1, numberOfAchievements2) -> -Integer.compare(numberOfAchievements1, numberOfAchievements2), false));
		PlayerIdentifier mustIncludePlayer = null;
		if (optionalIncludedPlayer.isPresent()) {
			PlayerIdentifier includedPlayer = optionalIncludedPlayer.get();
			PlayerAchievementsList includedPlayerAchievementsList = PlayerAchievementsManager.instance().getAchievementsListOrNullIfNotExists(includedPlayer);
			if (includedPlayerAchievementsList != null) {
				if (!includedPlayer.isOp()) {
					int numberOfAchievements = includedPlayerAchievementsList.getNumberOfCompletedAchievements();
					topPlayers.add(new Pair<>(includedPlayer, numberOfAchievements));
					mustIncludePlayer = includedPlayer;
				}
			}
		}
		for (PlayerAchievementsList playerAchievementsList : PlayerAchievementsManager.instance().getAchievementsLists()) {
			PlayerIdentifier playerIdentifier = playerAchievementsList.getPlayerIdentifier();
			if (playerIdentifier.isOp()) {
				continue;
			}
			int numberOfAchievements = playerAchievementsList.getNumberOfCompletedAchievements();
			topPlayers.add(new Pair<>(playerIdentifier, numberOfAchievements));
			if (topPlayers.size() > amount && (mustIncludePlayer == null || !topPlayers.last().first().equals(mustIncludePlayer))) {
				topPlayers.pollLast();
			}
		}
		return topPlayers.stream().map(Pair::first).collect(Collectors.toList());
	}
	
	//TODO perhaps optimize this so it doesn't get computed every time!
	/**
	 * @param optionalIncludedPlayer If a player identifier is provided here, the highscores will be calculated to at least include this player: but only the regular amount will be returned if the given player does not appear in the highscores at all
	 * @return A sorted list of pairs, where each pair holds the player at that position, and the position the player has (starting with 1, will be equal for ties, so the progression of position could be 1 -> 2 -> 2 -> 4 etc.) 
	 */
	public List<Pair<PlayerIdentifier, Integer>> getTopPlayersWithPositionsFixedForTies(int amount, Optional<PlayerIdentifier> optionalIncludedPlayer) {
		List<PlayerIdentifier> topPlayersList = getTopPlayers(amount, optionalIncludedPlayer);
		List<Pair<PlayerIdentifier, Integer>> topPlayersWithPositions = new ArrayList<>(topPlayersList.size());
		for (int i = 0; i < topPlayersList.size(); i++) {
			PlayerIdentifier playerIdentifier = topPlayersList.get(i);
			if (i == 0) {
				topPlayersWithPositions.add(new Pair<>(playerIdentifier, 1));
				continue;
			}
			PlayerIdentifier previousPlayerIdentifier = topPlayersList.get(i - 1);
			int numberOfAchievements = PlayerAchievementsManager.instance().getAchievementsListOrNullIfNotExists(playerIdentifier).getNumberOfCompletedAchievements();
			int previousNumberOfAchievements = PlayerAchievementsManager.instance().getAchievementsListOrNullIfNotExists(previousPlayerIdentifier).getNumberOfCompletedAchievements();
			if (numberOfAchievements == previousNumberOfAchievements) {
				topPlayersWithPositions.add(new Pair<>(playerIdentifier, topPlayersWithPositions.get(i - 1).second()));
			} else {
				topPlayersWithPositions.add(new Pair<>(playerIdentifier, i + 1));
			}
		}
		return topPlayersWithPositions;
	}
	
}
