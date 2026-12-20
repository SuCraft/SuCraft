package nl.martijnmuijsers.minecraft.achievements.event.custom;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.generator.structure.Structure;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import lombok.EqualsAndHashCode;
import lombok.Value;
import nl.martijnmuijsers.util.minecraft.world.StructureManager.MartijnsStructure;

@Value
@EqualsAndHashCode(callSuper = true)
public class CustomPlayerLeaveStructureEvent extends CustomEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	@NotNull Player player;
	@NotNull MartijnsStructure structure;
	
	public @NotNull Structure getStructureType() {
		return structure.getType();
	}
	
	public @Nullable String getStructureTemplateName() {
		return structure.getTemplateName().orElse(null);
	}
	
}
