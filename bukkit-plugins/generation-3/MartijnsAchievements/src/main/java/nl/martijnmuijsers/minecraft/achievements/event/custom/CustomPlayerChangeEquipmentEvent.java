package nl.martijnmuijsers.minecraft.achievements.event.custom;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.event.inventory.InventoryInteractEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import com.destroystokyo.paper.event.player.PlayerArmorChangeEvent;

import lombok.EqualsAndHashCode;
import lombok.Value;
import nl.martijnmuijsers.util.minecraft.item.EntityEquipmentState;

@Value
@EqualsAndHashCode(callSuper = true)
public class CustomPlayerChangeEquipmentEvent extends CustomEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	@Nullable InventoryInteractEvent originalInventoryInteractEvent;
	@Nullable PlayerArmorChangeEvent originalArmorChangeEvent;
	@NotNull EntityEquipmentState beforeEquipmentState;
	@NotNull EntityEquipmentState afterEquipmentState;
	
	public @NotNull Event getOriginalEvent() {
		return originalInventoryInteractEvent == null ? originalArmorChangeEvent : originalInventoryInteractEvent;
	}
	
	public @NotNull Player getPlayer() {
		return originalInventoryInteractEvent == null ? originalArmorChangeEvent.getPlayer() : (Player) originalInventoryInteractEvent.getWhoClicked(); 
	}
	
}
