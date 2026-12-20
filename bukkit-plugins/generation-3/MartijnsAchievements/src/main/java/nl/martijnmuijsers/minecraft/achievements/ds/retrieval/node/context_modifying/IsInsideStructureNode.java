package nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.context_modifying;

import java.util.Optional;

import org.bukkit.Location;
import org.bukkit.StructureType;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.generator.structure.Structure;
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
public class IsInsideStructureNode extends ContextModifyingSingleEncapsulatingRetrievalNode {

	public IsInsideStructureNode(RetrievalNode innerNode, String structureTypeName/*Structure structureType*/) {
		super(innerNode);
		// this.structureType = structureType;
        this.structureTypeName = structureTypeName;
	}

	// @NotNull Structure structureType;
    @NotNull String structureTypeName;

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
		boolean newContext = false;//StructureManager.instance().isInsideStructurePiece(center, Optional.of(structureType));
		return innerNode.get(player, newContext, getSetOfPotentiallyRelevantPlayers);
	}

	public static IsInsideStructureNode parse(String structureTypeName, YAMLNode innerYAMLNode) throws ParseException {
		// Structure structureType = null;
		// structureType = StructureManager.getBukkitStructureByName(structureTypeName);
		// if (structureType == null) {
		// 	throw new ParseException("Attempted to parse is inside structure node with a structure type name ('" + structureTypeName + "') that is not defined (should be one of: " + StructureType.getStructureTypes().keySet() + "): " + innerYAMLNode);
		// }
		return new IsInsideStructureNode(RetrievalParser.instance().parse(innerYAMLNode, Optional.of(Boolean.class)), structureTypeName/*structureType*/);
	}

	@Override
	public String getFormattedStringName() {
		return "isInsideStructure(" + structureTypeName/*structureType.getKey()*/ + ")";
	}

	@Override
	public String toString() {
		return super.toString();
	}

}
