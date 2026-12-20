package nl.martijnmuijsers.minecraft.trust.trust;

import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import lombok.EqualsAndHashCode;
import net.kyori.adventure.text.format.TextColor;

@EqualsAndHashCode(callSuper = true)
public class ItemFrameInteractionTrustOptionKey extends TrustOptionKey<ItemFrameInteractionTrustOptionKeyValue> {
	
	public ItemFrameInteractionTrustOptionKey(long orderIndex, String name, ItemFrameInteractionTrustOptionKeyValue defaultValue, ItemStack baseItemStack, String itemStackDisplayName, String itemStackDescriptionLore) {
		super(orderIndex, name, defaultValue, baseItemStack, itemStackDisplayName, itemStackDescriptionLore);
	}
	
	@Override
	public String serializeValue(ItemFrameInteractionTrustOptionKeyValue value) {
		return value.getSerial();
	}
	
	@Override
	public ItemFrameInteractionTrustOptionKeyValue deserializeValue(String serial) {
		for (ItemFrameInteractionTrustOptionKeyValue value : ItemFrameInteractionTrustOptionKeyValue.values()) {
			if (value.getSerial().equals(serial)) {
				return value;
			}
		}
		throw new IllegalArgumentException("Invalid serial provided to ItemFrameInteractionTrustOptionKey.deserializeValue: " + serial);
	}
	
	@Override
	public List<ItemFrameInteractionTrustOptionKeyValue> getPossibleValues() {
		return ItemFrameInteractionTrustOptionKeyValue.possibleValues;
	}
	
	@Override
	public String getValueDisplayString(ItemFrameInteractionTrustOptionKeyValue value)  {
		return value.getDisplayString();
	}
	
	@Override
	public @Nullable TextColor getValueDisplayTextColor(ItemFrameInteractionTrustOptionKeyValue value)  {
		return value.getDisplayTextColor();
	}
	
	@Override
	@Deprecated
	public @Nullable ChatColor getValueDisplayChatColor(ItemFrameInteractionTrustOptionKeyValue value)  {
		return value.getDisplayChatColor();
	}
	
}
