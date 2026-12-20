package nl.martijnmuijsers.minecraft.queries.query;

import java.io.IOException;

import org.jetbrains.annotations.NotNull;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import nl.martijnmuijsers.minecraft.queries.main.MartijnsQueriesPlugin;
import nl.martijnmuijsers.minecraft.queries.server.ServerManager;
import nl.martijnmuijsers.util.io.HTTPUtils;
import nl.martijnmuijsers.util.minecraft.log.Logger;

public class NoQueryManager implements HttpHandler {
	
	private static NoQueryManager instance;
	public static NoQueryManager instance() {
		if (instance == null) {
			instance = new NoQueryManager();
		}
		return instance;
	}
	
	public static final @NotNull String infoFileResourcePath = "info.html";
	
	public static Logger logger;
	
	private NoQueryManager() {
		logger = new Logger(false, "Empty query (information page)");
	}
	
	@Override
	public void handle(HttpExchange exchange) throws IOException {
		if (ServerManager.logAndContinueOnlyIfMethodIsGet(exchange)) {
			HTTPUtils.respondWithStream(exchange, MartijnsQueriesPlugin.instance().getResource(infoFileResourcePath));
		}
	}
	
}
