package nl.martijnmuijsers.minecraft.achievements.event.custom;

import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Value;

@Value
@EqualsAndHashCode(callSuper = true)
public class CustomPlayerEnchantItemIndividualAddedEnchantmentEvent extends CustomEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	@NotNull CustomPlayerEnchantItemEvent originalEvent;
	@NotNull Enchantment addedEnchantment;
	
	@Getter
	int addedEnchantmentLevel;
	
	public @NotNull ItemStack getResultItem() {
		return originalEvent.getResultItem();
	}
	
	public @NotNull Player getPlayer() {
		return originalEvent.getPlayer();
	}
	
	public @NotNull Block getEnchantBlock() {
		return originalEvent.getEnchantBlock();
	}
	
}
