package nl.martijnmuijsers.util.minecraft.player.skin;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.bukkit.Bukkit;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.jetbrains.annotations.NotNull;

import nl.martijnmuijsers.util.collection.Pair;
import nl.martijnmuijsers.util.io.FileUtils;
import nl.martijnmuijsers.util.minecraft.item.ItemStackBuilder;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.plugin.TypicalPlugin;

public class PlayerCustomSkinManagerBeforeUsingSkinsRestorer {

	// private static PlayerCustomSkinManagerBeforeUsingSkinsRestorer instance;
	// @SuppressWarnings("unused")
	// public static PlayerCustomSkinManagerBeforeUsingSkinsRestorer instance() {
	// 	if (instance == null) {
	// 		new PlayerCustomSkinManagerBeforeUsingSkinsRestorer();
	// 	}
	// 	return instance;
	// }
	//
	// private static final long maxCacheMillis = 5L*60*1000;
	//
	// public static Logger logger;
	//
	// private PlayerCustomSkinManagerBeforeUsingSkinsRestorer() {
	// 	instance = this;
	// 	logger = new Logger(false, "Utils / Player custom skins");
	// 	logger.info(Logger.initializingText);
	// }
	//
	// private final Map<PlayerIdentifier, Pair<Optional<String>, Long>> cachedCustomSkinPlayerNames = new HashMap<>();
	//
	// public @NotNull Optional<String> getPlayerNameOfCustomSkinOrCached(PlayerIdentifier playerIdentifier) {
	// 	Pair<Optional<String>, Long> cachedCustomSkinPlayerName = cachedCustomSkinPlayerNames.get(playerIdentifier);
	// 	if (cachedCustomSkinPlayerName != null) {
	// 		if (System.currentTimeMillis()-cachedCustomSkinPlayerName.second() <= maxCacheMillis) {
	// 			return cachedCustomSkinPlayerName.first();
	// 		}
	// 	}
	// 	Optional<String> playerName = determinePlayerNameOfCustomSkin(playerIdentifier);
	// 	cachedCustomSkinPlayerNames.put(playerIdentifier, new Pair<>(playerName, System.currentTimeMillis()));
	// 	return playerName;
	// }
	//
	// @SuppressWarnings("static-method")
	// private Optional<String> determinePlayerNameOfCustomSkin(PlayerIdentifier playerIdentifier) {
	// 	Optional<String> optionalOfflinePlayerName = playerIdentifier.getName(false);
	// 	if (optionalOfflinePlayerName.isEmpty()) {
	// 		return Optional.empty();
	// 	}
	// 	String offlinePlayerName = optionalOfflinePlayerName.get();
	// 	File customSkinFile = new File("plugins/SkinsRestorer/Players/" + offlinePlayerName.toLowerCase() + ".player");
	// 	if (customSkinFile.exists()) {
	// 		try {
	// 			return Optional.of(FileUtils.readFileToString(customSkinFile).trim());
	// 		} catch (@SuppressWarnings("unused") IOException e) {}
	// 	}
	// 	return Optional.empty();
	// }
	//
	// private boolean isPlayerHeadPreprocessingStarted = false;
	// private static final long playerHeadPreprocessingInterval = 5*60*20;
	// private static final boolean preprocessPlayerHeadsLogToConsole = false;
	//
	// public void startPlayerHeadPreprocessing(TypicalPlugin plugin) {
	// 	if (isPlayerHeadPreprocessingStarted) {
	// 		return;
	// 	}
	// 	isPlayerHeadPreprocessingStarted = true;
	// 	new BukkitRunnable() {
	//
	// 		@Override
	// 		public void run() {
	// 			if (preprocessPlayerHeadsLogToConsole) {
	// 				logger.info("Simulating player heads...");
	// 			}
	// 			long startTime = System.currentTimeMillis();
	// 			Set<PlayerIdentifier> playerIdentifiersToSimulate = new HashSet<>();
	// 			for (Plugin existingPlugin : Bukkit.getPluginManager().getPlugins()) {
	// 				if (existingPlugin instanceof TypicalPlugin) {
	// 					TypicalPlugin typicalPlugin = (TypicalPlugin) existingPlugin;
	// 					if (typicalPlugin.usesPlayerHeadProcessing()) {
	// 						playerIdentifiersToSimulate.addAll(typicalPlugin.getPlayerHeadsToPreprocess());
	// 					}
	// 				}
	// 			}
	// 			List<PlayerIdentifier> playerIdentifiersToSimulateList = new ArrayList<>(playerIdentifiersToSimulate);
	// 			for (int i = 0; i < playerIdentifiersToSimulate.size(); i += 6*9) {
	// 				Inventory fakeInventory = Bukkit.createInventory(null, 6*9);
	// 				for (int j = i; j < i + 6*9 && j < playerIdentifiersToSimulate.size(); j++) {
	// 					ItemStack itemStack = ItemStackBuilder.create(playerIdentifiersToSimulateList.get(j).getHeadItemStack()).build();
	// 					itemStack = ItemStackBuilder.createTypicalForInterfaceInventory(itemStack).build();
	// 					itemStack = ItemStackBuilder.create(itemStack).setUnusablePersistentData().build();
	// 					fakeInventory.setItem(j - i, itemStack);
	// 				}
	// 				fakeInventory.getContents();
	// 				fakeInventory.clear();
	// 			}
	// 			long endTime = System.currentTimeMillis();
	// 			if (preprocessPlayerHeadsLogToConsole) {
	// 				logger.info("Finished simulating " + playerIdentifiersToSimulateList.size() + " player heads (took " + (endTime-startTime) + " ms)");
	// 			}
	// 		}
	//
	// 	}.runTaskTimerAsynchronously(plugin, 5, playerHeadPreprocessingInterval);
	// }

}
