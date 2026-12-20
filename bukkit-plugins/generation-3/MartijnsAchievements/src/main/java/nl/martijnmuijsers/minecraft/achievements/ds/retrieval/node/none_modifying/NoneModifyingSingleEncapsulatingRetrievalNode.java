package nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.none_modifying;

import java.util.Optional;

import org.bukkit.entity.Player;

import lombok.EqualsAndHashCode;
import lombok.Value;
import lombok.experimental.NonFinal;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.RetrievalNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.SingleEncapsulatingRetrievalNode;

@Value@NonFinal
@EqualsAndHashCode(callSuper = false)
public abstract class NoneModifyingSingleEncapsulatingRetrievalNode extends SingleEncapsulatingRetrievalNode {
	
	public NoneModifyingSingleEncapsulatingRetrievalNode(RetrievalNode innerNode) {
		super(innerNode);
	}
	
	@Override
	public Optional<Object> get(Player player, Object context, boolean getSetOfPotentiallyRelevantPlayers) {
		return innerNode.get(player, context, getSetOfPotentiallyRelevantPlayers);
	}
	
	@Override
	public String toString() {
		return super.toString();
	}
	
}
