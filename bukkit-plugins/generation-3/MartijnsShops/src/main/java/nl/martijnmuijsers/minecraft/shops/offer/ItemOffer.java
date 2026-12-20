package nl.martijnmuijsers.minecraft.shops.offer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import java.util.Optional;
import net.kyori.adventure.text.JoinConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionData;
import org.bukkit.potion.PotionType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.json.JSONObject;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import nl.martijnmuijsers.minecraft.shops.economy.Money;
import nl.martijnmuijsers.minecraft.shops.locale.Locale;
import nl.martijnmuijsers.util.minecraft.item.ItemDescription;
import nl.martijnmuijsers.util.minecraft.item.ItemStackBuilder;
import nl.martijnmuijsers.util.minecraft.item.unusable.EnchantmentUtils;
import nl.martijnmuijsers.util.minecraft.item.unusable.PotionUtils;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public abstract class ItemOffer extends Offer {

	/**
	 * Do not access this constructor outside of Offer or subclasses
	 */
	protected ItemOffer(OfferId id, OfferType type, Money price, PlayerIdentifier owner, ItemDescription itemDescription) {
		super(id, type, price, owner);
		this.itemDescription = itemDescription;
	}

	static final String itemDatabaseKey = "item";

	@Getter
	protected ItemDescription itemDescription;

	public void setItemDescription(ItemDescription itemDescription) {
		ItemDescription oldItemDescription = this.itemDescription;
		this.itemDescription = itemDescription;
		OfferManager.instance().offerItemDescriptionChanged(this, oldItemDescription);
	}

	@Override
	public ItemStack itemize(boolean clearSellTypeIdentifier, boolean includeOwnerName, boolean includeOwnerAtType, boolean includeOwnerAtBottom, boolean includeId) {
		return itemize(clearSellTypeIdentifier, true, includeOwnerName, includeOwnerAtType, includeOwnerAtBottom, includeId);
	}

	public ItemStack itemize(boolean clearSellTypeIdentifier, boolean includeTotalCostIfBuy, boolean includeOwnerName, boolean includeOwnerAtType, boolean includeOwnerAtBottom, boolean includeId) {
		return ItemStackBuilder.create(itemDescription.itemize()).addLoreWithPossibleSeparatorLine(Locale.getUnclosedItemOfferLore(this, clearSellTypeIdentifier, true, true, includeTotalCostIfBuy, includeOwnerName, includeOwnerAtType, includeOwnerAtBottom, includeId))/*.setAmount(hasRunOut() ? 0 : 1)*/.build();
	}

	@Override
	public JSONObject toJSON() {
		JSONObject json = super.toJSON();
		json.put(itemDatabaseKey, itemDescription.toJSON());
		return json;
	}

	public boolean matchesBlockShopDisplayItemStack(ItemStack itemStack) {
		return itemDescription.matches(itemStack, true, true, false);
	}

	public ItemStack getBlockShopDisplayItemStack() {
		return ItemStack.deserialize(itemDescription.itemizeUnusable().serialize());
	}

	public String getBlockShopDisplayItemCustomName() {
		return null;
	}

	public abstract boolean hasRunOut();

	public @NotNull Optional<Component> getActionBarComponent() {
		@NotNull ItemStack itemStack = this.getItemDescription().itemize();
		List<Component> elements = new ArrayList<>();
		for (Entry<Enchantment, Integer> entry : itemStack.getEnchantments().entrySet()) {
			elements.add(EnchantmentUtils.getStandardColoredComponent(entry.getKey(), entry.getValue()));
		}
		@Nullable Component foundDisplayName = null;
		if (itemStack.hasItemMeta()) {
			ItemMeta itemMeta = itemStack.getItemMeta();
			if (itemMeta != null) {
				if (itemMeta.hasDisplayName()) {
					foundDisplayName = itemMeta.displayName();
				}
				if (itemMeta instanceof BookMeta) {
					BookMeta bookMeta = (BookMeta) itemMeta;
					@Nullable String foundTitle = null;
					@Nullable String foundAuthor = null;
					if (bookMeta.hasTitle()) {
						foundTitle = bookMeta.getTitle();
					}
					if (bookMeta.hasAuthor()) {
						foundAuthor = bookMeta.getAuthor();
					}
					if (foundTitle != null || foundAuthor != null) {
						Component titleDescription = null;
						if (foundTitle != null) {
							titleDescription =
									Component.join(JoinConfiguration.separator(Component.empty()),
											Component.text("\""),
											Component.text(foundTitle).color(NamedTextColor.WHITE),
											Component.text("\"")
											)
									.color(NamedTextColor.DARK_GRAY);
						}
						if (foundAuthor != null) {
							if (titleDescription == null) {
								titleDescription = Component.empty();
							} else {
								titleDescription = titleDescription.append(Component.text(" "));
							}
							titleDescription = titleDescription
									.append(
											Component.text("by ").color(NamedTextColor.DARK_GRAY)
											)
									.append(
											Component.text(foundAuthor).color(NamedTextColor.GRAY)
											);
						}
//						String titleDescription = foundTitle == null ? "<white>foundTitle</white>" : "<dark_gray>\"<white>" + foundTitle + "</white>\"</dark_gray>";
//						if (foundAuthor != null) {
//							titleDescription += "<dark_gray> by <gray>" + foundAuthor + "</gray></dark_gray>";
//						}
//						elements.add(FormattingUtils.formatMiniMessageWithDefinitions(titleDescription));
						if (titleDescription != null) {
							elements.add(titleDescription);
						}
					}
				}
				if (itemMeta instanceof EnchantmentStorageMeta) {
					EnchantmentStorageMeta enchantmentStorageMeta = (EnchantmentStorageMeta) itemMeta;
					for (Entry<Enchantment, Integer> entry : enchantmentStorageMeta.getStoredEnchants().entrySet()) {
						elements.add(EnchantmentUtils.getStandardColoredComponent(entry.getKey(), entry.getValue()));
					}
				}
				if (itemMeta instanceof PotionMeta) {
					PotionMeta potionMeta = (PotionMeta) itemMeta;
					PotionData basePotionData = potionMeta.getBasePotionData();
					PotionType basePotionType = basePotionData.getType();
					if (!basePotionType.equals(PotionType.WATER)) {
						Component basePotionName = PotionUtils.getColoredPotionNameComponent(basePotionType);
						elements.add(basePotionName);
					}
				}
			}
		}
		Component componentFromElements = elements.isEmpty() ? null : Component.join(
            JoinConfiguration.separator(Component.text(", ").color(NamedTextColor.DARK_GRAY))
//				FormattingUtils.formatMiniMessageWithDefinitions("<dark_gray>, </dark_gray>")
				, elements);
		if (foundDisplayName != null) {
			foundDisplayName = foundDisplayName.decoration(TextDecoration.ITALIC, true).color(NamedTextColor.WHITE);
			if (componentFromElements != null) {
				foundDisplayName = foundDisplayName.append(
						Component.text(": ").color(NamedTextColor.DARK_GRAY)
//						FormattingUtils.formatMiniMessageWithDefinitions("<dark_gray>: </dark_gray>")
						);
			}
			componentFromElements = foundDisplayName.append(componentFromElements == null ? Component.empty() : componentFromElements);
		}
		return Optional.ofNullable(componentFromElements);
	}

}
