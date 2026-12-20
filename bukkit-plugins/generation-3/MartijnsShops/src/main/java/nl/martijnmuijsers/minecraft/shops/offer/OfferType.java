package nl.martijnmuijsers.minecraft.shops.offer;

import org.apache.commons.lang3.text.WordUtils;
import org.bukkit.ChatColor;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum OfferType {
	
	BUY(0, ChatColor.BLUE, NamedTextColor.BLUE, "buy", "buying", "sell"),
	SELL(1, ChatColor.GOLD, NamedTextColor.GOLD, "sell", "selling", "buy");
	
	private OfferType(int index, ChatColor preferredChatColor, TextColor preferredTextColor, String lowerCaseUseWord, String lowerCaseUseWordActive, String lowerCaseReverseUseWord) {
		this(index, preferredChatColor, preferredTextColor, lowerCaseUseWord, WordUtils.capitalize(lowerCaseUseWord), WordUtils.capitalize(lowerCaseUseWordActive), lowerCaseReverseUseWord);
	}
	
	private OfferType(int index, ChatColor preferredChatColor, TextColor preferredTextColor, String lowerCaseUseWord, String capitalizedUseWord, String capitalizedUseWordActive, String lowerCaseReverseUseWord) {
		this(index, preferredChatColor, preferredTextColor, lowerCaseUseWord, capitalizedUseWord, preferredChatColor + capitalizedUseWord, capitalizedUseWordActive, preferredChatColor + capitalizedUseWordActive, lowerCaseReverseUseWord);
	}
	
	/**
	 * Used for sorting offers on offer type
	 */
	@Getter
	private final int index;
	@Deprecated
	public final ChatColor preferredChatColor;
	public final TextColor preferredTextColor;
	public final String lowerCaseUseWord;
	public final String capitalizedUseWord;
	public final String oneLineDescriptionTypeIdentifier;
	public final String capitalizedUseWordActive;
	public final String oneLineDescriptionTypeIdentifierActive;
	public final String lowerCaseReverseUseWord;
	
}
