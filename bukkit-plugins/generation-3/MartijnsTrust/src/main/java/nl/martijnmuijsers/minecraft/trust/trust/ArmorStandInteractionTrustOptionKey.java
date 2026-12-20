package nl.martijnmuijsers.minecraft.trust.trust;

import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import lombok.EqualsAndHashCode;
import net.kyori.adventure.text.format.TextColor;

@EqualsAndHashCode(callSuper = true)
public class ArmorStandInteractionTrustOptionKey extends TrustOptionKey<ArmorStandInteractionTrustOptionKeyValue> {
	
	public ArmorStandInteractionTrustOptionKey(long orderIndex, String name, ArmorStandInteractionTrustOptionKeyValue defaultValue, ItemStack baseItemStack, String itemStackDisplayName, String itemStackDescriptionLore) {
		super(orderIndex, name, defaultValue, baseItemStack, itemStackDisplayName, itemStackDescriptionLore);
	}
	
	@Override
	public String serializeValue(ArmorStandInteractionTrustOptionKeyValue value) {
		return value.getSerial();
	}
	
	@Override
	public ArmorStandInteractionTrustOptionKeyValue deserializeValue(String serial) {
		for (ArmorStandInteractionTrustOptionKeyValue value : ArmorStandInteractionTrustOptionKeyValue.values()) {
			if (value.getSerial().equals(serial)) {
				return value;
			}
		}
		throw new IllegalArgumentException("Invalid serial provided to ArmorStandInteractionTrustOptionKey.deserializeValue: " + serial);
	}
	
	@Override
	public List<ArmorStandInteractionTrustOptionKeyValue> getPossibleValues() {
		return ArmorStandInteractionTrustOptionKeyValue.possibleValues;
	}
	
	@Override
	public String getValueDisplayString(ArmorStandInteractionTrustOptionKeyValue value)  {
		return value.getDisplayString();
	}
	
	@Override
	public @Nullable TextColor getValueDisplayTextColor(ArmorStandInteractionTrustOptionKeyValue value)  {
		return value.getDisplayTextColor();
	}
	
	@Override
	@Deprecated
	public @Nullable ChatColor getValueDisplayChatColor(ArmorStandInteractionTrustOptionKeyValue value)  {
		return value.getDisplayChatColor();
	}
	
}
