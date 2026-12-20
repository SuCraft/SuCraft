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
public enum CanRemoveTrustOptionKeyValue {
	
	NO("false", "No", NamedTextColor.RED, ChatColor.RED, false, false),
	//CREMOVE("cremove", "Yes" + ChatColor.DARK_GRAY + ": " + ChatColor.DARK_GREEN + "/cremove", ChatColor.DARK_GREEN, true, false),
	ALWAYS_BREAK("always_break", "Yes"/*"Yes" + ChatColor.DARK_GRAY + ": " + ChatColor.DARK_GREEN + "/cremove" + ChatColor.DARK_GRAY + " + " + ChatColor.DARK_GREEN + "instant break"*/, NamedTextColor.AQUA, ChatColor.AQUA/*DARK_GREEN*/, true, true);
	
	String serial;
	String displayString;
	TextColor displayTextColor;
	@Deprecated
	ChatColor displayChatColor;
	@Accessors(fluent = true)
	boolean canCRemove, canBreak;
	
	public boolean canRemove(boolean isBreak) {
		return isBreak ? canBreak : canCRemove;
	}
	
	public static List<CanRemoveTrustOptionKeyValue> possibleValues = Arrays.asList(values());
	
}
