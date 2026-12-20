package nl.martijnmuijsers.minecraft.protectnonblockthings.entity;

import java.util.Optional;

import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.bukkit.event.player.PlayerArmorStandManipulateEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;

import nl.martijnmuijsers.minecraft.protectnonblockthings.data.StoredInformationManager;
import nl.martijnmuijsers.minecraft.protectnonblockthings.locale.Locale;
import nl.martijnmuijsers.minecraft.protectnonblockthings.main.MartijnsProtectNonBlockThingsPlugin;
import nl.martijnmuijsers.minecraft.protectnonblockthings.player.permission.MartijnsProtectNonBlockThingsPermission;
import nl.martijnmuijsers.minecraft.trust.trust.PlayerTrustPeopleList;
import nl.martijnmuijsers.minecraft.trust.trust.TrustListsManager;
import nl.martijnmuijsers.minecraft.trust.trust.TrustOptionKey;
import nl.martijnmuijsers.util.minecraft.entity.EntityUtils;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public class ArmorStandListener implements Listener {
	
	private static ArmorStandListener instance;
	public static ArmorStandListener instance() {
		if (instance == null) {
			instance = new ArmorStandListener();
		}
		return instance;
	}
	
	public static Logger logger;
	
	private ArmorStandListener() {
		logger = new Logger(MartijnsProtectNonBlockThingsPlugin.instance(), "Armor stand listener");
		logger.info(Logger.initializingText);
		logger.info(Logger.registeringEventsText);
		MartijnsProtectNonBlockThingsPlugin.instance().registerEvents(this);
	}
	
	@EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
	public void onEntityDamage(EntityDamageEvent event) {
		Entity damaged = event.getEntity();
		if (damaged instanceof ArmorStand) {
			if (!(event instanceof EntityDamageByEntityEvent)) {
				//System.out.println("Not from entity");
				event.setCancelled(true);
				return;
			}
			Entity damager = ((EntityDamageByEntityEvent) event).getDamager();
			if (!(damager instanceof Player)) {
				//System.out.println(damager.getType());
				//System.out.println("Not by player");
				event.setCancelled(true);
				return;
			}
			Player player = (Player) damager;
			Optional<PlayerIdentifier> owner = StoredInformationManager.instance().getArmorStandOwner((ArmorStand) damaged);
			boolean wouldBeBroken = ((ArmorStand) damaged).getHealth() - event.getFinalDamage() <= 0;
			if (!owner.isPresent()) {
				if (wouldBeBroken) {
					logger.info(player.getName() + " broke the ownerless armor stand " + EntityUtils.getPrintableEntityDescription(damaged));
					Locale.sendBreakEntityWithoutOwner(player, damaged);
				} else {
					logger.info(player.getName() + " damaged the ownerless armor stand " + EntityUtils.getPrintableEntityDescription(damaged));
					Locale.sendDamageEntityWithoutOwner(player, damaged);
				}
			} else if (isOwnerOrTrustedToDamage(player, (ArmorStand) damaged)) {
				if (wouldBeBroken) {
					if (owner.get().represents(player)) {
						logger.info(player.getName() + " broke their own armor stand " + EntityUtils.getPrintableEntityDescription(damaged));
					} else {
						logger.info(player.getName() + " used their trust from " + owner.get().getNameOrUUIDString(false) + " to break the armor stand " + EntityUtils.getPrintableEntityDescription(damaged));
					}
					Locale.sendBreakOwnEntity(player, damaged);
				} else {
					if (owner.get().represents(player)) {
						logger.info(player.getName() + " damaged their own armor stand " + EntityUtils.getPrintableEntityDescription(damaged));
					} else {
						logger.info(player.getName() + " used their trust from " + owner.get().getNameOrUUIDString(false) + " to damage the armor stand " + EntityUtils.getPrintableEntityDescription(damaged));
					}
					Locale.sendDamageOwnEntity(player, damaged);
				}
			} else if (wouldBeBroken && MartijnsProtectNonBlockThingsPermission.BREAK_OTHER_PLAYER_ARMOR_STANDS.has(player)) {
				logger.info(player.getName() + " used permission " + MartijnsProtectNonBlockThingsPermission.BREAK_OTHER_PLAYER_ARMOR_STANDS + " to break the armor stand " + EntityUtils.getPrintableEntityDescription(damaged));
				Locale.sendBreakEntityOfOtherPlayer(player, damaged, owner.get());
			} else if (!wouldBeBroken && MartijnsProtectNonBlockThingsPermission.CHANGE_OTHER_PLAYER_ARMOR_STANDS.has(player)) {
				logger.info(player.getName() + " used permission " + MartijnsProtectNonBlockThingsPermission.CHANGE_OTHER_PLAYER_ARMOR_STANDS + " to damage the armor stand " + EntityUtils.getPrintableEntityDescription(damaged));
				Locale.sendDamageEntityOfOtherPlayer(player, damaged, owner.get());
			} else {
				if (wouldBeBroken) {
					logger.info(player.getName() + " attempted to break the armor stand " + EntityUtils.getPrintableEntityDescription(damaged) + " they do not have the rights to");
					Locale.sendAttemptBreakEntityOfOtherPlayer(player, damaged, owner.get());
				} else {
					logger.info(player.getName() + " attempted to damage the armor stand " + EntityUtils.getPrintableEntityDescription(damaged) + " they do not have the rights to");
					Locale.sendAttemptDamageEntityOfOtherPlayer(player, damaged, owner.get());
				}
				event.setCancelled(true);
			}
		}
	}
	
	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
		Entity entity = event.getRightClicked();
		if (entity instanceof ArmorStand) {
			processInteractWithArmorStand(event.getPlayer(), (ArmorStand) entity, event);
		}
	}
	
	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void onPlayerArmorStandManipulate(PlayerArmorStandManipulateEvent event) {
		processInteractWithArmorStand(event.getPlayer(), event.getRightClicked(), event);
	}
	
	private void processInteractWithArmorStand(Player player, ArmorStand armorStand, Cancellable event) {
		Optional<PlayerIdentifier> owner = StoredInformationManager.instance().getArmorStandOwner(armorStand);
		if (!owner.isPresent()) {
			logger.info(player.getName() + " interacted with the ownerless armor stand " + EntityUtils.getPrintableEntityDescription(armorStand));
			Locale.sendInteractEntityWithoutOwner(player, armorStand);
		} else if (isOwnerOrTrustedToInteractArbitrarily(player, armorStand)) {
			if (owner.get().represents(player)) {
				logger.info(player.getName() + " interacted with their own armor stand " + EntityUtils.getPrintableEntityDescription(armorStand));
			} else {
				logger.info(player.getName() + " used their trust from " + owner.get().getNameOrUUIDString(false) + " to interact with the armor stand " + EntityUtils.getPrintableEntityDescription(armorStand));
			}
			Locale.sendInteractOwnEntity(player, armorStand);
		} else if (MartijnsProtectNonBlockThingsPermission.CHANGE_OTHER_PLAYER_ARMOR_STANDS.has(player)) {
			logger.info(player.getName() + " used permission " + MartijnsProtectNonBlockThingsPermission.CHANGE_OTHER_PLAYER_ARMOR_STANDS + " to interact with the armor stand " + EntityUtils.getPrintableEntityDescription(armorStand));
			Locale.sendInteractEntityOfOtherPlayer(player, armorStand, owner.get());
		} else {
			logger.info(player.getName() + " attempted to interact with the armor stand " + EntityUtils.getPrintableEntityDescription(armorStand) + " they do not have the rights to");
			Locale.sendAttemptInteractEntityOfOtherPlayer(player, armorStand, owner.get());
			event.setCancelled(true);
		}
	}
	
	/**
	 * @return False if this armor stand has no owner!
	 */
	public boolean isOwnerOrTrustedToInteractArbitrarily(Player player, ArmorStand armorStand) {
		Optional<PlayerIdentifier> owner = StoredInformationManager.instance().getArmorStandOwner(armorStand);
		if (!owner.isPresent()) {
			return false;
		}
		if (owner.get().represents(player)) {
			return true;
		}
		PlayerTrustPeopleList trustList = TrustListsManager.instance().getPeopleList(owner.get());
		return trustList.getTrustOptionOrDefault(PlayerIdentifier.getByPlayer(player), TrustOptionKey.INTERACT_WITH_ARMOR_STANDS).canArbitrarilyInteract();
	}
	
	/**
	 * @return False if this armor stand has no owner!
	 */
	public boolean isOwnerOrTrustedToDamage(Player player, ArmorStand armorStand) {
		Optional<PlayerIdentifier> owner = StoredInformationManager.instance().getArmorStandOwner(armorStand);
		if (!owner.isPresent()) {
			return false;
		}
		if (owner.get().represents(player)) {
			return true;
		}
		PlayerTrustPeopleList trustList = TrustListsManager.instance().getPeopleList(owner.get());
		return trustList.getTrustOptionOrDefault(PlayerIdentifier.getByPlayer(player), TrustOptionKey.INTERACT_WITH_ARMOR_STANDS).canDamage();
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onEntitySpawn(EntitySpawnEvent event) {
		Entity entity = event.getEntity();
		if (entity instanceof ArmorStand) {
			Player placerPlayer = null;
			double placerPlayerDistance = 0;
			for (Player player : event.getLocation().getWorld().getPlayers()) {
				try {
					double distance = player.getLocation().distance(event.getLocation());
					if (distance < 10) {
						if (player.getInventory().getItemInMainHand().getType().equals(Material.ARMOR_STAND) || player.getInventory().getItemInOffHand().getType().equals(Material.ARMOR_STAND)) {
							if (placerPlayer == null || distance < placerPlayerDistance) {
								placerPlayer = player;
								placerPlayerDistance = distance;
							}
						}
					}
				} catch (@SuppressWarnings("unused") Exception e) {}
			}
			if (placerPlayer != null) {
				StoredInformationManager.instance().setArmorStandOwner((ArmorStand) entity, PlayerIdentifier.getByPlayer(placerPlayer));
				logger.info("A " + Locale.getEntityDescription(entity) + " at " + entity.getLocation() + " has been protected for " + placerPlayer.getName());
				Locale.sendPlaceEntity(placerPlayer, entity);
			}
		}
	}
	
}
