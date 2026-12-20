package nl.martijnmuijsers.minecraft.trust.trust;

import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import lombok.EqualsAndHashCode;
import net.kyori.adventure.text.format.TextColor;

@EqualsAndHashCode(callSuper = true)
public class CanAccessOrRemoveTrustOptionKey extends TrustOptionKey<CanAccessOrRemoveTrustOptionKeyValue> {
	
	public CanAccessOrRemoveTrustOptionKey(long orderIndex, String name, CanAccessOrRemoveTrustOptionKeyValue defaultValue, ItemStack baseItemStack, String itemStackDisplayName, String itemStackDescriptionLore) {
		super(orderIndex, name, defaultValue, baseItemStack, itemStackDisplayName, itemStackDescriptionLore);
	}
	
	@Override
	public String serializeValue(CanAccessOrRemoveTrustOptionKeyValue value) {
		return value.getSerial();
	}
	
	@Override
	public CanAccessOrRemoveTrustOptionKeyValue deserializeValue(String serial) {
		for (CanAccessOrRemoveTrustOptionKeyValue value : CanAccessOrRemoveTrustOptionKeyValue.values()) {
			if (value.getSerial().equals(serial)) {
				return value;
			}
		}
		throw new IllegalArgumentException("Invalid serial provided to CanAccessOrRemoveTrustOptionKey.deserializeValue: " + serial);
	}
	
	@Override
	public List<CanAccessOrRemoveTrustOptionKeyValue> getPossibleValues() {
		return CanAccessOrRemoveTrustOptionKeyValue.possibleValues;
	}
	
	@Override
	public String getValueDisplayString(CanAccessOrRemoveTrustOptionKeyValue value)  {
		return value.getDisplayString();
	}
	
	@Override
	public @Nullable TextColor getValueDisplayTextColor(CanAccessOrRemoveTrustOptionKeyValue value)  {
		return value.getDisplayTextColor();
	}
	
	@Override
	@Deprecated
	public @Nullable ChatColor getValueDisplayChatColor(CanAccessOrRemoveTrustOptionKeyValue value)  {
		return value.getDisplayChatColor();
	}
	
}
