package nl.martijnmuijsers.minecraft.timeandweather.command;

import net.kyori.adventure.text.JoinConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import nl.martijnmuijsers.minecraft.timeandweather.main.MartijnsTimeAndWeatherPlugin;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.string.MinecraftStringUtils;

public class HintCommandAfterChatManager implements Listener {

	//TODO day/night/sleep + set/pls/plz/please/skip/make/toggle

	private static HintCommandAfterChatManager instance;
	public static HintCommandAfterChatManager instance() {
		if (instance == null) {
			instance = new HintCommandAfterChatManager();
		}
		return instance;
	}

	final Logger logger;

	private HintCommandAfterChatManager() {
		logger = new Logger(MartijnsTimeAndWeatherPlugin.instance(), "Hint command after chat");
		logger.info(Logger.initializingText);
		logger.info("Registering events...");
		MartijnsTimeAndWeatherPlugin.instance().registerEvents(this);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onAsyncChat(AsyncChatEvent event) {
		Player player = event.getPlayer();
		String messageString = MinecraftStringUtils.getComponentString(event.message()).toLowerCase();
		if ((messageString.contains("day") || messageString.contains("night") || messageString.contains("sleep")) && (messageString.contains("pls") || messageString.contains("plz") || messageString.contains("please") || messageString.contains("pleas") || messageString.contains("set") || messageString.contains("make") || messageString.contains("change") || messageString.contains("toggle") || messageString.contains("skip") || messageString.contains("time"))) {
			logger.info("Sending time command tip to " + player.getName());
			player.sendMessage(
					Component.join(JoinConfiguration.separator(Component.empty()),
							Component.text("Tip: you can use "),
							Component.text("/" + CommandName.TIME.name).color(NamedTextColor.WHITE),
							Component.text(" to influence the time :)")
							)
					.color(NamedTextColor.GRAY)
					);
//			player.sendMessage(FormattingUtils.formatMiniMessageWithDefinitions(
//					"<gray>Tip: you can use <white>/%command</white> to influence the time :)</gray>",
//					"command", CommandName.TIME.name
//					));
		}
		if ((messageString.contains("sun") || messageString.contains("clear") || messageString.contains("rain") || messageString.contains("storm") || messageString.contains("thunder") || messageString.contains("sleep")) && (messageString.contains("pls") || messageString.contains("plz") || messageString.contains("please") || messageString.contains("pleas") || messageString.contains("set") || messageString.contains("make") || messageString.contains("change") || messageString.contains("toggle") || messageString.contains("skip") || messageString.contains("stop") || messageString.contains("weather"))) {
			logger.info("Sending weather command tip to " + player.getName());
			player.sendMessage(
					Component.join(JoinConfiguration.separator(Component.empty()),
							Component.text("Tip: you can use "),
							Component.text("/" + CommandName.WEATHER.name).color(NamedTextColor.WHITE),
							Component.text(" to influence the weather :)")
							)
					.color(NamedTextColor.GRAY)
					);
//			player.sendMessage(FormattingUtils.formatMiniMessageWithDefinitions(
//					"<gray>Tip: you can use <white>/%command</white> to influence the weather :)</gray>",
//					"command", CommandName.WEATHER.name
//					));
		}
	}

}
