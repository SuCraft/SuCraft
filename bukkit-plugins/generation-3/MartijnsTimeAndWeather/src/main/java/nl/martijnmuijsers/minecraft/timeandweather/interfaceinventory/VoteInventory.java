package nl.martijnmuijsers.minecraft.timeandweather.interfaceinventory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.kyori.adventure.text.JoinConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.format.TextDecoration.State;
import nl.martijnmuijsers.minecraft.timeandweather.general.EnvironmentChoiceType;
import nl.martijnmuijsers.minecraft.timeandweather.general.EnvironmentOption;
import nl.martijnmuijsers.minecraft.timeandweather.general.EnvironmentVoteKeeper;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventoryListener;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.DynamicButtonsWithExitButtonInventory;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.RunnableStaticButton;
import nl.martijnmuijsers.util.minecraft.item.ItemStackBuilder;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public class VoteInventory extends DynamicButtonsWithExitButtonInventory {

	private static final int size = 45;

	private static final Component inventoryUpperTitle = Component.text("Time and weather");

	public VoteInventory(Player player, ExitButton exitButton, InterfaceInventoryListener... listeners) {
		super(player, inventoryUpperTitle, exitButton, size, listeners);
	}

	@Override
	public List<RunnableStaticButton> getButtons() {
		List<RunnableStaticButton> buttons = new ArrayList<>();
		for (EnvironmentChoiceType type : EnvironmentChoiceType.values()) {
			buttons.add(getVoteButton(type));
		}
		return buttons;
	}

	@Override
	public void onClickLower(int slot, ClickType clickType, boolean mayBeDoubleClick) {}

	public RunnableStaticButton getVoteButton(EnvironmentChoiceType type) {
		return getVoteButton(type, type.getOptionClass());
	}

	private <O extends EnvironmentOption<?>> RunnableStaticButton getVoteButton(EnvironmentChoiceType type, Class<O> optionClass) {
		try {
			ItemStackBuilder builder =
					ItemStackBuilder
					.create(type.getBaseVoteItemStack());
			builder.addLoreComponent(
					Component.empty(),
					Component.text("Your preference:").color(NamedTextColor.WHITE),
					Component.empty()
					);
					//new String[] {"", "<white>Your preference:</white>", ""});
			O chosenOption = type.getPlayerSetting(getPlayer().getPlayer(), optionClass).get();
			List<Component> currentPreferenceLines = new ArrayList<>();
			EnvironmentVoteKeeper<?> voteKeeper = type.getVoteKeeper();
			@SuppressWarnings("unchecked")
			Map<O, Integer> votesPerOption = (Map<O, Integer>) voteKeeper.getVotesPerOptionExceptPlayer(getPlayer().getPlayer());
			for (O option : type.getOptionValues(optionClass)) {
				boolean isSet = option.equals(chosenOption);
				builder.addLoreComponent(
						Component.text(option.getDisplayText()).color(isSet ? option.getDisplayColor() : NamedTextColor.GRAY).decoration(TextDecoration.STRIKETHROUGH, State.byBoolean(!isSet))
						);
//				builder.addLoreComponentSingle(
//						"  " + (isSet ? "<%option_color>⏵  " : "   " + "<gray><strikethrough>") + option.getDisplayText(),
//						"option_color", option.getDisplayColor()
//						);
				int numberOfVotes= votesPerOption.get(option);
				if (isSet) {
					numberOfVotes++;
				}
				if (numberOfVotes > 0 && option.getShortDisplayText() != null) {
					currentPreferenceLines.add(
							Component.join(JoinConfiguration.separator(Component.empty()),
									Component.text(option.getShortDisplayText()).color(NamedTextColor.WHITE),
									Component.text(": ").color(NamedTextColor.DARK_GRAY),
									Component.text(numberOfVotes).color(option.getDisplayColor())
									)
							);
//					currentPreferenceLines.add(FormattingUtils.replaceDefinitions(
//							"<white>%text</white><dark_gray>: </dark_gray><%option_color>%votes</%option_color>",
//							"text", option.getShortDisplayText(),
//							"option_color", option.getDisplayColor(),
//							"votes", "" + numberOfVotes
//							));
				}
			}
			builder.addLoreComponent(
					Component.empty(),
					Component.join(JoinConfiguration.separator(Component.empty()),
							Component.text("Current preferences").color(NamedTextColor.GRAY),
							Component.text(":").color(NamedTextColor.DARK_GRAY)
							)
					);
//			/builder.addLoreComponent(new String[] {"", "<gray>Current preferences</gray><dark_gray>:</dark_gray>"});
			if (currentPreferenceLines.isEmpty()) {
				builder.addLoreComponent(
						Component.text("  No preferences").color(NamedTextColor.DARK_GRAY)
						);
//				builder.addLoreComponentSingle("  <dark_gray>No preferences</dark_gray>");
			} else {
				for (Component currentPreferenceLine : currentPreferenceLines) {
					builder.addLoreComponent(
							Component.text("  ")
							.append(currentPreferenceLine)
							);
				}
//				for (String currentPreferenceLine : currentPreferenceLines) {
//					builder.addLoreComponentSingle("  " + currentPreferenceLine);
//				}
			}
			builder.addLoreComponent(Component.empty());
//			builder.addLoreComponentSingle("");
			builder.addLoreComponent(type.getVoteInventoryExplanation(), component -> component.color(NamedTextColor.DARK_GRAY), 35);
//			builder.addLoreComponent(type.getVoteInventoryExplanation(), "<dark_gray>", "</dark_gray>", 35);
			ItemStack itemStack = builder.build();
			return new RunnableStaticButton(ItemStackBuilder.createTypicalForInterfaceInventory(itemStack).build(), type.getVoteInventoryButtonIndex(), (clickType, mayBeDoubleClick) -> {
				if (clickType == ClickType.LEFT || clickType == ClickType.SHIFT_LEFT) {
					applyToListeners(listener -> listener instanceof VoteTimeAndWeatherInventoryListener, listener -> ((VoteTimeAndWeatherInventoryListener) listener).onClickVote(type));
				}
			});
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		return null;
	}

}
