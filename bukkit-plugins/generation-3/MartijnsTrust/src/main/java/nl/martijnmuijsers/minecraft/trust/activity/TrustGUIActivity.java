package nl.martijnmuijsers.minecraft.trust.activity;

import java.util.Optional;
import net.kyori.adventure.text.JoinConfiguration;
import nl.martijnmuijsers.util.minecraft.player.skin.PlayerCustomSkinManager;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import nl.martijnmuijsers.minecraft.trust.main.MartijnsTrustPlugin;
import nl.martijnmuijsers.minecraft.trust.trust.PersonTrustSettings;
import nl.martijnmuijsers.minecraft.trust.trust.PlayerTrustPeopleList;
import nl.martijnmuijsers.minecraft.trust.trust.TrustListsManager;
import nl.martijnmuijsers.minecraft.trust.trust.TrustOptionKey;
import nl.martijnmuijsers.util.function.cached.CachedSupplier;
import nl.martijnmuijsers.util.minecraft.activity.Activity;
import nl.martijnmuijsers.util.minecraft.activity.abstr.FinishableCompositeActivity;
import nl.martijnmuijsers.util.minecraft.activity.abstr.chat.InputPlayerNameActivity;
import nl.martijnmuijsers.util.minecraft.activity.abstr.chat.InputPlayerNameActivityCaller;
import nl.martijnmuijsers.util.minecraft.activity.abstr.inventory.ItemizedSelectionActivity;
import nl.martijnmuijsers.util.minecraft.activity.abstr.inventory.ItemizedSelectionActivityCaller;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventory;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.item.ItemStackBuilder;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public class TrustGUIActivity extends FinishableCompositeActivity {

	public static final ItemStack addPlayerButtonItemStack =
			ItemStackBuilder
			.create(Material.WRITABLE_BOOK)
			.addItemFlags(ItemFlag.HIDE_ATTRIBUTES)
			.setDisplayNameComponent(
					Component.text("Add player").color(NamedTextColor.GOLD).decorate(TextDecoration.BOLD)
					)
			//.setDisplayNameComponent(FormattingUtils.formatMiniMessageWithDefinitions("<gold><bold>Add player</bold></gold>"))
			.setLore(/*"Add a trusted player to give them permissions"*//*"Give a trusted person permissions"*/"Trust someone", "" + ChatColor.GRAY, 35)
			.build();

	private final Logger logger;

	private final Component inventoriesUpperTitle = Component.text("\u263a Trust");

	/**
	 * null if none
	 */
	private PlayerIdentifier chosenPlayerIdentifierToManage = null;

	static final int topBarAddPlayerButtonIndex = 8;

	public ItemStack getPeopleListPersonItemStack(PersonTrustSettings person) {
		ItemStackBuilder builder =
				ItemStackBuilder
				.create(PlayerCustomSkinManager.getTexturedHeadItemStackSync(MartijnsTrustPlugin.instance(), person.getPlayerIdentifier()))
				.addItemFlags(ItemFlag.HIDE_ATTRIBUTES)
				.setDisplayNameComponent(
						Component.text(person.getPlayerIdentifier().getNameOrUUIDString(false)).color(NamedTextColor.WHITE)
						);
				//.setDisplayNameComponent(FormattingUtils.formatMiniMessageWithDefinitions("<white>%name</white>", "name", person.getPlayerIdentifier().getNameOrUUIDString(false)));
		for (TrustOptionKey<?> key : TrustOptionKey.getOrderedKeys()) {
			Object value = person.getOptionOrDefault(key);
			builder.addLoreComponent(
					Component.join(JoinConfiguration.separator(Component.empty()),
							Component.text(" " + key.getItemStackDisplayName()).color(NamedTextColor.GRAY),
							Component.text(": ").color(NamedTextColor.DARK_GRAY),
							Component.text(key.getValueDisplayStringUnchecked(value)).color(key.getValueDisplayTextColorUnchecked(value))
							)
					);
			//builder.addLoreComponent(FormattingUtils.formatMiniMessageWithDefinitions("<gray> %key</gray><dark_gray: </dark_gray><%color>%value</%color>", "key", key.getItemStackDisplayName(), "color", "" + key.getValueDisplayColorUnchecked(value), "value", key.getValueDisplayStringUnchecked(value)));
		}
		return builder.build();
	}

	public <V> ItemStack getManagePersonOptionItemStack(PlayerIdentifier managedPlayerIdentifier, TrustOptionKey<V> key) {
		PlayerTrustPeopleList viewingPlayerPeopleList = TrustListsManager.instance().getPeopleList(this.getPlayer());
		ItemStackBuilder builder =
				ItemStackBuilder
				.create(key.getBaseItemStack())
				.addItemFlags(ItemFlag.HIDE_ATTRIBUTES)
				.setDisplayNameComponent(
						Component.text(key.getItemStackDisplayName()).color(key.getValueDisplayTextColor(viewingPlayerPeopleList.getTrustOptionOrDefault(managedPlayerIdentifier, key))).decorate(TextDecoration.BOLD)
						);
				//.setDisplayNameComponent("" + FormattingUtils.formatMiniMessageWithDefinitions("<%color><bold>%name</bold></%color>", "color", "" + key.getValueDisplayColor(viewingPlayerPeopleList.getTrustOptionOrDefault(managedPlayerIdentifier, key)), "name", key.getItemStackDisplayName()));
				//.setDisplayNameComponent(/*ChatColor.WHITE + managedPlayerIdentifier.getOfflinePlayerNameOrUUIDString() + ChatColor.DARK_GRAY + ": " + */"" + /*ChatColor.WHITE*/FormattingUtils.formatMiniMessageWithDefinitions("<%color><bold>%name</bold></%color>", "color", "" + key.getValueDisplayColor(viewingPlayerPeopleList.getTrustOptionOrDefault(managedPlayerIdentifier, key)), "name", key.getItemStackDisplayName()));
		//builder.addLore("");
		//builder.addLore(ChatColor.DARK_GRAY + "For " + ChatColor.WHITE + managedPlayerIdentifier.getOfflinePlayerNameOrUUIDString() + ChatColor.DARK_GRAY + ":");
		builder.addLore("");
		for (V value : key.getPossibleValues()) {
			boolean isSet = viewingPlayerPeopleList.getTrustOptionOrDefault(managedPlayerIdentifier, key).equals(value);
			String disabledFormat = ChatColor.GRAY + "" + ChatColor.STRIKETHROUGH;
			String displayString = key.getValueDisplayString(value);
			if (!isSet) {
				for (ChatColor color : ChatColor.values()) {
					displayString = displayString.replace("" + color, "");
				}
			}
			builder.addLore("  " + Optional.ofNullable(key.getValueDisplayChatColor(value)).orElse(ChatColor.WHITE) + (isSet ? "\u23f5  "/* + ChatColor.BOLD*//* + "" + ChatColor.UNDERLINE*/ : "   " + disabledFormat) + displayString);
		}
		builder.addLore("");
		builder.addLore(key.getItemStackDescriptionLore().replace("%p", ChatColor.WHITE + managedPlayerIdentifier.getNameOrUUIDString(false) + ChatColor.GRAY), ChatColor.GRAY + "", 35);
		//builder.addLore("");
		//builder.addLore(ChatColor.GRAY + "(Left-click to toggle)");
		return builder.build();
	}

	private final CachedSupplier<? extends ItemizedSelectionActivity<PersonTrustSettings>> subChoosePlayerToManagerActivitySupplier = new CachedSupplier<>(() -> {

		try {
			return new ItemizedSelectionActivity<PersonTrustSettings>(getPlayer().getPlayer(), new ItemizedSelectionActivityCaller<PersonTrustSettings>() {

				@Override
				public void selected(PersonTrustSettings person, int itemizedObjectIndex, int pageLookingAt, ClickType clickType, boolean mayBeDoubleClick) {
					setChosenPlayerIdentifierToManage(person.getPlayerIdentifier());
					startSubActivity(getSubManagePersonTrustSettingsActivitySupplier());
				}

				@Override
				public void exitButtonClicked() {
					escapeKeyPressed();
				}

				@Override
				public void escapeKeyPressed() {
					playerClose();
				}

			}, ExitButton.MINIMIZE, TrustGUIActivity.this.inventoriesUpperTitle, () -> TrustListsManager.instance().getPeopleList(TrustGUIActivity.this.getPlayer()).getPeople(), person -> TrustGUIActivity.this.getPeopleListPersonItemStack(person), true, 1) {

				@Override
				protected InterfaceInventory getInventory() throws PlayerOfflineException {
					return new ItemizedSelectionActivityInventory() {

						@Override
						public void onTopBarClick(int index, ClickType clickType, boolean mayBeDoubleClick) {
							if (index == topBarAddPlayerButtonIndex) {
								try {
									end();
								} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
								startSubActivity(getSubAddPersonActivitySupplier());
								return;
							}
							super.onTopBarClick(index, clickType, mayBeDoubleClick);
						}

						@Override
						public ItemStack getTopBarItemStack(int index) {
							if (index == topBarAddPlayerButtonIndex) {
								return addPlayerButtonItemStack;
							}
							return super.getTopBarItemStack(index);
						}
					};
				}

			};
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		return null;

	});

	private final CachedSupplier<? extends ItemizedSelectionActivity<TrustOptionKey<?>>> subManagePersonTrustSettingsActivitySupplier = new CachedSupplier<>(() -> {

		try {
			return new ItemizedSelectionActivity<TrustOptionKey<?>>(getPlayer().getPlayer(), new ItemizedSelectionActivityCaller<TrustOptionKey<?>>() {

				@Override
				public void selected(TrustOptionKey<?> key, int itemizedObjectIndex, int pageLookingAt, ClickType clickType, boolean mayBeDoubleClick) {
					if (clickType == ClickType.LEFT || clickType == ClickType.SHIFT_LEFT) {
						PlayerTrustPeopleList peopleList = TrustListsManager.instance().getPeopleList(getPlayer());
						peopleList.setTrustOptionToNext(TrustGUIActivity.this.getChosenPlayerIdentifierToManage(), key, true);
						try {
							getLogger().info(getPlayer().getPlayer().getName() + " set the trust setting '" + key.getName() + "' for " + getChosenPlayerIdentifierToManage().getNameOrUUIDString(false) + " to '" + peopleList.getTrustOptionOrDefault(getChosenPlayerIdentifierToManage(), key).toString() + "'");
						} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
					}
					startSubActivity(getSubManagePersonTrustSettingsActivitySupplier());
				}

				@Override
				public void exitButtonClicked() {
					startSubActivity(getSubChoosePlayerToManagerActivitySupplier());
				}

				@Override
				public void escapeKeyPressed() {
					playerClose();
				}

			}, ExitButton.BACK, TrustGUIActivity.this.inventoriesUpperTitle, TrustOptionKey::getOrderedKeys, key -> TrustGUIActivity.this.getManagePersonOptionItemStack(chosenPlayerIdentifierToManage, key), true, 1) {

				@Override
				public void start() throws PlayerOfflineException {
					PlayerTrustPeopleList peopleList = TrustListsManager.instance().getPeopleList(getPlayer());
					PersonTrustSettings trustSettings = peopleList.getSettingsForPersonOrEmptyIfNotPresent(getChosenPlayerIdentifierToManage(), false);
					if (!trustSettings.hasBeenOpenedBefore()) {
						if (!trustSettings.getOption(TrustOptionKey.IGNORE_GRIEF_WARNINGS).isPresent()) {
							trustSettings.setOption(TrustOptionKey.IGNORE_GRIEF_WARNINGS, true, false);
						}
						trustSettings.markAsHasBeenOpenedBefore(true);
					}
					try {
						getLogger().info(getPlayer().getPlayer().getName() + " opened the trust settings for " + getChosenPlayerIdentifierToManage().getNameOrUUIDString(false));
					} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
					super.start();
				}

			};
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		return null;

	});

	private final CachedSupplier<? extends InputPlayerNameActivity> subAddPersonActivitySupplier = new CachedSupplier<>(() -> {

		try {
			return new InputPlayerNameActivity(getPlayer().getPlayer(), new InputPlayerNameActivityCaller() {

				@Override
				public void cancelled() {
					startSubActivity(getSubChoosePlayerToManagerActivitySupplier());
				}

				@Override
				public void walkedAway() {}

				@Override
				public void playerInputted(PlayerIdentifier playerIdentifier) {
					TrustListsManager.instance().getPeopleList(getPlayer()).getSettingsForPersonOrEmptyIfNotPresent(playerIdentifier, true);
					setChosenPlayerIdentifierToManage(playerIdentifier);
					startSubActivity(getSubManagePersonTrustSettingsActivitySupplier());
				}

			}, false, true, ChatColor.WHITE + "Type the " + ChatColor.GOLD + ChatColor.BOLD + "name" + ChatColor.WHITE + " of the person in " + ChatColor.BOLD + "chat" + ChatColor.WHITE + " and "+ ChatColor.BOLD + "press enter:", ChatColor.GRAY + "You can cancel adding a new trusted person by typing " + ChatColor.RED + "cancel" + ChatColor.GRAY + ".");
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		return null;

	});

	public TrustGUIActivity(Player player) {
		super(player);
		this.logger = new Logger(MartijnsTrustPlugin.instance(), "Trust GUI activity");
	}

	@Override
	public CachedSupplier<? extends Activity> getInitialActivity() {
		if (chosenPlayerIdentifierToManage == null) {
			return getSubChoosePlayerToManagerActivitySupplier();
		}
		return getSubManagePersonTrustSettingsActivitySupplier();
	}

	public void playerClose() {
		try {
			end();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
	}

	public void setChosenPlayerIdentifierToManage(PlayerIdentifier chosenPlayerIdentifierToManage) {
		this.chosenPlayerIdentifierToManage = chosenPlayerIdentifierToManage;
	}

}
