package nl.martijnmuijsers.util.minecraft.item.unusable;

import java.util.Optional;

import org.bukkit.NamespacedKey;
import org.bukkit.potion.PotionType;
import org.jetbrains.annotations.NotNull;

import lombok.experimental.UtilityClass;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import nl.martijnmuijsers.util.minecraft.string.MinecraftLocaleManager;

@UtilityClass
public class PotionUtils {

	public @NotNull NamespacedKey getNamespacedKey(@NotNull PotionType type) {
		String key;
		switch (type) {
		case HARMING:
			key = "harming";
			break;
		case HEALING:
			key = "healing";
			break;
		case LEAPING:
			key = "leaping";
			break;
		case REGENERATION:
			key = "renegeration";
			break;
		case SWIFTNESS:
			key = "swiftness";
			break;
		case WATER:
			key = "empty";
			break;
		default:
			key = type.name().toLowerCase();
			break;
		}
		return NamespacedKey.minecraft(key);
	}

	public String getPotionName(@NotNull PotionType type) {
		String key = getNamespacedKey(type).getKey();
		return Optional.ofNullable(MinecraftLocaleManager.instance().getString("item.minecraft.potion.effect." + key)).orElse(key);
	}

	public @NotNull TextColor getTextColor(@NotNull PotionType type) {
		switch (type) {
		case AWKWARD:
		case MUNDANE:
		case THICK:
		case WATER:
			return NamedTextColor.GRAY;
		case HARMING:
		case POISON:
		case SLOWNESS:
		case WEAKNESS:
			return NamedTextColor.RED;
		case FIRE_RESISTANCE:
		case HEALING:
		case INVISIBILITY:
		case LEAPING:
		case LUCK:
		case NIGHT_VISION:
		case REGENERATION:
		case SLOW_FALLING:
		case SWIFTNESS:
		case STRENGTH:
		case WATER_BREATHING:
			return NamedTextColor.BLUE;
		case TURTLE_MASTER:
			return NamedTextColor.DARK_GREEN;
		}
		return NamedTextColor.GRAY;
	}

	/*
	public String getColoredPotionName(@NotNull PotionType type) {
		return getChatColor(type) + "" + getPotionName(type);
	}
	*/

	public Component getColoredPotionNameComponent(@NotNull PotionType type) {
		return Component.text(getPotionName(type)).color(getTextColor(type));
		//return FormattingUtils.formatMiniMessageWithDefinitions("<%color>%name</%color>", "name", getPotionName(type), "color", getChatColor(type).name().toLowerCase());
	}

}
