package nl.martijnmuijsers.minecraft.achievements.event.custom;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.generator.structure.Structure;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import lombok.EqualsAndHashCode;
import lombok.Value;
import nl.martijnmuijsers.util.minecraft.world.StructureManager.MartijnsStructure;
import nl.martijnmuijsers.util.minecraft.world.StructureManager.MartijnsStructurePiece;

@Value
@EqualsAndHashCode(callSuper = true)
public class CustomPlayerEnterStructurePieceEvent extends CustomEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	@NotNull Player player;
	@NotNull MartijnsStructurePiece structurePiece;
	
	public @Nullable String getStructurePieceName() {
		return structurePiece.getName().orElse(null);
	}
	
	public @NotNull MartijnsStructure getStructure() {
		return structurePiece.getParent();
	}
	
	public @NotNull Structure getStructureType() {
		return getStructure().getType();
	}
	
	public @Nullable String getStructureTemplateName() {
		return getStructure().getTemplateName().orElse(null);
	}
	
}
