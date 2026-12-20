package nl.martijnmuijsers.minecraft.achievements.achievement;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.io.SequenceInputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.bukkit.entity.Player;
import org.bukkit.event.Listener;

import lombok.Getter;
import nl.martijnmuijsers.minecraft.achievements.achievement.player.PlayerAchievementsManager;
import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.util.collection.Pair;
import nl.martijnmuijsers.util.collection.SupplierEnumeration;
import nl.martijnmuijsers.util.exception.ParseException;
import nl.martijnmuijsers.util.io.yaml.YAMLParser;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public class AchievementManager implements Listener {
	
	private static AchievementManager instance;
	public static AchievementManager instance() {
		if (instance == null) {
			instance = new AchievementManager();
		}
		return instance;
	}
	
	public static final String secretDescriptionDescription = "The requirements for this achievement are secret";
	public static final String missingDescriptionDescription = "This achievement has no description";
	
	//public static final boolean shouldAlwaysUseCompletedInventoryGUIDefaultBaseItemStack = false;
	//public static final ItemStack completedInventoryGUIDefaultBaseItemStack = new ItemStack(CreateResourcePackImages.completeBaseMaterial);//new ItemStack(Material.LIME_CONCRETE);
	//public static final boolean shouldAlwaysUseNotCompletedInventoryGUIDefaultBaseItemStack = true;
	//public static final ItemStack notCompletedInventoryGUIDefaultBaseItemStack = new ItemStack(CreateResourcePackImages.incompleteBaseMaterial);//new ItemStack(Material.RED_CONCRETE);
	
//	public static final String checkMarkPrefixTicked = "\u2611 ";
//	public static final String checkMarkPrefixUnticked = "\u2610 ";
	
	private static final long preprocessAchievementsInventoryInterval = 5*60*20;
	private static final boolean preprocessAchievementsInventoryLogToConsole = false;
	
	public static Logger logger;
	
	@Getter
	private List<Achievement> achievements;
	private Map<String, Achievement> achievementsById;
	private Map<String, Achievement> achievementsByNormalizedId;
	private Map<String, Achievement> achievementsByNormalizedName;
	private Map<AchievementDifficulty, List<Achievement>> achievementsPerDifficulty;
	
	private AchievementManager() {
		logger = new Logger(MartijnsAchievementsPlugin.instance(), "Achievements");
		logger.info(Logger.initializingText);
		logger.info(Logger.creatingManagersText);
		AchievementCompleteAnnouncementManager.instance();
		PlayerAchievementsManager.instance();
		HighscoresManager.instance();
		logger.info(Logger.registeringEventsText);
		MartijnsAchievementsPlugin.instance().registerEvents(this);
		logger.info(Logger.schedulingTasksText);
		// Compute from time to time so as to prevent having to wait long the first time a player requests the achievements inventory
		// Update ^ This is no longer necessary since RunnableMainCreateResourcePackImages was replaced by ResourcePackInformation, which doesn't really do much pre-processing
//		new BukkitRunnable() {
//			
//			@Override
//			public void run() {
//				if (preprocessAchievementsInventoryLogToConsole) {
//					logger.info("Preprocessing custom model data...");
//				}
//				long startTime = System.currentTimeMillis();
//				// The descriptor used (empty string) is arbitrary, but set to avoid any obvious problems
//				// This will cause the necessary preprocessing to be done
//				ResourcePackInformation.instance().getCustomModelDataForDescriptor("");
//				long endTime = System.currentTimeMillis();
//				if (preprocessAchievementsInventoryLogToConsole) {
//					logger.info("Finished preprocessing custom model data (took " + (endTime-startTime) + " ms)");
//				}
//			}
//			
//		}.runTaskTimerAsynchronously(MartijnsAchievementsPlugin.instance(), 1, preprocessAchievementsInventoryInterval);
	}
	
	public static InputStream getAchievementsConfigurationInputStream() {
		return getAchievementsConfigurationInputStream(null);
	}
	
	public static InputStream getAchievementsConfigurationInputStream(String providedPathToPluginDataFolder) {
		String pathToPluginDataFolder = providedPathToPluginDataFolder;
		if (pathToPluginDataFolder == null) {
			File dataFolder = MartijnsAchievementsPlugin.instance().getDataFolder();
			pathToPluginDataFolder = dataFolder.getPath();
		}
		File achievementsConfigurationFolder = new File(pathToPluginDataFolder+"/configuration/achievements");
		achievementsConfigurationFolder.mkdirs();
		List<Pair<String, Long>> filenames = new ArrayList<>();
		for (File file : achievementsConfigurationFolder.listFiles()) {
			if (file.isFile()) {
				String filename = file.getName();
				if (filename.toLowerCase().endsWith(".yml")) {
					int underscoreIndex = filename.indexOf('_');
					if (underscoreIndex != -1) {
						if (underscoreIndex > 0) {
							String numberString = filename.substring(0, underscoreIndex);
							try {
								long number = Long.parseLong(numberString);
								filenames.add(new Pair<>(filename, number));
							} catch (@SuppressWarnings("unused") NumberFormatException e) {
								logger.warning("There is a file with a filename that starts with a non-number string before the underscore ('_') in the achievements configuration folder ('" + achievementsConfigurationFolder.getPath() + "'): '" + filename + "'");
							}
						} else {
							logger.warning("There is a file with a filename that starts with an underscore ('_') in the achievements configuration folder ('" + achievementsConfigurationFolder.getPath() + "'): '" + filename + "'");
						}
					} else {
						logger.warning("There is a file with a filename that does not contain an underscore ('_') in the achievements configuration folder ('" + achievementsConfigurationFolder.getPath() + "'): '" + filename + "'");
					}
				} else {
					logger.warning("There is a file with a filename that does not end in .yml in the achievements configuration folder ('" + achievementsConfigurationFolder.getPath() + "'): '" + filename + "'");
				}
			}
		}
		Collections.sort(filenames, Pair.naturalOrderComparator(false));
		Stream<Supplier<InputStream>> inputStreamSuppliersStream = filenames.stream().map(Pair::first).map(filename -> achievementsConfigurationFolder.getPath() + "/" + filename).map(path -> () -> {
			try {
				return new FileInputStream(path);
			} catch (FileNotFoundException e) {
				e.printStackTrace();
			}
			return null;
		});
		List<Supplier<InputStream>> inputStreamSuppliers = inputStreamSuppliersStream.collect(Collectors.toList());
		return new SequenceInputStream(new SupplierEnumeration<>(inputStreamSuppliers));
	}
	
	public Optional<Achievement> getAchievementById(String id) {
		return Optional.ofNullable(achievementsById.get(id));
	}
	
	public List<Achievement> getAchievementsWithDifficulty(AchievementDifficulty difficulty) {
		return achievementsPerDifficulty.get(difficulty);
	}
	
	public List<Achievement> getAchievementsVisibleInList(PlayerIdentifier playerIdentifier) {
		return achievements.stream().filter(achievement -> achievement.getVisibility().allowsToSeeInList() || Optional.ofNullable(PlayerAchievementsManager.instance().getAchievementsListOrNullIfNotExists(playerIdentifier)).map(list -> list.hasCompleted(achievement)).orElse(false)).collect(Collectors.toList());
	}
	
	public List<Achievement> getAchievementsVisibleInList(Player player) {
		return getAchievementsVisibleInList(PlayerIdentifier.getByPlayer(player));
	}
	
	public List<Achievement> getAchievementsVisibleInCommandCompletion(PlayerIdentifier playerIdentifier) {
		return achievements.stream().filter(achievement -> achievement.getVisibility().allowsToSeeInCommandCompletion() || Optional.ofNullable(PlayerAchievementsManager.instance().getAchievementsListOrNullIfNotExists(playerIdentifier)).map(list -> list.hasCompleted(achievement)).orElse(false)).collect(Collectors.toList());
	}
	
	public List<Achievement> getAchievementsVisibleInCommandCompletion(Player player) {
		return getAchievementsVisibleInList(PlayerIdentifier.getByPlayer(player));
	}
	
	public Optional<Achievement> getAchievementByGivenArguments(String... arguments) {
		return getAchievementByGivenString(String.join(" ", arguments));
	}
	
	public Optional<Achievement> getAchievementByGivenString(String givenString) {
		String normalizedAlias = normalizeAchievementAlias(givenString);
		Optional<Achievement> byName = Optional.ofNullable(achievementsByNormalizedName.get(normalizedAlias));
		if (byName.isPresent()) {
			return byName;
		}
		Optional<Achievement> byId = Optional.ofNullable(achievementsByNormalizedId.get(normalizedAlias));
		return byId;
	}
	
	public static String normalizeAchievementAlias(String alias) {
		return alias.toLowerCase().replaceAll("[\\_\\- \\:\\/\\.\\:\\!\\?\\<\\>\\,\\~\\(\\)\\@\\*\\+\\|]", "");
	}
	
	public void loadFromConfiguration() {
		logger.info(Logger.readingFromConfigurationText);
		try {
			achievements = AchievementParser.instance().parseAchievementsFromFileNode(YAMLParser.parse(getAchievementsConfigurationInputStream()));
		} catch (ParseException e) {
			logger.severe("Exception while loading achievements:");
			e.printStackTrace();
		}
		Collections.sort(achievements);
		achievementsById = achievements.stream().collect(Collectors.toMap(Achievement::getId, Function.identity()));
		achievementsByNormalizedId = achievements.stream().collect(Collectors.toMap(achievement -> normalizeAchievementAlias(achievement.getId()), Function.identity()));
		achievementsByNormalizedName = achievements.stream().collect(Collectors.toMap(achievement -> normalizeAchievementAlias(achievement.getName()), Function.identity()));
		achievementsPerDifficulty = Arrays.stream(AchievementDifficulty.values()).collect(Collectors.toMap(Function.identity(), difficulty -> new ArrayList<>()));
		achievements.stream().forEach(achievement -> achievementsPerDifficulty.get(achievement.getDifficulty()).add(achievement));
	}
	
}
