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
public enum CanAccessOrRemoveTrustOptionKeyValue {
	
	NO("false", "No", NamedTextColor.RED, ChatColor.RED, false, false, false),
	YES("true", "Yes", NamedTextColor.GREEN, ChatColor.GREEN, true, false, false),
	//CREMOVE("cremove", "Yes" + ChatColor.DARK_GRAY + " + " + ChatColor.DARK_GREEN + "/cremove", ChatColor.DARK_GREEN, true, true, false),
	ALWAYS_BREAK("always_break", "Yes" + ChatColor.GRAY + " & " + ChatColor.AQUA + "remove"/*"Yes" + ChatColor.DARK_GRAY + " + " + ChatColor.DARK_GREEN + "/cremove" + ChatColor.DARK_GRAY + " + " + ChatColor.DARK_GREEN + "instant break"*/, NamedTextColor.AQUA, ChatColor.AQUA/*DARK_GREEN*/, true, true, true);
	
	String serial;
	String displayString;
	TextColor displayTextColor;
	@Deprecated
	ChatColor displayChatColor;
	@Accessors(fluent = true)
	boolean canAccess, canCRemove, canBreak;
	
	public boolean canRemove(boolean isBreak) {
		return isBreak ? canBreak : canCRemove;
	}
	
	public static List<CanAccessOrRemoveTrustOptionKeyValue> possibleValues = Arrays.asList(values());
	
}
