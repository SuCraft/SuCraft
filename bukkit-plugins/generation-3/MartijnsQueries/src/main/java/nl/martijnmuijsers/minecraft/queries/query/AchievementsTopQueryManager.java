package nl.martijnmuijsers.minecraft.queries.query;

import java.io.IOException;
import java.util.Optional;

import org.jetbrains.annotations.Nullable;
import org.json.JSONArray;
import org.json.JSONObject;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import nl.martijnmuijsers.minecraft.achievements.achievement.HighscoresManager;
import nl.martijnmuijsers.minecraft.achievements.achievement.player.PlayerAchievementsList;
import nl.martijnmuijsers.minecraft.achievements.achievement.player.PlayerAchievementsManager;
import nl.martijnmuijsers.minecraft.queries.main.MartijnsQueriesPlugin;
import nl.martijnmuijsers.minecraft.queries.server.ServerManager;
import nl.martijnmuijsers.util.collection.Pair;
import nl.martijnmuijsers.util.io.HTTPUtils;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public class AchievementsTopQueryManager implements HttpHandler {
	
	private static AchievementsTopQueryManager instance;
	public static AchievementsTopQueryManager instance() {
		if (instance == null) {
			instance = new AchievementsTopQueryManager();
		}
		return instance;
	}
	
	public static final long responseValidityTimeInMillis = ServerManager.typicalResponseValidityTimeInMillis;
	
	public static final int numberOfPlayersInTop = 250;
	
	public static Logger logger;
	
	private AchievementsTopQueryManager() {
		logger = new Logger(MartijnsQueriesPlugin.instance(), "Achievements top query");
	}
	
	private @Nullable String lastResponse = null;
	private long lastResponseTimestamp = 0;
	
	@Override
	public void handle(HttpExchange exchange) throws IOException {
		if (ServerManager.logAndContinueOnlyIfMethodIsGet(exchange)) {
			if (lastResponse == null || lastResponseTimestamp + responseValidityTimeInMillis < System.currentTimeMillis()) {
				lastResponseTimestamp = System.currentTimeMillis();
				JSONArray responseJSON = new JSONArray();
				{
					for (Pair<PlayerIdentifier, Integer> playerAndPlace : HighscoresManager.instance().getTopPlayersWithPositionsFixedForTies(numberOfPlayersInTop, Optional.empty())) {
						JSONObject playerJSON = new JSONObject();
						{
							PlayerIdentifier playerIdentifier = playerAndPlace.first();
							playerJSON.put("name", playerIdentifier.getNameOrUUIDString(false));
							playerJSON.put("number_of_achievements", Optional.ofNullable(PlayerAchievementsManager.instance().getAchievementsListOrNullIfNotExists(playerIdentifier)).map(PlayerAchievementsList::getNumberOfCompletedAchievements).orElse(0));
							playerJSON.put("place", playerAndPlace.second());
						}
						responseJSON.put(playerJSON);
					}
				}
				lastResponse = responseJSON.toString(1);
			}
			HTTPUtils.respondWithString(exchange, 200, lastResponse);
		}
	}
	
}
