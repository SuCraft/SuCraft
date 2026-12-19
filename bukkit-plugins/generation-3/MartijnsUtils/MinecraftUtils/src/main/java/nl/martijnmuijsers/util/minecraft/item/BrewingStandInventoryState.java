package nl.martijnmuijsers.util.minecraft.item;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.bukkit.inventory.BrewerInventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import lombok.Getter;
import lombok.Value;

@Value
public class BrewingStandInventoryState {
	
	public BrewingStandInventoryState(BrewerInventory inventory) {
		this(inventory.getFuel(), inventory.getIngredient(), Arrays.asList(inventory.getItem(0), inventory.getItem(1), inventory.getItem(2)));
	}
	
	public BrewingStandInventoryState(ItemStack fuel, ItemStack ingredient, List<ItemStack> results) {
		this.fuel = fuel == null ? fuel : fuel.clone();
		this.ingredient = ingredient == null ? ingredient: ingredient.clone();
		this.results = results.stream().map(result -> result == null ? result : result.clone()).collect(Collectors.toList());
	}
	
	@Getter(onMethod=@__({@Nullable}))
	ItemStack fuel, ingredient;
	
	/**
	 * Individual elements of this list may be null
	 */
	@Getter(onMethod=@__({@NotNull}))
	List<ItemStack> results;
	
}
