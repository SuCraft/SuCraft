package nl.martijnmuijsers.util.minecraft.string;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import lombok.experimental.UtilityClass;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;

@UtilityClass
public class MinecraftStringUtils {
	
	public void broadcastMessage(String message) {
		for (Player player : Bukkit.getOnlinePlayers()) {
			player.sendMessage(message);
		}
		Bukkit.getConsoleSender().sendMessage(message);
	}
	
	// Will not execute replacements for characters that make up a ChatColor
	public String replaceCharacterSkipChatColors(String string, char original, char replacement) {
		StringBuilder stringBuilder = new StringBuilder();
		int index = 0;
		forEachIndex: while (index < string.length()) {
			for (ChatColor chatColor : ChatColor.values()) {
				if (string.startsWith(""+chatColor, index)) {
					stringBuilder.append(""+chatColor);
					index += (""+chatColor).length();
					continue forEachIndex;
				}
			}
			if (string.charAt(index) == original) {
				stringBuilder.append(replacement);
			} else {
				stringBuilder.append(string.charAt(index));
			}
			index++;
		}
		return stringBuilder.toString();
	}
	
	// Will not execute replacements for characters that make up a ChatColor
	public String replaceCharactersSkipChatColors(String string, String originals, String replacements) {
		String replacedString = string;
		for (int i = 0; i < originals.length(); i++) {
			replacedString = replaceCharacterSkipChatColors(replacedString, originals.charAt(i), replacements.charAt(i));
		}
		return replacedString;
	}
	
	public final String subscriptOriginals = "0123456789()-=+";
	public final String subscriptReplacements = "\u2080\u2081\u2082\u2083\u2084\u2085\u2086\u2087\u2088\u2089\u208d\u208e\u208b\u208c\u208a";
	
	public String toSubscriptSkipChatColors(String string) {
		return replaceCharactersSkipChatColors(string, subscriptOriginals, subscriptReplacements);
	}
	
	public String getComponentString(Component component) {
		StringBuilder stringBuilder = new StringBuilder("");
		addComponentStringToStringBuilder(component, stringBuilder);
		return stringBuilder.toString();
	}
	
	private void addComponentStringToStringBuilder(Component component, StringBuilder stringBuilder) {
		if (component instanceof TextComponent) {
			TextComponent textComponent = (TextComponent) component;
			stringBuilder.append(textComponent.content());
		}
		for (Component child : component.children()) {
			addComponentStringToStringBuilder(child, stringBuilder);
		}
	}
	
}
