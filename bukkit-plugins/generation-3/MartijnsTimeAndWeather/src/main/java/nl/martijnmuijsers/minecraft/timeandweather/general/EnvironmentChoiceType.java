package nl.martijnmuijsers.minecraft.timeandweather.general;

import java.util.function.Function;
import java.util.function.Supplier;
import net.kyori.adventure.text.JoinConfiguration;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import nl.martijnmuijsers.minecraft.timeandweather.player.settings.PlayerSettingsManager;
import nl.martijnmuijsers.minecraft.timeandweather.time.TimeManager;
import nl.martijnmuijsers.minecraft.timeandweather.time.TimeOption;
import nl.martijnmuijsers.minecraft.timeandweather.weather.WeatherManager;
import nl.martijnmuijsers.minecraft.timeandweather.weather.WeatherOption;
import nl.martijnmuijsers.util.minecraft.item.ItemStackBuilder;
import nl.martijnmuijsers.util.minecraft.player.settings.Setting;

@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)@RequiredArgsConstructor@Getter
public enum EnvironmentChoiceType {

	TIME("Time",
			ItemStackBuilder.create(Material.CLOCK).build(),
			NamedTextColor.GOLD,
			"\u231a",
			18 + 3,
			"Day and night will cycle based on the preferences everyone gives :)",
			TimeOption.class,
			() -> TimeOption.values(),
			player -> PlayerSettingsManager.instance().getPlayerSettings(player).getTimeChoice(),
			() -> TimeManager.instance().getVoteKeeper()
			),
	WEATHER("Weather",
			ItemStackBuilder.create(Material.PLAYER_HEAD).setSkullTextures("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYmQyMTg4OGY4YTUyZDZiMTg1Yzc0NDA3NjNkYTdjMmE2MTk5ODFhNjk2ODU1NzRmYzlkMzE5ZjFkMDViMjIwMyJ9fX0=").build(),
			NamedTextColor.AQUA,
			"\u2600",
			18 + 5,
			"Sun and rain will cycle based on the preferences everyone gives :)",
			WeatherOption.class,
			() -> WeatherOption.values(),
			player -> PlayerSettingsManager.instance().getPlayerSettings(player).getWeatherChoice(),
			() -> WeatherManager.instance().getVoteKeeper()
			);

	@NotNull String displayName;
	@NotNull ItemStack baseVoteBaseItemStack;
	@NotNull TextColor baseVoteItemStackDisplayNameColor;
	@NotNull String baseVoteItemStackUnicodeIcon;
	int voteInventoryButtonIndex;
	@NotNull String voteInventoryExplanation;
	@NotNull Class<? extends EnvironmentOption<?>> optionClass;
	@NotNull Supplier<? extends EnvironmentOption<?>[]> optionValuesSupplier;
	@NotNull Function<Player, Setting<? extends EnvironmentOption<?>>> playerSettingFunction;
	@NotNull Supplier<EnvironmentVoteKeeper<? extends EnvironmentOption<?>>> voteKeeperSupplier;

	public ItemStack getBaseVoteItemStack() {
		return ItemStackBuilder
		.create(baseVoteBaseItemStack)
		.addItemFlags(ItemFlag.HIDE_ATTRIBUTES)
		.setDisplayNameComponent(
				Component.join(JoinConfiguration.separator(Component.empty()),
						Component.text(baseVoteItemStackUnicodeIcon),
						Component.text(" " + displayName).decorate(TextDecoration.BOLD)
						)
				.color(baseVoteItemStackDisplayNameColor)
				)
//		.setDisplayNameComponent(
//				"<%text_color>%icon<bold> %name</bold></%text_color>",
//				"name", displayName,
//				"icon", baseVoteItemStackUnicodeIcon,
//				"text_color", baseVoteItemStackDisplayNameColor
//				)
		.build();
	}

	@SuppressWarnings("unchecked")
	public <O extends EnvironmentOption<?>> O[] getOptionValues(@SuppressWarnings({ "unused", "hiding" }) Class<O> optionClass) {
		return (O[]) getOptionValues();
	}

	public EnvironmentOption<?>[] getOptionValues() {
		return optionValuesSupplier.get();
	}

	@SuppressWarnings("unchecked")
	public <O extends EnvironmentOption<?>> Setting<O> getPlayerSetting(Player player, @SuppressWarnings({ "unused", "hiding" }) Class<O> optionClass) {
		return (Setting<O>) getPlayerSetting(player);
	}

	public Setting<? extends EnvironmentOption<?>> getPlayerSetting(Player player) {
		return playerSettingFunction.apply(player);
	}

	@SuppressWarnings("unchecked")
	public <O extends EnvironmentOption<O>> EnvironmentVoteKeeper<O> getPlayerSetting(@SuppressWarnings({ "unused", "hiding" }) Class<O> optionClass) {
		return (EnvironmentVoteKeeper<O>) getVoteKeeper();
	}

	public EnvironmentVoteKeeper<? extends EnvironmentOption<?>> getVoteKeeper() {
		return voteKeeperSupplier.get();
	}

}
