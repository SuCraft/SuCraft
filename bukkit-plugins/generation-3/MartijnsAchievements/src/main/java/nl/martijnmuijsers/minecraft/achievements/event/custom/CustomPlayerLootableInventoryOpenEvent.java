package nl.martijnmuijsers.minecraft.achievements.event.custom;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.Inventory;
import org.bukkit.loot.LootTable;
import org.bukkit.loot.LootTables;
import org.bukkit.loot.Lootable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import lombok.EqualsAndHashCode;
import lombok.Value;

@Value
@EqualsAndHashCode(callSuper = true)
public class CustomPlayerLootableInventoryOpenEvent extends CustomEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	@NotNull CustomPlayerInventoryOpenEvent originalEvent;
	
	public @NotNull Inventory getInventory() {
		return originalEvent.getInventory();
	}
	
	public @NotNull Lootable getLootable() {
		return (Lootable) getInventory();
	}
	
	public @Nullable LootTable getLootTable() {
		return getLootable().getLootTable();
	}
	
	public @Nullable LootTables getKnownLootTable() {
		LootTable lootTable = getLootTable();
		if (lootTable == null) {
			return null;
		}
		for (LootTables knownLootTable : LootTables.values()) {
			if (knownLootTable.getLootTable().equals(lootTable)) {
				return knownLootTable;
			}
		}
		return null;
	}
	
	public @NotNull Player getPlayer() {
		return originalEvent.getPlayer();
	}
	
}
