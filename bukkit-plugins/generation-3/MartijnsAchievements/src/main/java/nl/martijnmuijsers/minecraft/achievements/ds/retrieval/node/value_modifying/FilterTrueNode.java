package nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_modifying;

import java.util.Collection;
import java.util.Optional;
import java.util.stream.Collectors;

import org.bukkit.entity.Player;

import lombok.EqualsAndHashCode;
import lombok.Value;
import nl.martijnmuijsers.minecraft.achievements.achievement.progress.Progress;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.RetrievalNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.SingleEncapsulatingRetrievalNode;

@Value
@EqualsAndHashCode(callSuper = false)
public class FilterTrueNode extends SingleEncapsulatingRetrievalNode {
	
	public FilterTrueNode(RetrievalNode innerNode) {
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
		return Optional.of(((Collection<?>) innerValue).stream().filter(innerValueElement -> (boolean) innerValueElement).collect(Collectors.toList()));
	}
	
	@Override
	public Progress getProgress(Player player) {
		return null;
	}
	
	@Override
	public String getFormattedStringName() {
		return "filter_true";
	}
	
	@Override
	public String toString() {
		return super.toString();
	}
	
}
