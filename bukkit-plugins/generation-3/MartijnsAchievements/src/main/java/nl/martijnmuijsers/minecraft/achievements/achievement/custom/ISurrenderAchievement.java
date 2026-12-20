package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import java.util.Optional;
import java.util.stream.Stream;

import org.bukkit.Material;
import org.bukkit.entity.Creeper;
import org.bukkit.entity.Enderman;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Skeleton;
import org.bukkit.entity.Spider;
import org.bukkit.entity.Zombie;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerToggleSprintEvent;

import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomEntityTargetPlayerEvent;
import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomEntityTargetPlayerEventAdapter;
import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomEventManager;
import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomPlayerChangeEquipmentEvent;
import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.util.minecraft.bukkit.SchedulerUtils;

public class ISurrenderAchievement extends CustomAchievement {
	
	@Override
	public String getAchievementId() {
		return "i_surrender";
	}
	
	private boolean isFleeingChase(Player player) {
		if (hasBeenCompletedBy(player)) {
			return false;
		}
		if (!player.isSprinting()) {
			return false;
		}
		if (!(player.getInventory().getItemInMainHand().getType() == Material.WHITE_BANNER || player.getInventory().getItemInOffHand().getType() == Material.WHITE_BANNER || Optional.ofNullable(player.getInventory().getHelmet()).map(itemStack -> itemStack.getType() == Material.WHITE_BANNER).orElse(false))) {
			return false;
		}
		boolean creeper = false;
		boolean enderman = false;
		boolean skeleton = false;
		boolean spider = false;
		boolean zombie = false;
		for (Entity targetingEntity : CustomEventManager.instance().getGenerator(CustomEntityTargetPlayerEventAdapter.class).getTargetingEntities(player)) {
			if (targetingEntity instanceof Creeper) {
				creeper = true;
			} else if (targetingEntity instanceof Enderman) {
				enderman = true;
			} else if (targetingEntity instanceof Skeleton) {
				skeleton = true;
			} else if (targetingEntity instanceof Spider) {
				spider = true;
			} else if (targetingEntity instanceof Zombie) {
				zombie = true;
			}
		}
		return creeper && enderman && skeleton && spider && zombie;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onCustomEntityTargetPlayer(CustomEntityTargetPlayerEvent event) {
		Player player = event.getPlayer();
		Entity entity = event.getEntity();
		if (entity instanceof Creeper || entity instanceof Enderman || entity instanceof Skeleton || entity instanceof Spider || entity instanceof Zombie) {
			if (isFleeingChase(player)) {
				markAsCompleted(player);
			}
		}
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerItemHeld(PlayerItemHeldEvent event) {
		Player player = event.getPlayer();
		if (Optional.ofNullable(player.getInventory().getItem(event.getNewSlot())).map(itemStack -> itemStack.getType() == Material.WHITE_BANNER).orElse(false) || Optional.ofNullable(player.getInventory().getItem(event.getPreviousSlot())).map(itemStack -> itemStack.getType() == Material.WHITE_BANNER).orElse(false)) {
			SchedulerUtils.runLaterForPlayerIfStillOnline(MartijnsAchievementsPlugin.instance(), player, onlinePlayer -> {
				if (isFleeingChase(onlinePlayer)) {
					markAsCompleted(onlinePlayer);
				}
			}, 1);
		}
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onCustomPlayerChangeEquipment(CustomPlayerChangeEquipmentEvent event) {
		Player player = event.getPlayer();
		boolean whiteBanner = Stream.concat(event.getBeforeEquipmentState().getNonAirNonNullItemStacks().stream(), event.getAfterEquipmentState().getNonAirNonNullItemStacks().stream()).anyMatch(itemStack -> itemStack.getType() == Material.WHITE_BANNER);
		if (whiteBanner) {
			SchedulerUtils.runLaterForPlayerIfStillOnline(MartijnsAchievementsPlugin.instance(), player, onlinePlayer -> {
				if (isFleeingChase(onlinePlayer)) {
					markAsCompleted(onlinePlayer);
				}
			}, 1);
		}
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerToggleSprint(PlayerToggleSprintEvent event) {
		Player player = event.getPlayer();
		if (event.isSprinting()) {
			SchedulerUtils.runLaterForPlayerIfStillOnline(MartijnsAchievementsPlugin.instance(), player, onlinePlayer -> {
				if (isFleeingChase(onlinePlayer)) {
					markAsCompleted(onlinePlayer);
				}
			}, 1);
		}
	}
	
}
