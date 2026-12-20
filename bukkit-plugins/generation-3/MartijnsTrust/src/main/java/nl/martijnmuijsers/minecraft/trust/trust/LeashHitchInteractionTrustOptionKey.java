package nl.martijnmuijsers.minecraft.trust.trust;

import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import lombok.EqualsAndHashCode;
import net.kyori.adventure.text.format.TextColor;

@EqualsAndHashCode(callSuper = true)
public class LeashHitchInteractionTrustOptionKey extends TrustOptionKey<LeashHitchInteractionTrustOptionKeyValue> {
	
	public LeashHitchInteractionTrustOptionKey(long orderIndex, String name, LeashHitchInteractionTrustOptionKeyValue defaultValue, ItemStack baseItemStack, String itemStackDisplayName, String itemStackDescriptionLore) {
		super(orderIndex, name, defaultValue, baseItemStack, itemStackDisplayName, itemStackDescriptionLore);
	}
	
	@Override
	public String serializeValue(LeashHitchInteractionTrustOptionKeyValue value) {
		return value.getSerial();
	}
	
	@Override
	public LeashHitchInteractionTrustOptionKeyValue deserializeValue(String serial) {
		for (LeashHitchInteractionTrustOptionKeyValue value : LeashHitchInteractionTrustOptionKeyValue.values()) {
			if (value.getSerial().equals(serial)) {
				return value;
			}
		}
		throw new IllegalArgumentException("Invalid serial provided to LeashHitchInteractionTrustOptionKey.deserializeValue: " + serial);
	}
	
	@Override
	public List<LeashHitchInteractionTrustOptionKeyValue> getPossibleValues() {
		return LeashHitchInteractionTrustOptionKeyValue.possibleValues;
	}
	
	@Override
	public String getValueDisplayString(LeashHitchInteractionTrustOptionKeyValue value)  {
		return value.getDisplayString();
	}
	
	@Override
	public @Nullable TextColor getValueDisplayTextColor(LeashHitchInteractionTrustOptionKeyValue value)  {
		return value.getDisplayTextColor();
	}
	
	@Override
	@Deprecated
	public @Nullable ChatColor getValueDisplayChatColor(LeashHitchInteractionTrustOptionKeyValue value)  {
		return value.getDisplayChatColor();
	}
	
}
