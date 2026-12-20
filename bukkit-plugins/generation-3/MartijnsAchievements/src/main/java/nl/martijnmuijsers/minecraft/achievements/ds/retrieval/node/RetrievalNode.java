package nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import nl.martijnmuijsers.minecraft.achievements.achievement.Achievement;
import nl.martijnmuijsers.minecraft.achievements.achievement.progress.Progress;

public abstract class RetrievalNode implements RetrievalNodeSubscriber {
	
	// Getting the value
	
	/**
	 * @param player can be null if getSetOfPotentiallyRelevantPlayers is true
	 * @return an empty optional if the retrieval does not make sense (to be interpreted as a default such as false by the parent node)
	 */
	public abstract Optional<Object> get(Player player, Object context, boolean getSetOfPotentiallyRelevantPlayers);
	
	/**
	 * @return null if not applicable or not gettable at this time
	 */
	public abstract @Nullable Progress getProgress(Player player);
	
	// Subscribing to updates
	
	private List<RetrievalNodeSubscriber> subscribers = null;
	
	public void subscribe(RetrievalNodeSubscriber subscriber) {
		if (subscribers == null) {
			subscribers = new ArrayList<>();
		}
		subscribers.add(subscriber);
	}
	
	@Override
	public void wasUpdated(RetrievalNode node, Player player) {
		if (subscribers == null) {
			return;
		}
		for (RetrievalNodeSubscriber subscriber : subscribers) {
			subscriber.wasUpdated(this, player);
		}
	}
	
	public Optional<Achievement> getOwningAchievement() {
		if (subscribers != null) {
			for (RetrievalNodeSubscriber subscriber : subscribers) {
				if (subscriber instanceof Achievement) {
					return Optional.of((Achievement) subscriber);
				}
				if (subscriber instanceof RetrievalNode) {
					Optional<Achievement> subscriberOwningAchievement = ((RetrievalNode) subscriber).getOwningAchievement();
					if (subscriberOwningAchievement.isPresent()) {
						return subscriberOwningAchievement;
					}
				}
			}
		}
		return Optional.empty();
	}
	
	public String getOwningAchievementString() {
		return getOwningAchievement().map(Achievement::getId).orElse("<none or unknown>");
	}
	
	public String toFormattedString() {
		return toFormattedString(0);
	}
	
	public abstract String toFormattedString(int tabs);
	
	public abstract String toCondensedString();
	
	@Override
	public String toString() {
		return toFormattedString();
	}
	
}
