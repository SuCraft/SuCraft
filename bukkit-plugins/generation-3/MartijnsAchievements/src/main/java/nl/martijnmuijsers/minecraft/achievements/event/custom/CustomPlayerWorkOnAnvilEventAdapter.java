package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.Optional;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType.SlotType;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class CustomPlayerWorkOnAnvilEventAdapter extends CustomEventAdapter<InventoryClickEvent, CustomPlayerWorkOnAnvilEvent> {
	
	@Override
	public Class<CustomPlayerWorkOnAnvilEvent> getAdaptedEventType() {
		return CustomPlayerWorkOnAnvilEvent.class;
	}
	
	@SuppressWarnings("static-method")
	private void callAdaptedEvent(InventoryClickEvent event, int amount, ItemStack craftingResult, ItemStack originalFirstItem, ItemStack originalSecondItem, String renameText, int repairCost) {
		CustomPlayerWorkOnAnvilEvent adaptedEvent = new CustomPlayerWorkOnAnvilEvent(event, amount, craftingResult, originalFirstItem, originalSecondItem, renameText, repairCost);
		//System.out.println("New anvil work:");
		//System.out.println("Result: " + amount + " * " + craftingResult);
		//System.out.println("First item: " + originalFirstItem);
		//System.out.println("Second item: " + originalSecondItem);
		//System.out.println("Rename text: " + renameText);
		//System.out.println("Repair cost: " + repairCost);
		Bukkit.getPluginManager().callEvent(adaptedEvent);
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(InventoryClickEvent event) {
		if (event.getWhoClicked() instanceof Player) {
			@NotNull Inventory inventory = event.getInventory();
			if (inventory instanceof AnvilInventory) {
				@NotNull AnvilInventory anvilInventory = (AnvilInventory) inventory;
				@Nullable ItemStack originalFirstItem = Optional.ofNullable(anvilInventory.getFirstItem()).map(ItemStack::clone).orElse(null);
				@Nullable ItemStack originalSecondItem = Optional.ofNullable(anvilInventory.getSecondItem()).map(ItemStack::clone).orElse(null);
				@Nullable String renameText = anvilInventory.getRenameText();
				if (renameText != null && renameText.trim().isEmpty()) {
					renameText = null;
				}
				int repairCost = anvilInventory.getRepairCost();
				@Nullable ItemStack result = anvilInventory.getResult();
				if (result != null && !result.getType().isAir()) {
					if (event.getSlotType().equals(SlotType.RESULT)) {
						int resultAmount = result.getAmount();
						callAdaptedEvent(event, resultAmount, result, originalFirstItem, originalSecondItem, renameText, repairCost);
					}
				}
			}
		}
	}
	
}
