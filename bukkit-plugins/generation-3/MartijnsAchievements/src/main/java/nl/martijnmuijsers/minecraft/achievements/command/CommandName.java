package nl.martijnmuijsers.minecraft.achievements.command;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum CommandName {
	
	CHECK_ACHIEVEMENTS("ach"),
	CHECK_ACHIEVEMENT_HIGHSCORES("highscores"),
	GRANT_ACHIEVEMENT("grantach"),
	TEST_EXPERIENCE_IN_EVERYTHING_ACHIEVEMENT("testeverythingach"),
	CHECK_PROGRESS("progress");
	
	public final String name;
	
}
