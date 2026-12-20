package nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.none_modifying;

import java.util.Optional;

import org.bukkit.entity.Player;

import lombok.EqualsAndHashCode;
import lombok.Value;
import nl.martijnmuijsers.minecraft.achievements.achievement.progress.Progress;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.RetrievalNode;

@Value
@EqualsAndHashCode(callSuper = false)
public class NameProgressNode extends NoneModifyingSingleEncapsulatingRetrievalNode {
	
	public NameProgressNode(RetrievalNode innerNode, String progressName) {
		super(innerNode);
		this.progressName = progressName;
	}
	
	String progressName;
	
	@Override
	public Progress getProgress(Player player) {
		//System.out.println("Getting progress for name progress node '" + progressName + "' with inner " + innerNode.getClass().getName());
		Progress innerProgress = innerNode.getProgress(player);
		if (innerProgress == null) {
			return null;
		}
		return innerProgress.rename(Optional.of(progressName));
	}
	
	@Override
	public String getFormattedStringName() {
		return "progress '" + progressName + "'";
	}
	
	@Override
	public String toString() {
		return super.toString();
	}
	
}
