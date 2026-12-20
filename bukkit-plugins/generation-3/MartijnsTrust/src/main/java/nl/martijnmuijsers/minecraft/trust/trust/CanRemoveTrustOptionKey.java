package nl.martijnmuijsers.minecraft.trust.trust;

import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import lombok.EqualsAndHashCode;
import net.kyori.adventure.text.format.TextColor;

@EqualsAndHashCode(callSuper = true)
public class CanRemoveTrustOptionKey extends TrustOptionKey<CanRemoveTrustOptionKeyValue> {
	
	public CanRemoveTrustOptionKey(long orderIndex, String name, CanRemoveTrustOptionKeyValue defaultValue, ItemStack baseItemStack, String itemStackDisplayName, String itemStackDescriptionLore) {
		super(orderIndex, name, defaultValue, baseItemStack, itemStackDisplayName, itemStackDescriptionLore);
	}
	
	@Override
	public String serializeValue(CanRemoveTrustOptionKeyValue value) {
		return value.getSerial();
	}
	
	@Override
	public CanRemoveTrustOptionKeyValue deserializeValue(String serial) {
		for (CanRemoveTrustOptionKeyValue value : CanRemoveTrustOptionKeyValue.values()) {
			if (value.getSerial().equals(serial)) {
				return value;
			}
		}
		throw new IllegalArgumentException("Invalid serial provided to CanRemoveTrustOptionKey.deserializeValue: " + serial);
	}
	
	@Override
	public List<CanRemoveTrustOptionKeyValue> getPossibleValues() {
		return CanRemoveTrustOptionKeyValue.possibleValues;
	}
	
	@Override
	public String getValueDisplayString(CanRemoveTrustOptionKeyValue value)  {
		return value.getDisplayString();
	}
	
	@Override
	public @Nullable TextColor getValueDisplayTextColor(CanRemoveTrustOptionKeyValue value)  {
		return value.getDisplayTextColor();
	}
	
	@Override
	@Deprecated
	public @Nullable ChatColor getValueDisplayChatColor(CanRemoveTrustOptionKeyValue value)  {
		return value.getDisplayChatColor();
	}
	
}
