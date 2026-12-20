package nl.martijnmuijsers.minecraft.achievements.achievement;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import com.fren_gor.ultimateAdvancementAPI.AdvancementTab;
import com.fren_gor.ultimateAdvancementAPI.UltimateAdvancementAPI;
import com.fren_gor.ultimateAdvancementAPI.advancement.Advancement;
import com.fren_gor.ultimateAdvancementAPI.advancement.RootAdvancement;
import com.fren_gor.ultimateAdvancementAPI.advancement.display.AdvancementDisplay;
import com.fren_gor.ultimateAdvancementAPI.advancement.display.AdvancementDisplayBuilder;
import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import lombok.Value;
import lombok.experimental.Helper;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.HoverEvent.Action;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.hover.content.Text;
import nl.martijnmuijsers.minecraft.achievements.achievement.player.PlayerAchievementsList;
import nl.martijnmuijsers.minecraft.achievements.achievement.player.PlayerAchievementsManager;
import nl.martijnmuijsers.minecraft.achievements.achievement.progress.MultiProgress;
import nl.martijnmuijsers.minecraft.achievements.achievement.progress.Progress;
import nl.martijnmuijsers.minecraft.achievements.achievement.progress.SingleProgress;
import nl.martijnmuijsers.minecraft.achievements.command.CommandName;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.RetrievalNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.RetrievalNodeSubscriber;
import nl.martijnmuijsers.minecraft.achievements.main.runnable.ResourcePackInformation;
import nl.martijnmuijsers.util.function.FunctionalChainer;
import nl.martijnmuijsers.util.minecraft.item.ItemStackBuilder;
import nl.martijnmuijsers.util.string.StringUtils;
import org.eclipse.sisu.Nullable;

@Value
public class Achievement implements RetrievalNodeSubscriber, Comparable<Achievement> {

	public Achievement(String id, String name, Optional<String> description, Optional<String> guiInventoryItemDescriptor, Optional<Integer> guiInventoryItemCustomModelData, RetrievalNode condition, AchievementVisibility visibility, AchievementDifficulty difficulty, Optional<ItemStack> completedInventoryGUIBaseItemStack, Optional<ItemStack> notCompletedInventoryGUIBaseItemStack) {
		this.id = id;
		this.name = name;
		this.description = description;
		this.guiInventoryItemDescriptor = guiInventoryItemDescriptor;
		this.guiItemStackCustomModelData = guiInventoryItemCustomModelData;
		this.condition = condition;
		this.visibility = visibility;
		this.difficulty = difficulty;
		this.completedInventoryGUIBaseItemStack = completedInventoryGUIBaseItemStack;
		this.notCompletedInventoryGUIBaseItemStack = notCompletedInventoryGUIBaseItemStack;
		this.condition.subscribe(this);
	}

	String id;
	String name;
	Optional<String> description;
	Optional<String> guiInventoryItemDescriptor;
	Optional<Integer> guiItemStackCustomModelData;
	RetrievalNode condition;
	AchievementVisibility visibility;
	AchievementDifficulty difficulty;
	Optional<ItemStack> completedInventoryGUIBaseItemStack;
	Optional<ItemStack> notCompletedInventoryGUIBaseItemStack;

	public boolean checkCondition(Player player) {
		return getCondition().get(player, null, false).filter(value -> value instanceof Boolean).map(value -> (boolean) value).orElse(false);
	}

	public boolean hasBeenCompletedBy(Player player) {
		return PlayerAchievementsManager.instance().getAchievementsListOrNew(player).hasCompleted(this);
	}

	public String getDescription(boolean canSeeDescription, boolean nullIfMissing, boolean nullIfSecret) {
		if (getDescription().isPresent()) {
			if (canSeeDescription) {
				return getDescription().get();
			}
			return nullIfSecret ? null : AchievementManager.secretDescriptionDescription;
		}
		return nullIfMissing ? null : AchievementManager.missingDescriptionDescription;
	}

	public String getDescription(Player player, boolean nullIfMissing, boolean nullIfSecret) {
		PlayerAchievementsList playerAchievementsList = PlayerAchievementsManager.instance().getAchievementsListOrNew(player);
		boolean canSeeDescription = getVisibility().allowsToSeeDescription() || playerAchievementsList.hasCompleted(this);
		return getDescription(canSeeDescription, nullIfMissing, nullIfSecret);
	}

	public ItemStack getGUIBaseItemStack(Player player, @SuppressWarnings("unused") Optional<String> otherPlayerName) {
		ItemStackBuilder itemStackBuilder = ItemStackBuilder.create(hasBeenCompletedBy(player) ? difficulty.getBaseMaterial() : ResourcePackInformation.instance().getIncompleteVisualType().getBaseMaterial());
		if (guiItemStackCustomModelData.isPresent()) {
			itemStackBuilder.setCustomModelData(guiItemStackCustomModelData.get());
		}
		return itemStackBuilder.build();
	}

	public String getGUITitle(Player player, boolean includeCompleted) {
		return getDifficulty().getDarkColor() + getName() + (includeCompleted && hasBeenCompletedBy(player) ? getDifficulty().getLightColor() + "  \u2611 Completed!" : "");
	}

	public BaseComponent getGUITitleAsBaseComponent(Player player, boolean includeCompleted) {
		return new TextComponent(TextComponent.fromLegacyText(getGUITitle(player, includeCompleted)));
	}

	public String getGUIDescription(Player player) {
		return getDescription(player, false, false);
	}

	/*public BaseComponent getInventoryGUIDescriptionAsBaseComponent(Player player) {
		return FunctionalChainer.inline(
				new TextComponent(getDescription(player, false, false)),
				component -> component.setColor(ChatColor.GRAY.asBungee())
		);
	}*/

	@SuppressWarnings("hiding")
	public List<String> getGUIProgressLines(Player player, Optional<String> otherPlayerName, boolean seeDetailedProgress) {
		List<String> progressLines = new ArrayList<>();
		boolean hasCompleted = hasBeenCompletedBy(player);
		if (hasCompleted) {
			if (otherPlayerName.isPresent()) {
				progressLines.add(getDifficulty().getLightColor() + "\u2611 " + otherPlayerName.get() + " and you have completed!");
			}
		} else {
			if (otherPlayerName.isPresent()) {
				progressLines.add(getDifficulty().getLightColor() + "\u2611 " + otherPlayerName.get() + " completed!");
				progressLines.add("");
				progressLines.add(ChatColor.DARK_GRAY + "Your completion:");
			}
			boolean addedProgress = false;
			boolean canSeeProgress = seeDetailedProgress && (hasCompleted || getVisibility().allowsToSeeProgress());
			if (canSeeProgress) {
				Progress progress = condition.getProgress(player);
				if (progress != null && progress.isInteresting()) {
					@Helper
					class PrintProgressToProgressLines {

						void printProgressToProgressLines(Progress progress, String prefix) {
							String nameString = progress.getName().map(progressName -> ChatColor.DARK_GRAY + progressName + ":").orElse("");
							if (progress instanceof SingleProgress) {
								SingleProgress singleProgress = (SingleProgress) progress;
								if (!nameString.isEmpty()) {
									nameString += " ";
								}
								progressLines.add(prefix + nameString + ChatColor.GRAY + singleProgress.getValue().toString(2) + ChatColor.DARK_GRAY + " / " + ChatColor./*DARK_GRAY*/WHITE + singleProgress.getTarget().toString(2));
							} else {
								if (!nameString.isEmpty()) {
									progressLines.add(prefix + nameString);
								}
								MultiProgress multiProgress = (MultiProgress) progress;
								for (Progress subprogress : multiProgress.getSubprogresses()) {
									printProgressToProgressLines(subprogress, nameString.isEmpty() ? prefix : (prefix+"  "));
								}
							}
						}

					}
					printProgressToProgressLines(progress, "");
					addedProgress = true;
				}
			}
			if (!addedProgress && otherPlayerName.isPresent()) {
				progressLines.add(ChatColor.DARK_GRAY + "\u2610 " + ChatColor.GRAY + "Not fulfilled yet");
			}
		}
		return progressLines;
	}

	public ItemStack getGUIItemStack(Player player, Optional<String> otherPlayerName) {
		Optional<String> otherPlayerNameIfNotOwn = otherPlayerName.filter(playerName -> !playerName.equalsIgnoreCase(player.getName()));
		ItemStack baseItemStack = getGUIBaseItemStack(player, otherPlayerNameIfNotOwn);
		String displayName = getGUITitle(player, otherPlayerName.isEmpty());
		List<String> loreLines = new ArrayList<>();
		@SuppressWarnings("hiding")
		String description = getGUIDescription(player);
		String descriptionLinePrefix = "" + ChatColor.WHITE;
		List<String> descriptionLines = StringUtils.splitIntoLines(description, 33, descriptionLinePrefix);
		loreLines.addAll(descriptionLines);
		List<String> inventoryGUIProgressLines = getGUIProgressLines(player, otherPlayerNameIfNotOwn, true);
		if (!inventoryGUIProgressLines.isEmpty()) {
			loreLines.add("");
			loreLines.addAll(inventoryGUIProgressLines);
		}
		return ItemStackBuilder.create(baseItemStack).setDisplayName(displayName).addLore(loreLines).build();
	}

	public void sendTitle(Player player) {
		player.sendTitle(getName(), getDescription(player, true, true), AchievementCompleteAnnouncementManager.announcementFadeIn, AchievementCompleteAnnouncementManager.announcementStay, AchievementCompleteAnnouncementManager.announcementFadeOut);
	}

	public String getNameInChatAnnouncement(Player player) {
		boolean hasCompleted = PlayerAchievementsManager.instance().getAchievementsListOrNew(player).hasCompleted(this);
		String chatNamePrefix;
		if (hasCompleted) {
			chatNamePrefix = AchievementCompleteAnnouncementManager.completedChatNamePrefix;
		} else {
			chatNamePrefix = AchievementCompleteAnnouncementManager.notCompletedChatNamePrefix;
		}
		return ChatColor.WHITE + chatNamePrefix + getName();
	}

	public BaseComponent getNameBaseComponentInChatAnnouncement(Player player) {
		List<BaseComponent> hoverTextBaseComponentsList = new ArrayList<>();
		hoverTextBaseComponentsList.addAll(Arrays.asList(TextComponent.fromLegacyText(getGUITitle(player, true))));
		hoverTextBaseComponentsList.add(new TextComponent("\n"));
		hoverTextBaseComponentsList.addAll(Arrays.asList(TextComponent.fromLegacyText(ChatColor.WHITE + getGUIDescription(player))));
		List<String> progressLines = this.getGUIProgressLines(player, Optional.empty(), false);
		if (!progressLines.isEmpty()) {
			hoverTextBaseComponentsList.add(new TextComponent("\n"));
			for (String line : progressLines) {
				hoverTextBaseComponentsList.add(new TextComponent("\n"));
				hoverTextBaseComponentsList.add(new TextComponent(TextComponent.fromLegacyText(line)));
			}
		}
		BaseComponent[] hoverTextBaseComponents = hoverTextBaseComponentsList.toArray(BaseComponent[]::new);
		HoverEvent hoverEvent = new HoverEvent(Action.SHOW_TEXT, new Text(
				hoverTextBaseComponents
		));
		ClickEvent clickEvent = new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/" + CommandName.CHECK_ACHIEVEMENTS.name + " " + getName());
		ChatColor textChatColor = getDifficulty().getLightColor();
		return FunctionalChainer.inline(
				new TextComponent(getName()),
				component -> component.setColor(textChatColor.asBungee()),
				component -> component.setHoverEvent(hoverEvent),
				component -> component.setClickEvent(clickEvent)
		);
	}

	@SuppressWarnings("deprecation")
	public void broadcastCompletedInChat(Player completer) {
		ChatColor nameColor = ChatColor.WHITE;
		ChatColor textColor = ChatColor.GRAY;
		Function<Player, BaseComponent[]> playerMessage = receiver -> {
			return new BaseComponent[] {
					FunctionalChainer.inline(new TextComponent(completer.getName()), component -> component.setColor(nameColor.asBungee())),
					FunctionalChainer.inline(new TextComponent(" just completed the achievement "), component -> component.setColor(textColor.asBungee())),
					getNameBaseComponentInChatAnnouncement(receiver),
					FunctionalChainer.inline(new TextComponent("!"), component -> component.setColor(textColor.asBungee())),

			};
		};
		for (Player receiver : Bukkit.getOnlinePlayers()) {
			receiver.spigot().sendMessage(playerMessage.apply(receiver));
		}
	}

    private static @Nullable UltimateAdvancementAPI ultimateAdvancementAPI;
    private static @Nullable AdvancementTab advancementTab;

    private static UltimateAdvancementAPI getUltimateAdvancementAPI() {
        if (ultimateAdvancementAPI == null) {
            ultimateAdvancementAPI = UltimateAdvancementAPI.getInstance(MartijnsAchievementsPlugin.instance());
        }
        return ultimateAdvancementAPI;
    }

    private static AdvancementTab getAdvancementTab() {
        if (advancementTab == null) {
            advancementTab = getUltimateAdvancementAPI().createAdvancementTab("achievements", "textures/block/concrete_yellow.png");;
        }
        return advancementTab;
    }

    private AdvancementDisplay createAdvancementDisplay(Player player) {
        ItemStack toastItemStack = getGUIBaseItemStack(player, Optional.empty());
        String toastDisplayName = ChatColor.WHITE + "/ach " + getGUITitle(player, false);
        String toastDescription = getGUIDescription(player);
        return new AdvancementDisplayBuilder(toastItemStack, toastDisplayName)
            .frame(getDifficulty().getAdvancementFrameType())
            .description(toastDescription)
            .showToast(true)
            .announceChat(false)
            .build();
    }

    private Advancement createAdvancement(Player player) {
        return new RootAdvancement(getAdvancementTab(), this.id, 1, createAdvancementDisplay(player));
    }

	public void displayToast(Player player) {
        createAdvancement(player).displayToastToPlayer(player);
	}

	public void startFireworks(Player player) {
		getDifficulty().startFireworks(player);
	}

	@Override
	public void wasUpdated(RetrievalNode node, Player player) {
		PlayerAchievementsManager.instance().getAchievementsListOrNew(player).checkAndUpdate(this);
	}

	@Override
	public int compareTo(Achievement o) {
		int difficultyCompare = getDifficulty().compareTo(o.getDifficulty());
		if (difficultyCompare != 0) {
			return difficultyCompare;
		}
		int nameCompare = getName().compareTo(o.getName());
		if (nameCompare != 0) {
			return nameCompare;
		}
		return getId().compareTo(o.getId());
	}

}
