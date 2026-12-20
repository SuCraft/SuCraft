package nl.martijnmuijsers.minecraft.timeandweather.command;

import org.bukkit.entity.Player;

import nl.martijnmuijsers.minecraft.timeandweather.activity.VoteActivity;
import nl.martijnmuijsers.minecraft.timeandweather.main.MartijnsTimeAndWeatherPlugin;
import nl.martijnmuijsers.util.minecraft.activity.ActivityManager;
import nl.martijnmuijsers.util.minecraft.command.TabCompletion;
import nl.martijnmuijsers.util.minecraft.command.TypicalCommand;
import nl.martijnmuijsers.util.minecraft.command.TypicalCommandManager;

public class CommandManager extends TypicalCommandManager {
	
	private static CommandManager instance;
	public static CommandManager instance() {
		if (instance == null) {
			instance = new CommandManager();
		}
		return instance;
	}
	
	private CommandManager() {
		super(MartijnsTimeAndWeatherPlugin.instance());
	}
	
	public static final TypicalCommand[] commands = {
			
			TypicalCommand.createOnlyPlayer(CommandName.TIME.name, (player, command, label, arguments) -> {
				CommandManager.instance().processTimeOrWeatherCommand(player);
			}, TabCompletion.EMPTY),
			
			TypicalCommand.createOnlyPlayer(CommandName.WEATHER.name, (player, command, label, arguments) -> {
				CommandManager.instance().processTimeOrWeatherCommand(player);
			}, TabCompletion.EMPTY)
			
	};
	
	@Override
	public TypicalCommand[] getCommands() {
		return commands;
	}
	
	public void processTimeOrWeatherCommand(Player player) {
		ActivityManager.instance().startActivity(new VoteActivity(player));
	}
	
}
