package nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_modifying;

import java.util.Collection;
import java.util.Optional;

import org.bukkit.entity.Player;

import lombok.EqualsAndHashCode;
import lombok.Value;
import nl.martijnmuijsers.minecraft.achievements.achievement.progress.Progress;
import nl.martijnmuijsers.minecraft.achievements.achievement.progress.SingleProgress;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.RetrievalNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.SingleEncapsulatingRetrievalNode;

@Value
@EqualsAndHashCode(callSuper = false)
public class CountTrueNode extends SingleEncapsulatingRetrievalNode {
	
	public CountTrueNode(RetrievalNode innerNode) {
		super(innerNode);
	}
	
	@Override
	public Optional<Object> get(Player player, Object context, boolean getSetOfPotentiallyRelevantPlayers) {
		Optional<Object> optionalInnerValue = innerNode.get(player, context, getSetOfPotentiallyRelevantPlayers);
		if (getSetOfPotentiallyRelevantPlayers) {
			return optionalInnerValue;
		}
		if (!optionalInnerValue.isPresent()) {
			return Optional.empty();
		}
		Object innerValue = optionalInnerValue.get();
		if (!Collection.class.isInstance(innerValue)) {
			return Optional.empty();
		}
		return Optional.of(((Collection<?>) innerValue).stream().filter(innerValueElement -> (boolean) innerValueElement).count());
	}
	
	@Override
	public Progress getProgress(Player player) {
		return SingleProgress.bySingleValue(get(player, null, false).orElse(0L));
	}
	
	@Override
	public String getFormattedStringName() {
		return "count_true";
	}
	
	@Override
	public String toString() {
		return super.toString();
	}
	
}
