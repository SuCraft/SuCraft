package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Merchant;
import org.bukkit.inventory.MerchantInventory;
import org.bukkit.inventory.MerchantRecipe;

import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.util.minecraft.event.AfterPlayerQuitOrPresentAtPluginDisableEvent;
import nl.martijnmuijsers.util.minecraft.item.InventoryUtils;
import nl.martijnmuijsers.util.minecraft.item.ItemDescription;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public class CustomPlayerTradeEventAdapter extends CustomEventAdapter<CraftItemEvent, CustomPlayerTradeEvent> {
	
	private final Map<PlayerIdentifier, UUID> lastClickedMerchantUUID = new HashMap<>();
	
	public Optional<Merchant> getLastClickedMerchant(Player player) {
		return Optional.ofNullable(lastClickedMerchantUUID.get(PlayerIdentifier.getByPlayer(player))).flatMap(uuid -> Optional.ofNullable(Bukkit.getEntity(uuid))).filter(entity -> entity instanceof Merchant).map(entity -> (Merchant) entity);
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
		if (event.getRightClicked() instanceof Merchant) {
			lastClickedMerchantUUID.put(PlayerIdentifier.getByPlayer(event.getPlayer()), event.getRightClicked().getUniqueId());
		}
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerQuit(AfterPlayerQuitOrPresentAtPluginDisableEvent event) {
		if (event.getPlugin().equals(MartijnsAchievementsPlugin.instance())) {
			lastClickedMerchantUUID.remove(PlayerIdentifier.getByPlayer(event.getPlayer()));
		}
	}
	
	@Override
	public Class<CustomPlayerTradeEvent> getAdaptedEventType() {
		return CustomPlayerTradeEvent.class;
	}
	
	private void callAdaptedEvent(InventoryClickEvent event, int timesTraded, ItemDescription tradeIngredient1, int tradeIngredient1Amount, ItemDescription tradeIngredient2, int tradeIngredient2Amount, ItemDescription tradeResult, int tradeResultAmount) {
		Optional<Merchant> merchant = getLastClickedMerchant((Player) event.getWhoClicked());
		if (merchant.isEmpty()) {
			return;
		}
		CustomPlayerTradeEvent adaptedEvent = new CustomPlayerTradeEvent(event, merchant.get(), timesTraded, tradeResult, tradeResultAmount, tradeIngredient1, tradeIngredient1Amount, tradeIngredient2, tradeIngredient2Amount);
		Bukkit.getPluginManager().callEvent(adaptedEvent);
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(InventoryClickEvent event) {
		if (event.getWhoClicked() instanceof Player) {
			if (event.getInventory() instanceof MerchantInventory) {
				MerchantInventory inventory = (MerchantInventory) event.getInventory();
				MerchantRecipe recipe = inventory.getSelectedRecipe();
				if (recipe != null) {
					if (recipe.getMaxUses()-recipe.getUses() > 0) {
						ItemStack tradeResult = recipe.getResult();
						if (!tradeResult.getType().isAir()) {
							ItemDescription tradeResultDescription = ItemDescription.getByItemStack(tradeResult);
							int tradeResultAmount = tradeResult.getAmount();
							ItemDescription tradeIngredient1Description = null;
							int tradeIngredient1Amount = 0;
							ItemDescription tradeIngredient2Description = null;
							int tradeIngredient2Amount = 0;
							if (recipe.getIngredients().size() >= 1) {
								ItemStack tradeIngredient1 = recipe.getIngredients().get(0);
								if (tradeIngredient1 != null && !tradeIngredient1.getType().isAir()) {
									tradeIngredient1Description = ItemDescription.getByItemStack(tradeIngredient1);
									tradeIngredient1Amount = tradeIngredient1.getAmount();
								}
							}
							if (recipe.getIngredients().size() >= 2) {
								ItemStack tradeIngredient2 = recipe.getIngredients().get(1);
								if (tradeIngredient2 != null && !tradeIngredient2.getType().isAir()) {
									tradeIngredient2Description = ItemDescription.getByItemStack(tradeIngredient2);
									tradeIngredient2Amount = tradeIngredient2.getAmount();
								}
							}
							ItemDescription finalTradeIngredient1Description = tradeIngredient1Description;
							int finalTradeIngredient1Amount = tradeIngredient1Amount;
							ItemDescription finalTradeIngredient2Description = tradeIngredient2Description;
							int finalTradeIngredient2Amount = tradeIngredient2Amount;
							InventoryUtils.operateOnClick(MartijnsAchievementsPlugin.instance(), event, (player, difference) -> {
								for (Entry<ItemDescription, Integer> differenceEntry : difference.getAmounts().entrySet()) {
									if (differenceEntry.getKey().equals(tradeResultDescription)) {
										int amount = differenceEntry.getValue();
										int tradesOccurred = amount/tradeResultAmount;
										callAdaptedEvent(event, tradesOccurred, finalTradeIngredient1Description, finalTradeIngredient1Amount*tradesOccurred, finalTradeIngredient2Description, finalTradeIngredient2Amount*tradesOccurred, tradeResultDescription, tradeResultAmount*tradesOccurred);
										return;
									}
								}
							}, tradeResultDescription, tradeResultAmount, player -> callAdaptedEvent(event, 1, finalTradeIngredient1Description, finalTradeIngredient1Amount, finalTradeIngredient2Description, finalTradeIngredient2Amount, tradeResultDescription, tradeResultAmount));
						}
					}
				}
			}
		}
	}
	
}
