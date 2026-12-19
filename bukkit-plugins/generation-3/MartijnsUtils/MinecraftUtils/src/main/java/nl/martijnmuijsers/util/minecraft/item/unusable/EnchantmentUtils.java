package nl.martijnmuijsers.util.minecraft.item.unusable;

import java.util.Optional;

import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;

import lombok.experimental.UtilityClass;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import nl.martijnmuijsers.util.minecraft.string.MinecraftLocaleManager;

@UtilityClass
public class EnchantmentUtils {
	
	public String getEnchantmentDisplayName(Enchantment enchantment) {
		String namespace = enchantment.getKey().getNamespace();
		String key = enchantment.getKey().getKey();
		return Optional.ofNullable(MinecraftLocaleManager.instance().getString("enchantment." + namespace + "." + key)).orElse(key);
	}
	
	public TextColor getEnchantmentDisplayColor(Enchantment enchantment) {
		return enchantment.getKey().getKey().endsWith("_curse") ? NamedTextColor.RED : NamedTextColor.GRAY;
	}
	
	public String getEnchantmentLevelDisplayText(int level) {
		return Optional.ofNullable(MinecraftLocaleManager.instance().getString("enchantment.level." + level)).orElse("" + level);
	}
	
	/*
	@Deprecated
	public String getStandardColoredString(Enchantment enchantment) {
		return EnchantmentUtils.getEnchantmentDisplayColor(enchantment) + EnchantmentUtils.getEnchantmentDisplayName(enchantment);
	}
	*/
	
	/*
	@Deprecated
	public String getStandardColoredString(Enchantment enchantment, int level) {
		String string = getStandardColoredString(enchantment);
		if (level != 1 || !isMaxLevel1(enchantment)) {
			string += " " + EnchantmentUtils.getEnchantmentLevelDisplayText(level);
		}
		return string;
	}
	*/
	
	public Component getStandardColoredComponent(Enchantment enchantment) {
		return Component.text(EnchantmentUtils.getEnchantmentDisplayName(enchantment)).color(EnchantmentUtils.getEnchantmentDisplayColor(enchantment));
		//return FormattingUtils.formatMiniMessageWithDefinitions("<%color>%name</%color>", "name", EnchantmentUtils.getEnchantmentDisplayName(enchantment), "color", EnchantmentUtils.getEnchantmentDisplayColor(enchantment).name().toLowerCase());
	}
	
	public Component getStandardColoredComponent(Enchantment enchantment, int level) {
		Component component = getStandardColoredComponent(enchantment);
		if (level != 1 || !isMaxLevel1(enchantment)) {
			component = component
					.append(
							Component.text(" " + EnchantmentUtils.getEnchantmentLevelDisplayText(level)).color(EnchantmentUtils.getEnchantmentDisplayColor(enchantment))
							);
			//component = component.append(FormattingUtils.formatMiniMessageWithDefinitions("<%color> %level</%color>", "level", EnchantmentUtils.getEnchantmentLevelDisplayText(level), "color", EnchantmentUtils.getEnchantmentDisplayColor(enchantment).name().toLowerCase()));
		}
		return component;
	}
	
	public boolean isMaxLevel1(Enchantment enchantment) {
		return enchantment.getMaxLevel() == 1;
	}
	
	public int getLevel(ItemStack itemStack, Enchantment enchantment) {
		if (itemStack == null || itemStack.getType().isAir()) {
			return 0;
		}
		if (itemStack.hasItemMeta()) {
			ItemMeta itemMeta = itemStack.getItemMeta();
			if (itemMeta instanceof EnchantmentStorageMeta) {
				EnchantmentStorageMeta enchantmentStorageMeta = (EnchantmentStorageMeta) itemMeta;
				Integer storedLevel = enchantmentStorageMeta.getStoredEnchants().get(enchantment);
				if (storedLevel != null) {
					return storedLevel;
				}
			}
		}
		return itemStack.getEnchantments().getOrDefault(enchantment, 0);
	}
	
}
