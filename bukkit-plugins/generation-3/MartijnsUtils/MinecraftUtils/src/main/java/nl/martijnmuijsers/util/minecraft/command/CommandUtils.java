package nl.martijnmuijsers.util.minecraft.command;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandMap;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import com.sk89q.util.ReflectionUtil;

import lombok.experimental.UtilityClass;
import nl.martijnmuijsers.util.minecraft.log.Logger;

@UtilityClass
public class CommandUtils {
	
	private @Nullable Logger logger = null;
	public @NotNull Logger getLogger() {
		if (logger == null) {
			logger = new Logger(false, "Utils / Command");
		}
		return logger;
	}
	
	private @Nullable CommandMap serverCommandMap = null;
	
	/**
	 * Copied from https://github.com/EngineHub/WorldEdit/blob/master/worldedit-bukkit/src/main/java/com/sk89q/bukkit/util/CommandRegistration.java
	 */
	public @Nullable CommandMap getCommandMap() {
        if (serverCommandMap != null) {
            return serverCommandMap;
        }
		CommandMap commandMap = ReflectionUtil.getField(Bukkit.getPluginManager(), "commandMap");
		if (commandMap == null) {
			logger.warning("Could not retrieve server CommandMap!");
		} else {
			serverCommandMap = commandMap;
		}
		return commandMap;
	}
	
}
