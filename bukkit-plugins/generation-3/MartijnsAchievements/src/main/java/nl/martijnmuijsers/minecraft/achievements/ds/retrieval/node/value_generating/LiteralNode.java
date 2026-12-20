package nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_generating;

import java.util.Collections;
import java.util.Optional;

import org.bukkit.entity.Player;

import lombok.EqualsAndHashCode;
import lombok.Value;
import nl.martijnmuijsers.minecraft.achievements.achievement.progress.Progress;
import nl.martijnmuijsers.minecraft.achievements.achievement.progress.SingleProgress;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.RetrievalNode;

@Value
@EqualsAndHashCode(callSuper = false)
public class LiteralNode extends RetrievalNode {
	
	Object value;
	
	@Override
	public Optional<Object> get(Player player, Object context, boolean getSetOfPotentiallyRelevantPlayers) {
		if (getSetOfPotentiallyRelevantPlayers) {
			return Optional.of(Collections.emptySet());
		}
		return Optional.of(value);
	}
	
	@Override
	public Progress getProgress(Player player) {
		return SingleProgress.bySingleValue(value);
	}
	
	@Override
	public String toFormattedString(int tabs) {
		StringBuilder stringBuilder = new StringBuilder("");
		for (int i = 0; i < tabs; i++) {
			stringBuilder.append("  ");
		}
		stringBuilder.append(value.toString());
		stringBuilder.append("\n");
		return stringBuilder.toString();
	}
	
	@Override
	public String toCondensedString() {
		return value.toString();
	}
	
	@Override
	public String toString() {
		return super.toString();
	}
	
}
