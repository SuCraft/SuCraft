package nl.martijnmuijsers.util.minecraft.string;

import java.io.IOException;
import java.util.Optional;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.json.JSONException;
import org.json.JSONObject;

import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.plugin.dependent.BasePluginDependent;

public class MinecraftLocaleManager extends BasePluginDependent {
	
	private static MinecraftLocaleManager instance;
	public static MinecraftLocaleManager instance() {
		if (instance == null) {
			instance = new MinecraftLocaleManager();
		}
		return instance;
	}
	
	final Logger logger;
	
	private MinecraftLocaleManager() {
		super();
		logger = new Logger(getBasePlugin(), "Minecraft locale");
	}
	
	private @Nullable Optional<JSONObject> json = null;
	
	public @Nullable JSONObject getJSON() {
		if (json == null) {
			try {
				json = Optional.of(new JSONObject(new String(getBasePlugin().getResource("en_us.json").readAllBytes())));
			} catch (JSONException | IOException e) {
				json = Optional.empty();
				logger.warning("An exception occured while opening the file containing the locale!");
				e.printStackTrace();
			}
		}
		return json.orElse(null);
	}
	
	public @Nullable String getString(@NotNull String key) {
		@SuppressWarnings("hiding")
		@Nullable JSONObject json = getJSON();
		if (json == null) {
			return null;
		}
		try {
			return json.getString(key);
		} catch (@SuppressWarnings("unused") JSONException e) {}
		return null;
	}
	
}
