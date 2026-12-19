package nl.martijnmuijsers.minecraft.chat.auth;

import java.util.Optional;

import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

// import fr.xephi.authme.api.v3.AuthMeApi;
import nl.martijnmuijsers.minecraft.chat.main.MartijnsChatPlugin;
import nl.martijnmuijsers.util.minecraft.log.Logger;

public class AuthManager {

	private static AuthManager instance;
	public static AuthManager instance() {
		if (instance == null) {
			instance = new AuthManager();
		}
		return instance;
	}

	final Logger logger;

	private AuthManager() {
		logger = new Logger(MartijnsChatPlugin.instance(), "Authentication");
		logger.info(Logger.initializingText);
	}

	/**
	 * @return an empty optional if the status cannot be determined
	 */
	public @NotNull Optional<Boolean> isRegistered(Player player) {
        return Optional.of(true);
		// try {
		// 	AuthMeApi authApi = AuthMeApi.getInstance();
		// 	if (authApi != null) {
		// 		return Optional.of(authApi.isRegistered(player.getName()));
		// 	}
		// } catch (@SuppressWarnings("unused") Exception e) {}
		// return Optional.empty();
	}

	/**
	 * @return an empty optional if the status cannot be determined
	 */
	public @NotNull Optional<Boolean> isLoggedIn(Player player) {
        return Optional.of(true);
		// try {
		// 	AuthMeApi authApi = AuthMeApi.getInstance();
		// 	if (authApi != null) {
		// 		return Optional.of(authApi.isAuthenticated(player));
		// 	}
		// } catch (@SuppressWarnings("unused") Exception e) {}
		// return Optional.empty();
	}

}
