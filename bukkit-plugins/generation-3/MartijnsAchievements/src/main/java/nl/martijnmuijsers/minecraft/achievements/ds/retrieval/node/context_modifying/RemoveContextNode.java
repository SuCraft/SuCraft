package nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.context_modifying;

import java.util.Optional;

import org.bukkit.entity.Player;

import lombok.EqualsAndHashCode;
import lombok.Value;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.RetrievalNode;

@Value
@EqualsAndHashCode(callSuper = false)
public class RemoveContextNode extends ContextModifyingSingleEncapsulatingRetrievalNode {
	
	public RemoveContextNode(RetrievalNode innerNode) {
		super(innerNode);
	}
	
	@Override
	public Optional<Object> get(Player player, Object context, boolean getSetOfPotentiallyRelevantPlayers) {
		return innerNode.get(player, null, getSetOfPotentiallyRelevantPlayers);
	}
	
	@Override
	public String getFormattedStringName() {
		return "literal";
	}
	
	@Override
	public String toString() {
		return super.toString();
	}
	
}
