package nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_generating;

import java.util.Optional;

import org.bukkit.entity.Player;

import lombok.EqualsAndHashCode;
import lombok.Value;
import nl.martijnmuijsers.minecraft.achievements.achievement.progress.Progress;
import nl.martijnmuijsers.minecraft.achievements.achievement.progress.SingleProgress;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.RetrievalNode;
import nl.martijnmuijsers.util.math.LongOrDouble;

@Value
@EqualsAndHashCode(callSuper = false)
public class CustomConditionNode extends RetrievalNode {
	
	@Override
	public Optional<Object> get(Player player, Object context, boolean getSetOfPotentiallyRelevantPlayers) {
		if (getSetOfPotentiallyRelevantPlayers) {
			// Should never happen (if it does, nothing will go wrong, it's just that it shouldn't happen because this node shouldn't exist below a CountEventNode)
			throw new IllegalStateException("Called CustomConditionNode.get with getSetOfPotentiallyRelevantPlayers = true");
		}
		return Optional.of(false);
	}
	
	@Override
	public Progress getProgress(Player player) {
		return SingleProgress.withoutName(LongOrDouble.ZERO, LongOrDouble.ONE);
	}
	
	@Override
	public String toFormattedString(int tabs) {
		StringBuilder stringBuilder = new StringBuilder("");
		for (int i = 0; i < tabs; i++) {
			stringBuilder.append("  ");
		}
		stringBuilder.append("<custom_condition>");
		stringBuilder.append("\n");
		return stringBuilder.toString();
	}
	
	@Override
	public String toCondensedString() {
		return "<custom_condition>";
	}
	
	@Override
	public String toString() {
		return super.toString();
	}
	
}
