package nl.martijnmuijsers.minecraft.achievements.command;

import lombok.experimental.UtilityClass;
import nl.martijnmuijsers.util.minecraft.command.SubArgument;

@UtilityClass
public class MartijnsAchievementsSubArgument {
	
	public final SubArgument
	ACHIEVEMENTS_TOP = new SubArgument("top", "hiscores", "highscores", "players", "rank", "ranking"),
	ACHIEVEMENTS_SEE = new SubArgument("see", "list", "all", "mine");
	
	public final SubArgument[] ACHIEVEMENTS = {
			ACHIEVEMENTS_TOP,
			ACHIEVEMENTS_SEE
	};
	
}
