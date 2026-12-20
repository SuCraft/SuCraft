package nl.martijnmuijsers.minecraft.shops.linkedshop.blockshop;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;

import nl.martijnmuijsers.minecraft.shops.activity.createshop.CreateFiniteItemAmountBlockShopActivity;
import nl.martijnmuijsers.minecraft.shops.activity.manageoffer.itemamount.ManageFiniteItemAmountLinkedShopChooseFiniteAmountAndPriceActivity;
import nl.martijnmuijsers.minecraft.shops.activity.useoffer.UseFiniteItemAmountLinkedShopActivity;
import nl.martijnmuijsers.minecraft.shops.locale.Locale;
import nl.martijnmuijsers.minecraft.shops.main.MartijnsShopsPlugin;
import nl.martijnmuijsers.minecraft.shops.offer.Offer;
import nl.martijnmuijsers.minecraft.shops.offer.amount.FiniteOfferAmount;
import nl.martijnmuijsers.minecraft.shops.offer.amount.ItemAmountOffer;
import nl.martijnmuijsers.minecraft.shops.player.settings.PlayerSettingsManager;
import nl.martijnmuijsers.util.minecraft.activity.ActivityManager;
import nl.martijnmuijsers.util.minecraft.block.BlockCoordinates;
import nl.martijnmuijsers.util.minecraft.item.InventoryUtils;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.world.PlayerInteractPreventRepeatEvents;

public class InteractListener implements Listener {
	
	final Logger logger;
	
	InteractListener(@SuppressWarnings("unused") BlockShopManager manager) {
		logger = new Logger(BlockShopManager.logger, "Interact listener");
		logger.info(Logger.registeringEventsText);
		MartijnsShopsPlugin.instance().registerEvents(this);
	}
	
	private PlayerInteractPreventRepeatEvents preventRepeatEvents = new PlayerInteractPreventRepeatEvents();
	
	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void onPlayerInteract(PlayerInteractEvent event) {
		if (!preventRepeatEvents.addToCacheAndGetIfRepeat(event)) {
			Block block = event.getClickedBlock();
			if (block != null) {
				Player player = event.getPlayer();
				Action action = event.getAction();
				BlockCoordinates blockCoordinates = BlockCoordinates.getByBlock(block);
				BlockShop blockShop = BlockShopManager.instance().getBlockShopByBlockCoordinates(blockCoordinates);
				boolean isSelectingBlockToCreateShop = BlockShopManager.instance().isSelectingBlockToCreateShop(player);
				if (blockShop == null) {
					boolean startCreatingBlockShop = false;
					boolean wasStartedBySneaking = false;
					if (isSelectingBlockToCreateShop) {
						if (action == Action.RIGHT_CLICK_BLOCK) {
							if (BlockShopManager.hasPermissionToCreateBlockShop(player, block)) {
								if (BlockShopManager.isValidMaterial(block)) {
									if (BlockShopManager.isEmptyAbove(block)) {
										startCreatingBlockShop = true;
										BlockShopManager.instance().stopSelectingBlockToCreateShop(player, false);
									} else {
										Locale.sendAboveBlockNotEmpty(player);
										BlockShopManager.instance().stopSelectingBlockToCreateShop(player, true);
									}
								} else {
									Locale.sendBlockInvalidForShop(player);
									BlockShopManager.instance().stopSelectingBlockToCreateShop(player, true);
								}
							} else {
								Locale.sendNoPermissionForShopAtBlock(player);
								BlockShopManager.instance().stopSelectingBlockToCreateShop(player, true);
							}
						} else {
							BlockShopManager.instance().stopSelectingBlockToCreateShop(player, true);
						}
						event.setCancelled(true);
					} else if (action == Action.RIGHT_CLICK_BLOCK && BlockShopManager.isSneakShopMaterial(block) && player.isSneaking()) {
						if (PlayerSettingsManager.instance().getPlayerSettings(player).getSneakShopsEnabled().get()) {
							startCreatingBlockShop = true;
							wasStartedBySneaking = true;
							event.setCancelled(true);
						}
					}
					if (startCreatingBlockShop) {
						ActivityManager.instance().startActivity(new CreateFiniteItemAmountBlockShopActivity(player, blockCoordinates, wasStartedBySneaking));
					}
				} else {
					if (isSelectingBlockToCreateShop) {
						Locale.sendOfferAlreadyExistsAtBlockCoordinates(player);
						BlockShopManager.instance().stopSelectingBlockToCreateShop(player, true);
						event.setCancelled(true);
					} else if (action == Action.LEFT_CLICK_BLOCK || (action == Action.RIGHT_CLICK_BLOCK && (!player.isSneaking() || (!InventoryUtils.isHoldingNonAirInMainHand(player) && !InventoryUtils.isHoldingNonAirInOffHand(player))))) {
						Offer offer = blockShop.getOffer();
						if (offer.belongsTo(player)) {
							switch (offer.getType()) {
							case BUY: case SELL:
								if (((ItemAmountOffer) offer).getAmount() instanceof FiniteOfferAmount) {
									ActivityManager.instance().startActivity(new ManageFiniteItemAmountLinkedShopChooseFiniteAmountAndPriceActivity(player, blockShop));
								} else {
									player.sendMessage("Unimplemented: interacting with buy/sell shops that are not finite");
								}
								break;
							default:
								player.sendMessage("Unimplemented: interacting with shops that are not buy/sell");
								break;
							}
						} else {
							switch (offer.getType()) {
							case BUY: case SELL:
								if (((ItemAmountOffer) offer).getAmount() instanceof FiniteOfferAmount) {
									ActivityManager.instance().startActivity(new UseFiniteItemAmountLinkedShopActivity(player, blockShop));
								} else {
									player.sendMessage("Unimplemented: interacting with buy/sell shops that are not finite");
								}
								break;
							default:
								player.sendMessage("Unimplemented: interacting with shops that are not buy/sell");
								break;
							}
						}
						event.setCancelled(true);
					}
				}
			}
		}
	}
	
}
