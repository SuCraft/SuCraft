package nl.martijnmuijsers.minecraft.achievements.player.permission;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import nl.martijnmuijsers.util.minecraft.player.permission.TypicalPermission;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum MartijnsAchievementsPermission implements TypicalPermission {
	
	CHECK_ACHIEVEMENTS("martijnsachievements.command.ach"),
	GRANT_ACHIEVEMENTS("martijnsachievements.command.grantach"),
	TEST_EXPERIENCE_IN_EVERYTHING_ACHIEVEMENT("martijnsachievements.command.testeverythingach"),
	CHECK_PROGRESS("martijnsachievements.command.progress");
	
	@Getter
	private final String name;
	
}
