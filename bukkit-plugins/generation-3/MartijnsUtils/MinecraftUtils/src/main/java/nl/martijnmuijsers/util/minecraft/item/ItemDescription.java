package nl.martijnmuijsers.util.minecraft.item;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;
import org.json.JSONObject;

public class ItemDescription implements Itemizeable {
	
	private ItemDescription(ItemStack itemStack) {
		this.itemStack = itemStack.clone();
		this.itemStack.setAmount(1);
	}
	
	private static final String itemStackDatabaseKey = "item_stack";
	
	final ItemStack itemStack;
	
	@Override
	public @NotNull ItemStack itemize() {
		return itemStack.clone();
	}
	
	public void serializeToConfigurationSection(ConfigurationSection section, @SuppressWarnings("unused") int version) {
		section.set(itemStackDatabaseKey, itemStack);
	}
	
	public boolean matches(@SuppressWarnings("hiding") ItemStack itemStack, boolean checkType, @SuppressWarnings("unused") boolean checkDamage, boolean checkAmount) {
		if (checkType && this.itemStack.getType() != itemStack.getType()) {
			return false;
		}
		ItemMeta thisItemMeta = ItemUtils.getGuaranteedItemMeta(this.itemStack);
		ItemMeta itemMeta = ItemUtils.getGuaranteedItemMeta(itemStack);
		if (thisItemMeta instanceof Damageable && itemMeta instanceof Damageable) {
			if (((Damageable) thisItemMeta).getDamage() != ((Damageable) itemMeta).getDamage()) {
				return false;
			}
		}
		if (checkAmount && this.itemStack.getAmount() != itemStack.getAmount()) {
			return false;
		}
		return true;
	}
	
	public JSONObject toJSON() {
		JSONObject json = new JSONObject();
		json.put(itemStackDatabaseKey, ItemUtils.itemStackToYamlConfiguration(itemStack).saveToString());
		return json;
	}
	
	public static ItemDescription fromJSON(JSONObject json) {
		YamlConfiguration itemStackYaml = new YamlConfiguration();
		try {
			itemStackYaml.loadFromString(json.getString(itemStackDatabaseKey));
		} catch (InvalidConfigurationException e) {
			e.printStackTrace();
		}
		return new ItemDescription(ItemUtils.yamlConfigurationToItemStack(itemStackYaml));
	}
	
	public static ItemDescription getByItemStack(ItemStack itemStack) {
		return new ItemDescription(itemStack);
	}
	
	@Override
	public String toString() {
		return StandardItemStackNameManager.instance().getStandardName(this);
	}
	
	@Override
	public boolean equals(Object obj) {
		if (!(obj instanceof ItemDescription)) {
			return false;
		}
		return itemStack.isSimilar(((ItemDescription) obj).itemStack);
	}
	
	@Override
	public int hashCode() {
		return itemStack.hashCode();
	}
	
	@Override
	public ItemDescription clone() {
		return getByItemStack(itemStack.clone());
	}
	
	public @NotNull Material getType() {
		return itemStack.getType();
	}
	
}
