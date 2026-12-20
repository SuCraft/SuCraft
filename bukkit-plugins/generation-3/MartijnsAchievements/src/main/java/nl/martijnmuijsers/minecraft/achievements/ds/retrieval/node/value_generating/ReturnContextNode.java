package nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_generating;

import java.util.Collections;
import java.util.Optional;

import org.bukkit.entity.Player;

import lombok.EqualsAndHashCode;
import lombok.Value;
import nl.martijnmuijsers.minecraft.achievements.achievement.progress.Progress;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.RetrievalNode;

@Value
@EqualsAndHashCode(callSuper = false)
public class ReturnContextNode extends RetrievalNode {
	
	@Override
	public Optional<Object> get(Player player, Object context, boolean getSetOfPotentiallyRelevantPlayers) {
		if (getSetOfPotentiallyRelevantPlayers) {
			if (context instanceof Player) {
				//System.out.println("Returning context (Player): " + ((Player) context).getName());
				return Optional.of(Collections.singleton((Player) context));
			}
			return Optional.of(Collections.emptySet());
		}
		return Optional.ofNullable(context);
	}
	
	@Override
	public Progress getProgress(Player player) {
		return null;
	}
	
	@Override
	public String toFormattedString(int tabs) {
		StringBuilder stringBuilder = new StringBuilder("");
		for (int i = 0; i < tabs; i++) {
			stringBuilder.append("  ");
		}
		stringBuilder.append("<context>");
		stringBuilder.append("\n");
		return stringBuilder.toString();
	}
	
	@Override
	public String toCondensedString() {
		return "<context>";
	}
	
	@Override
	public String toString() {
		return super.toString();
	}
	
}
