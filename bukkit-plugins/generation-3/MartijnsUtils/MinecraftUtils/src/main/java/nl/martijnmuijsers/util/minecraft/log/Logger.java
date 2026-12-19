package nl.martijnmuijsers.util.minecraft.log;

import java.util.function.Supplier;

import org.bukkit.Bukkit;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;
import nl.martijnmuijsers.util.minecraft.plugin.TypicalPlugin;

@RequiredArgsConstructor
public class Logger {
	
	public static final String
	enablingText = "Enabling...",
	enabledText = "Enabled!",
	disablingText = "Disabling...",
	disabledText = "Disabled!",
	creatingManagersText = "Creating managers...",
	initializingText = "Initializing...",
	registeringEventsText = "Registering events...",
	creatingDirectoriesText = "Creating directories...",
	initializingDatabaseConnectionText = "Initializing database connection...",
	connectingToDatabaseText = "Connecting to database...",
	creatingDatabaseTableText = "Creating database tables...",
	readingFromDatabaseText = "Reading from database...",
	noOldDataToImportText = "No old data to import",
	importingOldDataText = "Importing old data...",
	readingFromConfigurationText = "Reading from configuration...",
	schedulingTasksText = "Scheduling tasks...",
	schedulingBackupTask = "Scheduling backup task...",
	nullSubActivityText = "A subactivity to start was null, did the player just log out? This shouldn't happen!";
	
	@Getter@Accessors(fluent = true)
	private final boolean debugEnabled;
	private final TypicalPlugin plugin;
	private final Logger parent;
	private final String name;
	
	/**
	 * @deprecated Replaced by SuCraft-Core
	 */
	@Deprecated
	public Logger(boolean debugEnabled, String name) {
		this(debugEnabled, null, null, name);
	}
	
	/**
	 * @deprecated Replaced by SuCraft-Core
	 */
	@Deprecated
	public Logger(Logger parent, String name) {
		this(parent.debugEnabled, null, parent, name);
	}
	
	/**
	 * @deprecated Replaced by SuCraft-Core
	 */
	@Deprecated
	public Logger(TypicalPlugin plugin) {
		this(plugin.isDebugLoggingEnabled(), plugin, null, null);
	}
	
	/**
	 * @deprecated Replaced by SuCraft-Core
	 */
	@Deprecated
	public Logger(TypicalPlugin plugin, String name) {
		this(new Logger(plugin), name);
	}
	
	private String prefixMessage(String message) {
		if (name != null) {
			return "[" + name + "] " + message;
		}
		return message;
	}
	
	public void color(String message) {
		String resultingMessage = prefixMessage(message);
		if (parent != null) {
			parent.color(resultingMessage);
			return;
		}
		if (plugin != null) {
			resultingMessage = "[" + plugin.getName() + "] " + resultingMessage;
		}
		Bukkit.getConsoleSender().sendMessage(resultingMessage);
	}
	
	public void debug(Supplier<String> messageSupplier) {
		if (!debugEnabled) {
			return;
		}
		String message = messageSupplier.get();
		message = prefixMessage(message);
		message = "[DEBUG] " + message;
		if (plugin != null) {
			plugin.getLogger().info(message);
			return;
		}
		if (parent != null) {
			parent.info(message);
			return;
		}
		systemPrint(message);
	}
	
	public void info(String message) {
		String resultingMessage = prefixMessage(message);
		if (plugin != null) {
			plugin.getLogger().info(resultingMessage);
			return;
		}
		if (parent != null) {
			parent.info(resultingMessage);
			return;
		}
		systemPrint(resultingMessage);
	}
	
	public void warning(String message) {
		String resultingMessage = prefixMessage(message);
		if (plugin != null) {
			plugin.getLogger().warning(resultingMessage);
			return;
		}
		if (parent != null) {
			parent.warning(resultingMessage);
			return;
		}
		systemPrint("[WARN] " + resultingMessage);
	}
	
	public void severe(String message) {
		String resultingMessage = prefixMessage(message);
		if (plugin != null) {
			plugin.getLogger().severe(resultingMessage);
			return;
		}
		if (parent != null) {
			parent.severe(resultingMessage);
			return;
		}
		systemPrint("[SEVERE] " + resultingMessage);
	}
	
	public void infoOrWarning(String message, boolean useWarning) {
		if (useWarning) {
			warning(message);
		} else {
			info(message);
		}
	}
	
	private static void systemPrint(String message) {
		// The console adds a line ending, so using System.out.print instead of System.out.println
		//System.out.print(message);
		// ^ EDIT: Not anymore, so we use println again instead of print
		System.out.println(message);
	}
	
}
