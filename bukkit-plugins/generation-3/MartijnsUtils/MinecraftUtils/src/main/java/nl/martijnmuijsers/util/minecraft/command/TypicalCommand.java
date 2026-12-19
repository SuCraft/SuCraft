package nl.martijnmuijsers.util.minecraft.command;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.PluginCommand;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public class TypicalCommand {
	
	@Getter
	private final String name;
	@Getter
	private final CommandAction action;
	@Getter
	private final TabCompletion tabCompletion;
	
	/**
	 * @return null if the command isn't registered with Bukkit
	 */
	public PluginCommand getCommand() {
		return Bukkit.getPluginCommand(name);
	}
	
	public boolean matches(Command command) {
		return name.equals(command.getName());
	}
	
	public static TypicalCommand create(String name, CommandAction action, TabCompletion tabCompletion, boolean filterTabCompletionOnPrefix) {
		return new TypicalCommand(name, action, filterTabCompletionOnPrefix?new FilteredOnPrefixTabCompletion(tabCompletion, true):tabCompletion);
	}
	
	public static TypicalCommand create(String name, CommandAction action, TabCompletion tabCompletion) {
		return create(name, action, tabCompletion, true);
	}
	
	public static TypicalCommand create(String name, CommandAction action) {
		return create(name, action, TabCompletion.DEFAULT, false);
	}
	
	public static TypicalCommand createOnlyPlayer(String name, OnlyPlayerCommandAction action, TabCompletion tabCompletion, boolean filterTabCompletionOnPrefix) {
		return create(name, action, tabCompletion, filterTabCompletionOnPrefix);
	}
	
	public static TypicalCommand createOnlyPlayer(String name, OnlyPlayerCommandAction action, TabCompletion tabCompletion) {
		return create(name, action, tabCompletion);
	}
	
	public static TypicalCommand createOnlyPlayer(String name, OnlyPlayerCommandAction action, OnlyPlayerTabCompletion tabCompletion, boolean filterTabCompletionOnPrefix) {
		return create(name, action, tabCompletion, filterTabCompletionOnPrefix);
	}
	
	public static TypicalCommand createOnlyPlayer(String name, OnlyPlayerCommandAction action, OnlyPlayerTabCompletion tabCompletion) {
		return create(name, action, tabCompletion);
	}
	
	public static TypicalCommand createOnlyPlayer(String name, OnlyPlayerCommandAction action) {
		return create(name, action);
	}
	
}
