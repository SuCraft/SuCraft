package nl.martijnmuijsers.minecraft.trust.trust;

import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import lombok.EqualsAndHashCode;
import net.kyori.adventure.text.format.TextColor;

@EqualsAndHashCode(callSuper = true)
public class PaintingInteractionTrustOptionKey extends TrustOptionKey<PaintingInteractionTrustOptionKeyValue> {
	
	public PaintingInteractionTrustOptionKey(long orderIndex, String name, PaintingInteractionTrustOptionKeyValue defaultValue, ItemStack baseItemStack, String itemStackDisplayName, String itemStackDescriptionLore) {
		super(orderIndex, name, defaultValue, baseItemStack, itemStackDisplayName, itemStackDescriptionLore);
	}
	
	@Override
	public String serializeValue(PaintingInteractionTrustOptionKeyValue value) {
		return value.getSerial();
	}
	
	@Override
	public PaintingInteractionTrustOptionKeyValue deserializeValue(String serial) {
		for (PaintingInteractionTrustOptionKeyValue value : PaintingInteractionTrustOptionKeyValue.values()) {
			if (value.getSerial().equals(serial)) {
				return value;
			}
		}
		throw new IllegalArgumentException("Invalid serial provided to PaintingInteractionTrustOptionKey.deserializeValue: " + serial);
	}
	
	@Override
	public List<PaintingInteractionTrustOptionKeyValue> getPossibleValues() {
		return PaintingInteractionTrustOptionKeyValue.possibleValues;
	}
	
	@Override
	public String getValueDisplayString(PaintingInteractionTrustOptionKeyValue value)  {
		return value.getDisplayString();
	}
	
	@Override
	public @Nullable TextColor getValueDisplayTextColor(PaintingInteractionTrustOptionKeyValue value)  {
		return value.getDisplayTextColor();
	}
	
	@Override
	@Deprecated
	public @Nullable ChatColor getValueDisplayChatColor(PaintingInteractionTrustOptionKeyValue value)  {
		return value.getDisplayChatColor();
	}
	
}
