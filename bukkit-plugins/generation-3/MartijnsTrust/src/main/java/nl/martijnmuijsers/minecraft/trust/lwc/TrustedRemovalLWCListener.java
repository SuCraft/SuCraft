package nl.martijnmuijsers.minecraft.trust.lwc;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;

import com.griefcraft.lwc.LWC;
import com.griefcraft.model.LWCPlayer;
import com.griefcraft.model.Protection;

import nl.martijnmuijsers.minecraft.trust.main.MartijnsTrustPlugin;
import nl.martijnmuijsers.minecraft.trust.trust.PersonTrustSettings;
import nl.martijnmuijsers.minecraft.trust.trust.PlayerTrustPeopleList;
import nl.martijnmuijsers.minecraft.trust.trust.TrustListsManager;
import nl.martijnmuijsers.minecraft.trust.trust.TrustOptionKey;
import nl.martijnmuijsers.util.minecraft.event.EventUtils;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public class TrustedRemovalLWCListener implements Listener {
	
	private static TrustedRemovalLWCListener instance;
	public static TrustedRemovalLWCListener instance() {
		if (instance == null) {
			instance = new TrustedRemovalLWCListener();
		}
		return instance;
	}
	
	public static Logger logger;
	
	private TrustedRemovalLWCListener() {
		super();
		logger = new Logger(MartijnsTrustPlugin.instance(), "Trusted removal LWC listener");
		logger.info(Logger.initializingText);
		// Unregister all LWC listeners so we can get earlier priority than any of them, then re-register them again alter
		/*logger.info("Temporarily unregistering LWC's event listeners...");
		Plugin lwcPlugin = LWC.getInstance().getPlugin();
		@SuppressWarnings("unchecked")
		Supplier<HandlerList>[] handlerListSuppliers = new Supplier[] {BlockBreakEvent::getHandlerList, PlayerInteractEvent::getHandlerList};
		@SuppressWarnings("unchecked")
		List<RegisteredListener>[] unregisteredLWCListeners = new List[handlerListSuppliers.length];
		for (int eventI = 0; eventI < handlerListSuppliers.length; eventI++) {
			HandlerList handlerList = handlerListSuppliers[eventI].get();
			unregisteredLWCListeners[eventI] = new ArrayList<>();
			for (RegisteredListener listener : handlerList.getRegisteredListeners()) {
				if (listener.getPlugin().equals(lwcPlugin)) {
					unregisteredLWCListeners[eventI].add(listener);
				}
			}
			for (RegisteredListener listener : unregisteredLWCListeners[eventI]) {
				handlerList.unregister(listener);
			}
		}
		logger.info(Logger.registeringEventsText);
		MartijnsTrustPlugin.instance().registerEvents(this);
		logger.info("Re-registering LWC's temporarily unregistered event listeners...");
		for (int eventI = 0; eventI < handlerListSuppliers.length; eventI++) {
			HandlerList handlerList = handlerListSuppliers[eventI].get();
			for (RegisteredListener listener : unregisteredLWCListeners[eventI]) {
				handlerList.register(listener);
			}
		}*/
		logger.info(Logger.registeringEventsText);
		MartijnsTrustPlugin.instance().registerEvents(this);
		EventUtils.registerEventAsFirst(MartijnsTrustPlugin.instance(), BlockBreakEvent.class, this, this::onBlockBreak, true);
		EventUtils.registerEventAsFirst(MartijnsTrustPlugin.instance(), PlayerInteractEvent.class, this, this::onPlayerInteract, true);
	}
	
	private Set<Integer> temporarilyChangedProtectionIds = new HashSet<>();
	
	public boolean canRemoveProtection(Player player, Protection protection, boolean isBreak) {
		String protectionOwnerString = protection.getOwner();
		PlayerIdentifier owner = null;
		try {
			UUID uuid = UUID.fromString(protectionOwnerString);
			owner = PlayerIdentifier.getByUUID(uuid, false).orElse(null);
		} catch (@SuppressWarnings("unused") IllegalArgumentException e) {}
		if (owner == null) {
			owner = PlayerIdentifier.getByCaseInsensitiveName(protectionOwnerString, false).orElse(null);
		}
		if (owner == null) {
			return false;
		}
		PlayerIdentifier requester = PlayerIdentifier.getByPlayer(player);
		PlayerTrustPeopleList ownerTrustPeopleList = TrustListsManager.instance().getPeopleList(owner);
		Optional<PersonTrustSettings> optionalPersonSettings = ownerTrustPeopleList.getSettingsForPersonIfPresent(requester);
		if (optionalPersonSettings.isEmpty()) {
			return false;
		}
		Block block = protection.getBlock();
		PersonTrustSettings personSettings = optionalPersonSettings.get();
		return getCanRemoveProtection(personSettings, block, isBreak);
	}
	
	public static boolean getCanRemoveProtection(PersonTrustSettings personSettings, Block block, boolean isBreak) {
		if (TrustedAccessLWCModule.isUnsharable(block)) {
			return false;
		}
		if (TrustedAccessLWCModule.isDoorEtc(block)) {
			return personSettings.getOptionOrDefault(TrustOptionKey.OPEN_DOORS_ETC).canRemove(isBreak);
		} else if (TrustedAccessLWCModule.isNonInventoryToolBlock(block)) {
			return personSettings.getOptionOrDefault(TrustOptionKey.USE_TOOL_BLOCKS).canRemove(isBreak);
		} else if (TrustedAccessLWCModule.isDeterioratingToolBlock(block)) {
			return personSettings.getOptionOrDefault(TrustOptionKey.USE_DETERIORATING_TOOL_BLOCKS).canRemove(isBreak);
		} else if (TrustedAccessLWCModule.isInventoryToolBlock(block)) {
			return personSettings.getOptionOrDefault(TrustOptionKey.USE_INVENTORY_TOOL_BLOCKS).canRemove(isBreak);
		} else if (TrustedAccessLWCModule.isStorageContainer(block)) {
			return personSettings.getOptionOrDefault(TrustOptionKey.OPEN_CONTAINERS).canRemove(isBreak);
		} else if (TrustedAccessLWCModule.isButtonEtc(block)) {
			return personSettings.getOptionOrDefault(TrustOptionKey.USE_BUTTONS_ETC).canRemove(isBreak);
		} else if (TrustedAccessLWCModule.isModifiableRedstoneComponent(block)) {
			return personSettings.getOptionOrDefault(TrustOptionKey.MODIFY_REDSTONE_COMPONENTS).canRemove(isBreak);
		} else if (TrustedAccessLWCModule.isGrowablePlant(block)) {
			return personSettings.getOptionOrDefault(TrustOptionKey.GROW_PLANTS).canRemove(isBreak);
		} else if (TrustedAccessLWCModule.isInformationBlock(block)) {
			return personSettings.getOptionOrDefault(TrustOptionKey.REMOVE_INFORMATION_PROTECTIONS).canRemove(isBreak);
		}
		return personSettings.getOptionOrDefault(TrustOptionKey.REMOVE_NON_INFORMATION_PROTECTIONS).canRemove(isBreak);
	}
	
	public void possiblySetOwnerTemporarily(Player player, Block block, boolean isBreak) {
		try {
			LWC lwc = LWC.getInstance();
			Protection protection = lwc.findProtection(block);
			if (protection == null) {
				return;
			}
			if (protection.isOwner(player)) {
				return;
			}
			if (protection.getType() == Protection.Type.PASSWORD) {
				return;
			}
			if (temporarilyChangedProtectionIds.contains(protection.getId())) {
				return;
			}
			if (canRemoveProtection(player, protection, isBreak)) {
				String protectionOwnerString = protection.getOwner();
				temporarilyChangedProtectionIds.add(protection.getId());
				protection.setOwner(player.getUniqueId().toString());
				Bukkit.getScheduler().runTaskLater(MartijnsTrustPlugin.instance(), () -> {
					if (!isProtectionRemoved(protection)) {
						protection.setOwner(protectionOwnerString);
					}
					temporarilyChangedProtectionIds.remove(protection.getId());
				}, 1);
			}
		} catch (Exception e) {
			logger.info("Exception while possibly setting owner temporarily:");
			e.printStackTrace();
		}
	}
	
	public static boolean isProtectionRemoved(Protection protection) {
		try {
			Field field = protection.getClass().getDeclaredField("removed");
			field.setAccessible(true);
			return field.getBoolean(protection);
		} catch (@SuppressWarnings("unused") Exception e) {
			return false;
		}
	}
	
	/*@EventHandler(priority = EventPriority.LOWEST)
	public void onBlockBreakNotIgnoreCancelled(BlockBreakEvent event) {
		System.out.println("Broke at lowest " + event.getBlock().getType() + ", cancelled: " + event.isCancelled());
	}*/
	
	//@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void onBlockBreak(BlockBreakEvent event) {
		Player player = event.getPlayer();
		Block block = event.getBlock();
		//System.out.println("Broke " + event.getBlock().getType());
		possiblySetOwnerTemporarily(player, block, true);
	}
	
	//@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void onPlayerInteract(PlayerInteractEvent event) {
		//System.out.println("Player interact (cancelled: " + event.isCancelled() + ") " + event.getAction() + (event.getClickedBlock() == null ? null : event.getClickedBlock().getType()));
		Player player = event.getPlayer();
		if (event.getAction() == Action.LEFT_CLICK_BLOCK || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
			Block block = event.getClickedBlock();
			if (block != null) {
				try {
					//Disabled the check to see if removal is the next action: if the player has access to remove this block they now have access to any action on it they can otherwise do (otherwise 'breaking' also counts as interacting and thereby is cancelled anyway)
					// Edit: enabled again, a better strategy is to allow 'access' as to chests also to iron blocks etc., then LWC won't cancel the interaction
					LWC lwc = LWC.getInstance();
					LWCPlayer lwcPlayer = lwc.wrapPlayer(player);
					if (lwcPlayer.getActionNames().contains("free")) {
						possiblySetOwnerTemporarily(player, block, false);
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		}
	}
	
}
