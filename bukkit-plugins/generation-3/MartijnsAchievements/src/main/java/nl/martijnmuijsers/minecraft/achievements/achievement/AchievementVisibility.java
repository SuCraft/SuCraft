package nl.martijnmuijsers.minecraft.achievements.achievement;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@Getter
public enum AchievementVisibility {
	
	VISIBLE(true, true, true, true),
	SECRET(false, true, true, false),
	HIDDEN(true, false, true, true),
	HIDDEN_SECRET(false, false, false, false);
	
	@Accessors(fluent = true)
	boolean allowsToSeeDescription;
	@Accessors(fluent = true)
	boolean allowsToSeeInList;
	@Accessors(fluent = true)
	boolean allowsToSeeInCommandCompletion;
	@Accessors(fluent = true)
	boolean allowsToSeeProgress;
	
}
