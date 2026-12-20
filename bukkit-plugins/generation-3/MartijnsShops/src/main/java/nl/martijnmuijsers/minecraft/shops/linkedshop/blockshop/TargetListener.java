package nl.martijnmuijsers.minecraft.shops.linkedshop.blockshop;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import org.bukkit.Bukkit;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import net.kyori.adventure.text.Component;
import nl.martijnmuijsers.minecraft.shops.main.MartijnsShopsPlugin;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public class TargetListener implements Listener {
	
	public final int maxTargetDistance = 6;
	
	final Logger logger;
	
	TargetListener(@SuppressWarnings("unused") BlockShopManager manager) {
		logger = new Logger(BlockShopManager.logger, "Target listener");
		logger.info(Logger.registeringEventsText);
		MartijnsShopsPlugin.instance().registerEvents(this);
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerMove(PlayerMoveEvent event) {
		scheduledPlayerIdentifiers.add(PlayerIdentifier.getByPlayer(event.getPlayer()));
		scheduleUpdateTaskIfNotScheduled();
	}
	
	private @Nullable BukkitTask updateTask = null;
	private final @NotNull Set<@NotNull PlayerIdentifier> scheduledPlayerIdentifiers = new HashSet<>();
	
	public void scheduleUpdateTaskIfNotScheduled() {
		if (updateTask != null) {
			return;
		}
		updateTask = Bukkit.getScheduler().runTaskLater(MartijnsShopsPlugin.instance(), () -> {
			for (PlayerIdentifier scheduledPlayerIdentifier : scheduledPlayerIdentifiers) {
				scheduledPlayerIdentifier.getOptionalPlayer().ifPresent(this::updateActionBar);
			}
			scheduledPlayerIdentifiers.clear();
			updateTask = null;
		}, 0);
	}
	
	public void updateActionBar(Player player) {
		@Nullable Block block = player.getTargetBlock(maxTargetDistance);
		if (block != null) {
			@Nullable BlockShop blockShop = BlockShopManager.instance().getBlockShopByBlock(block);
			if (blockShop != null) {
				@NotNull Optional<Component> actionBarComponent = blockShop.getOffer().getActionBarComponent();
				player.sendActionBar(actionBarComponent.orElse(Component.empty()));
			}
		}
	}
	
}
