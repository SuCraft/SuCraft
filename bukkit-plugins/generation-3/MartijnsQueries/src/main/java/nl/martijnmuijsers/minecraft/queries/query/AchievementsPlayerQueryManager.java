package nl.martijnmuijsers.minecraft.queries.query;

import java.io.IOException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;

import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.json.JSONArray;
import org.json.JSONObject;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import nl.martijnmuijsers.minecraft.achievements.achievement.Achievement;
import nl.martijnmuijsers.minecraft.achievements.achievement.player.PlayerAchievementsList;
import nl.martijnmuijsers.minecraft.achievements.achievement.player.PlayerAchievementsManager;
import nl.martijnmuijsers.minecraft.queries.main.MartijnsQueriesPlugin;
import nl.martijnmuijsers.minecraft.queries.server.ServerManager;
import nl.martijnmuijsers.util.collection.Pair;
import nl.martijnmuijsers.util.io.HTTPUtils;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.PlayerUtils;

public class AchievementsPlayerQueryManager implements HttpHandler {
	
	private static AchievementsPlayerQueryManager instance;
	public static AchievementsPlayerQueryManager instance() {
		if (instance == null) {
			instance = new AchievementsPlayerQueryManager();
		}
		return instance;
	}
	
	public static final long responseValidityTimeInMillis = ServerManager.typicalResponseValidityTimeInMillis;
	public static final long clearInvalidResponsesIntervalInTicks = 20L * 30; // 30 seconds
	
	public static Logger logger;
	
	private AchievementsPlayerQueryManager() {
		logger = new Logger(MartijnsQueriesPlugin.instance(), "Achievements player query");
		Bukkit.getScheduler().runTaskTimer(MartijnsQueriesPlugin.instance(), () -> {
			Iterator<Entry<String, Pair<String, Long>>> responseIterator = lastResponsePerLowerCasePlayerName.entrySet().iterator();
			while (responseIterator.hasNext()) {
				Entry<String, Pair<String, Long>> response = responseIterator.next();
				if (response.getValue().second() + responseValidityTimeInMillis < System.currentTimeMillis()) {
					responseIterator.remove();
				}
			}
		}, clearInvalidResponsesIntervalInTicks, clearInvalidResponsesIntervalInTicks);
	}
	
	private final @NotNull Map<String, Pair<String, Long>> lastResponsePerLowerCasePlayerName = new HashMap<>();
	
	@Override
	public void handle(HttpExchange exchange) throws IOException {
		if (ServerManager.logAndContinueOnlyIfMethodIsGet(exchange)) {
			Map<String, String> arguments = HTTPUtils.parseQueryString(exchange.getRequestURI().getQuery(), true);
			@Nullable String playerName = arguments.get("name");
			@NotNull String lookupResponsePlayerName = playerName == null ? "" : playerName.toLowerCase();
			@Nullable Pair<String, Long> lastResponse = lastResponsePerLowerCasePlayerName.get(lookupResponsePlayerName);
			if (lastResponse == null || lastResponse.second() + responseValidityTimeInMillis < System.currentTimeMillis()) {
				@Nullable PlayerIdentifier foundPlayerIdentifier = null;
				if (playerName != null) {
					if (PlayerUtils.isPlayerNameLegal(playerName)) {
						foundPlayerIdentifier = PlayerIdentifier.getByCaseInsensitiveName(playerName, false).orElse(null);
					}
				}
				JSONObject responseJSON = new JSONObject();
				{
					if (foundPlayerIdentifier == null) {
						responseJSON.put("player_exists", false);
					} else {
						responseJSON.put("player_exists", true);
						responseJSON.put("player_name", foundPlayerIdentifier.getName(true).orElse(playerName));
						JSONArray achievementsListJSON = new JSONArray();
						{
							@Nullable PlayerAchievementsList achievementsList = PlayerAchievementsManager.instance().getAchievementsListOrNullIfNotExists(foundPlayerIdentifier);
							if (achievementsList != null) {
								for (Achievement achievement : achievementsList.getCompletedAchievements()) {
									achievementsListJSON.put(achievement.getName());
								}
							}
						}
						responseJSON.put("achievements", achievementsListJSON);
					}
				}
				lastResponse = new Pair<>(responseJSON.toString(1), System.currentTimeMillis());
			}
			HTTPUtils.respondWithString(exchange, 200, lastResponse.first());
		}
	}
	
}
