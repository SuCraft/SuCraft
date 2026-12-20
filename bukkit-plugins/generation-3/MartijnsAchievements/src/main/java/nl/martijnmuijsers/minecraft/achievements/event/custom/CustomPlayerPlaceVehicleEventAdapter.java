package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Vehicle;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.vehicle.VehicleCreateEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.jetbrains.annotations.Nullable;

import lombok.AccessLevel;
import lombok.Getter;
import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.util.minecraft.persistent_data.PersistentDataUtils;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public class CustomPlayerPlaceVehicleEventAdapter extends CustomEventAdapter<VehicleCreateEvent, CustomPlayerPlaceVehicleEvent> {

	public static Map<Material, EntityType> vehiclePlacementTypes;
	static {
		vehiclePlacementTypes = new HashMap<>();
		vehiclePlacementTypes.put(Material.ACACIA_BOAT, EntityType.ACACIA_BOAT);
		vehiclePlacementTypes.put(Material.BAMBOO_RAFT, EntityType.BAMBOO_RAFT);
		vehiclePlacementTypes.put(Material.BIRCH_BOAT, EntityType.BIRCH_BOAT);
		vehiclePlacementTypes.put(Material.CHERRY_BOAT, EntityType.CHERRY_BOAT);
		vehiclePlacementTypes.put(Material.DARK_OAK_BOAT, EntityType.DARK_OAK_BOAT);
		vehiclePlacementTypes.put(Material.JUNGLE_BOAT, EntityType.JUNGLE_BOAT);
		vehiclePlacementTypes.put(Material.MANGROVE_BOAT, EntityType.MANGROVE_BOAT);
		vehiclePlacementTypes.put(Material.OAK_BOAT, EntityType.OAK_BOAT);
        vehiclePlacementTypes.put(Material.POPLAR_BOAT, EntityType.POPLAR_BOAT);
        vehiclePlacementTypes.put(Material.SPRUCE_BOAT, EntityType.SPRUCE_BOAT);
		vehiclePlacementTypes.put(Material.ACACIA_CHEST_BOAT, EntityType.ACACIA_CHEST_BOAT);
		vehiclePlacementTypes.put(Material.BAMBOO_CHEST_RAFT, EntityType.BAMBOO_CHEST_RAFT);
		vehiclePlacementTypes.put(Material.BIRCH_CHEST_BOAT, EntityType.BIRCH_CHEST_BOAT);
		vehiclePlacementTypes.put(Material.CHERRY_CHEST_BOAT, EntityType.CHERRY_CHEST_BOAT);
		vehiclePlacementTypes.put(Material.DARK_OAK_CHEST_BOAT, EntityType.DARK_OAK_CHEST_BOAT);
		vehiclePlacementTypes.put(Material.JUNGLE_CHEST_BOAT, EntityType.JUNGLE_CHEST_BOAT);
		vehiclePlacementTypes.put(Material.MANGROVE_CHEST_BOAT, EntityType.MANGROVE_CHEST_BOAT);
		vehiclePlacementTypes.put(Material.OAK_CHEST_BOAT, EntityType.OAK_CHEST_BOAT);
        vehiclePlacementTypes.put(Material.POPLAR_CHEST_BOAT, EntityType.POPLAR_CHEST_BOAT);
        vehiclePlacementTypes.put(Material.SPRUCE_CHEST_BOAT, EntityType.SPRUCE_CHEST_BOAT);
		vehiclePlacementTypes.put(Material.MINECART, EntityType.MINECART);
		vehiclePlacementTypes.put(Material.CHEST_MINECART, EntityType.CHEST_MINECART);
		vehiclePlacementTypes.put(Material.COMMAND_BLOCK_MINECART, EntityType.COMMAND_BLOCK_MINECART);
		vehiclePlacementTypes.put(Material.FURNACE_MINECART, EntityType.FURNACE_MINECART);
		vehiclePlacementTypes.put(Material.HOPPER_MINECART, EntityType.HOPPER_MINECART);
		vehiclePlacementTypes.put(Material.TNT_MINECART, EntityType.TNT_MINECART);
	}

	public static final double maxDistanceToPlacedVehicle = 10;

	public final NamespacedKey vehiclePlacerPersistentDataNamespacedKey = MartijnsAchievementsPlugin.instance().getNamespacedKey("vehicle_placer");

	@Getter(AccessLevel.PROTECTED)
	private Map<PlayerIdentifier, List<EntityType>> possiblyPlacedVehicleTypes = new HashMap<>();

	@Override
	public Class<CustomPlayerPlaceVehicleEvent> getAdaptedEventType() {
		return CustomPlayerPlaceVehicleEvent.class;
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(VehicleCreateEvent event) {
		callAdapted(event);
	}

	@Override
	public Optional<CustomPlayerPlaceVehicleEvent> adapt(VehicleCreateEvent event) {
		Vehicle vehicle = event.getVehicle();
		Player placer = null;
		double placerDistance = 0;
		for (Player player : Bukkit.getOnlinePlayers()) {
			if (player.getWorld().equals(vehicle.getWorld())) {
				double distance = player.getLocation().distance(vehicle.getLocation());
				if (distance < maxDistanceToPlacedVehicle) {
					if (placer == null || distance < placerDistance) {
						List<EntityType> possiblePlacedVehicleTypesForPlayer = possiblyPlacedVehicleTypes.get(PlayerIdentifier.getByPlayer(player));
						//System.out.println("Got vehicles " + possiblePlacedVehicleTypesForPlayer + " for " + player.getName() + " , " + event.getVehicle().getType());
						if (possiblePlacedVehicleTypesForPlayer != null && possiblePlacedVehicleTypesForPlayer.contains(vehicle.getType())) {
							placer = player;
							placerDistance = distance;
						}
					}
				}
			}
		}
		if (placer != null) {
			return Optional.of(new CustomPlayerPlaceVehicleEvent(event, placer));
		}
		return Optional.empty();
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerInteract(PlayerInteractEvent event) {
		Action action = event.getAction();
		if (action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK) {
			ItemStack itemStack = event.getItem();
			if (itemStack != null) {
				EntityType resultingEntityType = vehiclePlacementTypes.get(itemStack.getType());
				if (resultingEntityType != null) {
					PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(event.getPlayer());
					List<EntityType> possiblePlacedVehicleTypesForPlayer = possiblyPlacedVehicleTypes.get(playerIdentifier);
					if (possiblePlacedVehicleTypesForPlayer == null) {
						possiblePlacedVehicleTypesForPlayer = new ArrayList<>();
						possiblyPlacedVehicleTypes.put(playerIdentifier, possiblePlacedVehicleTypesForPlayer);
					}
					possiblePlacedVehicleTypesForPlayer.add(resultingEntityType);
					//System.out.println("Adding vehicle " + resultingEntityType + " to " + event.getPlayer().getName());
					new BukkitRunnable() {

						@Override
						public void run() {
							//System.out.println("Removing vehicle " + resultingEntityType + " from " + event.getPlayer().getName());
							@SuppressWarnings("hiding")
							List<EntityType> possiblePlacedVehicleTypesForPlayer = getPossiblyPlacedVehicleTypes().get(playerIdentifier);
							if (possiblePlacedVehicleTypesForPlayer != null) {
								possiblePlacedVehicleTypesForPlayer.remove(resultingEntityType);
								if (possiblePlacedVehicleTypesForPlayer.size() == 0 || playerIdentifier.getOptionalPlayer().isEmpty()) {
									getPossiblyPlacedVehicleTypes().remove(playerIdentifier);
								}
							}
						}

					}.runTaskLater(MartijnsAchievementsPlugin.instance(), 3);
				}
			}
		}
	}

	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void onCustomPlayerPlaceVehicle(CustomPlayerPlaceVehicleEvent event) {
		//System.out.println("Set " + event.getVehicle().getType() + " to placer " + event.getPlayer().getName());
		PersistentDataUtils.setPlayerIdentifier(event.getVehicle(), vehiclePlacerPersistentDataNamespacedKey, PlayerIdentifier.getByPlayer(event.getPlayer()));
	}

	public @Nullable Player getVehiclePlacer(Entity vehicle) {
		//System.out.println("Get " + vehicle.getType() + " placer: " + PersistentDataUtils.getPlayerIdentifier(vehicle, vehiclePlacerPersistentDataNamespacedKey).flatMap(PlayerIdentifier::getOptionalPlayer).map(Player::getName).orElse("null"));
		return PersistentDataUtils.getPlayerIdentifier(vehicle, vehiclePlacerPersistentDataNamespacedKey).flatMap(PlayerIdentifier::getOptionalPlayer).orElse(null);
	}

}
