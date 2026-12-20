package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.HashSet;
import java.util.Set;

import org.bukkit.Bukkit;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryInteractEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import com.destroystokyo.paper.event.player.PlayerArmorChangeEvent;

import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.util.minecraft.bukkit.SchedulerUtils;
import nl.martijnmuijsers.util.minecraft.item.EntityEquipmentState;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public class CustomPlayerChangeEquipmentEventAdapter extends CustomEventAdapter<InventoryInteractEvent, CustomPlayerChangeEquipmentEvent> {
	
	private final Set<PlayerIdentifier> willBeCheckedPlayers = new HashSet<>();
	
	@Override
	public Class<CustomPlayerChangeEquipmentEvent> getAdaptedEventType() {
		return CustomPlayerChangeEquipmentEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onInventoryClick(InventoryClickEvent event) {
		onInventoryInteract(event);
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onInventoryDrag(InventoryDragEvent event) {
		onInventoryInteract(event);
	}
	
	public void compareLaterToNow(@NotNull Player player, @Nullable InventoryInteractEvent originalInventoryInteractEvent, @Nullable PlayerArmorChangeEvent originalArmorChangeEvent) {
		synchronized (willBeCheckedPlayers) {
			PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(player);
			if (willBeCheckedPlayers.add(playerIdentifier)) {
				EntityEquipmentState beforeEquipmentState = new EntityEquipmentState(player.getInventory());
				SchedulerUtils.runLaterForPlayerIfStillOnline(MartijnsAchievementsPlugin.instance(), player, onlinePlayer -> {
					synchronized (willBeCheckedPlayers) {
						willBeCheckedPlayers.remove(playerIdentifier);
						EntityEquipmentState afterEquipmentState = new EntityEquipmentState(onlinePlayer.getInventory());
						if (!beforeEquipmentState.equals(afterEquipmentState)) {
							Bukkit.getPluginManager().callEvent(new CustomPlayerChangeEquipmentEvent(originalInventoryInteractEvent, originalArmorChangeEvent, beforeEquipmentState, afterEquipmentState));
						}
					}
				}, 1);
			}
		}
	}
	
	public void onInventoryInteract(InventoryInteractEvent event) {
		HumanEntity whoClicked = event.getWhoClicked();
		if (whoClicked instanceof Player) {
			Player player = (Player) whoClicked;
			compareLaterToNow(player, event, null);
		}
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerArmorChange(PlayerArmorChangeEvent event) {
		compareLaterToNow(event.getPlayer(), null, event);
	}
	
}
