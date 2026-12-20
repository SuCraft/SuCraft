package nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.context_modifying;

import java.util.Optional;

import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import lombok.EqualsAndHashCode;
import lombok.Value;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.RetrievalParser;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.RetrievalNode;
import nl.martijnmuijsers.util.exception.ParseException;
import nl.martijnmuijsers.util.io.yaml.YAMLNode;
import nl.martijnmuijsers.util.minecraft.world.StructureManager;
import nl.martijnmuijsers.util.minecraft.world.StructureManager.ChunkCoordinatesForStructures.ChunkCoordinatesSearchCenter;

@Value
@EqualsAndHashCode(callSuper = false)
public class IsInsideStructurePieceNode extends ContextModifyingSingleEncapsulatingRetrievalNode {
	
	public IsInsideStructurePieceNode(RetrievalNode innerNode, String structurePieceName) {
		super(innerNode);
		this.structurePieceName = structurePieceName;
	}
	
	@NotNull String structurePieceName;
	
	@Override
	public Optional<Object> get(Player player, Object context, boolean getSetOfPotentiallyRelevantPlayers) {
		ChunkCoordinatesSearchCenter center = null;
		if (context instanceof Location) {
			center = ChunkCoordinatesSearchCenter.get((Location) context);
		} else if (context instanceof Entity) {
			center = ChunkCoordinatesSearchCenter.get((Entity) context);
		} else if (context instanceof Block) {
			center = ChunkCoordinatesSearchCenter.get(((Block) context).getLocation());
		}
		if (center == null) {
			return Optional.empty();
		}
		boolean newContext = StructureManager.instance().isInsideStructurePiece(center, Optional.empty(), structurePieceName);
		return innerNode.get(player, newContext, getSetOfPotentiallyRelevantPlayers);
	}
	
	public static IsInsideStructurePieceNode parse(String structurePieceName, YAMLNode innerYAMLNode) throws ParseException {
		return new IsInsideStructurePieceNode(RetrievalParser.instance().parse(innerYAMLNode, Optional.of(Boolean.class)), structurePieceName);
	}
	
	@Override
	public String getFormattedStringName() {
		return "isInsideStructurePiece(" + structurePieceName + ")";
	}
	
	@Override
	public String toString() {
		return super.toString();
	}
	
}
