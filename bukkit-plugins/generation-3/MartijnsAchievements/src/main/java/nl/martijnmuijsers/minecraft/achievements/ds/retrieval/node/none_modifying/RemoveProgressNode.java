package nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.none_modifying;

import org.bukkit.entity.Player;

import lombok.EqualsAndHashCode;
import lombok.Value;
import nl.martijnmuijsers.minecraft.achievements.achievement.progress.Progress;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.RetrievalNode;

@Value
@EqualsAndHashCode(callSuper = false)
public class RemoveProgressNode extends NoneModifyingSingleEncapsulatingRetrievalNode {
	
	public RemoveProgressNode(RetrievalNode innerNode) {
		super(innerNode);
	}
	
	@Override
	public Progress getProgress(Player player) {
		return null;
	}
	
	@Override
	public String getFormattedStringName() {
		return "remove_progress'";
	}
	
	@Override
	public String toString() {
		return super.toString();
	}
	
}
