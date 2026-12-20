package nl.martijnmuijsers.minecraft.votes.votifier;

import java.util.Optional;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import com.vexsoftware.votifier.model.VotifierEvent;

import nl.martijnmuijsers.minecraft.votes.main.MartijnsVotesPlugin;
import nl.martijnmuijsers.minecraft.votes.vote.Vote;
import nl.martijnmuijsers.minecraft.votes.vote.VoteProcessManager;
import nl.martijnmuijsers.minecraft.votes.vote.VoteWebsite;
import nl.martijnmuijsers.minecraft.votes.vote.VotesManager;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public class VotifierManager implements Listener {
	
	private static VotifierManager instance = null;
	public static VotifierManager instance() {
		if (instance == null) {
			instance = new VotifierManager();
		}
		return instance;
	}
	
	public static Logger logger;
	
	private VotifierManager() {
		logger = new Logger(MartijnsVotesPlugin.instance(), "Votifier hook");
		logger.info(Logger.initializingText);
		logger.info(Logger.registeringEventsText);
		MartijnsVotesPlugin.instance().registerEvents(this);
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onVotifier(VotifierEvent event) {
		com.vexsoftware.votifier.model.Vote votifierVote = event.getVote();
		String playerName = votifierVote.getUsername();
		logger.info("Received a Votifier vote for " + playerName + " on service " + event.getVote().getServiceName() + " from address " + event.getVote().getAddress());
		Optional<PlayerIdentifier> optionalPlayerIdentifier = PlayerIdentifier.getByCaseInsensitiveName(playerName, false);
		if (optionalPlayerIdentifier.isPresent()) {
			PlayerIdentifier playerIdentifier = optionalPlayerIdentifier.get();
			VoteWebsite website = VoteWebsite.getByVotifierServiceName(votifierVote.getServiceName());
			if (website == VoteWebsite.UNKNOWN) {
				logger.warning("For a vote by '" + playerName + "' for service name '" + votifierVote.getServiceName() + "', no vote website with the given service name exists (using UNKNOWN instead)");
			}
			Vote vote = Vote.createNewForNow(playerIdentifier, website);
			VotesManager.instance().getVotesList(playerIdentifier).addVote(vote, true);
			VoteProcessManager.instance().scheduleProcessingVotes(playerIdentifier, 1);
		}
	}
	
}
