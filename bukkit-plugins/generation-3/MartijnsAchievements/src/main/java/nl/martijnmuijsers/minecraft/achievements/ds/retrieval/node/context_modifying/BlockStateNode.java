package nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.context_modifying;

import java.util.Map;
import java.util.Optional;

import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;

import lombok.EqualsAndHashCode;
import lombok.Value;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.RetrievalParser;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.RetrievalNode;
import nl.martijnmuijsers.util.exception.ParseException;
import nl.martijnmuijsers.util.io.yaml.YAMLNode;
import nl.martijnmuijsers.util.minecraft.block.BlockUtils;

@Value
@EqualsAndHashCode(callSuper = false)
public class BlockStateNode extends ContextModifyingSingleEncapsulatingRetrievalNode {
	
	public BlockStateNode(RetrievalNode innerNode, String blockStateName) {
		super(innerNode);
		this.blockStateName = blockStateName;
	}
	
	String blockStateName;
	
	@Override
	public Optional<Object> get(Player player, Object context, boolean getSetOfPotentiallyRelevantPlayers) {
		BlockData blockData = null;
		if (context instanceof Block) {
			blockData = ((Block) context).getBlockData();
		} else if (context instanceof BlockData) {
			blockData = (BlockData) context;
		} else if (context instanceof BlockState) {
			blockData = ((BlockState) context).getBlockData();
		}
		if (blockData == null) {
			return Optional.empty();
		}
		Map<String, String> states = BlockUtils.getStates(blockData);
		String newContext = states.get(blockStateName);
		return innerNode.get(player, newContext, getSetOfPotentiallyRelevantPlayers);
	}
	
	public static BlockStateNode parse(String blockStateName, YAMLNode innerYAMLNode) throws ParseException {
		return new BlockStateNode(RetrievalParser.instance().parse(innerYAMLNode, Optional.of(String.class)), blockStateName);
	}
	
	@Override
	public String getFormattedStringName() {
		return "getState(" + blockStateName + ")";
	}
	
	@Override
	public String toString() {
		return super.toString();
	}
	
}
