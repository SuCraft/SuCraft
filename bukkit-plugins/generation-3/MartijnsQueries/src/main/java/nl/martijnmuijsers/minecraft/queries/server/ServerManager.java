package nl.martijnmuijsers.minecraft.queries.server;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import nl.martijnmuijsers.minecraft.queries.main.MartijnsQueriesPlugin;
import nl.martijnmuijsers.minecraft.queries.query.AchievementsPlayerQueryManager;
import nl.martijnmuijsers.minecraft.queries.query.AchievementsTopQueryManager;
import nl.martijnmuijsers.minecraft.queries.query.NoQueryManager;
import nl.martijnmuijsers.minecraft.queries.query.ServerQueryManager;
import nl.martijnmuijsers.minecraft.queries.query.TestQueryManager;
import nl.martijnmuijsers.util.io.HTTPUtils;
import nl.martijnmuijsers.util.minecraft.log.Logger;

public final class ServerManager {
	
	private static ServerManager instance;
	public static ServerManager instance() {
		if (instance == null) {
			instance = new ServerManager();
		}
		return instance;
	}
	
	public static void main(String[] args) {
		ServerManager.instance().startHTTPServer();
	}
	
	public static boolean isInMinecraftServerInstance = false;
	
	public static final @NotNull String address = "0.0.0.0";
	public static final int port = 9001;
	
	public static final int threads = 2;
	
	public static final int secondsToWaitWhenStopping = 5;
	
	public static final long typicalResponseValidityTimeInMillis = 1000L * 5; // 5 seconds
	
	public static final boolean logGetRequests = false;
	public static final boolean logNonGetRequests = false;
	
	public static Logger logger;
	
	private ServerManager() {
		if (isInMinecraftServerInstance) {
			logger = new Logger(MartijnsQueriesPlugin.instance(), "HTTP server");
		} else {
			logger = new Logger(false, "HTTP server");
		}
	}
	
	private @Nullable HttpServer httpServer = null;
	
	public boolean startHTTPServer() {
		logger.info("Starting HTTP server...");
		try {
			httpServer = HttpServer.create(new InetSocketAddress(address, port), 0);
			httpServer.createContext("/", NoQueryManager.instance());
			if (isInMinecraftServerInstance) {
				httpServer.createContext("/api/server", ServerQueryManager.instance());
				httpServer.createContext("/api/achievements/top", AchievementsTopQueryManager.instance());
				httpServer.createContext("/api/achievements/player", AchievementsPlayerQueryManager.instance());
			}
			httpServer.createContext("/api/test", TestQueryManager.instance());
			@NotNull ExecutorService threadPool = Executors.newFixedThreadPool(threads, runnable -> {
				Thread thread = new Thread(runnable);
				thread.setPriority(2);
				return thread;
			});
			httpServer.setExecutor(threadPool);
			httpServer.start();
			logger.info("HTTP server started on " + httpServer.getAddress());
			return true;
		} catch (Exception e) {
			logger.warning("Exception occurred while starting HTTP server:");
			e.printStackTrace();
		}
		return false;
	}
	
	public boolean stopHTTPServer() {
		logger.info("Stopping HTTP server...");
		try {
			httpServer.stop(secondsToWaitWhenStopping);
			return true;
		} catch (Exception e) {
			logger.warning("Exception occurred while stopping HTTP server:");
			e.printStackTrace();
		}
		return false;
	}
	
	public static boolean logAndContinueOnlyIfMethodIsGet(HttpExchange exchange) throws IOException {
		if ("GET".equals(exchange.getRequestMethod())) {
			if (logGetRequests) {
				logger.info("Received GET request from " + exchange.getRemoteAddress() + ": " + exchange.getRequestURI());
			}
			return true;
		}
		if (logNonGetRequests) {
			logger.info("Received " + exchange.getRequestMethod() + " request from " + exchange.getRemoteAddress());
		}
		HTTPUtils.respondWithString(exchange, 501, "This service only supports GET requests.");
		return false;
	}
	
}
