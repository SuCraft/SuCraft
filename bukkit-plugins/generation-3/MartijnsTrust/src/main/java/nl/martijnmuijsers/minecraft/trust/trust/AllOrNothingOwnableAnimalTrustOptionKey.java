package nl.martijnmuijsers.minecraft.trust.trust;

import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import lombok.EqualsAndHashCode;
import net.kyori.adventure.text.format.TextColor;

@EqualsAndHashCode(callSuper = true)
public class AllOrNothingOwnableAnimalTrustOptionKey extends TrustOptionKey<AllOrNothingOwnableAnimalTrustOptionKeyValue> {
	
	public AllOrNothingOwnableAnimalTrustOptionKey(long orderIndex, String name, AllOrNothingOwnableAnimalTrustOptionKeyValue defaultValue, ItemStack baseItemStack, String itemStackDisplayName, String itemStackDescriptionLore) {
		super(orderIndex, name, defaultValue, baseItemStack, itemStackDisplayName, itemStackDescriptionLore);
	}
	
	@Override
	public String serializeValue(AllOrNothingOwnableAnimalTrustOptionKeyValue value) {
		return value.getSerial();
	}
	
	@Override
	public AllOrNothingOwnableAnimalTrustOptionKeyValue deserializeValue(String serial) {
		for (AllOrNothingOwnableAnimalTrustOptionKeyValue value : AllOrNothingOwnableAnimalTrustOptionKeyValue.values()) {
			if (value.getSerial().equals(serial)) {
				return value;
			}
		}
		throw new IllegalArgumentException("Invalid serial provided to AllOrNothingOwnableAnimalTrustOptionKey.deserializeValue: " + serial);
	}
	
	@Override
	public List<AllOrNothingOwnableAnimalTrustOptionKeyValue> getPossibleValues() {
		return AllOrNothingOwnableAnimalTrustOptionKeyValue.possibleValues;
	}
	
	@Override
	public String getValueDisplayString(AllOrNothingOwnableAnimalTrustOptionKeyValue value)  {
		return value.getDisplayString();
	}
	
	@Override
	public @Nullable TextColor getValueDisplayTextColor(AllOrNothingOwnableAnimalTrustOptionKeyValue value)  {
		return value.getDisplayTextColor();
	}
	
	@Override
	@Deprecated
	public @Nullable ChatColor getValueDisplayChatColor(AllOrNothingOwnableAnimalTrustOptionKeyValue value)  {
		return value.getDisplayChatColor();
	}
	
}
