package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import lombok.EqualsAndHashCode;
import lombok.Value;
import nl.martijnmuijsers.util.minecraft.item.ItemUtils;

@Value
@EqualsAndHashCode(callSuper = true)
public class CustomPlayerBrewIndividualResultEvent extends CustomEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	@NotNull CustomPlayerBrewEvent originalEvent;
	int index;
	
	public @NotNull Player getPlayer() {
		return originalEvent.getPlayer();
	}
	
	public @Nullable ItemStack getBeforeItem() {
		return originalEvent.getBeforeInventoryState().getResults().get(index);
	}
	
	public @Nullable ItemStack getAfterItem() {
		return originalEvent.getAfterInventoryState().getResults().get(index);
	}
	
	public @NotNull List<PotionEffect> getBeforePotionEffects() {
		return ItemUtils.getPotionEffects(getBeforeItem());
	}
	
	public @NotNull List<PotionEffect> getAfterPotionEffects() {
		return ItemUtils.getPotionEffects(getAfterItem());
	}
	
	public @NotNull Set<PotionEffectType> getBeforePotionEffectTypes() {
		return ItemUtils.getPotionEffectTypes(getBeforeItem());
	}
	
	public @NotNull Set<PotionEffectType> getAfterPotionEffectTypes() {
		return ItemUtils.getPotionEffectTypes(getAfterItem());
	}
	
	public @NotNull Set<PotionEffectType> getAddedPotionEffectTypes() {
		Set<PotionEffectType> addedPotionEffectTypes = new HashSet<>();
		addedPotionEffectTypes.addAll(getAfterPotionEffectTypes());
		addedPotionEffectTypes.removeAll(getBeforePotionEffectTypes());
		return addedPotionEffectTypes;
	}
	
}
