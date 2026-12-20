package nl.martijnmuijsers.minecraft.achievements.activity;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.player.PlayerResourcePackStatusEvent.Status;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import nl.martijnmuijsers.minecraft.achievements.achievement.Achievement;
import nl.martijnmuijsers.minecraft.achievements.achievement.AchievementDifficulty;
import nl.martijnmuijsers.minecraft.achievements.achievement.AchievementManager;
import nl.martijnmuijsers.minecraft.achievements.achievement.player.PlayerAchievementsList;
import nl.martijnmuijsers.minecraft.achievements.achievement.player.PlayerAchievementsManager;
import nl.martijnmuijsers.minecraft.achievements.interfaceinventory.DifficultySelectionInventory;
import nl.martijnmuijsers.minecraft.achievements.interfaceinventory.PlayerHighscoresInventory;
import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.minecraft.achievements.player.PlayerDisplayNameManager;
import nl.martijnmuijsers.util.function.cached.CachedSupplier;
import nl.martijnmuijsers.util.function.cached.NotCachedException;
import nl.martijnmuijsers.util.minecraft.activity.Activity;
import nl.martijnmuijsers.util.minecraft.activity.abstr.FinishableCompositeActivity;
import nl.martijnmuijsers.util.minecraft.activity.abstr.inventory.ItemizedSelectionActivity;
import nl.martijnmuijsers.util.minecraft.activity.abstr.inventory.ItemizedSelectionActivityCaller;
import nl.martijnmuijsers.util.minecraft.activity.sub.resource_pack.SetResourcePackActivity;
import nl.martijnmuijsers.util.minecraft.activity.sub.resource_pack.SetResourcePackActivityCaller;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventory;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.page.EntiretyPageInventory;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.page.ItemizedSelectionInventory;
import nl.martijnmuijsers.util.minecraft.item.ItemStackBuilder;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public class AchievementsGUIActivity extends FinishableCompositeActivity {
	
	public static final ItemStack switchToHighscoresButtonItemStack =
			ItemStackBuilder
			.create(Material.PLAYER_HEAD)
			.addItemFlags(ItemFlag.HIDE_ATTRIBUTES)
			.setSkullTextures("eyJ0aW1lc3RhbXAiOjE1ODU1NzM2MjIzMTMsInByb2ZpbGVJZCI6ImIxNjdjNTk3MGMyOTQ1OTY4ZDEzYTRhMzk5ZDZjODE0IiwicHJvZmlsZU5hbWUiOiJWeWNoZXNsYXZvbyIsInNpZ25hdHVyZVJlcXVpcmVkIjp0cnVlLCJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNzVlMDAzODZmNGZmZDhjZjQ1YjhlMjIwMmZlY2M5ZmExNDBkZjQ0NjQ1MmFkYTQ2M2UwMTMxNzE4NzQ4OTc3YiJ9fX0=")
			//.setSkullOwner(Bukkit.getOfflinePlayer("Vycheslavoo"))
			//.setSkullOwner(Bukkit.getOfflinePlayer("0qt"))
			//.setSkullOwner(/*0qt*/Bukkit.getOfflinePlayer(UUID.fromString("1e22033e-297b-3e9a-ae78-356d4f6b67d4")))
			.setDisplayNameComponent(
					Component.text("Highscores").color(NamedTextColor.GOLD).decorate(TextDecoration.BOLD)
					)
//			.setDisplayName(ChatColor.GOLD + "" + ChatColor.BOLD + "Highscores")
			//.setLore(new String[] {ChatColor.GRAY + "/ach highscores"})
			//.setLore(new String[] {ChatColor.GRAY + "Who has the most", ChatColor.GRAY + "achievements?"})
			.build();
	
	public static final ItemStack switchToAchievementsButtonItemStack =
			ItemStackBuilder
			.create(Material.NETHER_STAR)
			.addItemFlags(ItemFlag.HIDE_ATTRIBUTES)
			.setDisplayNameComponent(
					Component.text("Achievements").color(NamedTextColor.GREEN).decorate(TextDecoration.BOLD)
					)
//			.setDisplayName(ChatColor.GREEN + "" + ChatColor.BOLD + "Achievements")
			.build();
	
	/**
	 * This field is not actually used to set the page size: it is just used to calculate which page an achievement appears on
	 * It is set to match EntiretyPageInventory.defaultPageSize, which we know will actually be used for the achievement list interface inventories used in this class
	 */
	public static final int achievementListPageSize = EntiretyPageInventory.defaultPageSize;
	
	private final Logger logger;
	
	private Component inventoriesUpperTitle;
	
	/**
	 * null if none
	 */
	private PlayerIdentifier chosenPlayerIdentifierToView = null;
	/**
	 * null if none
	 */
	private Achievement chosenAchievementToView = null;
	/**
	 * null if none
	 */
	private AchievementDifficulty chosenDifficultyToView = null;
	private boolean viewTopAtOpen = false;
	
	static final int topBarHighscoresButtonIndex = 8;
	static final int topBarAchievementsButtonIndex = topBarHighscoresButtonIndex;
	
	static final int topBarDifficultyHeadingButtonIndex = 8;//2;//4;//1;
	static final int frameDifficultyHeadingButtonIndex = 9*5-1-4;
	
	void onClickTopBarHighscoresButton() {
		setChosenAchievementToView(null);
		setChosenDifficultyToView(null);
		startSubActivity(getSubViewHighscoresActivitySupplier());
	}
	
	void onClickTopBarAchievementsButton() {
		setChosenPlayerIdentifierToView(null);
		setChosenAchievementToView(null);
		setChosenDifficultyToView(null);
		startSubActivity(getSubChooseDifficultyActivitySupplier());
	}
	
	public <I> ItemizedSelectionInventory<I> getItemizedSelectionActivityInventoryWithHighscoresButtonAndDifficultyHeading(ItemizedSelectionActivity<I> activity) throws PlayerOfflineException {
		return activity.new ItemizedSelectionActivityInventory() {
			
			public ItemStack getDifficultyHeadingButtonItemStack() {
				ItemStack itemStack = DifficultySelectionInventory.createItemStackForDifficulty(getChosenDifficultyToView(), getPlayer(), "You completed", false);
				//itemStack = getItemStackWithPageChangeLoreAdded(itemStack, true);
				return itemStack;
			}
			
			@Override
			public void onTopBarClick(int index, ClickType clickType, boolean mayBeDoubleClick) {
				/*if (index == topBarHighscoresButtonIndex) {
					onClickTopBarHighscoresButton();
					return;
				} else */if (index == topBarDifficultyHeadingButtonIndex) {
					//startSubActivity(getSubViewDifficultyAchievementsActivitySupplier());
					return;
				}
				super.onTopBarClick(index, clickType, mayBeDoubleClick);
			}
			
			@Override
			public ItemStack getTopBarItemStack(int index) {
				/*if (index == topBarHighscoresButtonIndex) {
					return switchToHighscoresButtonItemStack;
				} else */if (index == topBarDifficultyHeadingButtonIndex) {
					return getDifficultyHeadingButtonItemStack();
				}
				return super.getTopBarItemStack(index);
			}
			
//			@Override
//			public ItemStack[] getFrameContents() {
//				ItemStack[] frameContents = super.getFrameContents();
//				frameContents[frameDifficultyHeadingButtonIndex] = getDifficultyHeadingButtonItemStack();
//				return frameContents;
//			}
//			
//			@Override
//			public void onClickFrame(int slot, ClickType clickType, boolean mayBeDoubleClick) {
//				if (slot == frameDifficultyHeadingButtonIndex) {
//					return;
//				}
//				super.onClickFrame(slot, clickType, mayBeDoubleClick);
//			}
			
		};
	}
	
	public DifficultySelectionInventory getDifficultySelectionActivityInventoryWithHighscoresButton(DifficultySelectionActivity activity) throws PlayerOfflineException {
		return activity.new DifficultySelectionActivityInventory() {
			
			@Override
			public void onTopBarClick(int index, ClickType clickType, boolean mayBeDoubleClick) {
				if (index == topBarHighscoresButtonIndex) {
					onClickTopBarHighscoresButton();
					return;
				}
				super.onTopBarClick(index, clickType, mayBeDoubleClick);
			}
			
			@Override
			public ItemStack getTopBarItemStack(int index) {
				if (index == topBarHighscoresButtonIndex) {
					return switchToHighscoresButtonItemStack;
				}
				return super.getTopBarItemStack(index);
			}
			
		};
	}
	
	public PlayerHighscoresInventory getPlayerHighscoresActivityInventoryWithAchievementsButton(PlayerHighscoresActivity activity) throws PlayerOfflineException {
		return activity.new PlayerHighscoresActivityInventory() {
			
//			@Override
//			public void onTopBarClick(int index, ClickType clickType, boolean mayBeDoubleClick) {
//				if (index == topBarAchievementsButtonIndex) {
//					onClickTopBarAchievementsButton();
//				}
//				super.onTopBarClick(index, clickType, mayBeDoubleClick);
//			}
//			
//			@Override
//			public ItemStack getTopBarItemStack(int index) {
//				if (index == topBarAchievementsButtonIndex) {
//					return switchToAchievementsButtonItemStack;
//				}
//				return super.getTopBarItemStack(index);
//			}
			
		};
	}
	
	private final CachedSupplier<? extends SetResourcePackActivity> setResourcePackActivitySupplier = new CachedSupplier<>(() -> {
		
		try {
			return new SetResourcePackActivity(getPlayer().getPlayer(), new SetResourcePackActivityCaller() {
				
				@Override
				public void selected(Status status) {
					skipped();
				}
				
				@Override
				public void skipped() {
					startSubActivity(getActivityAfterSetResourcePack());
				}
				
			});
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		return null;
		
	});
	
	/*private final CachedSupplier<? extends AchievementSelectionActivity> subViewAllAchievementsActivitySupplier = new CachedSupplier<>(() -> {
		
		try {
			return new AchievementSelectionActivity(getPlayer().getPlayer(), new ItemizedSelectionActivityCaller<Achievement>() {
				
				@Override
				public void selected(Achievement achievement, int itemizedObjectIndex, int pageLookingAt, ClickType clickType, boolean mayBeDoubleClick) {
					setChosenAchievementToView(achievement);
					startSubActivity(getSubViewAchievementDetailsActivitySupplier());
				}
				
				@Override
				public void exitButtonClicked() {
					escapeKeyPressed();
				}
				
				@Override
				public void escapeKeyPressed() {
					playerClose();
				}
				
			}, ExitButton.MINIMIZE, AchievementsGUIActivity.this.inventoriesUpperTitle, this::getAllAchievementsList, Optional::empty, getAllAchievementsPageForChosenAchievementToView()) {
				
				@Override
				protected InterfaceInventory getInventory() throws PlayerOfflineException {
					return getItemizedSelectionActivityInventoryWithHighscoresButton(this);
				}
				
			};
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		return null;
		
	});*/
	
	private final CachedSupplier<? extends DifficultySelectionActivity> subChooseDifficultyActivitySupplier = new CachedSupplier<>(() -> {
		
		try {
			return new DifficultySelectionActivity(getPlayer().getPlayer(), new DifficultySelectionActivityCaller() {
				
				@Override
				public void playerClicked(AchievementDifficulty dificulty) {
					setChosenDifficultyToView(dificulty);
					startSubActivity(getSubViewDifficultyAchievementsActivitySupplier());
				}
				
				@Override
				public void exitButtonClicked() {
					escapeKeyPressed();
				}
				
				@Override
				public void escapeKeyPressed() {
					playerClose();
				}
				
			}, ExitButton.MINIMIZE, AchievementsGUIActivity.this.inventoriesUpperTitle) {
				
				@Override
				protected InterfaceInventory getInventory() throws PlayerOfflineException {
					return getDifficultySelectionActivityInventoryWithHighscoresButton(this);
				}
				
			};
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		return null;
		
	});
	
	private final CachedSupplier<? extends AchievementSelectionActivity> subViewDifficultyAchievementsActivitySupplier = new CachedSupplier<>(() -> {
		
		try {
			return new AchievementSelectionActivity(getPlayer().getPlayer(), new ItemizedSelectionActivityCaller<Achievement>() {
				
				@Override
				public void selected(Achievement achievement, int itemizedObjectIndex, int pageLookingAt, ClickType clickType, boolean mayBeDoubleClick) {
					setChosenAchievementToView(achievement);
					startSubActivity(getSubViewAchievementDetailsActivitySupplier());
				}
				
				@Override
				public void exitButtonClicked() {
					setChosenDifficultyToView(null);
					startSubActivity(getSubChooseDifficultyActivitySupplier());
				}
				
				@Override
				public void escapeKeyPressed() {
					playerClose();
				}
				
			}, ExitButton.BACK, AchievementsGUIActivity.this.inventoriesUpperTitle, this::getChosenDifficultyAchievementsList, Optional::empty, getDifficultyAchievementsPageForChosenAchievementToView()) {
				
				@Override
				protected InterfaceInventory getInventory() throws PlayerOfflineException {
					return getItemizedSelectionActivityInventoryWithHighscoresButtonAndDifficultyHeading(this);
				}
				
			};
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		return null;
		
	});
	
	private final CachedSupplier<? extends AchievementSelectionActivity> subViewPlayerAchievementsActivitySupplier = new CachedSupplier<>(() -> {
		
		try {
			return new AchievementSelectionActivity(getPlayer().getPlayer(), new ItemizedSelectionActivityCaller<Achievement>() {
				
				@Override
				public void selected(Achievement achievement, int itemizedObjectIndex, int pageLookingAt, ClickType clickType, boolean mayBeDoubleClick) {
					setChosenAchievementToView(achievement);
					startSubActivity(getSubViewAchievementDetailsActivitySupplier());
				}
				
				@Override
				public void exitButtonClicked() {
					setChosenAchievementToView(null);
					startSubActivity(getSubViewHighscoresActivitySupplier());
				}
				
				@Override
				public void escapeKeyPressed() {
					playerClose();
				}
				
			}, ExitButton.BACK, AchievementsGUIActivity.this.inventoriesUpperTitle, this::getChosenPlayerAchievementsList, () -> Optional.of(getChosenPlayerToViewName()), getChosenPlayerAchievementsPageForChosenAchievementToView());
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		return null;
		
	});
	
	private final CachedSupplier<? extends PlayerHighscoresActivity> subViewHighscoresActivitySupplier = new CachedSupplier<>(() -> {
		
		try {
			return new PlayerHighscoresActivity(getPlayer().getPlayer(), new PlayerHighscoresActivityCaller() {
				
				@Override
				public void playerClicked(PlayerIdentifier playerIdentifier) {
					if (playerIdentifier != getChosenPlayerIdentifierToView()) {
						try {
							getSubViewPlayerAchievementsActivitySupplier().getIfCached().setPage(1);
						} catch (@SuppressWarnings("unused") NotCachedException e) {}
					}
					setChosenPlayerIdentifierToView(playerIdentifier);
					startSubActivity(getSubViewPlayerAchievementsActivitySupplier());
				}
				
				@Override
				public void exitButtonClicked() {
					onClickTopBarAchievementsButton();
				}
				
				@Override
				public void escapeKeyPressed() {
					playerClose();
				}
				
			}, ExitButton.BACK, AchievementsGUIActivity.this.inventoriesUpperTitle) {
				
				@Override
				protected InterfaceInventory getInventory() throws PlayerOfflineException {
					return getPlayerHighscoresActivityInventoryWithAchievementsButton(this);
				}
				
			};
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		return null;
		
	});
	
	private final CachedSupplier<? extends AchievementDetailsActivity> subViewAchievementDetailsActivitySupplier = new CachedSupplier<>(() -> {
		
		try {
			return new AchievementDetailsActivity(getPlayer().getPlayer(), new AchievementDetailsActivityCaller() {
				
				@Override
				public void achievementClicked() {
					// Do nothing at the moment TODO fire an event for this so it can be used in achievements
					startSubActivity(getSubViewAchievementDetailsActivitySupplier());
				}
				
				@Override
				public void exitButtonClicked() {
					setChosenAchievementToView(getChosenAchievementToView());
					if (AchievementsGUIActivity.this.getChosenPlayerIdentifierToView() == null) {
						startSubActivity(getSubViewDifficultyAchievementsActivitySupplier());
					} else {
						startSubActivity(getSubViewPlayerAchievementsActivitySupplier());
					}
				}
				
				@Override
				public void escapeKeyPressed() {
					playerClose();
				}
				
			}, ExitButton.BACK, AchievementsGUIActivity.this.inventoriesUpperTitle, chosenAchievementToView);
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		return null;
		
	});
	
	public AchievementsGUIActivity(Player player) {
		super(player);
		this.logger = new Logger(MartijnsAchievementsPlugin.instance(), "Achievements GUI activity");
		this.inventoriesUpperTitle = Component.text("Achievements");
	}
	
	@Override
	public CachedSupplier<? extends Activity> getInitialActivity() {
		return setResourcePackActivitySupplier;
	}
	
	public CachedSupplier<? extends Activity> getActivityAfterSetResourcePack() {
		if (this.chosenAchievementToView != null) {
			return subViewAchievementDetailsActivitySupplier;
		}
		if (this.chosenPlayerIdentifierToView != null) {
			return subViewPlayerAchievementsActivitySupplier;
		}
		if (this.viewTopAtOpen) {
			return subViewHighscoresActivitySupplier;
		}
		//return subViewAllAchievementsActivitySupplier;
		return subChooseDifficultyActivitySupplier;
	}
	
	public void playerClose() {
		try {
			end();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
	}
	
	public void setChosenPlayerIdentifierToView(PlayerIdentifier chosenPlayerIdentifierToView) {
		this.chosenPlayerIdentifierToView = chosenPlayerIdentifierToView;
	}
	
	public void setChosenAchievementToView(Achievement chosenAchievementToView) {
		this.chosenAchievementToView = chosenAchievementToView;
		if (chosenAchievementToView != null) {
			setChosenDifficultyToView(chosenAchievementToView.getDifficulty());
			try {
				subViewAchievementDetailsActivitySupplier.getIfCached().setAchievement(chosenAchievementToView);
			} catch (@SuppressWarnings("unused") NotCachedException e) {}
			try {
				subViewDifficultyAchievementsActivitySupplier.getIfCached().setPage(getDifficultyAchievementsPageForChosenAchievementToView());
			} catch (@SuppressWarnings("unused") NotCachedException e) {}
			try {
				subViewPlayerAchievementsActivitySupplier.getIfCached().setPage(getChosenPlayerAchievementsPageForChosenAchievementToView());
			} catch (@SuppressWarnings("unused") NotCachedException e) {}
		}
	}
	
	public void setChosenDifficultyToView(AchievementDifficulty chosenDifficultyToView) {
		this.chosenDifficultyToView = chosenDifficultyToView;
		if (chosenDifficultyToView != null) {
			try {
				subViewDifficultyAchievementsActivitySupplier.getIfCached().setPage(1);
			} catch (@SuppressWarnings("unused") NotCachedException e) {}
		}
	}
	
	public void setViewTopAtOpen(boolean viewTopAtOpen) {
		this.viewTopAtOpen = viewTopAtOpen;
	}
	
	public List<Achievement> getAllAchievementsList() {
		return AchievementManager.instance().getAchievementsVisibleInList(getPlayer());
	}
	
	public List<Achievement> getChosenDifficultyAchievementsList() {
		return AchievementManager.instance().getAchievementsVisibleInList(getPlayer()).stream().filter(achievement -> achievement.getDifficulty().equals(this.chosenDifficultyToView)).collect(Collectors.toList());
	}
	
	public List<Achievement> getChosenPlayerAchievementsList() {
		if (this.chosenPlayerIdentifierToView == null) {
			return Collections.emptyList();
		}
		return Optional.ofNullable(PlayerAchievementsManager.instance().getAchievementsListOrNullIfNotExists(this.chosenPlayerIdentifierToView)).map(PlayerAchievementsList::getCompletedAchievements).orElse(Collections.emptyList());
	}
	
	public int getAllAchievementsPageForChosenAchievementToView() {
		return getPageForChosenAchievementToView(getAllAchievementsList());
	}
	
	public int getDifficultyAchievementsPageForChosenAchievementToView() {
		if (this.chosenDifficultyToView == null) {
			return 1;
		}
		return getPageForChosenAchievementToView(getChosenDifficultyAchievementsList());
	}
	
	public int getChosenPlayerAchievementsPageForChosenAchievementToView() {
		return getPageForChosenAchievementToView(getChosenPlayerAchievementsList());
	}
	
	public int getPageForChosenAchievementToView(List<Achievement> achievementList) {
		if (this.chosenAchievementToView == null) {
			return 1;
		}
		for (int i = 0; i < achievementList.size(); i++) {
			if (achievementList.get(i).equals(this.chosenAchievementToView)) {
				return getAchievementListPage(i);
			}
		}
		return 1;
	}
	
	public static int getAchievementListPage(int element) {
		return 1 + (element / achievementListPageSize);
	}
	
	public String getChosenPlayerToViewName() {
		return PlayerDisplayNameManager.instance().getPreferredDisplayName(chosenPlayerIdentifierToView);
	}
	
}
