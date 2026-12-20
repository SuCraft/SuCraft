package nl.martijnmuijsers.minecraft.achievements.event.custom;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import lombok.EqualsAndHashCode;
import lombok.Value;

@Value
@EqualsAndHashCode(callSuper = true)
public class CustomPlayerFoodLevelChangeEvent extends CustomEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	@NotNull FoodLevelChangeEvent originalEvent;
	
	public @NotNull Player getPlayer() {
		return (Player) originalEvent.getEntity();
	}
	
	public @Nullable ItemStack getFoodItem() {
		return originalEvent.getItem();
	}
	
	public int getOldLevel() {
		return getPlayer().getFoodLevel();
	}
	
	public int getNewLevel() {
		return originalEvent.getFoodLevel();
	}
	
	public int getLevelChange() {
		return getNewLevel()-getOldLevel();
	}
	
}
