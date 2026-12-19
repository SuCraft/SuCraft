package nl.martijnmuijsers.util.minecraft.interfaceinventory;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;
import nl.martijnmuijsers.util.minecraft.bukkit.SelfStartingTimer;
import nl.martijnmuijsers.util.minecraft.event.AfterPlayerQuitOrPresentAtPluginDisableEvent;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.HumanEntityIsNotPlayerException;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;
import nl.martijnmuijsers.util.minecraft.plugin.dependent.BasePluginDependent;

public final class InterfaceInventoryManager extends BasePluginDependent implements Listener {
	
	@Getter@Accessors(fluent = true)
	private static boolean isInUse = false;
	
	private static InterfaceInventoryManager instance = null;
	public static InterfaceInventoryManager instance() {
		if (instance == null) {
			isInUse = true;
			instance = new InterfaceInventoryManager();
		}
		return instance;
	}
	
	/*
	private static final KnownUsableBasePlugin[] usableBasePlugins = {
			KnownUsableBasePlugin.MARTIJNS_SHOPS,
			KnownUsableBasePlugin.MARTIJNS_WARPS,
			KnownUsableBasePlugin.MARTIJNS_HELP,
			KnownUsableBasePlugin.MARTIJNS_ACHIEVEMENTS,
			KnownUsableBasePlugin.MARTIJNS_TRUST
	};
	@Override
	public KnownUsableBasePlugin[] getUsableBasePlugins() {
		return usableBasePlugins;
	}
	*/
	
	final Logger logger;
	
	private InterfaceInventoryManager() {
		super();
		logger = new Logger(getBasePlugin(), "Utils / Interface inventories");
		logger.info(Logger.initializingText);
		logger.info(Logger.registeringEventsText);
		Bukkit.getPluginManager().registerEvents(this, getBasePlugin());
		logger.info(Logger.schedulingTasksText);
		closePlannedToCloseInventoriesTimer = new SelfStartingTimer(getBasePlugin(), this::closePlannedtoCloseInventories, () -> !inventoriesPlannedToClose.isEmpty(), 1);
	}
	
	private final SelfStartingTimer closePlannedToCloseInventoriesTimer;
	
	private final Map<PlayerIdentifier, InterfaceInventory> inventories = new HashMap<>();
	private final Map<PlayerIdentifier, Set<InterfaceInventory>> inventoriesPlannedToClose = new HashMap<>();
	
	/**
	 * Do not access this method outside of InterfaceInventory
	 */
	public void showInventory(Player player, InterfaceInventory inventory) {
		if (player.isDead()) {
			return;
		}
		PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(player);
		InterfaceInventory openInventory = inventories.get(playerIdentifier);
		if (openInventory != null) {
			inventories.put(playerIdentifier, inventory);
			try {
				inventory.update();
			} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		} else {
			try {
				if (player.getOpenInventory() != null) {
					player.closeInventory();
				}
			} catch (@SuppressWarnings("unused") Exception e) {}
			inventories.put(playerIdentifier, inventory);
			player.openInventory(inventory.constructUpper());
		}
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerQuit(AfterPlayerQuitOrPresentAtPluginDisableEvent event) {
		if (event.getPlugin().equals(getBasePlugin())) {
			PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(event.getPlayer());
			inventories.remove(playerIdentifier);
			lastClickTimes.remove(playerIdentifier);
		}
	}
	
	@SuppressWarnings("static-method")
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerDeath(PlayerDeathEvent event) {
		// PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(event.getPlayer());
		event.getEntity().closeInventory();
	}
	
	@RequiredArgsConstructor
	private static class RememberLastClickTime {
		
		/**
		 * I've seen it personally count as double-click up to (and including) a time of 250ms, took 280ms as buffer before, but turned out to be too high, so now just taking 255ms
		 */
		public static final long mayCauseDoubleClickTime = 255*1000000L;
		
		long lastClickTime = 0;
		boolean shouldSkipNextClick = false;
		
		public boolean mayBeDoubleClick() {
			if (shouldSkipNextClick) {
				shouldSkipNextClick = false;
				return true;
			}
			long time = System.nanoTime();
			if (time-lastClickTime < mayCauseDoubleClickTime) {
				lastClickTime = 0;
				shouldSkipNextClick = true;
			} else {
				lastClickTime = time;
			}
			return false;
		}
		
	}
	
	private Map<PlayerIdentifier, Map<Integer, RememberLastClickTime>> lastClickTimes = new HashMap<>();
	
	private RememberLastClickTime getLastClickTime(PlayerIdentifier playerIdentifier, int rawSlot) {
		 Map<Integer, RememberLastClickTime> playerLastClickTimes = lastClickTimes.get(playerIdentifier);
		 if (playerLastClickTimes == null) {
			 playerLastClickTimes = new HashMap<>();
			 lastClickTimes.put(playerIdentifier, playerLastClickTimes);
		 }
		 RememberLastClickTime lastClickTime = playerLastClickTimes.get(rawSlot);
		 if (lastClickTime == null) {
			 lastClickTime = new RememberLastClickTime();
			 playerLastClickTimes.put(rawSlot, lastClickTime);
		 }
		 return lastClickTime;
	}
	
	@EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
	public void onInventoryClickToNotifyInterface(InventoryClickEvent event) {
		try {
			PlayerIdentifier playerIdentifier = PlayerIdentifier.getByHumanEntity(event.getWhoClicked());
			InterfaceInventory inventory = inventories.get(playerIdentifier);
			if (inventory != null) {
				int rawSlot = event.getRawSlot();
				int upperSize = inventory.getUpperContents().length;
				ClickType clickType = event.getClick();
				// At the comment below: never mind, it seems after trying with collection box that it does do a double-click still, hm, weird
				/*
				boolean mayBeDoubleClick;
				switch (clickType) {
				//case SHIFT_LEFT:
				//case SHIFT_RIGHT:
					// So apparently, it seems these don't trigger extra double-click events, even though I thought they did before, I am slightly confused but will just excuse these click types now
					mayBeDoubleClick = false;
					break;
				default:
					mayBeDoubleClick = getLastClickTime(playerIdentifier, rawSlot).mayBeDoubleClick();
					break;
				}*/
				boolean mayBeDoubleClick = getLastClickTime(playerIdentifier, rawSlot).mayBeDoubleClick();
				if (rawSlot < upperSize) {
					inventory.onClickUpper(rawSlot, clickType, mayBeDoubleClick);
				} else {
					int lowerSlot = rawSlot-upperSize;
					if (lowerSlot < 27) {
						lowerSlot += 9;
					} else {
						lowerSlot -= 27;
					}
					inventory.onClickLower(lowerSlot, clickType, mayBeDoubleClick);
				}
				event.setCancelled(true);
			}
		} catch (@SuppressWarnings("unused") HumanEntityIsNotPlayerException e) {}
	}
	
	@EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
	public void onInventoryClose(InventoryCloseEvent event) {
		try {
			PlayerIdentifier playerIdentifier = PlayerIdentifier.getByHumanEntity(event.getPlayer());
			InterfaceInventory inventory = inventories.get(playerIdentifier);
			if (inventory != null) {
				inventory.onPressEscapeKey();
				inventories.remove(playerIdentifier);
			}
		} catch (@SuppressWarnings("unused") HumanEntityIsNotPlayerException e) {}
	}
	
	public void planToCloseInterfaceInventory(Player player) {
		PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(player);
		InterfaceInventory openInventory = inventories.get(playerIdentifier);
		if (openInventory != null) {
			@SuppressWarnings("hiding")
			Set<InterfaceInventory> inventories = inventoriesPlannedToClose.get(playerIdentifier);
			if (inventories == null) {
				inventories = new HashSet<>();
				inventoriesPlannedToClose.put(playerIdentifier, inventories);
			}
			inventories.add(openInventory);
			closePlannedToCloseInventoriesTimer.startIfShouldBeRunning();
		}
	}
	
	public void closePlannedtoCloseInventories() {
		
		for (Entry<PlayerIdentifier, Set<InterfaceInventory>> entry : inventoriesPlannedToClose.entrySet()) {
			PlayerIdentifier playerIdentifier = entry.getKey();
			InterfaceInventory openInventory = inventories.get(playerIdentifier);
			for (InterfaceInventory inventory : entry.getValue()) {
				if (inventory == openInventory) {
					
					inventories.remove(playerIdentifier);
					try {
						playerIdentifier.getPlayer().closeInventory();
					} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
					
					// Added much later, I think this is fine?
					break;
					
				}
			}
		}
		
		// Added much later, I think this is fine? It's never cleared anywhere else and the above loop continuously running is taking > 1% of server tick time for no apparent necessary reason
		inventoriesPlannedToClose.clear();
		
	}
	
	public void closeOpenInventories() {
		for (Entry<PlayerIdentifier, InterfaceInventory> entry : inventories.entrySet()) {
			try {
				entry.getKey().getPlayer().closeInventory();
			} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		}
	}
	
}
