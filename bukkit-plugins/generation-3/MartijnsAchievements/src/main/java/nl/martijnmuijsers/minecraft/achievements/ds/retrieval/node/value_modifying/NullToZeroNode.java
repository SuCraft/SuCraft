package nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_modifying;

import java.util.Optional;

import org.bukkit.entity.Player;

import lombok.EqualsAndHashCode;
import lombok.Value;
import nl.martijnmuijsers.minecraft.achievements.achievement.progress.Progress;
import nl.martijnmuijsers.minecraft.achievements.achievement.progress.SingleProgress;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.RetrievalNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.SingleEncapsulatingRetrievalNode;
import nl.martijnmuijsers.util.math.LongOrDouble;

@Value
@EqualsAndHashCode(callSuper = false)
public class NullToZeroNode extends SingleEncapsulatingRetrievalNode {
	
	public NullToZeroNode(RetrievalNode innerNode) {
		super(innerNode);
	}
	
	@Override
	public Optional<Object> get(Player player, Object context, boolean getSetOfPotentiallyRelevantPlayers) {
		Optional<Object> innerValue = innerNode.get(player, context, getSetOfPotentiallyRelevantPlayers);
		if (getSetOfPotentiallyRelevantPlayers) {
			return innerValue;
		}
		return Optional.of(innerValue.orElse(0));
	}
	
	@Override
	public Progress getProgress(Player player) {
		Progress innerProgress = innerNode.getProgress(player);
		if (innerProgress == null) {
			return SingleProgress.withoutName(LongOrDouble.ZERO, LongOrDouble.ONE);
		}
		return innerProgress.invert();
	}
	
	@Override
	public String getFormattedStringName() {
		return "null_to_zero";
	}
	
	@Override
	public String toString() {
		return super.toString();
	}
	
}
