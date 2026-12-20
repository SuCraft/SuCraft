package nl.martijnmuijsers.minecraft.votes.vote;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import net.kyori.adventure.text.Component;
import nl.martijnmuijsers.minecraft.rewardtokens.tokens.TokensManager;
import nl.martijnmuijsers.minecraft.votes.event.PlayerVoteEvent;
import nl.martijnmuijsers.minecraft.votes.locale.MartijnsVotesChatDefinition;
import nl.martijnmuijsers.minecraft.votes.main.MartijnsVotesPlugin;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

public class VoteProcessManager implements Listener {
	
	private static VoteProcessManager instance = null;
	public static VoteProcessManager instance() {
		if (instance == null) {
			instance = new VoteProcessManager();
		}
		return instance;
	}
	
	public static Logger logger;
	
	private VoteProcessManager() {
		logger = new Logger(MartijnsVotesPlugin.instance(), "Vote processing");
		logger.info(Logger.initializingText);
		logger.info(Logger.registeringEventsText);
		MartijnsVotesPlugin.instance().registerEvents(this);
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerJoin(PlayerJoinEvent event) {
		scheduleProcessingVotes(event.getPlayer(), 20L*10); // After 10 seconds
	}
	
	public void scheduleProcessingVotes(Player player, long delay) {
		scheduleProcessingVotes(PlayerIdentifier.getByPlayer(player), delay);
	}
	
	public void scheduleProcessingVotes(PlayerIdentifier playerIdentifier, long delay) {
		Bukkit.getScheduler().runTaskLater(MartijnsVotesPlugin.instance(), () -> {
			try {
				Player player = playerIdentifier.getPlayer();
				PlayerVotesList votesList = VotesManager.instance().getVotesList(playerIdentifier);
				List<Vote> voteBatch = new ArrayList<>();
				for (Vote vote : votesList.getVotes()) {
					if (!vote.isProcessed()) {
						voteBatch.add(vote);
					}
				}
				if (!voteBatch.isEmpty()) {
					try {
						List<VoteWebsite> knownVoteWebsites = voteBatch.stream().map(Vote::getWebsite).distinct().filter(website -> !website.equals(VoteWebsite.UNKNOWN)).sorted().collect(Collectors.toList());
						int tokensToAdd = 0;
						for (Vote vote : voteBatch) {
							try {
								tokensToAdd += 2;
								vote.markAsProcessed(false);
							} catch (Exception e) {
								logger.warning("Exception while processing vote:");
								e.printStackTrace();
							}
						}
						if (tokensToAdd > 0) {
							TokensManager.instance().addTokens(playerIdentifier, tokensToAdd);
						}
						logger.info("Processed vote for " + player.getName() + " with websites " + knownVoteWebsites + " for " + tokensToAdd + " Reward Tokens");
//						Component message = Component.empty();
//						String knownWebsiteString;
//						if (knownVoteWebsites.isEmpty()) {
//							knownWebsiteString = "";
//						} else {
//							StringBuilder knownWebsiteStringBuilder = new StringBuilder(" on <%topHighlightColor>" + knownVoteWebsites.get(0).getDisplayName() + "</%topHighlightColor>");
//							for (int i = 1; i < knownVoteWebsites.size(); i++) {
//								if (i == knownVoteWebsites.size() - 1) {
//									knownWebsiteStringBuilder.append(" and ");
//								} else {
//									knownWebsiteStringBuilder.append(", ");
//								}
//								knownWebsiteStringBuilder.append("<%topHighlightColor>" + knownVoteWebsites.get(i).getDisplayName() + "</%topHighlightColor>");
//							}
//							knownWebsiteString = knownWebsiteStringBuilder.toString();
//						}
//						message = message.append(FormattingUtils.formatMiniMessageWithDefinitions(
//								"<%topColor>Thanks for voting" + knownWebsiteString + " :)</%topColor>",
//								"topColor", MartijnsVotesChatDefinition.textColor,
//								"topHighlightColor", MartijnsVotesChatDefinition.textHighlightColor));
//						if (tokensToAdd > 0) {
//							message = message
//									.append(Component.newline())
//									.append(FormattingUtils.formatMiniMessageWithDefinitions(
//											"<%bottomColor><%bottomHighlightColor>%tokens Reward Tokens</%bottomHighlightColor> have been added to your total!</%bottomColor>",
//											"bottomColor", MartijnsVotesChatDefinition.rewardColor,
//											"bottomHighlightColor", MartijnsVotesChatDefinition.rewardHighlightColor,
//											"tokens", "" + tokensToAdd
//									));
//						}
//						player.sendMessage(message);
						Component message = Component.empty();
						Component knownWebsiteComponent = Component.empty();
						if (!knownVoteWebsites.isEmpty()) {
							knownWebsiteComponent = knownWebsiteComponent
									.append(
											Component.text(" on ")
											)
									.append(
											Component.text(knownVoteWebsites.get(0).getDisplayName()).color(MartijnsVotesChatDefinition.textHighlightColor)
											);
							for (int i = 1; i < knownVoteWebsites.size(); i++) {
								if (i == knownVoteWebsites.size() - 1) {
									knownWebsiteComponent = knownWebsiteComponent
											.append(
													Component.text(" and ")
													);
								} else {
									knownWebsiteComponent = knownWebsiteComponent
											.append(
													Component.text(", ")
													);
								}
								knownWebsiteComponent = knownWebsiteComponent
										.append(
												Component.text(knownVoteWebsites.get(i).getDisplayName()).color(MartijnsVotesChatDefinition.textHighlightColor)
												);
							}
						}
						message = message
								.append(
										Component.text("Thanks for voting")
										.append(knownWebsiteComponent)
										.append(
												Component.text(" :)")
												)
										.color(MartijnsVotesChatDefinition.textColor)
										);
						if (tokensToAdd > 0) {
							message = message
									.append(Component.newline())
									.append(
											Component.empty()
											.append(
													Component.text(tokensToAdd + " Reward Tokens").color(MartijnsVotesChatDefinition.rewardHighlightColor)
													)
											.append(
													Component.text(" have been added to your total!")
													)
											.color(MartijnsVotesChatDefinition.rewardColor)
											);
						}
						player.sendMessage(message);
						Map<VoteWebsite, Integer> votesByWebsite = new HashMap<>();
						for (Vote vote : voteBatch) {
							votesByWebsite.put(vote.getWebsite(), votesByWebsite.getOrDefault(vote.getWebsite(), 0) + 1);
						}
						Bukkit.getPluginManager().callEvent(new PlayerVoteEvent(player, votesByWebsite));
					} catch (Exception e) {
						logger.warning("Exception while processing vote batch:");
						e.printStackTrace();
					}
					VotesManager.instance().saveToDatabase(votesList);
				}
			} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		}, delay);
	}
	
}
