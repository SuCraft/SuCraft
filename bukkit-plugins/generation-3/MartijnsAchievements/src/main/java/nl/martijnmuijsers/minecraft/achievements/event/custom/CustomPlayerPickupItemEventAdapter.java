package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDropItemEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.jetbrains.annotations.Nullable;

import lombok.AccessLevel;
import lombok.Getter;
import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.util.minecraft.log.Logger;

public class CustomPlayerPickupItemEventAdapter extends CustomEventAdapter<EntityPickupItemEvent, CustomPlayerPickupItemEvent> {
	
	@Getter(AccessLevel.PROTECTED)
	private Map<UUID, ItemStack> lastPickedUpItems = new HashMap<>();
	
	public final static long cleanLastPickedUpItemsInterval = 120*20;
	
	public CustomPlayerPickupItemEventAdapter() {
		super();
		logger.info(Logger.schedulingTasksText);
		new BukkitRunnable() {
			
			@Override
			public void run() {
				Set<UUID> toRemove = new HashSet<>();
				for (Entry<UUID, ItemStack> entry : getLastPickedUpItems().entrySet()) {
					Entity entity = Bukkit.getEntity(entry.getKey());
					if (entity == null || !entity.isValid()) {
						toRemove.add(entry.getKey());
					}
				}
				for (UUID uuidToRemove : toRemove) {
					getLastPickedUpItems().remove(uuidToRemove);
				}
			}
			
		}.runTaskTimer(MartijnsAchievementsPlugin.instance(), cleanLastPickedUpItemsInterval, cleanLastPickedUpItemsInterval);
	}
	
	@Override
	public Class<CustomPlayerPickupItemEvent> getAdaptedEventType() {
		return CustomPlayerPickupItemEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(EntityPickupItemEvent event) {
		callAdapted(event);
	}
	
	@Override
	public Optional<CustomPlayerPickupItemEvent> adapt(EntityPickupItemEvent event) {
		LivingEntity entity = event.getEntity();
		ItemStack itemStack = event.getItem().getItemStack();
		lastPickedUpItems.put(entity.getUniqueId(), itemStack.clone());
		//System.out.println("Stored item for " + entity.getUniqueId());
		//System.out.println(entity.getType() + " " + entity + " picked up " + itemStack);
		if (entity instanceof Player) {
			return Optional.of(new CustomPlayerPickupItemEvent(event));
		}
		return Optional.empty();
	}
	
	/*@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onEntityTeleport(EntityTeleportEvent event) {
		//System.out.println(event.getEntity().getType() + " " + event.getEntity() + " teleport with item " + (event.getEntity() instanceof LivingEntity ? getLivingEntityLastPickedUpItem((LivingEntity) event.getEntity()) : null));
	}*/
	
	/**
	 * Guarantee the Item.getThrower is set
	 */
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onEntityDropItem(EntityDropItemEvent event) {
		Item item = event.getItemDrop();
		if (item.getThrower() == null) {
			item.setThrower(event.getEntity().getUniqueId());
		}
	}
	
	public @Nullable ItemStack getLivingEntityLastPickedUpItem(LivingEntity entity) {
		//System.out.println("Getting item for " + entity.getUniqueId());
		return lastPickedUpItems.get(entity.getUniqueId());
	}
	
}
