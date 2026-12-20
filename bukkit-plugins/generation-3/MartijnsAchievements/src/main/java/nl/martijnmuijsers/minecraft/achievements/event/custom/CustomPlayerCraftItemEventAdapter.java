package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.Map.Entry;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;

import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.util.minecraft.item.InventoryUtils;
import nl.martijnmuijsers.util.minecraft.item.ItemDescription;

public class CustomPlayerCraftItemEventAdapter extends CustomEventAdapter<CraftItemEvent, CustomPlayerCraftItemEvent> {
	
	@Override
	public Class<CustomPlayerCraftItemEvent> getAdaptedEventType() {
		return CustomPlayerCraftItemEvent.class;
	}
	
	private static ItemStack getResultItemStack(CraftItemEvent event) {
		Recipe recipe = event.getRecipe();
		ItemStack craftingResult = recipe.getResult();
		ItemStack inventoryResult = event.getInventory().getResult();
		//System.out.println("Crafting: " + craftingResult);
		//System.out.println("Inventory: " + inventoryResult);
		if (craftingResult == null || craftingResult.getType().isAir()) {
			craftingResult = inventoryResult;
		}
		/*if (inventoryResult != null && !inventoryResult.getType().isAir()) {
			if (!inventoryResult.isSimilar(craftingResult)) {
				craftingResult = inventoryResult;
			}
		}*/
		return craftingResult == null ? null : craftingResult.clone();
	}
	
	@SuppressWarnings("static-method")
	private void callAdaptedEvent(CraftItemEvent event, int amount, ItemStack craftingResult) {
		CustomPlayerCraftItemEvent adaptedEvent = new CustomPlayerCraftItemEvent(event, amount, craftingResult);
		Bukkit.getPluginManager().callEvent(adaptedEvent);
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(CraftItemEvent event) {
		if (event.getWhoClicked() instanceof Player) {
			//Recipe recipe = event.getRecipe();
			ItemStack craftingResult = getResultItemStack(event);
			/*System.out.println("Fixed result: " + craftingResultAlsoFromSlot);
			boolean existsInBukkit = false;
			boolean existsSameRealResultInBukkit = false;
			Iterator<Recipe> recipeIterator = Bukkit.recipeIterator();
			while (recipeIterator.hasNext()) {
				Recipe bukkitRecipe = recipeIterator.next();
				//System.out.println("bukkit recipe: '" + ((bukkitRecipe instanceof Keyed) ? (((Keyed) bukkitRecipe).getKey().toString()) : "<no key>") + "' gives '" + bukkitRecipe.getResult());
				if (bukkitRecipe.equals(recipe)) {
					existsInBukkit = true;
				}
				if (bukkitRecipe.getResult().isSimilar(craftingResultAlsoFromSlot)) {
					existsSameRealResultInBukkit = true;
				}
			}
			final boolean finalExistsInBukkit = existsInBukkit;
			final boolean finalExistsSameRealResultInBukkit = existsSameRealResultInBukkit;
			logger.debug(() -> "Crafting recipe '" + ((recipe instanceof Keyed) ? (((Keyed) recipe).getKey().toString()) : "<no key>") + "' (exists in Bukkit: {exact: " + finalExistsInBukkit + ", registered similar: " + finalExistsSameRealResultInBukkit+ "}) with result '" + craftingResult + "' of type '" + craftingResult.getType() + "'");*/
			if (craftingResult != null && !craftingResult.getType().isAir()) {
				ItemDescription craftingResultDescription = ItemDescription.getByItemStack(craftingResult);
				int craftingAmount = craftingResult.getAmount();
				InventoryUtils.operateOnClick(MartijnsAchievementsPlugin.instance(), event, (player, difference) -> {
					logger.debug(() -> "Using difference, looking for " + craftingResultDescription.getType());
					for (Entry<ItemDescription, Integer> differenceEntry : difference.getAmounts().entrySet()) {
						logger.debug(() -> "Difference: " + differenceEntry.getKey().getType() + " -> " + differenceEntry.getValue());
						if (differenceEntry.getKey().equals(craftingResultDescription)) {
							logger.debug(() -> "Found: " + craftingResultDescription.getType() + " -> " + differenceEntry.getValue());
							callAdaptedEvent(event, differenceEntry.getValue(), craftingResult);
							return;
						}
					}
				}, craftingResultDescription, craftingAmount, player -> callAdaptedEvent(event, craftingAmount, craftingResult));
			}
		}
	}
	
}
