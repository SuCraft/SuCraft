package nl.martijnmuijsers.minecraft.achievements.achievement;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.scheduler.BukkitRunnable;

import lombok.AccessLevel;
import lombok.Getter;
import nl.martijnmuijsers.minecraft.achievements.event.achievement.PlayerAchievementCompleteAnnouncementEvent;
import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.minecraft.achievements.player.PlayerJoinTimeManager;
import nl.martijnmuijsers.util.minecraft.bukkit.SchedulerUtils;
import nl.martijnmuijsers.util.minecraft.event.BeforePlayerJoinOrPresentAtPluginEnableEvent;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public class AchievementCompleteAnnouncementManager implements Listener {

	private static AchievementCompleteAnnouncementManager instance;
	public static AchievementCompleteAnnouncementManager instance() {
		if (instance == null) {
			instance = new AchievementCompleteAnnouncementManager();
		}
		return instance;
	}

	public static final int announcementFadeIn = 10;
	public static final int announcementStay = 90;
	public static final int announcementFadeOut = 25;
	public static final long announcementDelay = announcementFadeIn+announcementStay+announcementFadeOut+5;
	public static final long minimumJoinedServerTicksBeforeAnnouncements = (120-2)*20;
	public static final long minimumOnlineTicksBeforeAnnouncements = (10-2)*20;
	public static final long[] retryTickDelaysAfterAddingAnnouncement = {1, 20};

	public static final ChatColor completedChatNameColor = ChatColor.GREEN;
	public static final ChatColor notCompletedChatNameColor = ChatColor.RED;
	public static final String completedChatNamePrefix = "" + completedChatNameColor;
	public static final String notCompletedChatNamePrefix = "" + notCompletedChatNameColor;

	public static Logger logger;

	@Getter(AccessLevel.PROTECTED)
	private Map<PlayerIdentifier, LinkedList<Achievement>> scheduledAnnouncements = new HashMap<>();
	//private Set<PlayerIdentifier> isAnnouncingPlayerIds = new HashSet<>();
	private Map<PlayerIdentifier, Long> lastAnnouncementTimesAsMillisSinceUnixEpoch = new HashMap<>();

	private AchievementCompleteAnnouncementManager() {
		logger = new Logger(AchievementManager.logger, "Achievement-complete announcements");
		logger.info(Logger.initializingText);
		logger.info(Logger.registeringEventsText);
		MartijnsAchievementsPlugin.instance().registerEvents(this);
		logger.info(Logger.schedulingTasksText);
		new BukkitRunnable() {

			@Override
			public void run() {
				for (Player player : Bukkit.getOnlinePlayers()) {
					PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(player);
					if (getScheduledAnnouncements().containsKey(playerIdentifier)) {
						announceOneAnnouncementIfNotAlreadyAnnouncing(player);
					}
				}
			}

		}.runTaskTimer(MartijnsAchievementsPlugin.instance(), announcementDelay, announcementDelay);
	}

	public void addAnnouncement(Player player, Achievement achievement) {
		PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(player);
		LinkedList<Achievement> scheduledAnnouncementsForPlayer = scheduledAnnouncements.get(playerIdentifier);
		if (scheduledAnnouncementsForPlayer == null) {
			scheduledAnnouncementsForPlayer = new LinkedList<>();
			scheduledAnnouncements.put(playerIdentifier, scheduledAnnouncementsForPlayer);
		}
		scheduledAnnouncementsForPlayer.addLast(achievement);
		announceOneAnnouncementIfNotAlreadyAnnouncing(player);
		for (long retryTickDelay : retryTickDelaysAfterAddingAnnouncement) {
			SchedulerUtils.runLaterForPlayerIfStillOnline(MartijnsAchievementsPlugin.instance(), player, onlinePlayer -> {
				announceOneAnnouncementIfNotAlreadyAnnouncing(onlinePlayer);
			}, retryTickDelay);
		}
	}

	public void announceOneAnnouncementIfNotAlreadyAnnouncing(Player player) {

		PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(player);

		//long currentMainWorldFullTimeTicks = Bukkit.getWorlds().get(0).getFullTime();
		Long lastAnnouncementTime = lastAnnouncementTimesAsMillisSinceUnixEpoch.get(playerIdentifier);
		if (lastAnnouncementTime != null && lastAnnouncementTime+announcementDelay*1000/20 > System.currentTimeMillis()) {
			return;
		}

		long maxOnlineTicks = PlayerJoinTimeManager.instance().getPlayerMaxOnlineTicks(player);
		if (maxOnlineTicks < minimumOnlineTicksBeforeAnnouncements) {
			return;
		}

		long firstPlayedTime = player.getFirstPlayed();
		if (firstPlayedTime == 0 || System.currentTimeMillis()-firstPlayedTime < minimumJoinedServerTicksBeforeAnnouncements*1000/20) {
			return;
		}

		LinkedList<Achievement> scheduledAnnouncementsForPlayer = scheduledAnnouncements.get(playerIdentifier);
		if (scheduledAnnouncementsForPlayer != null) {

			Achievement achievement = scheduledAnnouncementsForPlayer.pollFirst();

            if (achievement != null) {
                // Announce the announcement
                PlayerAchievementCompleteAnnouncementEvent event = new PlayerAchievementCompleteAnnouncementEvent(player, achievement);
                Bukkit.getPluginManager().callEvent(event);
                lastAnnouncementTimesAsMillisSinceUnixEpoch.put(playerIdentifier, System.currentTimeMillis());
                String consoleAnnouncement = player.getName() + " just completed the achievement '" + achievement.getName() + "' (id: '" + achievement.getId() + "')";
                if (!event.isCancelled()) {
                    logger.info("Announcing: " + consoleAnnouncement);
                    achievement.broadcastCompletedInChat(player);
                    achievement.sendTitle(player);
                    achievement.displayToast(player);
                    achievement.startFireworks(player);
                } else {
                    logger.info("The following announcement was planned but cancelled: " + consoleAnnouncement);
                }

                // Schedule the next announcement
                try {
                    SchedulerUtils.runLaterForPlayerIfStillOnline(MartijnsAchievementsPlugin.instance(), player, this::announceOneAnnouncementIfNotAlreadyAnnouncing, announcementDelay + 5);
                } catch (Exception e) {
                    logger.warning("Exception while scheduling an achievement complete announcement for player '" + player.getName() + "':");
                    e.printStackTrace();
                }
            }

			if (scheduledAnnouncementsForPlayer.isEmpty()) {
				scheduledAnnouncements.remove(playerIdentifier);
			}

		}

	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerJoin(BeforePlayerJoinOrPresentAtPluginEnableEvent event) {
		if (event.getPlugin().equals(MartijnsAchievementsPlugin.instance())) {
			Player player = event.getPlayer();
			PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(player);
			SchedulerUtils.runSyncIfEnabledAndNotDisabling(MartijnsAchievementsPlugin.instance(), "announce_ach_post_join", false, playerIdentifier, this::announceOneAnnouncementIfNotAlreadyAnnouncing, 1);
			SchedulerUtils.runSyncIfEnabledAndNotDisabling(MartijnsAchievementsPlugin.instance(), "announce_ach_post_minimum_joined_server", false, playerIdentifier, this::announceOneAnnouncementIfNotAlreadyAnnouncing, minimumJoinedServerTicksBeforeAnnouncements+2);
			SchedulerUtils.runSyncIfEnabledAndNotDisabling(MartijnsAchievementsPlugin.instance(), "announce_ach_post_minimum_online", false, playerIdentifier, this::announceOneAnnouncementIfNotAlreadyAnnouncing, minimumOnlineTicksBeforeAnnouncements+2);
			SchedulerUtils.runSyncIfEnabledAndNotDisabling(MartijnsAchievementsPlugin.instance(), "announce_ach_post_announcement_delay", false, playerIdentifier, this::announceOneAnnouncementIfNotAlreadyAnnouncing, announcementDelay+2);
		}
	}

}
