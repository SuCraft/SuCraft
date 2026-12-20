package nl.martijnmuijsers.minecraft.achievements.event.custom;

import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

import lombok.EqualsAndHashCode;
import lombok.Value;
import nl.martijnmuijsers.util.minecraft.world.StructureManager.MartijnsStructure;

@Value
@EqualsAndHashCode(callSuper = true)
public class CustomPlayerEnterVillageEvent extends CustomEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	@NotNull CustomPlayerEnterStructureEvent originalEvent;
	@NotNull Villager closestVillager;
	
	public @NotNull Player getPlayer() {
		return originalEvent.getPlayer();
	}
	
	public @NotNull Villager.Type getClosestVillagerType() {
		return closestVillager.getVillagerType();
	}
	
	public @NotNull MartijnsStructure getVillageStructure() {
		return originalEvent.getStructure();
	}
	
}
