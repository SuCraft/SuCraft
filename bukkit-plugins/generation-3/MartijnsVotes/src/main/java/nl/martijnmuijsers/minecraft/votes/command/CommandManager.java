package nl.martijnmuijsers.minecraft.votes.command;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import nl.martijnmuijsers.minecraft.votes.locale.MartijnsVotesChatDefinition;
import nl.martijnmuijsers.minecraft.votes.main.MartijnsVotesPlugin;
import nl.martijnmuijsers.minecraft.votes.vote.PlayerVotesList;
import nl.martijnmuijsers.minecraft.votes.vote.VoteWebsite;
import nl.martijnmuijsers.minecraft.votes.vote.VotesManager;
import nl.martijnmuijsers.util.minecraft.command.TabCompletion;
import nl.martijnmuijsers.util.minecraft.command.TypicalCommand;
import nl.martijnmuijsers.util.minecraft.command.TypicalCommandManager;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public class CommandManager extends TypicalCommandManager {

	private static CommandManager instance;
	public static CommandManager instance() {
		if (instance == null) {
			instance = new CommandManager();
		}
		return instance;
	}

	private CommandManager() {
		super(MartijnsVotesPlugin.instance());
	}

	public static final TypicalCommand[] commands = {

			TypicalCommand.createOnlyPlayer(CommandName.VOTE_INFO.name, (player, command, label, arguments) -> {

				PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(player);
				PlayerVotesList votesList = VotesManager.instance().getVotesList(playerIdentifier);

				Component message = Component.empty();
				message = message
						//.append(MineDown.parse("[It would be really nice of you to vote on several websites. Each vote helps, and means more people can join the server :)](green)"));
//						.append(FormattingUtils.formatMiniMessageWithDefinitions(
//								"<%color>It would be really nice of you to vote on several websites. Each vote helps, and means more people can join the server :)</%color>",
//								"color", MartijnsVotesChatDefinition.textHighlightColor
//						));
						.append(
								Component.text("It would be really nice of you to vote on several websites. Each vote helps, and means more people can join the server :)").color(MartijnsVotesChatDefinition.textHighlightColor)
								);
				message = message
						.append(Component.newline())
						//.append(MineDown.parse("[Each vote also gives you [2 Reward Tokens](aqua) (so voting on all sites below gives you the same as 2 hours of playing!)](#45D9D9)"));
//						.append(FormattingUtils.formatMiniMessageWithDefinitions(
//								"<%color>Each vote also gives you <%highlight_color>2 Reward Tokens</%highlight_color>!</%color>",
//								"color", MartijnsVotesChatDefinition.rewardColor,
//								"highlight_color", MartijnsVotesChatDefinition.rewardHighlightColor
//						));
						.append(
								Component.join(JoinConfiguration.separator(Component.empty()),
										Component.text("Each vote also gives you "),
										Component.text("2 Reward Tokens").color(MartijnsVotesChatDefinition.rewardHighlightColor),
										Component.text("!")
										)
								.color(MartijnsVotesChatDefinition.rewardColor)
								);
				for (VoteWebsite website : VoteWebsite.values()) {
					if (website != VoteWebsite.UNKNOWN) {
						boolean hasRecentlyVoted = votesList.hasRecentlyVotedFor(website);
						String url = website.getURL(player.getName());
						message = message
								.append(Component.newline())
//								.append(FormattingUtils.formatMiniMessageWithDefinitions(
//										"<click:open_url:%url><hover:show_text:'<gray>%url</gray>'><%nonFocusColor>➲ </%nonFocusColor></hover>" + (hasRecentlyVoted ? "<st>" : "") + "<%displayFormat><%focusColor>%displayName</%focusColor></%displayFormat></click>",
//										"nonFocusColor", hasRecentlyVoted ?  : "gray",
//										"focusColor", hasRecentlyVoted ? "" : "white",
//										"displayFormat", hasRecentlyVoted ? "strikethrough" : "underlined",
//										"url", website.getURL(player.getName()),
//										"displayName", website.getDisplayName()
//								));
								.append(
										Component.join(JoinConfiguration.separator(Component.empty()),
												Component.text("\u27B2 ").color(hasRecentlyVoted ? TextColor.fromCSSHexString("#737373") : NamedTextColor.GRAY).hoverEvent(HoverEvent.showText(Component.text(url).color(NamedTextColor.GRAY))),
												Component.text(website.getDisplayName()).color(hasRecentlyVoted ? TextColor.fromCSSHexString("#D1D1D1") : NamedTextColor.WHITE).decorate(hasRecentlyVoted ? TextDecoration.STRIKETHROUGH : TextDecoration.UNDERLINED)
												)
										.clickEvent(ClickEvent.openUrl(url))
										);
						/*message = message
								.append(Component.newline())
								.append(MineDown.parse("[[➲ ](%nonFocusColor)(hover=[%url](gray))[%displayname](%focusColor)" + formatLink + "](open_url=%url)",
										"%nonFocusColor", nonFocusColor, "%focusColor", focusColor, "%url", website.getURL(), "%displayname", website.getDisplayName()));*/
						/*message = message
								.append(Component.newline())
								.append(Component.empty()
										.append((Component.text("➲ ")
												.color(NamedTextColor.GRAY)
												.hoverEvent(
														Component.text(website.getURL())
														.color(NamedTextColor.GRAY)))
										.append(Component.text(website.getName())
												.color(NamedTextColor.WHITE))
										.clickEvent(ClickEvent.openUrl(website.getURL()))));
								*/
						//messageBuilder.append("\n[➲ ](gray " + website.getURL() + " [" + website.getURL() + "](gray))
					}
				}
				player.sendMessage(message);

			}, TabCompletion.EMPTY)

	};

	@Override
	public TypicalCommand[] getCommands() {
		return commands;
	}

}
