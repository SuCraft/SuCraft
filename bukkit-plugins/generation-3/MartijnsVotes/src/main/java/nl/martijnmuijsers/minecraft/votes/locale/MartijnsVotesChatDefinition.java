package nl.martijnmuijsers.minecraft.votes.locale;

import lombok.experimental.UtilityClass;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;

@UtilityClass
public class MartijnsVotesChatDefinition {
	
	public final TextColor
	textColor = TextColor.fromCSSHexString("#29C529"),
	textHighlightColor = NamedTextColor.GREEN,
	rewardColor = TextColor.fromCSSHexString("#45D9D9"),
	rewardHighlightColor = NamedTextColor.AQUA;
	
}
