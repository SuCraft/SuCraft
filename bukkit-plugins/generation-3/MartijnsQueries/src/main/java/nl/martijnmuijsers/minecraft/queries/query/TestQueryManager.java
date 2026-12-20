package nl.martijnmuijsers.minecraft.queries.query;

import java.io.IOException;
import java.util.Optional;

import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONObject;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import nl.martijnmuijsers.minecraft.queries.server.ServerManager;
import nl.martijnmuijsers.util.io.HTTPUtils;
import nl.martijnmuijsers.util.minecraft.log.Logger;

public class TestQueryManager implements HttpHandler {
	
	private static TestQueryManager instance;
	public static TestQueryManager instance() {
		if (instance == null) {
			instance = new TestQueryManager();
		}
		return instance;
	}
	
	public static final boolean addAchievementsTop = false;
	public static final boolean addAchievementsPlayerSaigai = true;
	
	public static final @NotNull String response;
	static {
		JSONObject responseJSON = new JSONObject();
		responseJSON.put("description", "Hey! You found the test!");
		// test achievements top format (THIS IS AN OLD FORMAT FOR THE TEST - DOES NOT MATCH ACTUAL FORMAT)
		if (addAchievementsTop) {
			JSONArray achievementsTopJSON = new JSONArray();
			{
				JSONObject firstPlaceJSON = new JSONObject();
				{
					firstPlaceJSON.put("place", 1);
					firstPlaceJSON.put("name", "Saigai");
					firstPlaceJSON.put("number_of_achievements", 348);
				}
				achievementsTopJSON.put(firstPlaceJSON);
			}
			responseJSON.put("achievements_top", achievementsTopJSON);
		}
		// test achievements players format (THIS IS AN OLD FORMAT FOR THE TEST - DOES NOT MATCH ACTUAL FORMAT)
		if (addAchievementsPlayerSaigai) {
			JSONObject achievementsForPlayerJSON = new JSONObject();
			{
				achievementsForPlayerJSON.put("player_exists", true);
				achievementsForPlayerJSON.put("player_name", "Saigai");
				JSONArray achievementsListJSON = new JSONArray();
				{
					achievementsListJSON.put("Beacon of Divinity");
					achievementsListJSON.put("Experience in Everything");
					achievementsListJSON.put("Click Me");
				}
				achievementsForPlayerJSON.put("achievements", achievementsListJSON);
			}
			responseJSON.put("achievements_for_player", achievementsForPlayerJSON);
		}
		response = Optional.ofNullable(responseJSON.toString(1)).orElse("{}");
	}
	
	public static Logger logger;
	
	private TestQueryManager() {
		logger = new Logger(false, "Test query");
	}
	
	@Override
	public void handle(HttpExchange exchange) throws IOException {
		if (ServerManager.logAndContinueOnlyIfMethodIsGet(exchange)) {
			HTTPUtils.respondWithString(exchange, response);
		}
	}
	
}
