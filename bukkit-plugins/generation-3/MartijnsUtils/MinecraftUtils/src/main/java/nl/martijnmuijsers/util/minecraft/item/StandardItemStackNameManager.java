package nl.martijnmuijsers.util.minecraft.item;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import org.apache.commons.lang3.text.WordUtils;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.json.JSONObject;

import io.papermc.paper.text.PaperComponents;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.plugin.dependent.BasePluginDependent;
import nl.martijnmuijsers.util.minecraft.string.MinecraftLocaleManager;

public final class StandardItemStackNameManager extends BasePluginDependent {

	private static StandardItemStackNameManager instance;
	public static StandardItemStackNameManager instance() {
		if (instance == null) {
			instance = new StandardItemStackNameManager();
		}
		return instance;
	}

	/*
	private static final KnownUsableBasePlugin[] usableBasePlugins = {KnownUsableBasePlugin.MARTIJNS_SHOPS};
	@Override
	public KnownUsableBasePlugin[] getUsableBasePlugins() {
		return usableBasePlugins;
	}
	*/

	final Logger logger;

	private StandardItemStackNameManager() {
		super();
		logger = new Logger(getBasePlugin(), "Standard item names");
		logger.info(Logger.initializingText);
		logger.info(Logger.readingFromConfigurationText);
		readAllFromConfiguration();
	}

	private Map<String, String> standardNamesByKey = new HashMap<>();

	private void readAllFromConfiguration() {
		JSONObject json = MinecraftLocaleManager.instance().getJSON();
		if (json != null) {
			for (String name : JSONObject.getNames(json)) {
				String[] split = name.split("\\.");
				if (split.length == 3 && split[1].equals("minecraft") && (split[0].equals("item") || split[0].equals("block"))) {
					Object value = json.get(name);
					if (value instanceof String) {
						standardNamesByKey.put(split[2], (String) value);
					}
				}
			}
		}
	}

	private Optional<String> getStandardName(String key) {
		return Optional.ofNullable(standardNamesByKey.get(key));
	}

	private Optional<String> getStandardName(NamespacedKey key) {
		return getStandardName(key.getKey());
	}

	private Optional<String> getStandardName(Material type) {
		return getStandardName(type.getKey());
	}

	public String getStandardName(ItemStack itemStack) {
		if (itemStack == null) {
			return "Air";
		}
		// Get from meta localized name
		ItemMeta itemMeta = ItemUtils.getGuaranteedItemMeta(itemStack);
		if (itemMeta.hasLocalizedName()) {
			return itemStack.getItemMeta().getLocalizedName();
		}
		// Get from read locale file
		Optional<String> nameFromType = getStandardName(itemStack.getType());
		if (nameFromType.isPresent()) {
			return nameFromType.get();
		}
		// Get from custom
		net.minecraft.world.item.ItemStack minecraftItemStack = CraftItemStack.asNMSCopy(itemStack);
		Component customDisplayName = minecraftItemStack.get(DataComponents.CUSTOM_NAME);
		if (customDisplayName != null) {
            return customDisplayName.plainCopy().getString();
		}
		// Get from key
		return WordUtils.capitalize(itemStack.getType().getKey().getKey());
	}

	public String getStandardName(ItemDescription itemDescription) {
		return getStandardName(itemDescription.itemize());
	}

}
