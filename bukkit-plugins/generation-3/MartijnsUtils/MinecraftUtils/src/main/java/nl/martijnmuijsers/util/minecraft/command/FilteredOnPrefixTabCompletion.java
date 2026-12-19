package nl.martijnmuijsers.util.minecraft.command;

import java.util.List;
import java.util.stream.Collectors;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class FilteredOnPrefixTabCompletion implements TabCompletion {
	
	private final TabCompletion subTabCompletion;
	private final boolean ignoreCase;
	
	@Override
	public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] arguments) {
		List<String> completions = subTabCompletion.onTabComplete(sender, command, alias, arguments);
		if (completions == null) {
			return null;
		}
		if (arguments.length == 0) {
			return completions;
		}
		String lastArgument = arguments[arguments.length-1].trim();
		if (lastArgument.isEmpty()) {
			return completions;
		}
		if (ignoreCase) {
			lastArgument = lastArgument.toLowerCase();
		}
		final String finalLastArgument = lastArgument;
		return completions.stream().filter(completion -> (ignoreCase?completion.toLowerCase():completion).startsWith(finalLastArgument)).collect(Collectors.toList());
	}
	
}
