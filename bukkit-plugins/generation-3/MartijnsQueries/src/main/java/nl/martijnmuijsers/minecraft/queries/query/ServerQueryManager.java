package nl.martijnmuijsers.minecraft.queries.query;

import java.io.IOException;

import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.json.JSONObject;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import nl.martijnmuijsers.minecraft.queries.main.MartijnsQueriesPlugin;
import nl.martijnmuijsers.minecraft.queries.server.ServerManager;
import nl.martijnmuijsers.util.io.HTTPUtils;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerUtils;

public class ServerQueryManager implements HttpHandler {
	
	private static ServerQueryManager instance;
	public static ServerQueryManager instance() {
		if (instance == null) {
			instance = new ServerQueryManager();
		}
		return instance;
	}
	
	public static final long responseValidityTimeInMillis = ServerManager.typicalResponseValidityTimeInMillis;
	
	public static final @NotNull String @NotNull [] tpsNames = {"1m", "5m", "15m"};
	
	public static Logger logger;
	
	private ServerQueryManager() {
		logger = new Logger(MartijnsQueriesPlugin.instance(), "Server query");
	}
	
	private @Nullable String lastResponse = null;
	private long lastResponseTimestamp = 0;
	
	@Override
	public void handle(HttpExchange exchange) throws IOException {
		if (ServerManager.logAndContinueOnlyIfMethodIsGet(exchange)) {
			if (lastResponse == null || lastResponseTimestamp + responseValidityTimeInMillis < System.currentTimeMillis()) {
				lastResponseTimestamp = System.currentTimeMillis();
				JSONObject responseJSON = new JSONObject();
				JSONObject tpsJSON = new JSONObject();
				{
					double[] tps = Bukkit.getTPS();
					for (int tpsI = 0; tpsI < tps.length && tpsI < tpsNames.length; tpsI++) {
						tpsJSON.put(tpsNames[tpsI], formatTPS(Math.min(20, Math.max(0, tps[tpsI]))));
					}
				}
				responseJSON.put("tps", tpsJSON);
				responseJSON.put("name", "SuCraft");
				@SuppressWarnings("deprecation")
				@NotNull String motd = Bukkit.getMotd();
				responseJSON.put("motd", motd);
				responseJSON.put("ip", "sucraft.org");
				responseJSON.put("port", Bukkit.getPort());
				responseJSON.put("minecraft_version", Bukkit.getMinecraftVersion()); // Returns something like: 1.17.1
				responseJSON.put("software_name", Bukkit.getName()); // Returns something like: Paper
				//responseJSON.put("software_version", Bukkit.getVersion()); // Returns something like: git-Paper-"41b8c75" (MC: 1.17.1)
				responseJSON.put("bukkit_version", Bukkit.getBukkitVersion()); // Returns something like: 1.17.1-R0.1-SNAPSHOT
				JSONObject playersJSON = new JSONObject();
				{
					playersJSON.put("number_online", Bukkit.getOnlinePlayers().size());
					JSONObject uniqueJSON = new JSONObject();
					{
						uniqueJSON.put("24h", PlayerUtils.getNumberOfUniquePlayersThatJoinedInTheLast24Hours());
					}
					playersJSON.put("number_unique", uniqueJSON);
				}
				responseJSON.put("players", playersJSON);
				lastResponse = responseJSON.toString(1);
			}
			HTTPUtils.respondWithString(exchange, lastResponse);
		}
	}
	
	public static float formatTPS(double tps) {
		return Math.round(((float) tps) * 100f) / 100f;
	}
	
}
