package nl.martijnmuijsers.util.minecraft.item;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.TooltipDisplay;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionData;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionType;
import org.bukkit.util.Consumer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import nl.martijnmuijsers.util.collection.CollectionUtils;
import nl.martijnmuijsers.util.collection.Pair;
import nl.martijnmuijsers.util.minecraft.item.unusable.UnusableItemManager;
import nl.martijnmuijsers.util.minecraft.persistent_data.PersistentDataUtils;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.string.FormattingUtils;
import nl.martijnmuijsers.util.string.StringUtils;

/**
 * @deprecated Replaced by SuCraft-Core
 */
@Deprecated
public class ItemStackBuilder {

	private final @NotNull ItemStack itemStack;

	private ItemStackBuilder(@NotNull ItemStack itemStack) {
		this.itemStack = itemStack.clone();
	}

	public static @NotNull ItemStackBuilder create(@NotNull ItemStack itemStack) {
		return new ItemStackBuilder(itemStack);
	}

	/*@SuppressWarnings("deprecation")
	public static ItemStackBuilder create(Material type, int amount, int durability) {
		return create(new ItemStack(type, amount, (short) durability));
	}*/

	public static @NotNull ItemStackBuilder create(@NotNull Material type, int amount) {
		return create(new ItemStack(type, amount));
	}

	public static @NotNull ItemStackBuilder create(@NotNull Material type) {
		return create(new ItemStack(type));
	}

	public static @NotNull ItemStackBuilder createWaterBottle() {
		return create(Material.POTION).setBasePotionData(new PotionData(PotionType.WATER));
	}

	public static @NotNull ItemStackBuilder createTypicalForInterfaceInventory(@NotNull ItemStack itemStack) {
		return create(itemStack).addItemFlags(ItemFlag.HIDE_ATTRIBUTES).hideNoPotionEffects().setUnusablePersistentData().setAddTechnicalPropertiesLore(false);
	}

	/*@SuppressWarnings("deprecation")
	public static ItemStackBuilder createUnusable(Material type, int amount, int durability) {
		return createUnusable(new ItemStack(type, amount, (short) durability));
	}*/

	public static @NotNull ItemStackBuilder createUnusable(@NotNull Material type, int amount) {
		return createTypicalForInterfaceInventory(new ItemStack(type, amount));
	}

	public static @NotNull ItemStackBuilder createUnusable(@NotNull Material type) {
		return createTypicalForInterfaceInventory(new ItemStack(type));
	}

	@NotNull
	public Material getType() {
		return itemStack.getType();
	}

	public @NotNull ItemStackBuilder setAmount(int amount) {
		itemStack.setAmount(amount);
		return this;
	}

	public int getAmount() {
		return itemStack.getAmount();
	}

	private @NotNull ItemStackBuilder applyToMeta(Consumer<ItemMeta> metaConsumer) {
		ItemMeta meta = ItemUtils.getGuaranteedItemMeta(itemStack);
		if (meta == null) {
			return this;
		}
		metaConsumer.accept(meta);
		itemStack.setItemMeta(meta);
		return this;
	}

	private <T> @NotNull ItemStackBuilder applyToMeta(Class<T> metaType, Consumer<? super T> metaConsumer) {
		return applyToMeta(meta -> {
			if (metaType.isInstance(meta)) {
				@SuppressWarnings("unchecked")
				T typedMeta = (T) meta;
				metaConsumer.accept(typedMeta);
			}
		});
	}

	/**
	 * @return may be empty if and only if the meta function returns null or the item is air
	 */
	private <V> @NotNull Optional<V> getFromMeta(Function<ItemMeta, V> metaFunction) {
		ItemMeta meta = ItemUtils.getGuaranteedItemMeta(itemStack);
		if (meta == null) {
			return Optional.empty();
		}
		return Optional.ofNullable(metaFunction.apply(meta));
	}

	/**
	 * @return may be empty if and only if the meta function returns null, the item is air or the item meta is not of the given type
	 */
	private <T, V> @NotNull Optional<V> getFromMeta(Class<T> metaType, Function<? super T, ? extends V> metaFunction) {
		return getFromMeta(meta -> {
			if (!metaType.isInstance(meta)) {
				return null;
			}
			@SuppressWarnings("unchecked")
			T typedMeta = (T) meta;
			return metaFunction.apply(typedMeta);
		});
	}

	public @NotNull ItemStackBuilder setCustomModelData(@Nullable Integer customModelData) {
		return applyToMeta(meta -> meta.setCustomModelData(customModelData));
	}

	public @NotNull Optional<Integer> getCustomModelData() {
		return getFromMeta(meta -> {
			if (!meta.hasCustomModelData()) {
				return null;
			}
			return meta.getCustomModelData();
		});
	}

	public @NotNull ItemStackBuilder setDamage(int damage) {
		return applyToMeta(Damageable.class, meta -> meta.setDamage(damage));
	}

	public @NotNull Optional<Integer> getDamage() {
		return getFromMeta(Damageable.class, meta -> meta.getDamage());
	}

	/*public ItemStackBuilder setDurability(int durability) {
		itemStack.setDurability((short) durability);
		return this;
	}*/

	public @NotNull ItemStackBuilder addItemFlags(@NotNull ItemFlag... flags) {
		return applyToMeta(meta -> meta.addItemFlags(flags));
	}

	public @NotNull Set<ItemFlag> getItemFlags() {
		return getFromMeta(meta -> Collections.unmodifiableSet(meta.getItemFlags())).orElse(Collections.emptySet());
	}

	public boolean hasItemFlag(@NotNull ItemFlag itemFlag) {
		return getFromMeta(meta -> meta.hasItemFlag(itemFlag)).orElse(false);
	}

	public @NotNull ItemStackBuilder hideNoPotionEffects() {
		ItemMeta meta = ItemUtils.getGuaranteedItemMeta(itemStack);
		if (meta instanceof PotionMeta && !ItemUtils.hasNonBasePotionEffect((PotionMeta) meta)) {
            itemStack.setData(
                DataComponentTypes.TOOLTIP_DISPLAY,
                TooltipDisplay.tooltipDisplay()
                    .addHiddenComponents(DataComponentTypes.POTION_CONTENTS)
                    .build()
            );
		}
		return this;
	}

	@SuppressWarnings("deprecation")
	@Deprecated
	public @NotNull ItemStackBuilder setDisplayName(@Nullable String name) {
		return applyToMeta(meta -> meta.setDisplayName(name));
	}

	public @NotNull ItemStackBuilder setDisplayNameComponent(@Nullable Component name) {
		return setDisplayNameComponent(true, name);
	}

	@Deprecated
	public @NotNull ItemStackBuilder setDisplayNameComponent(String nameMiniMessageString, String... nameFormattedDefinitions) {
		return setDisplayNameComponent(true, nameMiniMessageString, nameFormattedDefinitions);
	}

	public @NotNull ItemStackBuilder setDisplayNameComponent(boolean removeItalic, @Nullable Component name) {
		@Nullable Component namePossiblyWithoutItalic = (name == null || !removeItalic) ? name : name.decoration(TextDecoration.ITALIC, false);
		return applyToMeta(meta -> meta.displayName(namePossiblyWithoutItalic));
	}

	@Deprecated
	public @NotNull ItemStackBuilder setDisplayNameComponent(boolean removeItalic, String nameMiniMessageString, String... nameFormattedDefinitions) {
		return setDisplayNameComponent(removeItalic, FormattingUtils.formatMiniMessageWithDefinitions(nameMiniMessageString, nameFormattedDefinitions));
	}

	@SuppressWarnings("deprecation")
	@Deprecated
	public @NotNull Optional<String> getDisplayName() {
		return getFromMeta(meta -> {
			if (!meta.hasDisplayName()) {
				return null;
			}
			return meta.getDisplayName();
		});
	}

	public @NotNull Optional<Component> getDisplayNameComponent() {
		return getFromMeta(meta -> {
			if (!meta.hasDisplayName()) {
				return null;
			}
			return meta.displayName();
		});
	}

	public boolean hasDisplayName() {
		return getDisplayName().isPresent();
	}

	@SuppressWarnings("deprecation")
	@Deprecated
	public @NotNull ItemStackBuilder setLore(@Nullable List<String> lore) {
		return applyToMeta(meta -> meta.setLore(lore));
	}

	public @NotNull ItemStackBuilder setLore(@NotNull String... lore) {
		return setLore(CollectionUtils.toArrayList(lore));
	}

	public @NotNull ItemStackBuilder setLore(@NotNull String loreText, @NotNull String lorePrefix, int loreMaxPartLength) {
		return setLore(StringUtils.cutStringIntoParts(loreText, lorePrefix, null, loreMaxPartLength));
	}

	public @NotNull ItemStackBuilder setLoreComponent(boolean removeItalic, @Nullable List<Component> lore) {
		@Nullable List<Component> lorePossiblyWithoutItalic = (lore == null || !removeItalic) ? lore : lore.stream().map(component -> component.decoration(TextDecoration.ITALIC, false)).collect(Collectors.toList());
		return applyToMeta(meta -> meta.lore(lorePossiblyWithoutItalic));
	}

	public @NotNull ItemStackBuilder setLoreComponent(boolean removeItalic, @NotNull Component... lore) {
		return setLoreComponent(removeItalic, CollectionUtils.toArrayList(lore));
	}

	@Deprecated
	public @NotNull ItemStackBuilder setLoreComponentSingle(boolean removeItalic, @NotNull String loreMiniMessageString, String... loreFormattedDefinitions) {
		return setLoreComponent(removeItalic, new String[] {loreMiniMessageString}, loreFormattedDefinitions);
	}

	@Deprecated
	public @NotNull ItemStackBuilder setLoreComponent(boolean removeItalic, @NotNull String[] loreMiniMessageStrings, String... loreFormattedDefinitions) {
		return setLoreComponent(removeItalic, FormattingUtils.formatMiniMessageWithDefinitionsForAll(loreMiniMessageStrings, loreFormattedDefinitions));
	}

	@Deprecated
	public @NotNull ItemStackBuilder setLoreComponent(boolean removeItalic, @NotNull List<String> loreMiniMessageStrings, String... loreFormattedDefinitions) {
		return setLoreComponent(removeItalic, loreMiniMessageStrings.toArray(String[]::new), loreFormattedDefinitions);
	}

	@Deprecated
	public @NotNull ItemStackBuilder setLoreComponent(boolean removeItalic, @NotNull String loreMiniMessageString, @Nullable String loreLinePrefix, @Nullable String loreLineSuffix, int loreMaxLineLength, String... loreFormattedDefinitions) {
		return setLoreComponent(removeItalic, StringUtils.cutStringIntoParts(loreMiniMessageString, loreLinePrefix, loreLineSuffix, loreMaxLineLength), loreFormattedDefinitions);
	}

	public @NotNull ItemStackBuilder setLoreComponent(@Nullable List<Component> lore) {
		return setLoreComponent(true, lore);
	}

	public @NotNull ItemStackBuilder setLoreComponent(@NotNull Component... lore) {
		return setLoreComponent(true, lore);
	}

	@Deprecated
	public @NotNull ItemStackBuilder setLoreComponentSingle(@NotNull String loreMiniMessageString, String... loreFormattedDefinitions) {
		return setLoreComponent(new String[] {loreMiniMessageString}, loreFormattedDefinitions);
	}

	@Deprecated
	public @NotNull ItemStackBuilder setLoreComponent(@NotNull String[] loreMiniMessageStrings, String... loreFormattedDefinitions) {
		return setLoreComponent(true, loreMiniMessageStrings, loreFormattedDefinitions);
	}

	@Deprecated
	public @NotNull ItemStackBuilder setLoreComponent(@NotNull List<String> loreMiniMessageStrings, String... loreFormattedDefinitions) {
		return setLoreComponent(true, loreMiniMessageStrings, loreFormattedDefinitions);
	}

	@Deprecated
	public @NotNull ItemStackBuilder setLoreComponent(@NotNull String loreMiniMessageString, @Nullable String loreLinePrefix, @Nullable String loreLineSuffix, int loreMaxLineLength, String... loreFormattedDefinitions) {
		return setLoreComponent(true, loreMiniMessageString, loreLinePrefix, loreLineSuffix, loreMaxLineLength, loreFormattedDefinitions);
	}

	@SuppressWarnings("deprecation")
	@Deprecated
	public @NotNull ItemStackBuilder addLore(@NotNull List<String> lore) {
		return applyToMeta(meta -> {
			List<String> existingLore = meta.getLore();
			if (existingLore == null) {
				existingLore = new ArrayList<>();
			}
			existingLore.addAll(lore);
			meta.setLore(existingLore);
		});
	}

	@Deprecated
	public @NotNull ItemStackBuilder addLore(@NotNull String... lore) {
		return addLore(CollectionUtils.toArrayList(lore));
	}

	@Deprecated
	public @NotNull ItemStackBuilder addLore(@NotNull String loreText, @NotNull String lorePrefix, int loreMaxPartLength) {
		return addLore(StringUtils.cutStringIntoParts(loreText, lorePrefix, null, loreMaxPartLength));
	}

	@SuppressWarnings("deprecation")
	@Deprecated
	public @NotNull ItemStackBuilder addLoreWithPossibleSeparatorLine(@NotNull List<String> lore) {
		return applyToMeta(meta -> {
			List<String> existingLore = meta.getLore();
			if (existingLore == null) {
				existingLore = new ArrayList<>();
			}
			boolean hasInformation = false;
			if (!existingLore.isEmpty()) {
				hasInformation = true;
			} else if (!meta.getEnchants().isEmpty() && !meta.getItemFlags().contains(ItemFlag.HIDE_ENCHANTS)) {
				hasInformation = true;
			} else if (meta instanceof PotionMeta && ItemUtils.hasNonBasePotionEffect((PotionMeta) meta) && !meta.getItemFlags().contains(ItemFlag.HIDE_ADDITIONAL_TOOLTIP)) {
				hasInformation = true;
			}
			if (hasInformation && (!lore.isEmpty() && !lore.get(0).isBlank()) && (existingLore.isEmpty() || !existingLore.get(existingLore.size()-1).isBlank())) {
				existingLore.add("");
			}
			existingLore.addAll(lore);
			meta.setLore(existingLore);
		});
	}

	@Deprecated
	public @NotNull ItemStackBuilder addLoreWithPossibleSeparatorLine(@NotNull String... lore) {
		return addLoreWithPossibleSeparatorLine(CollectionUtils.toArrayList(lore));
	}

	@Deprecated
	public @NotNull ItemStackBuilder addLoreWithPossibleSeparatorLine(@NotNull String loreText, @NotNull String lorePrefix, int loreMaxPartLength) {
		return addLoreWithPossibleSeparatorLine(StringUtils.cutStringIntoParts(loreText, lorePrefix, null, loreMaxPartLength));
	}

	public @NotNull ItemStackBuilder addLoreComponent(boolean removeItalic, @Nullable List<Component> lore) {
		if (lore == null) {
			return this;
		}
		List<Component> newLore = new ArrayList<>(getLoreComponent());
		newLore.addAll(!removeItalic ? lore : lore.stream().map(component -> component.decoration(TextDecoration.ITALIC, false)).collect(Collectors.toList()));
		return setLoreComponent(false, newLore);
	}

	public @NotNull ItemStackBuilder addLoreComponent(boolean removeItalic, @NotNull Component... lore) {
		return addLoreComponent(removeItalic, CollectionUtils.toArrayList(lore));
	}

	@Deprecated
	public @NotNull ItemStackBuilder addLoreComponentSingle(boolean removeItalic, @NotNull String loreMiniMessageString, String... loreFormattedDefinitions) {
		return addLoreComponent(removeItalic, new String[] {loreMiniMessageString}, loreFormattedDefinitions);
	}

	@Deprecated
	public @NotNull ItemStackBuilder addLoreComponent(boolean removeItalic, @NotNull String[] loreMiniMessageStrings, String... loreFormattedDefinitions) {
		return addLoreComponent(removeItalic, FormattingUtils.formatMiniMessageWithDefinitionsForAll(loreMiniMessageStrings, loreFormattedDefinitions));
	}

	@Deprecated
	public @NotNull ItemStackBuilder addLoreComponent(boolean removeItalic, @NotNull List<String> loreMiniMessageStrings, String... loreFormattedDefinitions) {
		return addLoreComponent(removeItalic, loreMiniMessageStrings.toArray(String[]::new), loreFormattedDefinitions);
	}

	@Deprecated
	public @NotNull ItemStackBuilder addLoreComponent(boolean removeItalic, @NotNull String loreMiniMessageString, @Nullable String loreLinePrefix, @Nullable String loreLineSuffix, int loreMaxLineLength, String... loreFormattedDefinitions) {
		return addLoreComponent(removeItalic, StringUtils.cutStringIntoParts(loreMiniMessageString, loreLinePrefix, loreLineSuffix, loreMaxLineLength), loreFormattedDefinitions);
	}

	public @NotNull ItemStackBuilder addLoreComponent(@Nullable List<Component> lore) {
		return addLoreComponent(true, lore);
	}

	public @NotNull ItemStackBuilder addLoreComponent(@NotNull Component... lore) {
		return addLoreComponent(true, lore);
	}

	@Deprecated
	public @NotNull ItemStackBuilder addLoreComponentSingle(@NotNull String loreMiniMessageString, String... loreFormattedDefinitions) {
		return addLoreComponent(new String[] {loreMiniMessageString}, loreFormattedDefinitions);
	}

	@Deprecated
	public @NotNull ItemStackBuilder addLoreComponent(@NotNull String[] loreMiniMessageStrings, String... loreFormattedDefinitions) {
		return addLoreComponent(true, loreMiniMessageStrings, loreFormattedDefinitions);
	}

	@Deprecated
	public @NotNull ItemStackBuilder addLoreComponent(@NotNull List<String> loreMiniMessageStrings, String... loreFormattedDefinitions) {
		return addLoreComponent(true, loreMiniMessageStrings, loreFormattedDefinitions);
	}

	@Deprecated
	public @NotNull ItemStackBuilder addLoreComponent(@NotNull String loreMiniMessageString, @Nullable String loreLinePrefix, @Nullable String loreLineSuffix, int loreMaxLineLength, String... loreFormattedDefinitions) {
		return addLoreComponent(true, loreMiniMessageString, loreLinePrefix, loreLineSuffix, loreMaxLineLength, loreFormattedDefinitions);
	}

	public @NotNull ItemStackBuilder addLoreComponent(@NotNull String unformattedString, @Nullable Function<Component, Component> componentPostprocessing, int loreMaxLineLength) {
		return addLoreComponent(
				StringUtils.cutStringIntoParts(unformattedString, null, null, loreMaxLineLength)
				.stream()
				.map(Component::text)
				.map(componentPostprocessing == null ? Function.identity() : componentPostprocessing)
				.collect(Collectors.toList())
				);
	}

	@SuppressWarnings("deprecation")
	@Deprecated
	public @NotNull List<String> getLore() {
		return Collections.unmodifiableList(getFromMeta(meta -> meta.getLore()).orElse(Collections.emptyList()));
	}

	public @NotNull List<Component> getLoreComponent() {
		return Collections.unmodifiableList(getFromMeta(meta -> meta.lore()).orElse(Collections.emptyList()));
	}

	public @NotNull ItemStackBuilder setLeatherColor(@Nullable Color color) {
		return applyToMeta(LeatherArmorMeta.class, meta -> meta.setColor(color));
	}

	public @NotNull Optional<Color> getLeatherColor() {
		return getFromMeta(LeatherArmorMeta.class, meta -> meta.getColor());
	}

	/*public ItemStackBuilder setSkullOwner(String skullOwnerName) {
		return setSkullOwner(Bukkit.getOfflinePlayer(skullOwnerName));
	}*/

	public @NotNull ItemStackBuilder setSkullOwner(@Nullable OfflinePlayer skullOwner) {
		return applyToMeta(SkullMeta.class, meta -> meta.setOwningPlayer(skullOwner));
	}

	public @NotNull Optional<OfflinePlayer> getSkullOwner() {
		return getFromMeta(SkullMeta.class, meta -> meta.getOwningPlayer());
	}

	/**
	 * @param textures b64 string textures
	 */
	public @NotNull ItemStackBuilder setSkullTextures(@NotNull String textures) {
		return applyToMeta(SkullMeta.class, meta -> {
			PlayerProfile profile = Bukkit.createProfile(UUID.randomUUID());
			ProfileProperty property = new ProfileProperty("textures", textures);
			profile.setProperty(property);
			meta.setPlayerProfile(profile);
		});
	}

	public @NotNull ItemStackBuilder setBookTitle(@Nullable String title) {
		return applyToMeta(BookMeta.class, meta -> meta.setTitle(title));
	}

	public @NotNull Optional<String> getBookTitle() {
		return getFromMeta(BookMeta.class, meta -> meta.getTitle());
	}

	public @NotNull ItemStackBuilder setBookAuthor(@Nullable String author) {
		return applyToMeta(BookMeta.class, meta -> meta.setAuthor(author));
	}

	public @NotNull Optional<String> getBookAuthor() {
		return getFromMeta(BookMeta.class, meta -> meta.getAuthor());
	}

	@SuppressWarnings("deprecation")
	@Deprecated
	public @NotNull ItemStackBuilder setBookPage(int pageNumber, @NotNull String page) {
		return applyToMeta(BookMeta.class, meta -> meta.setPage(pageNumber, page));
	}

	@SuppressWarnings("deprecation")
	@Deprecated
	public @NotNull ItemStackBuilder setBookPages(@NotNull List<String> pages) {
		return applyToMeta(BookMeta.class, meta -> meta.setPages(pages));
	}

	@SuppressWarnings("deprecation")
	@Deprecated
	public @NotNull ItemStackBuilder setBookPages(@NotNull String... pages) {
		return applyToMeta(BookMeta.class, meta -> meta.setPages(pages));
	}

	@SuppressWarnings("deprecation")
	@Deprecated
	public @NotNull Optional<List<String>> getBookPages() {
		return getFromMeta(BookMeta.class, meta -> Collections.unmodifiableList(meta.getPages()));
	}

	public @NotNull ItemStackBuilder addEnchantment(@NotNull Pair<Enchantment, Integer> enchantmentAndLevel) {
		return addEnchantment(enchantmentAndLevel.first(), enchantmentAndLevel.second());
	}

	public @NotNull ItemStackBuilder addEnchantment(@NotNull Enchantment enchantment, int level) {
		itemStack.addUnsafeEnchantment(enchantment, level);
		return this;
	}

	public @NotNull Map<Enchantment, Integer> getEnchantments() {
		return Collections.unmodifiableMap(itemStack.getEnchantments());
	}

	public @NotNull ItemStackBuilder setPotionColor(@Nullable Color color) {
		return applyToMeta(PotionMeta.class, meta -> meta.setColor(color));
	}

	public @NotNull Optional<Color> getPotionColor() {
		return getFromMeta(PotionMeta.class, meta -> meta.getColor());
	}

	public @NotNull ItemStackBuilder setBasePotionData(@NotNull PotionData basePotionData) {
		return applyToMeta(PotionMeta.class, meta -> meta.setBasePotionData(basePotionData));
	}

	public @NotNull Optional<PotionData> getBasePotionData() {
		return getFromMeta(PotionMeta.class, meta -> meta.getBasePotionData());
	}

	public @NotNull ItemStackBuilder addCustomPotionEffect(@NotNull PotionEffect potionEffect, boolean overwrite) {
		return applyToMeta(PotionMeta.class, meta -> meta.addCustomEffect(potionEffect, overwrite));
	}

	public @NotNull Optional<List<PotionEffect>> getCustomPotionEffects() {
		return getFromMeta(PotionMeta.class, meta -> meta.getCustomEffects());
	}

	public @NotNull ItemStackBuilder setUnusablePersistentData() {
		return setPersistentData(UnusableItemManager.unusablePersistentDataNamespacedKey, UnusableItemManager.unusablePersistentDataType, UnusableItemManager.unusablePersistentDataValue);
	}

	public @NotNull ItemStackBuilder removePersistentData(@NotNull NamespacedKey namespacedKey) {
		return applyToMeta(meta -> meta.getPersistentDataContainer().remove(namespacedKey));
	}

	public <T, Z> @NotNull ItemStackBuilder setPersistentData(@NotNull NamespacedKey namespacedKey, @NotNull PersistentDataType<T, Z> type, @NotNull Z value) {
		return applyToMeta(meta -> meta.getPersistentDataContainer().set(namespacedKey, type, value));
	}

	public <T, Z> @NotNull Optional<Z> getPersistentData(@NotNull NamespacedKey namespacedKey, @NotNull PersistentDataType<T, Z> type) {
		return getFromMeta(meta -> meta.getPersistentDataContainer().getOrDefault(namespacedKey, type, null));
	}

	public @NotNull ItemStackBuilder setPersistentDataPlayer(@NotNull NamespacedKey namespacedKey, @NotNull PlayerIdentifier value) {
		return applyToMeta(meta -> PersistentDataUtils.setPlayerIdentifier(meta, namespacedKey, value));
	}

	public @NotNull Optional<PlayerIdentifier> getPersistentDataPlayer(@NotNull NamespacedKey namespacedKey) {
		return getFromMeta(meta -> PersistentDataUtils.getPlayerIdentifier(meta, namespacedKey).orElse(null));
	}

	public @NotNull ItemStackBuilder setPersistentDataBoolean(@NotNull NamespacedKey namespacedKey, boolean value) {
		return applyToMeta(meta -> PersistentDataUtils.setBoolean(meta, namespacedKey, value));
	}

	public @NotNull Optional<Boolean> getPersistentDataBoolean(@NotNull NamespacedKey namespacedKey) {
		return getFromMeta(meta -> PersistentDataUtils.getBoolean(meta, namespacedKey).orElse(null));
	}

	public @NotNull ItemStackBuilder setPersistentDataTag(@NotNull NamespacedKey namespacedKey) {
		return applyToMeta(meta -> PersistentDataUtils.setTag(meta, namespacedKey));
	}

	public boolean getPersistentDataTag(@NotNull NamespacedKey namespacedKey) {
		return getFromMeta(meta -> PersistentDataUtils.getTag(meta, namespacedKey)).orElse(false);
	}

	public @NotNull ItemStackBuilder setAddTechnicalPropertiesLore(boolean add) {
        this.itemStack.setData(
            DataComponentTypes.TOOLTIP_DISPLAY,
            TooltipDisplay.tooltipDisplay()
                .addHiddenComponents(DataComponentTypes.ATTACK_ANIMATION)
                .addHiddenComponents(DataComponentTypes.ATTACK_RANGE)
                .addHiddenComponents(DataComponentTypes.ATTRIBUTE_MODIFIERS)
                .addHiddenComponents(DataComponentTypes.BANNER_PATTERNS)
                .addHiddenComponents(DataComponentTypes.BLOCKS_ATTACKS)
                .addHiddenComponents(DataComponentTypes.DAMAGE)
                .addHiddenComponents(DataComponentTypes.DAMAGE_RESISTANT)
                .addHiddenComponents(DataComponentTypes.DAMAGE_TYPE)
                .addHiddenComponents(DataComponentTypes.PROVIDES_BANNER_PATTERNS)
                .addHiddenComponents(DataComponentTypes.TOOL)
                .addHiddenComponents(DataComponentTypes.WEAPON)
                .build()
        );
        return this;
	}

	// public boolean getAddTechnicalPropertiesLore() {
	// 	return getFromMeta(meta -> meta.getAddTechnicalPropertiesLore()).orElse(true);
	// }

	public @NotNull ItemStack build() {
		return itemStack.clone();
	}

	public static final String loreNewLine = "%NEWLINE%";

	public static String[] translateLoreNewLines(String[] lore, boolean startWithNewLine, boolean endWithNewLine) {
		return translateLoreNewLines(Arrays.asList(lore), startWithNewLine, endWithNewLine).toArray(String[]::new);
	}

	public static List<String> translateLoreNewLines(List<String> lore, boolean startWithNewLine, boolean endWithNewLine) {
		List<String> translatedLore = new ArrayList<>();
		boolean shouldPlaceLineWhenSeeingText = false;
		if (startWithNewLine) {
			shouldPlaceLineWhenSeeingText = true;
		}
		for (String line : lore) {
			if (line.equals(loreNewLine)) {
				if (!translatedLore.isEmpty()) {
					shouldPlaceLineWhenSeeingText = true;
				}
			} else {
				if (shouldPlaceLineWhenSeeingText) {
					translatedLore.add("");
					shouldPlaceLineWhenSeeingText = false;
				}
				translatedLore.add(line);
			}
		}
		if (endWithNewLine) {
			translatedLore.add("");
		}
		return translatedLore;
	}

}
