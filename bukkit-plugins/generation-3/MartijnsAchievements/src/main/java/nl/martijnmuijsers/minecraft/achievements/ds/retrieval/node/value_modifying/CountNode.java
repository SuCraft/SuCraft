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
public class CountNode extends SingleEncapsulatingRetrievalNode {
	
	public CountNode(RetrievalNode innerNode) {
		super(innerNode);
	}
	
	@Override
	public Optional<Object> get(Player player, Object context, boolean getSetOfPotentiallyRelevantPlayers) {
		Optional<Object> optionalInnerValue = innerNode.get(player, context, getSetOfPotentiallyRelevantPlayers);
		if (getSetOfPotentiallyRelevantPlayers) {
			//System.out.println("getSetOfPotentiallyRelevantPlayers");
			return optionalInnerValue;
		}
		if (!optionalInnerValue.isPresent()) {
			//System.out.println("No inner value");
			return Optional.empty();
		}
		Object innerValue = optionalInnerValue.get();
		if (!Collection.class.isInstance(innerValue)) {
			//System.out.println("No collection");
			return Optional.empty();
		}
		//System.out.println("Counted:");
		//System.out.println(innerNode.toFormattedString());
		//System.out.println("Got as count: " + ((Collection<?>) innerValue).size());
		return Optional.of(((Collection<?>) innerValue).size());
	}
	
	@Override
	public Progress getProgress(Player player) {
		//System.out.println("Getting progress of count:");
		Optional<Object> value = get(player, null, false);
		//System.out.println("-> Count got value " + value);
		return SingleProgress.bySingleValue(value.orElse(0L));
	}
	
	@Override
	public String getFormattedStringName() {
		return "count";
	}
	
	@Override
	public String toString() {
		return super.toString();
	}
	
}
