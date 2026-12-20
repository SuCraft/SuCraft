package nl.martijnmuijsers.minecraft.trust.trust;

import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import lombok.EqualsAndHashCode;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;

@EqualsAndHashCode(callSuper = true)
public class BooleanTrustOptionKey extends TrustOptionKey<Boolean> {
	
	private final static List<Boolean> possibleValues = List.of(false, true);
	
	public BooleanTrustOptionKey(long orderIndex, String name, boolean defaultValue, ItemStack baseItemStack, String itemStackDisplayName, String itemStackDescriptionLore) {
		super(orderIndex, name, defaultValue, baseItemStack, itemStackDisplayName, itemStackDescriptionLore);
	}
	
	@Override
	public String serializeValue(Boolean value) {
		return Boolean.toString(value);
	}
	
	@Override
	public Boolean deserializeValue(String serial) {
		return Boolean.valueOf(serial);
	}
	
	@Override
	public List<Boolean> getPossibleValues() {
		return possibleValues;
	}
	
	@Override
	public String getValueDisplayString(Boolean value)  {
		return value == true ? "Yes" : "No";//"Allow" : "Block";
	}
	
	@Override
	public @Nullable TextColor getValueDisplayTextColor(Boolean value)  {
		return value == true ? NamedTextColor.GREEN : NamedTextColor.RED;
	}
	
	@Override
	@Deprecated
	public @Nullable ChatColor getValueDisplayChatColor(Boolean value)  {
		return value == true ? ChatColor.GREEN : ChatColor.RED;
	}
	
}
