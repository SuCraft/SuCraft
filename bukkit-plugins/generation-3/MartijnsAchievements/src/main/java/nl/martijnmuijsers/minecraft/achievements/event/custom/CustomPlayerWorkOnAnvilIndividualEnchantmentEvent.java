package nl.martijnmuijsers.minecraft.achievements.event.custom;

import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import lombok.EqualsAndHashCode;
import lombok.Value;
import nl.martijnmuijsers.util.minecraft.item.unusable.EnchantmentUtils;

@Value
@EqualsAndHashCode(callSuper = true)
public class CustomPlayerWorkOnAnvilIndividualEnchantmentEvent extends CustomEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	@NotNull CustomPlayerWorkOnAnvilEvent originalEvent;
	@NotNull Enchantment enchantment;
	
	public @Nullable ItemStack getOriginalFirstItem() {
		return originalEvent.getOriginalFirstItem();
	}
	
	public @Nullable ItemStack getOriginalSecondItem() {
		return originalEvent.getOriginalSecondItem();
	}
	
	public @NotNull ItemStack getResult() {
		return originalEvent.getResult();
	}
	
	public int getOriginalFirstItemLevel() {
		return EnchantmentUtils.getLevel(getOriginalFirstItem(), getEnchantment());
	}
	
	public int getOriginalSecondItemLevel() {
		return EnchantmentUtils.getLevel(getOriginalSecondItem(), getEnchantment());
	}
	
	public int getHighestOriginalLevel() {
		return Math.max(getOriginalFirstItemLevel(), getOriginalSecondItemLevel());
	}
	
	public int getResultLevel() {
		return EnchantmentUtils.getLevel(getResult(), getEnchantment());
	}
	
	public int getLevelChangeFromOriginalFirstItem() {
		return getResultLevel() - getOriginalFirstItemLevel();
	}
	
	public int getLevelChangeFromOriginalSecondItem() {
		return getResultLevel() - getOriginalSecondItemLevel();
	}
	
	public int getLevelChangeFromHighestOriginalItem() {
		return getResultLevel() - getHighestOriginalLevel();
	}
	
	public @NotNull Player getPlayer() {
		return originalEvent.getPlayer();
	}
	
}
