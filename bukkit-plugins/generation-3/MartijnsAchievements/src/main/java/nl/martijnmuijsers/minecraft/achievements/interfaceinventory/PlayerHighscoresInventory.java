package nl.martijnmuijsers.minecraft.achievements.interfaceinventory;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.util.minecraft.player.skin.PlayerCustomSkinManager;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import net.md_5.bungee.api.ChatColor;
import nl.martijnmuijsers.minecraft.achievements.achievement.AchievementDifficulty;
import nl.martijnmuijsers.minecraft.achievements.achievement.HighscoresManager;
import nl.martijnmuijsers.minecraft.achievements.achievement.player.PlayerAchievementsList;
import nl.martijnmuijsers.minecraft.achievements.achievement.player.PlayerAchievementsManager;
import nl.martijnmuijsers.minecraft.achievements.player.PlayerDisplayNameManager;
import nl.martijnmuijsers.util.collection.Pair;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventoryListener;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.DynamicButtonsWithExitButtonInventory;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.RunnableStaticButton;
import nl.martijnmuijsers.util.minecraft.item.ItemStackBuilder;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

@Getter
public class PlayerHighscoresInventory extends DynamicButtonsWithExitButtonInventory {

	public static final int[][] playerRows = {
			{4, 4},
			{3, 5},
			{2, 6},
			{1, 7},
			{0, 8}
	};
	public static final int numberOfPlayers;
	static {
		int totalPlayersOnRows = 0;
		for (int[] playerRow : playerRows) {
			totalPlayersOnRows += playerRow[1]-playerRow[0]+1;
		}
		numberOfPlayers = totalPlayersOnRows;
	}

	private static final int size = 9*playerRows.length;

	private static final int topBarSelfButtonIndex = 8;//7;

	private ItemStack selfButtonItemStack = null;

	private List<Pair<PlayerIdentifier, Integer>> cachedTopPlayers = null;

	public PlayerHighscoresInventory(Player player, Component upperTitle, ExitButton exitButton, InterfaceInventoryListener... listeners) {
		super(player, upperTitle, exitButton, size, listeners);
	}

	@Override
	public void updateData() {
		cachedTopPlayers = HighscoresManager.instance().getTopPlayersWithPositionsFixedForTies(numberOfPlayers, Optional.ofNullable(getPlayer()));
		if (getPlayer() != null) {
			int positionAccordingToTopPlayers = 0;
			for (int i = 0; i < cachedTopPlayers.size(); i++) {
				if (cachedTopPlayers.get(i).first().equals(getPlayer())) {
					positionAccordingToTopPlayers = cachedTopPlayers.get(i).second();
					break;
				}
			}
			final int finalPositionAccordingToTopPlayers = positionAccordingToTopPlayers;
			HighscoresManager.logger.debug(() -> "Highscores inventory for '" + Optional.ofNullable(getPlayer()).map(playerIdentifier -> playerIdentifier.getNameOrUUIDString(false)).orElse("<no player>") + "' has a top player list size of '" + cachedTopPlayers.size() + "', with self at index '" + finalPositionAccordingToTopPlayers + "'");
//			if (positionAccordingToTopPlayers >= 1 && positionAccordingToTopPlayers <= numberOfPlayers) {
//				selfButtonItemStack = null;
//			} else {
			selfButtonItemStack = createItemStackForHighscoresPosition(getPlayer(), finalPositionAccordingToTopPlayers);
//			}
		} else {
			selfButtonItemStack = null;
		}
		super.updateData();
	}

	@Override
	public List<RunnableStaticButton> getButtons() {
		List<RunnableStaticButton> buttons = new ArrayList<>();
		buttons.addAll(getPlayerButtons());
		return buttons;
	}

	@Override
	public void onClickLower(int slot, ClickType clickType, boolean mayBeDoubleClick) {}

	/**
	 * @param position Should start with 1: so 1 denotes 1st place
	 */
	public static ItemStack createItemStackForHighscoresPosition(PlayerIdentifier playerIdentifier, int position) {
		PlayerAchievementsList playerAchievementsList = PlayerAchievementsManager.instance().getAchievementsListOrNew(playerIdentifier);
		int numberOfAchievements = playerAchievementsList.getNumberOfCompletedAchievements();
		//Pair<String, OfflinePlayer> nameAndOfflinePlayer = PlayerDisplayNameManager.instance().getPreferredDisplayNameAndOfflinePlayer(playerIdentifier);
		//String playerName = nameAndOfflinePlayer.first();
		String playerName = PlayerDisplayNameManager.instance().getPreferredDisplayName(playerIdentifier);
		//OfflinePlayer offlinePlayer = nameAndOfflinePlayer.second();
		StringBuilder displayNameBuilder = new StringBuilder("");
		switch (position) {
		case 1: displayNameBuilder.append(ChatColor.GOLD + "\uD83D\uDDE1 "); break;
		case 2: displayNameBuilder.append(ChatColor.GRAY + "\uD83D\uDDE1 "); break;
		case 3: displayNameBuilder.append(ChatColor.DARK_RED + "\uD83D\uDDE1 "); break;
		case 4: displayNameBuilder.append(ChatColor.DARK_GRAY + "\uD83D\uDDE1 "); break;
		}
		displayNameBuilder.append(ChatColor.WHITE + "" + ChatColor.BOLD + position);
		displayNameBuilder.append(ChatColor.GRAY + ". ");
		displayNameBuilder.append(ChatColor.WHITE + playerName);
		List<String> lore = new ArrayList<>();
		lore.add("");
		lore.add(" " + ChatColor.WHITE + "" + numberOfAchievements + ChatColor.GRAY + /*" completed!"*/" achievements " + (numberOfAchievements == 69 ? ";)" : ":)") + " ");
		if (numberOfAchievements > 0) {
			LinkedList<String> difficultiesLore = new LinkedList<>();
			for (AchievementDifficulty difficulty : AchievementDifficulty.values()) {
				int numberOfAchievementsForDifficulty = playerAchievementsList.getNumberOfCompletedAchievementsForDifficulty(difficulty);
				if (numberOfAchievementsForDifficulty > 0) {
					difficultiesLore.addLast(" " + difficulty.getLightColor() + numberOfAchievementsForDifficulty + difficulty.getDarkColor() + " " + difficulty.getDisplayName() + (numberOfAchievementsForDifficulty == 69 ? " ;)" : "") + " ");
					//difficultiesLore.addFirst("  " + difficulty.getDarkColor() + difficulty.getDisplayName() + ": " + difficulty.getLightColor() + numberOfAchievementsForDifficulty);
				}
			}
			difficultiesLore.addFirst("");
			lore.addAll(difficultiesLore);
		}
		ItemStack itemStack = ItemStackBuilder.create(PlayerCustomSkinManager.getTexturedHeadItemStackSync(MartijnsAchievementsPlugin.instance(), playerIdentifier)).setDisplayName(displayNameBuilder.toString()).setLore(lore).build();
		return ItemStackBuilder.createTypicalForInterfaceInventory(itemStack).build();
	}

	public List<RunnableStaticButton> getPlayerButtons() {
		List<RunnableStaticButton> playerButtons = new ArrayList<>();
		List<Pair<PlayerIdentifier, Integer>> topPlayers = cachedTopPlayers;
		int topPlayerI = 0;
		for (int rowI = 0; rowI < playerRows.length; rowI++) {
			int[] playerRow = playerRows[rowI];
			for (int columnI = playerRow[0]; columnI <= playerRow[1]; columnI++) {
				if (topPlayerI < topPlayers.size()) {
					PlayerIdentifier topPlayer = topPlayers.get(topPlayerI).first();
					int position = topPlayers.get(topPlayerI).second();
					ItemStack itemStack = createItemStackForHighscoresPosition(topPlayer, position);
					playerButtons.add(new RunnableStaticButton(itemStack, rowI*9+columnI, (clickType, mayBeDoubleClick) -> {
						applyToListeners(listener -> listener instanceof PlayerHighscoresInventoryListener, listener -> ((PlayerHighscoresInventoryListener) listener).onClickPlayer(topPlayer));
					}));
				}
				topPlayerI++;
			}
		}
		return playerButtons;
	}

	public void onSelfButton(@SuppressWarnings("unused") ClickType clickType, @SuppressWarnings("unused") boolean mayBeDoubleClick) {
		applyToListeners(listener -> listener instanceof PlayerHighscoresInventoryListener, listener -> ((PlayerHighscoresInventoryListener) listener).onClickPlayer(getPlayer()));
	}

	@Override
	public void onTopBarClick(int index, ClickType clickType, boolean mayBeDoubleClick) {
		if (index == topBarSelfButtonIndex && getSelfButtonItemStack() != null) {
			onSelfButton(clickType, mayBeDoubleClick);
			return;
		}
		super.onTopBarClick(index, clickType, mayBeDoubleClick);
	}

	@Override
	public ItemStack getTopBarItemStack(int index) {
		if (index == topBarSelfButtonIndex && getSelfButtonItemStack() != null) {
			return getSelfButtonItemStack();
		}
		return super.getTopBarItemStack(index);
	}

}
