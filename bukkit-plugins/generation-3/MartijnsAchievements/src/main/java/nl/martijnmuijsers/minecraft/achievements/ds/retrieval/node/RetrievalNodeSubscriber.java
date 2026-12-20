package nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node;

import org.bukkit.entity.Player;

public interface RetrievalNodeSubscriber {
	
	public void wasUpdated(RetrievalNode node, Player player);
	
}
