package nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.context_modifying;

import java.util.Optional;

import org.bukkit.entity.Player;

import lombok.EqualsAndHashCode;
import lombok.Value;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.RetrievalNode;

@Value
@EqualsAndHashCode(callSuper = false)
public class SetContextToPlayerNode extends ContextModifyingSingleEncapsulatingRetrievalNode {
	
	public SetContextToPlayerNode(RetrievalNode innerNode) {
		super(innerNode);
	}
	
	@Override
	public Optional<Object> get(Player player, Object context, boolean getSetOfPotentiallyRelevantPlayers) {
		//System.out.println("Setting context to player (player: '" + Optional.ofNullable(player).map(Player::getName).orElse("null") + "') and calling " + innerNode.getClass().getSimpleName());
		return innerNode.get(player, player, getSetOfPotentiallyRelevantPlayers);
	}
	
	@Override
	public String getFormattedStringName() {
		return "<player>";
	}
	
	@Override
	public String toString() {
		return super.toString();
	}
	
}
