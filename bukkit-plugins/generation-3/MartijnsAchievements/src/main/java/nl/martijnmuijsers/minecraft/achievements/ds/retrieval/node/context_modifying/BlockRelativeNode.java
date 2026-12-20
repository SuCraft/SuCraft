package nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.context_modifying;

import java.util.Arrays;
import java.util.Optional;

import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Player;

import lombok.EqualsAndHashCode;
import lombok.Value;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.RetrievalParser;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.RetrievalNode;
import nl.martijnmuijsers.util.exception.ParseException;
import nl.martijnmuijsers.util.io.yaml.YAMLNode;

@Value
@EqualsAndHashCode(callSuper = false)
public class BlockRelativeNode extends ContextModifyingSingleEncapsulatingRetrievalNode {
	
	public BlockRelativeNode(RetrievalNode innerNode, BlockFace blockFace) {
		super(innerNode);
		this.blockFace = blockFace;
	}
	
	BlockFace blockFace;
	
	@Override
	public Optional<Object> get(Player player, Object context, boolean getSetOfPotentiallyRelevantPlayers) {
		Block block = null;
		if (context instanceof Block) {
			block = (Block) context;
		} else if (context instanceof BlockState) {
			block = ((BlockState) context).getBlock();
		}
		if (block == null) {
			return Optional.empty();
		}
		Block newContext = block.getRelative(blockFace);
		return innerNode.get(player, newContext, getSetOfPotentiallyRelevantPlayers);
	}
	
	public static BlockRelativeNode parse(String blockFaceName, YAMLNode innerYAMLNode) throws ParseException {
		BlockFace blockFace = null;
		try {
			blockFace = BlockFace.valueOf(blockFaceName);
		} catch (IllegalArgumentException e) {
			throw new ParseException("Attempted to parse get block relative node with a block face name ('" + blockFaceName + "') that is not defined (should be one of: " + Arrays.toString(BlockFace.values()) + "): " + innerYAMLNode, e);
		}
		return new BlockRelativeNode(RetrievalParser.instance().parse(innerYAMLNode, Optional.of(Block.class)), blockFace);
	}
	
	@Override
	public String getFormattedStringName() {
		return "getRelative(" + blockFace.name() + ")";
	}
	
	@Override
	public String toString() {
		return super.toString();
	}
	
}
