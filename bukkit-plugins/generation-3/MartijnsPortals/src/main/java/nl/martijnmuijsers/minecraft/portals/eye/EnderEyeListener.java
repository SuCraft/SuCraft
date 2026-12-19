package nl.martijnmuijsers.minecraft.portals.eye;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.TextColor;
import nl.martijnmuijsers.minecraft.portals.main.MartijnsPortalsPlugin;
import nl.martijnmuijsers.util.minecraft.log.Logger;

public class EnderEyeListener implements Listener {

	private static EnderEyeListener instance;
	public static EnderEyeListener instance() {
		if (instance == null) {
			instance = new EnderEyeListener();
		}
		return instance;
	}

	public static Logger logger;

	private EnderEyeListener() {
		logger = new Logger(MartijnsPortalsPlugin.instance(), "Ender eye listener");
		logger.info(Logger.initializingText);
		logger.info(Logger.registeringEventsText);
		MartijnsPortalsPlugin.instance().registerEvents(this);
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onPlayerInteract(PlayerInteractEvent event) {
		ItemStack itemStack = event.getItem();
		if (itemStack != null && itemStack.getType() == Material.ENDER_EYE) {
			if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
				if (!event.useItemInHand().equals(PlayerInteractEvent.Result.DENY)) {
					Player player = event.getPlayer();
					final TextComponent message =
							Component.text("Notice: throwing ender eyes may sometimes lead you to a place without a stronghold, because some areas were generated in previous versions or even before strongholds existed. If you are in newly generated terrain far away from spawn, the chance of finding a stronghold is very high. Strongholds can spawn at any distance from spawn, even millions of blocks away.").color(TextColor.color(50, 98, 100));
					player.sendMessage(message);
				}
			}
		}
	}

}
