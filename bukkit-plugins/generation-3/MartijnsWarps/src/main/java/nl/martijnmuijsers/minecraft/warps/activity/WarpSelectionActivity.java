package nl.martijnmuijsers.minecraft.warps.activity;

import org.bukkit.entity.Player;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import nl.martijnmuijsers.minecraft.warps.warp.Warp;
import nl.martijnmuijsers.minecraft.warps.warp.WarpsManager;
import nl.martijnmuijsers.util.minecraft.activity.abstr.FinishableActivity;
import nl.martijnmuijsers.util.minecraft.activity.abstr.inventory.ItemizedSelectionActivity;
import nl.martijnmuijsers.util.minecraft.activity.abstr.inventory.ItemizedSelectionActivityCaller;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.ExitButton;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

@Getter
public class WarpSelectionActivity extends ItemizedSelectionActivity<Warp> implements FinishableActivity {
	
	public WarpSelectionActivity(Player player, ItemizedSelectionActivityCaller<Warp> caller) {
		super(player, caller, ExitButton.MINIMIZE, Component.text("Warps"), () -> WarpsManager.instance().getVisibleWarpsSorted(player), warp -> warp.getDisplayItemStack(player), true, 1);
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
	
}
