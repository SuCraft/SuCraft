package nl.martijnmuijsers.minecraft.achievements.activity;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

import org.bukkit.entity.Player;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import nl.martijnmuijsers.minecraft.achievements.achievement.Achievement;
import nl.martijnmuijsers.util.minecraft.activity.abstr.FinishableActivity;
import nl.martijnmuijsers.util.minecraft.activity.abstr.inventory.ItemizedSelectionActivity;
import nl.martijnmuijsers.util.minecraft.activity.abstr.inventory.ItemizedSelectionActivityCaller;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public class AchievementSelectionActivity extends ItemizedSelectionActivity<Achievement> implements FinishableActivity {
	
	public AchievementSelectionActivity(Player player, ItemizedSelectionActivityCaller<Achievement> caller, ExitButton exitButton, Component inventoryUpperTitle, Supplier<? extends List<? extends Achievement>> achievementsSupplier, Supplier<Optional<String>> otherPlayerNameSupplier) {
		this(player, caller, exitButton, inventoryUpperTitle, achievementsSupplier, otherPlayerNameSupplier, 1);
	}
	
	public AchievementSelectionActivity(Player player, ItemizedSelectionActivityCaller<Achievement> caller, ExitButton exitButton, Component inventoryUpperTitle, Supplier<? extends List<? extends Achievement>> achievementsSupplier, Supplier<Optional<String>> otherPlayerNameSupplier, int page) {
		super(player, caller, exitButton, inventoryUpperTitle, achievementsSupplier, achievement -> achievement.getGUIItemStack(player, otherPlayerNameSupplier.get()), true, page);
	}
	
	@Override
	public void start() {
		try {
			super.start();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
	}
	
	@Override
	public void forceEnd() throws PlayerOfflineException {}
	
	public void playerClose() {
		try {
			end();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
	}
	
	@Override
	public Optional<Boolean> cacheItemStacksAfterOneUpdate() {
		return Optional.of(true);
	}
	
}
