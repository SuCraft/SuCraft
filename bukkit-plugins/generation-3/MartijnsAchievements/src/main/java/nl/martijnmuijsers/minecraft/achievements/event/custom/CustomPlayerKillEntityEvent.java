package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.List;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import lombok.EqualsAndHashCode;
import lombok.Value;
import nl.martijnmuijsers.util.minecraft.item.EntityEquipmentState;
import nl.martijnmuijsers.util.minecraft.item.MaterialGroups;

@Value
@EqualsAndHashCode(callSuper = true)
public class CustomPlayerKillEntityEvent extends CustomEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	@NotNull EntityDeathEvent originalEvent;
	
	public @NotNull LivingEntity getEntity() {
		return originalEvent.getEntity();
	}
	
	public @NotNull Player getPlayer() {
		return originalEvent.getEntity().getKiller();
	}
	
	public @NotNull List<ItemStack> getDrops() {
		return originalEvent.getDrops();
	}
	
	public @NotNull EntityEquipmentState getEntityEquipmentStateBeforeDropping() {
		EntityEquipment equipment = getEntity().getEquipment();
		EntityEquipmentState state;
		if (equipment == null) {
			state = EntityEquipmentState.createEmpty();
		} else {
			state = new EntityEquipmentState(equipment);
		}
		//final EntityEquipmentState stateBeforeAddingDrops = state;
		//CustomEventManager.logger.debug(() -> "Determing entity equipment of '" + getEntity().getType() + "' before dropping, starting with: " + stateBeforeAddingDrops);
		for (ItemStack drop : getDrops()) {
			if (drop != null && !drop.getType().isAir()) {
				if (state.getHelmet() == null || state.getHelmet().getType().isAir()) {
					if (MaterialGroups.isHelmet(drop.getType())) {
						state = state.withHelmet(drop);
						continue;
					}
				}
				if (state.getChestplate() == null || state.getChestplate().getType().isAir()) {
					if (MaterialGroups.isChestplate(drop.getType())) {
						state = state.withChestplate(drop);
						continue;
					}
				}
				if (state.getLeggings() == null || state.getLeggings().getType().isAir()) {
					if (MaterialGroups.isLeggings(drop.getType())) {
						state = state.withLeggings(drop);
						continue;
					}
				}
				if (state.getBoots() == null || state.getBoots().getType().isAir()) {
					if (MaterialGroups.isBoots(drop.getType())) {
						try {
							state = state.withBoots(drop);
						} catch (Exception e) {
							e.printStackTrace();
						}
						continue;
					}
				}
				if (state.getMainHand().getType().isAir()) {
					if (MaterialGroups.isMainHandWeapon(drop.getType())) {
						state = state.withMainHand(drop);
						continue;
					}
				}
				if (state.getOffHand().getType().isAir()) {
					if (MaterialGroups.isOffHandCombatItem(drop.getType())) {
						state = state.withOffHand(drop);
						continue;
					}
				}
			}
		}
		return state;
	}
	
}
