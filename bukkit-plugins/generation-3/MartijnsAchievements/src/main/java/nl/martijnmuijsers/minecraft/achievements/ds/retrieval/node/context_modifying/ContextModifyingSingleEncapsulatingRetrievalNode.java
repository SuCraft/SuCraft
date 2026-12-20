package nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.context_modifying;

import org.bukkit.entity.Player;

import lombok.EqualsAndHashCode;
import lombok.Value;
import lombok.experimental.NonFinal;
import nl.martijnmuijsers.minecraft.achievements.achievement.progress.Progress;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.RetrievalNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.SingleEncapsulatingRetrievalNode;

@Value@NonFinal
@EqualsAndHashCode(callSuper = false)
public abstract class ContextModifyingSingleEncapsulatingRetrievalNode extends SingleEncapsulatingRetrievalNode {
	
	public ContextModifyingSingleEncapsulatingRetrievalNode(RetrievalNode innerNode) {
		super(innerNode);
	}
	
	@Override
	public Progress getProgress(Player player) {
		return innerNode.getProgress(player);
	}
	
	@Override
	public String toString() {
		return super.toString();
	}
	
}
