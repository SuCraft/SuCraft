package nl.martijnmuijsers.minecraft.achievements.interfaceinventory;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import net.md_5.bungee.api.ChatColor;
import nl.martijnmuijsers.minecraft.achievements.achievement.Achievement;
import nl.martijnmuijsers.minecraft.achievements.achievement.AchievementDifficulty;
import nl.martijnmuijsers.minecraft.achievements.achievement.player.PlayerAchievementsList;
import nl.martijnmuijsers.minecraft.achievements.achievement.player.PlayerAchievementsManager;
import nl.martijnmuijsers.minecraft.achievements.main.runnable.ResourcePackInformation;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventoryListener;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.DynamicButtonsWithExitButtonInventory;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.RunnableStaticButton;
import nl.martijnmuijsers.util.minecraft.item.ItemStackBuilder;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

@Getter
public class DifficultySelectionInventory extends DynamicButtonsWithExitButtonInventory {
	
	private static final int size = 45;
	
	public DifficultySelectionInventory(Player player, Component upperTitle, ExitButton exitButton, InterfaceInventoryListener... listeners) {
		super(player, upperTitle, exitButton, size, listeners);
	}
	
	@Override
	public List<RunnableStaticButton> getButtons() {
		List<RunnableStaticButton> buttons = new ArrayList<>();
		for (AchievementDifficulty difficulty : AchievementDifficulty.values()) {
			int position = /*9*2+2+*/difficulty.ordinal();
			ItemStack itemStack = createItemStackForDifficulty(difficulty, getPlayer(), "\u2714", true);
			buttons.add(new RunnableStaticButton(itemStack, position, (clickType, mayBeDoubleClick) -> {
				applyToListeners(listener -> listener instanceof DifficultySelectionInventoryListener, listener -> ((DifficultySelectionInventoryListener) listener).onClickDifficulty(difficulty));
			}));
		}
		return buttons;
	}
	
	@Override
	public void onClickLower(int slot, ClickType clickType, boolean mayBeDoubleClick) {}
	
	@SuppressWarnings("unused")
	public static ItemStack createItemStackForDifficulty(AchievementDifficulty difficulty, PlayerIdentifier playerIdentifier, String numberPrefix, boolean addBlocks) {
		boolean addNumber = numberPrefix != null;
		ItemStackBuilder builder = ItemStackBuilder
				.createTypicalForInterfaceInventory(new ItemStack(difficulty.getBaseMaterial()))
				.setCustomModelData(ResourcePackInformation.instance().getDifficultyButtonCustomModelData())
				.setDisplayName(difficulty.getDarkColor() + "" + ChatColor.BOLD + difficulty.getDisplayName());
		List<String> lore = new ArrayList<>();
		PlayerAchievementsList playerAchievementsList = PlayerAchievementsManager.instance().getAchievementsListOrNew(playerIdentifier);
		List<Achievement> achievements = playerAchievementsList.getCanSeeInListAchievements();
		int completedAchievements = 0;
		int totalAchievements = 0;
		StringBuilder lineBuilder = null;
		int numberOfCharactersOnLine = 0;
		List<String> blocksLore = new ArrayList<>();
		for (Achievement achievement : achievements) {
			if (achievement.getDifficulty().equals(difficulty)) {
				totalAchievements++;
				if (lineBuilder == null) {
					lineBuilder = new StringBuilder("");
				}
				if (playerAchievementsList.hasCompleted(achievement)) {
					completedAchievements++;
					lineBuilder.append(difficulty.getDarkColor());
					lineBuilder.append("\u2611");
				} else {
					lineBuilder.append(ChatColor.DARK_GRAY/*ChatColor.GRAY*/);
					lineBuilder.append("\u2610");
				}
				//lineBuilder.append("■");
				numberOfCharactersOnLine++;
				if (numberOfCharactersOnLine >= 9) {
					blocksLore.add(lineBuilder.toString());
					numberOfCharactersOnLine = 0;
					lineBuilder = null;
				}
			}
		}
		if (lineBuilder != null) {
			blocksLore.add(lineBuilder.toString());
		}
		if (addNumber && addBlocks) {
			lore.add("");
		}
		//lore.add(difficulty.getLightColor() + "" + completedAchievements + ChatColor.GRAY + " complete");//!");
		//lore.add("");
		//lore.add(ChatColor.GRAY + "Complete: " + difficulty.getLightColor() + "" + completedAchievements + ChatColor.DARK_GRAY + " / " + ChatColor.WHITE + totalAchievements);//!");
		if (addNumber) {
			lore.add(ChatColor.GRAY + numberPrefix + " "/*"Complete: "*/ + difficulty.getLightColor() + "" + completedAchievements);//!");
		}
		//lore.add(ChatColor.GRAY + "Done: "/*"Complete: "*/ + difficulty.getLightColor() + "" + completedAchievements);//!");
		//lore.add(ChatColor.GRAY + "Done: "/*"Complete: "*/ + difficulty.getLightColor() + "" + completedAchievements + ChatColor.GRAY + "!");//!");
		if (addBlocks) {
			lore.add("");
			lore.addAll(blocksLore);
		}
		//lore.add(ChatColor.GRAY + "Complete: " + difficulty.getDarkColor() + "" + completedAchievements);//!");
		//lore.add(difficulty.getLightColor() + "" + completedAchievements + ChatColor.DARK_GRAY + " / " + ChatColor.WHITE + totalAchievements);
		builder.setLore(lore);
		return builder.build();
	}
	
}
