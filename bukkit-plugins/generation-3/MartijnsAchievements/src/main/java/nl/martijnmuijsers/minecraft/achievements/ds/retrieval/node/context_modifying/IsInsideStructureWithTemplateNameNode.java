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
public class IsInsideStructureWithTemplateNameNode extends ContextModifyingSingleEncapsulatingRetrievalNode {
	
	public IsInsideStructureWithTemplateNameNode(RetrievalNode innerNode, String structureTemplateName) {
		super(innerNode);
		this.structureTemplateName = structureTemplateName;
	}
	
	@NotNull String structureTemplateName;
	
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
		boolean newContext = StructureManager.instance().isInsideStructurePieceWithStructureTemplateName(center, Optional.empty(), structureTemplateName);
		return innerNode.get(player, newContext, getSetOfPotentiallyRelevantPlayers);
	}
	
	public static IsInsideStructureWithTemplateNameNode parse(String structureTemplateName, YAMLNode innerYAMLNode) throws ParseException {
		return new IsInsideStructureWithTemplateNameNode(RetrievalParser.instance().parse(innerYAMLNode, Optional.of(Boolean.class)), structureTemplateName);
	}
	
	@Override
	public String getFormattedStringName() {
		return "isInsideStructureWithTemplateName(" + structureTemplateName + ")";
	}
	
	@Override
	public String toString() {
		return super.toString();
	}
	
}
