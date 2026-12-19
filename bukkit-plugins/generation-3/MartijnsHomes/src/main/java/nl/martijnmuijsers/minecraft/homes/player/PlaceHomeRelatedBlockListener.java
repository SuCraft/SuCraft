package nl.martijnmuijsers.minecraft.homes.player;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.sucraft.common.itemstack.material.MaterialCategoryExtensionsKt;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.format.NamedTextColor;
import nl.martijnmuijsers.minecraft.homes.home.HomesManager;
import nl.martijnmuijsers.minecraft.homes.home.PlayerHomesList;
import nl.martijnmuijsers.minecraft.homes.main.MartijnsHomesPlugin;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

/**
 * Sends a tip message to the player when they place a home-related block like a
 * bed, and they don't have a home set yet.
 */
public class PlaceHomeRelatedBlockListener implements Listener {

	private static PlaceHomeRelatedBlockListener instance;

	public static PlaceHomeRelatedBlockListener instance() {
		if (instance == null) {
			instance = new PlaceHomeRelatedBlockListener();
		}
		return instance;
	}

	public static Logger logger;

	private PlaceHomeRelatedBlockListener() {
		super();
		logger = new Logger(MartijnsHomesPlugin.instance(), "Place home related block listener");
		logger.info(Logger.initializingText);
		logger.info(Logger.registeringEventsText);
		MartijnsHomesPlugin.instance().registerEvents(this);
	}

	@EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
	public void onBlockPlace(BlockPlaceEvent event) {
		Material type = event.getBlock().getType();
		if (type == Material.CHEST || type == Material.BARREL
				|| MaterialCategoryExtensionsKt.isBed(type)) {
			Player player = event.getPlayer();
			PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(player);
			PlayerHomesList homesList = HomesManager.instance().getHomesList(playerIdentifier);
			if (homesList.getSetHomesStream().findAny().isEmpty()) {
				player.sendMessage(Component.join(JoinConfiguration.noSeparators(),
						Component.text("You can set your home location with ", NamedTextColor.GRAY),
						Component.text("/sethome", NamedTextColor.WHITE), Component.text(". You can then always teleport there with ", NamedTextColor.GRAY),
						Component.text("/home", NamedTextColor.WHITE), Component.text("! You can always change the location later.", NamedTextColor.GRAY)));
			}
		}
	}

}
