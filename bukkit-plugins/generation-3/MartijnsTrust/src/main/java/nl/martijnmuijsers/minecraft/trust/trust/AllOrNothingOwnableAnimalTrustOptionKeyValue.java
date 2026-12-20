package nl.martijnmuijsers.minecraft.trust.trust;

import java.util.Arrays;
import java.util.List;

import org.bukkit.ChatColor;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;

@RequiredArgsConstructor@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)@Getter
public enum AllOrNothingOwnableAnimalTrustOptionKeyValue implements OwnableAnimalTrustOptionKeyValue {
	
	NO("false", "No", NamedTextColor.RED, ChatColor.RED, false),
	EVERYTHING("everything", "Yes", NamedTextColor.AQUA, ChatColor.AQUA, true);
	
	String serial;
	String displayString;
	TextColor displayTextColor;
	@Deprecated
	ChatColor displayChatColor;
	@Accessors(fluent = true)
	boolean canDoEverything;
	
	public static List<AllOrNothingOwnableAnimalTrustOptionKeyValue> possibleValues = Arrays.asList(values());
	
}
