package nl.martijnmuijsers.minecraft.achievements.command;

import java.util.Arrays;
import java.util.stream.Collectors;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import nl.martijnmuijsers.util.minecraft.command.SubArgument;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)@Getter
public enum ProgressCheckable {
	
	// Achievements
	EXPERIENCE_IN_EVERYTHING("Experience in Everything", "experienceineverything"),
	// Advancements
	A_BALANCED_DIET("A Balanced Diet", "abalanceddiet"),
	A_COMPLETE_CATALOGUE("A Complete Catalogue", "acompletecatalogue"),
	ADVENTURING_TIME("Adventuring Time", "adventuringtime"),
	HOT_TOURIST_DESTINATIONS("Hot Tourist Destinations", "hottouristdestinations"),
	MONSTERS_HUNTED("Monsters Hunted", "monstershunted"),
	TWO_BY_TWO("Two by Two", "twobytwo");
	
	ProgressCheckable(@NotNull String displayName, @NotNull String name, @NotNull String... aliases) {
		this.displayName = displayName;
		this.subArgument = new SubArgument(name, aliases);
	}
	
	@NotNull String displayName;
	@NotNull SubArgument subArgument;
	
	public static final @NotNull SubArgument[] subArguments = Arrays.stream(values()).map(ProgressCheckable::getSubArgument).collect(Collectors.toList()).toArray(SubArgument[]::new);
	
	public static @Nullable ProgressCheckable getBySubArgument(@NotNull SubArgument subArgument) {
		for (ProgressCheckable progressCheckable : values()) {
			if (progressCheckable.getSubArgument().equals(subArgument)) {
				return progressCheckable;
			}
		}
		return null;
	}
	
}
