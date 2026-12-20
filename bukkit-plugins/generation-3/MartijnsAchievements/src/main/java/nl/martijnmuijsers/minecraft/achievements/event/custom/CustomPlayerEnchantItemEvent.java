package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import lombok.EqualsAndHashCode;
import lombok.Value;

@Value
@EqualsAndHashCode(callSuper = true)
public class CustomPlayerEnchantItemEvent extends CustomEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	@NotNull EnchantItemEvent originalEvent;
	@NotNull ItemStack resultItem;
	int experienceLevelBefore;
	int experienceLevelAfter;
	@Nullable ItemStack secondaryItemBefore;
	@Nullable ItemStack secondaryItemAfter;
	
	public int getUsedLevels() {
		return experienceLevelBefore-experienceLevelAfter;
	}
	
	public int getSecondaryItemAmountBefore() {
		return (secondaryItemBefore == null || secondaryItemBefore.getType().isAir()) ? 0 : secondaryItemBefore.getAmount();
	}
	
	public int getSecondaryItemAmountAfter() {
		return (secondaryItemAfter == null || secondaryItemAfter.getType().isAir()) ? 0 : secondaryItemAfter.getAmount();
	}
	
	public int getUsedSecondaryItemAmount() {
		return getSecondaryItemAmountBefore()-getSecondaryItemAmountAfter();
	}
	
	public @NotNull Player getPlayer() {
		return originalEvent.getEnchanter();
	}
	
	public @NotNull Map<Enchantment, Integer> getEnchantmentsAndLevels() {
		return originalEvent.getEnchantsToAdd();
	}
	
	public @NotNull List<Enchantment> getEnchantmentsList() {
		return new ArrayList<>(getEnchantmentsAndLevels().keySet());
	}
	
	public int getMinimumExperienceNeeded() {
		return originalEvent.getExpLevelCost();
	}
	
	public @NotNull Block getEnchantBlock() {
		return originalEvent.getEnchantBlock();
	}
	
}
