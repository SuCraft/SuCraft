package nl.martijnmuijsers.minecraft.protectnonblockthings.entity;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Waterlogged;
import org.bukkit.entity.AbstractVillager;
import org.bukkit.entity.AnimalTamer;
import org.bukkit.entity.Animals;
import org.bukkit.entity.Axolotl;
import org.bukkit.entity.ChestBoat;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Fish;
import org.bukkit.entity.Fox;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Sittable;
import org.bukkit.entity.Snowman;
import org.bukkit.entity.Tameable;
import org.bukkit.entity.Vehicle;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;
import org.bukkit.event.entity.EntityCombustEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityEnterLoveModeEvent;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.bukkit.event.entity.EntityTameEvent;
import org.bukkit.event.entity.EntityTransformEvent;
import org.bukkit.event.entity.EntityTransformEvent.TransformReason;
import org.bukkit.event.entity.PlayerLeashEntityEvent;
import org.bukkit.event.entity.VillagerAcquireTradeEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.vehicle.VehicleDamageEvent;
import org.bukkit.event.vehicle.VehicleDestroyEvent;
import org.bukkit.event.vehicle.VehicleEnterEvent;
import org.bukkit.event.vehicle.VehicleExitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.projectiles.BlockProjectileSource;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.scheduler.BukkitRunnable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import com.destroystokyo.paper.event.entity.EntityZapEvent;

import io.papermc.paper.event.player.PlayerNameEntityEvent;
import io.papermc.paper.event.player.PlayerTradeEvent;
import net.kyori.adventure.text.Component;
import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomPlayerLetEntitiesBreedEvent;
import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomPlayerPlaceVehicleEvent;
import nl.martijnmuijsers.minecraft.protectnonblockthings.data.StoredInformationManager;
import nl.martijnmuijsers.minecraft.protectnonblockthings.data.StoredInformationManager.SetOwnableAnimalOwnerReason;
import nl.martijnmuijsers.minecraft.protectnonblockthings.locale.Locale;
import nl.martijnmuijsers.minecraft.protectnonblockthings.main.MartijnsProtectNonBlockThingsPlugin;
import nl.martijnmuijsers.minecraft.trust.trust.OwnableAnimalTrustOptionKeyValue;
import nl.martijnmuijsers.minecraft.trust.trust.PlayerTrustPeopleList;
import nl.martijnmuijsers.minecraft.trust.trust.TrustListsManager;
import nl.martijnmuijsers.minecraft.trust.trust.TrustOptionKey;
import nl.martijnmuijsers.util.minecraft.bukkit.SchedulerUtils;
import nl.martijnmuijsers.util.minecraft.entity.EntityUtils;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.persistent_data.PersistentDataUtils;
import nl.martijnmuijsers.util.minecraft.player.HumanEntityIsNotPlayerException;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.world.EntityTeleportBlocker;
import nl.martijnmuijsers.util.minecraft.world.WorldUtils;

public class OwnableAnimalListener implements Listener, EntityTeleportBlocker {

	private static OwnableAnimalListener instance;
	public static OwnableAnimalListener instance() {
		if (instance == null) {
			instance = new OwnableAnimalListener();
		}
		return instance;
	}

	// Disabled for now since it leads to fish in the ocean being owned
	public static final boolean ownFishOnBucketEmpty = false;

	public static final boolean ownAxolotlOnBucketEmpty = true;

	public static Logger logger;

	private OwnableAnimalListener() {
		logger = new Logger(MartijnsProtectNonBlockThingsPlugin.instance(), "Ownable animal listener");
		logger.info(Logger.initializingText);
		logger.info(Logger.registeringEventsText);
		MartijnsProtectNonBlockThingsPlugin.instance().registerEvents(this);
		logger.info("Registering as entity teleport blocker...");
		WorldUtils.registerEntityTeleportBlocker(this);
	}

	public void unregisterAsEntityTeleportBlocker() {
		logger.info("Unregistering as entity teleport blocker...");
		WorldUtils.unregisterEntityTeleportBlocker(this);
	}

	Set<Integer> recentlySentMessages = new HashSet<>();
	public static final long messageAntiDuplicationIntervalInTicks = 60*20;//1 minute

	/**
	 * @return whether the message was actually logged
	 */
	private boolean logMessagePreventDuplicates(Supplier<String> message, Object... uniqueElements) {
		int hash = 0;
		for (Object uniqueElement : uniqueElements) {
			hash = 173 + 377171 * (uniqueElement == null ? 0 : uniqueElement.hashCode());
		}
		final int finalHash = hash;
		if (recentlySentMessages.add(hash)) {
			new BukkitRunnable() {

				@Override
				public void run() {
					recentlySentMessages.remove(finalHash);
				}

			}.runTaskLater(MartijnsProtectNonBlockThingsPlugin.instance(), messageAntiDuplicationIntervalInTicks);
			logger.info(message.get());
			return true;
		}
		return false;
	}

	// TODO MUST POTENTIALLY BE UPDATED EVERY VERSION
	public boolean isOwnableAnimalType(EntityType type) {
		switch (type) {
		case PLAYER:
			return false;
		case UNKNOWN:
			return false;
		case AREA_EFFECT_CLOUD:
		case ARMOR_STAND:
		case ARROW:
        case ACACIA_BOAT:
        case BAMBOO_RAFT:
        case BIRCH_BOAT:
        case CHERRY_BOAT:
        case DARK_OAK_BOAT:
        case JUNGLE_BOAT:
        case MANGROVE_BOAT:
        case OAK_BOAT:
        case PALE_OAK_BOAT:
        case POPLAR_BOAT:
        case SPRUCE_BOAT:
		case DRAGON_FIREBALL:
		case ITEM:
		case EGG:
		case END_CRYSTAL:
		case ENDER_PEARL:
		case EYE_OF_ENDER:
		case EVOKER_FANGS:
		case EXPERIENCE_ORB:
		case FALLING_BLOCK:
		case FIREBALL:
		case FIREWORK_ROCKET:
		case FISHING_BOBBER:
		case GLOW_ITEM_FRAME:
		case ITEM_FRAME:
		case LEASH_KNOT:
		case LIGHTNING_BOLT:
		case LLAMA_SPIT:
		case MARKER:
		case MINECART:
		case COMMAND_BLOCK_MINECART:
		case SPAWNER_MINECART:
		case TNT_MINECART:
		case PAINTING:
		case TNT:
		case SHULKER_BULLET:
		case SMALL_FIREBALL:
		case SNOWBALL:
		case SPECTRAL_ARROW:
		case SPLASH_POTION:
		case EXPERIENCE_BOTTLE:
		case TRIDENT:
		case WITHER_SKULL:
			return false;
		case CHEST_MINECART:// By placing
		case FURNACE_MINECART:// By placing
		case HOPPER_MINECART:// By placing
        case ACACIA_CHEST_BOAT:// By placing / riding
        case BAMBOO_CHEST_RAFT:// By placing / riding
        case BIRCH_CHEST_BOAT:// By placing / riding
        case CHERRY_CHEST_BOAT:// By placing / riding
        case DARK_OAK_CHEST_BOAT:// By placing / riding
        case JUNGLE_CHEST_BOAT:// By placing / riding
        case MANGROVE_CHEST_BOAT:// By placing / riding
        case OAK_CHEST_BOAT:// By placing / riding
        case PALE_OAK_CHEST_BOAT:// By placing / riding
        case POPLAR_CHEST_BOAT:// By placing / riding
        case SPRUCE_CHEST_BOAT:// By placing / riding
			return true;
		case BLAZE:
		case CAVE_SPIDER:
		case CREEPER:
		case DROWNED:
		case ELDER_GUARDIAN:
		case ENDERMAN:
		case ENDERMITE:
		case ENDER_DRAGON:
		case EVOKER:
		case GHAST:
		case GIANT:
		case GUARDIAN:
		case HOGLIN:
		case HUSK:
		case ILLUSIONER:
		case IRON_GOLEM:
		case MAGMA_CUBE:
		case PHANTOM:
		case PIGLIN_BRUTE:
		case PILLAGER:
		case RAVAGER:
		case SHULKER:
		case SILVERFISH:
		case SKELETON:
		case SLIME:
		case SPIDER:
		case STRAY:
		case VEX:
		case VINDICATOR:
		case WARDEN:
		case WITCH:
		case WITHER:
		case WITHER_SKELETON:
		case ZOGLIN:
		case ZOMBIE:
		case ZOMBIE_VILLAGER:
		case ZOMBIFIED_PIGLIN:
			return false;
		case ALLAY:// By naming / leashing
		case AXOLOTL:// By naming / breeding / triggering love mode / releasing from bucket
		case BAT:// By naming
		case BEE:// By naming / breeding / triggering love mode
		case CAT:// By breeding / taming / triggering love mode
		case CHICKEN:// By naming / breeding / triggering love mode
		case COD:// By naming / releasing from bucket
		case COW:// By naming / breeding / triggering love mode
		case DOLPHIN:// By naming / leashing
		case DONKEY:// By breeding / taming / triggering love mode
		case FOX:// By naming / breeding / being trusted at spawn / triggering love mode
		case FROG:// By naming / leashing / triggering love mode
		case GLOW_SQUID:// By naming
		case GOAT:// By naming / breeding / triggering love mode
		case HORSE:// By breeding / taming / triggering love mode
		case LLAMA:// By breeding / taming / triggering love mode
		case MULE:// By breeding / taming / triggering love mode
		case MOOSHROOM:// By naming / breeding / triggering love mode
		case OCELOT:// By naming / breeding / triggering love mode
		case PANDA:// By naming / breeding / triggering love mode
		case PARROT:// By breeding / taming / triggering love mode
		case PIG:// By naming / breeding / triggering love mode
		case PIGLIN:// By naming
		case POLAR_BEAR:// By naming / breeding / leashing / triggering love mode
		case PUFFERFISH:// By naming / releasing from bucket
		case RABBIT:// By naming / breeding / triggering love mode
		case SALMON:// By naming / releasing from bucket
		case SHEEP:// By naming / breeding / triggering love mode
		case SKELETON_HORSE:// By naming / breeding / taming / leashing / triggering love mode / riding
		case SNOW_GOLEM:// By naming / building
		case SQUID:// By naming
		case STRIDER:// By naming / breeding / triggering love mode
		case TADPOLE:// By naming (by releasing from bucket has not been added because it would be confusing as the ownership would disappear upon growing into a frog)
		case TRADER_LLAMA:// By breeding / taming / triggering love mode
		case TROPICAL_FISH:// By naming / releasing from bucket
		case TURTLE:// By naming / breeding / triggering love mode
		case VILLAGER:// By naming / breeding / leveling / triggering love mode
		case WANDERING_TRADER:// By naming / breeding / triggering love mode
		case WOLF:// By breeding / taming / triggering love mode
		case ZOMBIE_HORSE:// By naming / breeding / taming / leashing / triggering love mode / riding
			return true;
		}
		return false;
	}

	// TODO MUST POTENTIALLY BE UPDATED EVERY VERSION
	// Must cover precisely the same entity types as above!
	public @Nullable TrustOptionKey<? extends OwnableAnimalTrustOptionKeyValue> getApplicableTrustOptionKey(Entity entity) {
		switch (entity.getType()) {
		case CHEST_MINECART:
		case FURNACE_MINECART:
		case HOPPER_MINECART:
        case ACACIA_CHEST_BOAT:
        case BAMBOO_CHEST_RAFT:
        case BIRCH_CHEST_BOAT:
        case CHERRY_CHEST_BOAT:
        case DARK_OAK_CHEST_BOAT:
        case JUNGLE_CHEST_BOAT:
        case MANGROVE_CHEST_BOAT:
        case OAK_CHEST_BOAT:
        case PALE_OAK_CHEST_BOAT:
        case POPLAR_CHEST_BOAT:
        case SPRUCE_CHEST_BOAT:
			return TrustOptionKey.HANDLE_INVENTORY_MINECARTS;
		case ALLAY:
			return TrustOptionKey.HANDLE_ALLAYS;
		case BAT:
		case DOLPHIN:
		case FOX:
		case GLOW_SQUID:
		case OCELOT:
		case PANDA:
		case POLAR_BEAR:
		case RABBIT:
		case SQUID:
			return TrustOptionKey.HANDLE_OTHER_PETS;
		case BEE:
			return TrustOptionKey.HANDLE_BEES;
		case CAT:
		case PARROT:
		case WOLF:
			return TrustOptionKey.HANDLE_PETS;
		case CHICKEN:
		case COW:
		case GOAT:
		case MOOSHROOM:
		case PIG:
		case SHEEP:
			return TrustOptionKey.HANDLE_FARM_ANIMALS;
		case AXOLOTL:
			return TrustOptionKey.HANDLE_AXOLOTLS;
		case FROG:
		case TADPOLE:
			return TrustOptionKey.HANDLE_FROGS;
		case COD:
		case PUFFERFISH:
		case SALMON:
		case TROPICAL_FISH:
			return TrustOptionKey.HANDLE_FISH;
		case DONKEY:
		case LLAMA:
		case MULE:
		case TRADER_LLAMA:
			return TrustOptionKey.HANDLE_INVENTORY_ANIMALS;
		case HORSE:
		case SKELETON_HORSE:
		case STRIDER:
		case ZOMBIE_HORSE:
			return TrustOptionKey.HANDLE_VEHICLE_ANIMALS;
		case PIGLIN:
		case VILLAGER:
		case WANDERING_TRADER:
			return TrustOptionKey.HANDLE_TRADERS;
		case SNOW_GOLEM:
			return TrustOptionKey.HANDLE_SNOW_GOLEMS;
		case TURTLE:
			return TrustOptionKey.HANDLE_TURTLES;
		default:
			return null;
		}
	}

	// TODO MUST POTENTIALLY BE UPDATED EVERY VERSION
	public static boolean isFightingFriendlyOwnableAnimalType(EntityType type) {
		switch (type) {
		case AXOLOTL:
		case BEE:
		case FOX:
		case LLAMA:
		case PIGLIN:
		case SNOW_GOLEM:
		case TRADER_LLAMA:
		case WOLF:
			return true;
		case PARROT:
			return false;
		case PLAYER:
			return false;
		case UNKNOWN:
			return false;
		case AREA_EFFECT_CLOUD:
		case ARMOR_STAND:
		case ARROW:
        case ACACIA_BOAT:
        case BAMBOO_RAFT:
        case BIRCH_BOAT:
        case CHERRY_BOAT:
        case DARK_OAK_BOAT:
        case JUNGLE_BOAT:
        case MANGROVE_BOAT:
        case OAK_BOAT:
        case PALE_OAK_BOAT:
        case POPLAR_BOAT:
        case SPRUCE_BOAT:
        case ACACIA_CHEST_BOAT:
        case BAMBOO_CHEST_RAFT:
        case BIRCH_CHEST_BOAT:
        case CHERRY_CHEST_BOAT:
        case DARK_OAK_CHEST_BOAT:
        case JUNGLE_CHEST_BOAT:
        case MANGROVE_CHEST_BOAT:
        case OAK_CHEST_BOAT:
        case PALE_OAK_CHEST_BOAT:
        case POPLAR_CHEST_BOAT:
        case SPRUCE_CHEST_BOAT:
		case DRAGON_FIREBALL:
		case ITEM:
		case EGG:
		case END_CRYSTAL:
		case ENDER_PEARL:
		case EYE_OF_ENDER:
		case EVOKER_FANGS:
		case EXPERIENCE_ORB:
		case FALLING_BLOCK:
		case FIREBALL:
		case FIREWORK_ROCKET:
		case FISHING_BOBBER:
		case GLOW_ITEM_FRAME:
		case ITEM_FRAME:
		case LEASH_KNOT:
		case LIGHTNING_BOLT:
		case LLAMA_SPIT:
		case MARKER:
		case MINECART:
		case CHEST_MINECART:
		case COMMAND_BLOCK_MINECART:
		case FURNACE_MINECART:
		case HOPPER_MINECART:
		case SPAWNER_MINECART:
		case TNT_MINECART:
		case PAINTING:
		case TNT:
		case SHULKER_BULLET:
		case SMALL_FIREBALL:
		case SNOWBALL:
		case SPECTRAL_ARROW:
		case SPLASH_POTION:
		case EXPERIENCE_BOTTLE:
		case TRIDENT:
		case WITHER_SKULL:
			return false;
		case BLAZE:
		case CAVE_SPIDER:
		case CREEPER:
		case DROWNED:
		case ELDER_GUARDIAN:
		case ENDERMAN:
		case ENDERMITE:
		case ENDER_DRAGON:
		case EVOKER:
		case GHAST:
		case GIANT:
		case GUARDIAN:
		case HOGLIN:
		case HUSK:
		case ILLUSIONER:
		case IRON_GOLEM:
		case MAGMA_CUBE:
		case PHANTOM:
		case PIGLIN_BRUTE:
		case PILLAGER:
		case RAVAGER:
		case SHULKER:
		case SILVERFISH:
		case SKELETON:
		case SLIME:
		case SPIDER:
		case STRAY:
		case VEX:
		case VINDICATOR:
		case WARDEN:
		case WITCH:
		case WITHER:
		case WITHER_SKELETON:
		case ZOGLIN:
		case ZOMBIE:
		case ZOMBIE_VILLAGER:
		case ZOMBIFIED_PIGLIN:
			return false;
		case ALLAY:
		case BAT:
		case CAT:
		case CHICKEN:
		case COD:
		case COW:
		case DOLPHIN:
		case DONKEY:
		case FROG:
		case GLOW_SQUID:
		case GOAT:
		case HORSE:
		case MULE:
		case MOOSHROOM:
		case OCELOT:
		case PANDA:
		case PIG:
		case POLAR_BEAR:
		case PUFFERFISH:
		case RABBIT:
		case SALMON:
		case SHEEP:
		case SKELETON_HORSE:
		case SQUID:
		case STRIDER:
		case TADPOLE:
		case TROPICAL_FISH:
		case TURTLE:
		case VILLAGER:
		case WANDERING_TRADER:
		case ZOMBIE_HORSE:
			return false;
		}
		return false;
	}

	// TODO MUST POTENTIALLY BE UPDATED EVERY VERSION
	/**
	 * Set owner on naming
	 */
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerInteractEntity_setOwnerOnNaming(PlayerInteractEntityEvent event) {
		Player player = event.getPlayer();
		if (player.getInventory().getItemInMainHand().getType() == Material.NAME_TAG || player.getInventory().getItemInOffHand().getType() == Material.NAME_TAG) {
			Entity entity = event.getRightClicked();
			switch (entity.getType()) {
			case ALLAY:
			case AXOLOTL:
			case BAT:
			case BEE:
			case CHICKEN:
			case COD:
			case COW:
			case DOLPHIN:
			case FOX:
			case FROG:
			case GLOW_SQUID:
			case GOAT:
			case MOOSHROOM:
			case OCELOT:
			case PANDA:
			case PIG:
			case PIGLIN:
			case POLAR_BEAR:
			case PUFFERFISH:
			case RABBIT:
			case SALMON:
			case SHEEP:
			case SKELETON_HORSE:
			case SNOW_GOLEM:
			case SQUID:
			case STRIDER:
			case TADPOLE:
			case TROPICAL_FISH:
			case TURTLE:
			case VILLAGER:
			case WANDERING_TRADER:
			case ZOMBIE_HORSE:
				break;
			default:
				return;
			}
			String nameBefore = entity.getCustomName();
			SchedulerUtils.runLaterForPlayerIfStillOnline(MartijnsProtectNonBlockThingsPlugin.instance(), player, onlinePlayer -> {
				if (!entity.isDead() && entity.isValid()) {
					String nameAfter = entity.getCustomName();
					if (nameAfter != null && (nameBefore == null || !nameAfter.equals(nameBefore))) {
						StoredInformationManager.instance().setOwnableAnimalOwnerIfNotOwned(entity, PlayerIdentifier.getByPlayer(onlinePlayer), SetOwnableAnimalOwnerReason.ACQUIRE_BY_NAMING);
					}
				}
			}, 1);
		}
	}

	/**
	 * Set owner on placing vehicle
	 */
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onCustomPlayerPlaceVehicle_setOwnerOnPlacingVehicle(CustomPlayerPlaceVehicleEvent event) {
		Vehicle vehicle = event.getVehicle();
		EntityType type = vehicle.getType();
		if (type == EntityType.CHEST_MINECART || type == EntityType.FURNACE_MINECART || type == EntityType.HOPPER_MINECART || vehicle instanceof ChestBoat) {
			StoredInformationManager.instance().setOwnableAnimalOwner(vehicle, PlayerIdentifier.getByPlayer(event.getPlayer()), SetOwnableAnimalOwnerReason.ACQUIRE_BY_PLACING_VEHICLE);
		}
	}

	// TODO MUST POTENTIALLY BE UPDATED EVERY VERSION
	/**
	 * Set owner on breeding
	 */
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onCustomPlayerLetEntitiesBreed_setOwnerOnBreeding(CustomPlayerLetEntitiesBreedEvent event) {
		forAllMembers: for (LivingEntity member : new LivingEntity[] {event.getMother(), event.getFather(), event.getChild()}) {
			switch (member.getType()) {
			case AXOLOTL:
			case BEE:
			case FOX:
			case GOAT:
			case LLAMA:
			case PARROT:
			case TRADER_LLAMA:
			case WOLF:
			case CAT:
			case CHICKEN:
			case COW:
			case DONKEY:
			case FROG:
			case HORSE:
			case MULE:
			case MOOSHROOM:
			case OCELOT:
			case PANDA:
			case PIG:
			case POLAR_BEAR:
			case RABBIT:
			case SHEEP:
			case SKELETON_HORSE:
			case STRIDER:
			case TURTLE:
			case VILLAGER:
			case WANDERING_TRADER:
			case ZOMBIE_HORSE:
				break;
			default:
				continue forAllMembers;
			}
			StoredInformationManager.instance().setOwnableAnimalOwnerIfNotOwned(member, PlayerIdentifier.getByPlayer(event.getPlayer()), SetOwnableAnimalOwnerReason.ACQUIRE_BY_BREEDING);
		}
	}

	/**
	 * Set owner on taming
	 */
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onEntityTame_setOwnerOnTaming(EntityTameEvent event) {
		LivingEntity tamed = event.getEntity();
		if (!(tamed instanceof Tameable)) {
			AnimalTamer tamer = event.getOwner();
			if (tamer instanceof Player) {
				StoredInformationManager.instance().setOwnableAnimalOwnerIfNotOwned(tamed, PlayerIdentifier.getByPlayer((Player) tamer), SetOwnableAnimalOwnerReason.ACQUIRE_BY_TAMING);
			}
		}
	}

	/**
	 * Store last trader to later be able to set owner on leveling
	 */
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerTrade_storeLastTraderForLevelingOwner(PlayerTradeEvent event) {
		AbstractVillager merchant = event.getVillager();
		if (merchant instanceof Villager) {
			Villager villager = (Villager) merchant;
			PersistentDataUtils.setPlayerIdentifier(villager, StoredInformationManager.instance().villagerLastTraderPersistentDataNamespacedKey, PlayerIdentifier.getByPlayer(event.getPlayer()));
		}
	}

	/**
	 * Set owner on leveling after trade
	 */
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onVillagerAcquireTrade_setOwnerOnLeveling(VillagerAcquireTradeEvent event) {
		AbstractVillager merchant = event.getEntity();
		if (merchant instanceof Villager) {
			Villager villager = (Villager) merchant;
			new BukkitRunnable() {

				@Override
				public void run() {
					if (!villager.isDead() && villager.isValid()) {
						if (villager.getVillagerLevel() >= 2) {
							Optional<PlayerIdentifier> optionalLastTrader = PersistentDataUtils.getPlayerIdentifier(villager, StoredInformationManager.instance().villagerLastTraderPersistentDataNamespacedKey);
							if (optionalLastTrader.isPresent()) {
								StoredInformationManager.instance().setOwnableAnimalOwnerIfNotOwned(villager, optionalLastTrader.get(), SetOwnableAnimalOwnerReason.ACQUIRE_BY_LEVELING);
							}
						}
					}
				}

			}.runTaskLater(MartijnsProtectNonBlockThingsPlugin.instance(), 1);
		}
	}

	// TODO MUST POTENTIALLY BE UPDATED EVERY VERSION
	/**
	 * Set owner on spawn if trusted or from bucket
	 */
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onEntitySpawn_setOwnerOnSpawn(EntitySpawnEvent event) {
		Entity entity = event.getEntity();
		if (entity instanceof Fox) {
			UUID entityUUID = entity.getUniqueId();
			new BukkitRunnable() {

				@Override
				public void run() {
					Entity stillExistingEntity = Bukkit.getEntity(entityUUID);
					if (stillExistingEntity instanceof Fox) {
						Fox fox = (Fox) stillExistingEntity;
						AnimalTamer firstTrustedPlayer = fox.getFirstTrustedPlayer();
						if (firstTrustedPlayer instanceof OfflinePlayer) {
							PlayerIdentifier.getByOfflinePlayer((OfflinePlayer) firstTrustedPlayer, true).ifPresent(firstTrustedPlayerIdentifier -> StoredInformationManager.instance().setOwnableAnimalOwnerIfNotOwned(fox, firstTrustedPlayerIdentifier, SetOwnableAnimalOwnerReason.ACQUIRE_ON_SPAWN_DUE_TO_TRUST));
						}
						AnimalTamer secondTrustedPlayer = fox.getFirstTrustedPlayer();
						if (secondTrustedPlayer instanceof OfflinePlayer) {
							PlayerIdentifier.getByOfflinePlayer((OfflinePlayer) secondTrustedPlayer, true).ifPresent(secondTrustedPlayerIdentifier -> StoredInformationManager.instance().setOwnableAnimalOwnerIfNotOwned(fox, secondTrustedPlayerIdentifier, SetOwnableAnimalOwnerReason.ACQUIRE_ON_SPAWN_DUE_TO_TRUST));
						}
					}
				}

			}.runTaskLater(MartijnsProtectNonBlockThingsPlugin.instance(), 1);
		} else if (event instanceof CreatureSpawnEvent) {
			CreatureSpawnEvent creatureEvent = (CreatureSpawnEvent) event;
			SpawnReason reason = creatureEvent.getSpawnReason();
			if (reason.equals(SpawnReason.BUILD_SNOWMAN) || entity instanceof Snowman) {
				Optional<Player> optionalClosestPlayer = WorldUtils.getClosestPlayer(event.getLocation());
				if (optionalClosestPlayer.isPresent()) {
					SchedulerUtils.runLaterForPlayerIfStillOnline(MartijnsProtectNonBlockThingsPlugin.instance(), optionalClosestPlayer.get(), onlinePlayer -> {
						if (!entity.isDead() && entity.isValid()) {
							StoredInformationManager.instance().setOwnableAnimalOwnerIfNotOwned(entity, PlayerIdentifier.getByPlayer(onlinePlayer), SetOwnableAnimalOwnerReason.ACQUIRE_ON_BUILD);
						}
					}, 1);
				}
			} else if (entity instanceof Axolotl) {
				if (ownAxolotlOnBucketEmpty) {
					Optional<Player> optionalClosestPlayer = WorldUtils.getClosestPlayer(event.getLocation(), closePlayer -> {
						if (closePlayer.getLocation().distance(event.getLocation()) >= 10) {
							return false;
						}
						for (ItemStack itemInHand : new ItemStack[] {closePlayer.getInventory().getItemInMainHand(), closePlayer.getInventory().getItemInOffHand()}) {
							if (itemInHand.getType() == Material.BUCKET || itemInHand.getType() == Material.WATER_BUCKET || itemInHand.getType() == Material.AXOLOTL_BUCKET) {
								return true;
							}
						}
						return false;
					});
					if (optionalClosestPlayer.isPresent()) {
						SchedulerUtils.runLaterForPlayerIfStillOnline(MartijnsProtectNonBlockThingsPlugin.instance(), optionalClosestPlayer.get(), onlinePlayer -> {
							if (!entity.isDead() && entity.isValid()) {
								StoredInformationManager.instance().setOwnableAnimalOwnerIfNotOwned(entity, PlayerIdentifier.getByPlayer(onlinePlayer), SetOwnableAnimalOwnerReason.ACQUIRE_ON_SPAWN_FROM_BUCKET);
							}
						}, 1);
					}
				}
			} else if (entity instanceof Fish) {
				if (ownFishOnBucketEmpty) {
					Optional<Player> optionalClosestPlayer = WorldUtils.getClosestPlayer(event.getLocation(), closePlayer -> {
						if (closePlayer.getLocation().distance(event.getLocation()) >= 10) {
							return false;
						}
						for (ItemStack itemInHand : new ItemStack[] {closePlayer.getInventory().getItemInMainHand(), closePlayer.getInventory().getItemInOffHand()}) {
							if (itemInHand.getType() == Material.BUCKET || itemInHand.getType() == Material.WATER_BUCKET || itemInHand.getType() == Material.COD_BUCKET || itemInHand.getType() == Material.PUFFERFISH_BUCKET || itemInHand.getType() == Material.SALMON_BUCKET || itemInHand.getType() == Material.TROPICAL_FISH_BUCKET) {
								return true;
							}
						}
						return false;
					});
					if (optionalClosestPlayer.isPresent()) {
						SchedulerUtils.runLaterForPlayerIfStillOnline(MartijnsProtectNonBlockThingsPlugin.instance(), optionalClosestPlayer.get(), onlinePlayer -> {
							if (!entity.isDead() && entity.isValid()) {
								StoredInformationManager.instance().setOwnableAnimalOwnerIfNotOwned(entity, PlayerIdentifier.getByPlayer(onlinePlayer), SetOwnableAnimalOwnerReason.ACQUIRE_ON_SPAWN_FROM_BUCKET);
							}
						}, 1);
					}
				}
			}
		}
	}

	// TODO MUST POTENTIALLY BE UPDATED EVERY VERSION
	/**
	 * Set owner on entering love mode
	 */
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onEntityEnterLoveMode_setOwnerOnEnteringLoveMode(EntityEnterLoveModeEvent event) {
		Animals entity = event.getEntity();
		switch (entity.getType()) {
		case AXOLOTL:
		case BEE:
		case FOX:
		case GOAT:
		case LLAMA:
		case PARROT:
		case TRADER_LLAMA:
		case WOLF:
		case CAT:
		case CHICKEN:
		case COW:
		case DONKEY:
		case FROG:
		case HORSE:
		case MULE:
		case MOOSHROOM:
		case OCELOT:
		case PANDA:
		case PIG:
		case POLAR_BEAR:
		case RABBIT:
		case SHEEP:
		case SKELETON_HORSE:
		case STRIDER:
		case TURTLE:
		case VILLAGER:
		case WANDERING_TRADER:
		case ZOMBIE_HORSE:
			break;
		default:
			return;
		}
		HumanEntity humanEntity = event.getHumanEntity();
		if (humanEntity == null) {
			return;
		}
		try {
			StoredInformationManager.instance().setOwnableAnimalOwnerIfNotOwned(entity, PlayerIdentifier.getByHumanEntity(humanEntity), SetOwnableAnimalOwnerReason.ACQUIRE_BY_TRIGGERING_LOVE_MODE);
		} catch (@SuppressWarnings("unused") HumanEntityIsNotPlayerException e) {}
	}

	// TODO MUST POTENTIALLY BE UPDATED EVERY VERSION
	/**
	 * Set owner on leashing
	 */
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerLeashEntityEvent_setOwnerOnLeashing(PlayerLeashEntityEvent event) {
		Entity entity = event.getEntity();
		Player player = event.getPlayer();
		EntityType type = entity.getType();
		if (type == EntityType.AXOLOTL) {
			player.sendMessage(ChatColor.DARK_GRAY + "An axolotl will become protected if you feed it tropical fish, name it or catch it.");
			return;
		}
		if (type == EntityType.FOX) {
			player.sendMessage(ChatColor.DARK_GRAY + "A fox will become protected if you feed it sweet berries or name it.");
			return;
		}
		if (type == EntityType.OCELOT) {
			player.sendMessage(ChatColor.DARK_GRAY + "An ocelot will become protected if you feed it raw cod or raw salmon and it goes into love mode, or when you name it.");
			return;
		}
		if (type == EntityType.PANDA) {
			player.sendMessage(ChatColor.DARK_GRAY + "A panda will become protected if you feed it bamboo and it goes into love mode, or when you name it.");
			return;
		}
		if (type == EntityType.SQUID || type == EntityType.GLOW_SQUID) {
			player.sendMessage(ChatColor.DARK_GRAY + "A squid will become protected if you name it.");
			return;
		}
		if (type == EntityType.VILLAGER) {
			player.sendMessage(ChatColor.DARK_GRAY + "A villager will become protected if you let it level up or name it.");
			return;
		}
		switch (type) {
		case ALLAY:
		case DOLPHIN:
		case FROG:
		case POLAR_BEAR:
		case SKELETON_HORSE:
		case ZOMBIE_HORSE:
			break;
		default:
			return;
		}
		StoredInformationManager.instance().setOwnableAnimalOwnerIfNotOwned(entity, PlayerIdentifier.getByPlayer(player), SetOwnableAnimalOwnerReason.ACQUIRE_BY_LEASHING);
	}

	// TODO MUST POTENTIALLY BE UPDATED EVERY VERSION
	/**
	 * Set owner on riding
	 */
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onVehicleEnter_setOwnerOnRiding(VehicleEnterEvent event) {
		Entity rider = event.getEntered();
		if (rider instanceof Player) {
			Vehicle vehicle = event.getVehicle();
            if (!(vehicle instanceof ChestBoat)) {
                switch (vehicle.getType()) {
                    case SKELETON_HORSE:
                    case ZOMBIE_HORSE:
                        break;
                    default:
                        return;
                }
            }
			StoredInformationManager.instance().setOwnableAnimalOwnerIfNotOwned(vehicle, PlayerIdentifier.getByPlayer((Player) rider), SetOwnableAnimalOwnerReason.ACQUIRE_BY_RIDING);
		}
	}

	/**
	 * Cancel leashing of animals if necessary
	 */
	@EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
	public void onPlayerLeashEntityEvent_cancelLeashingOfAnimals(PlayerLeashEntityEvent event) {
		Entity entity = event.getEntity();
		Player player = event.getPlayer();
		if (StoredInformationManager.instance().isOwnedOwnableAnimal(entity)) {
			if (!canLeash(player, entity)) {
				// Cancel if the player is not allowed to leash the entity
				event.setCancelled(true);
				StoredInformationManager.instance().getOwnableAnimalOwner(entity).ifPresent(owner -> Locale.sendAttemptInteractEntityOfOtherPlayer(player, entity, owner));
				return;
			}
		}
	}

	/**
	 * Cancel damage done by animals to players
	 */
	@EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
	public void onEntityDamageByEntity_cancelDamageByAnimalsToPlayers(EntityDamageByEntityEvent event) {
		Entity damaged = event.getEntity();
		if (damaged instanceof Player) {
			Player damagedPlayer = (Player) damaged;
			Entity damager = event.getDamager();
			if (!StoredInformationManager.instance().isOwnedOwnableAnimal(damaged)) {
				return;
			}
			if (!canPlayerBeDamagedBy(damagedPlayer, damager)) {
				// Cancel if the player can not be damaged by the entity
				event.setCancelled(true);
				return;
			}
		}
	}

	/**
	 * Cancel player interactions with animals
	 */
	@EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
	public void onPlayerInteractEntity_cancelPlayerInteractionsWithAnimals(PlayerInteractEntityEvent event) {
		Entity entity = event.getRightClicked();
		if (!StoredInformationManager.instance().isOwnedOwnableAnimal(entity)) {
			return;
		}
		Player player = event.getPlayer();
		ItemStack itemUsed = player.getInventory().getItem(event.getHand());
		if (!canArbitrarilyInteract(player, entity, itemUsed)) {
			// Cancel if the player is not allowed to interact with the entity
			event.setCancelled(true);
			StoredInformationManager.instance().getOwnableAnimalOwner(entity).ifPresent(owner -> Locale.sendAttemptInteractEntityOfOtherPlayer(player, entity, owner));
			return;
		}
	}

	/**
	 * Cancel animals being caught with a fishing rod
	 */
	@EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
	public void onPlayerFish_cancelCatchAnimals(PlayerFishEvent event) {
		Entity caught = event.getCaught();
		if (caught == null) {
			return;
		}
		if (!StoredInformationManager.instance().isOwnedOwnableAnimal(caught)) {
			return;
		}
		if (!canCatchWithFishingRod(event.getPlayer(), caught) ) {
			// Cancel if the player is not allowed to catch the entity with a fishing rod
			event.setCancelled(true);
			StoredInformationManager.instance().getOwnableAnimalOwner(caught).ifPresent(owner -> Locale.sendAttemptDamageEntityOfOtherPlayer(event.getPlayer(), caught, owner));
			return;
		}
	}

	/**
	 * Cancel opening animal inventories
	 */
	@EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
	public void onInventoryOpen_cancelOpeningAnimalInventories(InventoryOpenEvent event) {
		if (!(event.getPlayer() instanceof Player)) {
			return;
		}
		Inventory inventory = event.getInventory();
		InventoryHolder holder = inventory.getHolder();
		if (holder instanceof Entity) {
			Entity entity = (Entity) holder;
			if (!StoredInformationManager.instance().isOwnedOwnableAnimal(entity)) {
				return;
			}
			if (!canOpenInventoryOn((Player) event.getPlayer(), entity, inventory) ) {
				// Cancel if the player is not allowed to open the entity's inventory
				event.setCancelled(true);
				StoredInformationManager.instance().getOwnableAnimalOwner(entity).ifPresent(owner -> Locale.sendAttemptInteractEntityOfOtherPlayer((Player) event.getPlayer(), entity, owner));
				return;
			}
		}
	}

	/**
	 * Cancel vehicles being destroyed
	 */
	@EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
	public void onVehicleDestroy_cancelBeingDestroyed(VehicleDestroyEvent event) {
		Vehicle damaged = event.getVehicle();
		if (!StoredInformationManager.instance().isOwnedOwnableAnimal(damaged)) {
			return;
		}
		PlayerIdentifier owner = StoredInformationManager.instance().getOwnableAnimalOwner(damaged).get();
		Entity attacker = event.getAttacker();
		if (attacker == null || !(attacker instanceof Player)) {
			// Cancel if the cause is not a player
			// Disabled logging due to lag from even checking whether to log logMessagePreventDuplicatesNope("Protected a " + Locale.getEntityDescription(damaged) + " owned by " + owner.getNameOrUUIDString(false) + " at " + damaged.getLocation() + " from being destroyed " + (attacker == null ? "by a non-entity cause" : "by a " + attacker.getType()), "VEHICLE_DESTROY_CANCEL", damaged.getUniqueId(), (attacker == null ? 0 : attacker.getUniqueId()));
			event.setCancelled(true);
			return;
		}
		Player attackerPlayer = (Player) attacker;
		if (!canDestroyVehicle(attackerPlayer, damaged)) {
			// Disabled logging due to lag from even checking whether to log logMessagePreventDuplicatesNope("Protected a " + Locale.getEntityDescription(damaged) + " owned by " + owner.getNameOrUUIDString(false) + " at " + damaged.getLocation() + " from being destroyed by a player without permission " + ((Player) attacker).getName(), "VEHICLE_DESTROY_BY_OTHER_PLAYER_CANCEL", damaged.getUniqueId(), attacker.getUniqueId());
			// Cancel if the player is not allowed to destroy the vehicle
			event.setCancelled(true);
			Locale.sendAttemptBreakEntityOfOtherPlayer(attackerPlayer, damaged, owner);
			return;
		}
	}

	/**
	 * Cancel vehicles being damaged
	 */
	@EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
	public void onVehicleDamage_cancelBeingDamaged(VehicleDamageEvent event) {
		Vehicle damaged = event.getVehicle();
		if (!StoredInformationManager.instance().isOwnedOwnableAnimal(damaged)) {
			return;
		}
		PlayerIdentifier owner = StoredInformationManager.instance().getOwnableAnimalOwner(damaged).get();
		Entity attacker = event.getAttacker();
		if (attacker == null || !(attacker instanceof Player)) {
			// Cancel if the cause is not a player
			// Disabled logging due to lag from even checking whether to log logMessagePreventDuplicatesNope("Protected a " + Locale.getEntityDescription(damaged) + " owned by " + owner.getNameOrUUIDString(false) + " at " + damaged.getLocation() + " from being damaged " + (attacker == null ? "by a non-entity cause" : "by a " + attacker.getType()), "VEHICLE_DAMAGE_CANCEL", damaged.getUniqueId(), (attacker == null ? 0 : attacker.getUniqueId()));
			event.setCancelled(true);
			return;
		}
		Player attackerPlayer = (Player) attacker;
		if (!canDamageVehicle(attackerPlayer, damaged)) {
			// Disabled logging due to lag from even checking whether to log logMessagePreventDuplicatesNope("Protected a " + Locale.getEntityDescription(damaged) + " owned by " + owner.getNameOrUUIDString(false) + " at " + damaged.getLocation() + " from being damaged by a player wihout permission " + ((Player) attacker).getName(), "VEHICLE_DAMAGE_BY_OTHER_PLAYER_CANCEL", damaged.getUniqueId(), attacker.getUniqueId());
			// Cancel if the player is not allowed to destroy the vehicle
			event.setCancelled(true);
			Locale.sendAttemptDamageEntityOfOtherPlayer(attackerPlayer, damaged, owner);
			return;
		}
	}

	/**
	 * Cancel animals being set on fire
	 */
	@EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
	public void onEntityCombust_cancelSettingAnimalsOnFire(EntityCombustEvent event) {
		Entity entity = event.getEntity();
		if (!StoredInformationManager.instance().isOwnedOwnableAnimal(entity)) {
			return;
		}
		// Disabled logging due to lag from even checking whether to log PlayerIdentifier owner = StoredInformationManager.instance().getOwnableAnimalOwner(entity).get();
		for (Player player : entity.getWorld().getPlayers()) {
			if (!canCombust(player, entity) ) {
				if (player.getLocation().distance(entity.getLocation()) < 50) {
					// Cancel if there is another player nearby that does not have permission to combust the entity
					// Disabled logging due to lag from even checking whether to log logMessagePreventDuplicatesNope("Protected a " + Locale.getEntityDescription(entity) + " owned by " + owner.getNameOrUUIDString(false) + " at " + entity.getLocation() + " from being set on fire because another player (" + player.getName() + ") is nearby (at distance " + player.getLocation().distance(entity.getLocation()) + ")", "ENTITY_COMBUST_CANCEL", entity.getUniqueId());
					event.setCancelled(true);
					return;
				}
			}
		}
	}

	/**
	 * Cancel animals entering vehicles
	 */
	@EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
	public void onVehicleEnter_cancelAnimalsEnteringVehicles(VehicleEnterEvent event) {
		Entity entity = event.getEntered();
		if (!StoredInformationManager.instance().isOwnedOwnableAnimal(entity)) {
			return;
		}
		// Disabled logging due to lag from even checking whether to log PlayerIdentifier owner = StoredInformationManager.instance().getOwnableAnimalOwner(entity).get();
		Optional<Player> optionalClosestPlayer = EntityUtils.getClosestPlayer(entity);
		if (optionalClosestPlayer.isEmpty()) {
			// Cancel if there is no player in the same world
			// Disabled logging due to lag from even checking whether to log logMessagePreventDuplicatesNope("Protected a " + Locale.getEntityDescription(entity) + ", without a player in the same world, owned by " + owner.getNameOrUUIDString(false) + " at " + entity.getLocation() + " from entering a vehicle of type " + event.getVehicle().getType(), "ENTER_VEHICLE_WHILE_NO_PLAYER_IN_SAME_WORLD_CANCEL", entity.getUniqueId(), event.getVehicle().getUniqueId());
			event.setCancelled(true);
			return;
		}
		Player closestPlayer = optionalClosestPlayer.get();
		if (!canLetEnterVehicles(closestPlayer, entity)) {
			// Cancel if the closest player is not allowed to let the entity enter vehicles
			// Disabled logging due to lag from even checking whether to log logMessagePreventDuplicatesNope("Protected a " + Locale.getEntityDescription(entity) + ", with another player (" + closestPlayer.getName() + ") closer than a player with permission (owner: " + owner.getNameOrUUIDString(false) + ") at " + entity.getLocation() + " from entering a vehicle of type " + event.getVehicle().getType(), "ENTER_VEHICLE_WHILE_ANOTHER_PLAYER_IS_CLOSER_CANCEL", entity.getUniqueId(), event.getVehicle().getUniqueId());
			event.setCancelled(true);
			return;
		}
		if (closestPlayer.getLocation().distance(entity.getLocation()) >= 30) {
			// Cancel if the closest player is too far away
			// Disabled logging due to lag from even checking whether to log logMessagePreventDuplicatesNope("Protected a " + Locale.getEntityDescription(entity) + " that is too far (" + closestPlayer.getLocation().distance(entity.getLocation()) + ") from a player with permission (owner: " + owner.getNameOrUUIDString(false) + ") at " + entity.getLocation() + " from entering a vehicle of type " + event.getVehicle().getType(), "ENTER_VEHICLE_WHILE_OWNER_IS_TOO_FAR_AWAY", entity.getUniqueId(), event.getVehicle().getUniqueId());
			event.setCancelled(true);
			return;
		}
	}

	/**
	 * Cancel animals exiting vehicles
	 */
	@EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
	public void onVehicleExit_cancelAnimalsExitingVehicles(VehicleExitEvent event) {
		Entity entity = event.getExited();
		if (!StoredInformationManager.instance().isOwnedOwnableAnimal(entity)) {
			return;
		}
		// Disabled logging due to lag from even checking whether to log PlayerIdentifier owner = StoredInformationManager.instance().getOwnableAnimalOwner(entity).get();
		Optional<Player> optionalClosestPlayer = EntityUtils.getClosestPlayer(entity);
		if (optionalClosestPlayer.isEmpty()) {
			// Cancel if there is no player in the same world
			// Disabled logging due to lag from even checking whether to log logMessagePreventDuplicatesNope("Protected a " + Locale.getEntityDescription(entity) + ", without a player in the same world, owned by " + owner.getNameOrUUIDString(false) + " at " + entity.getLocation() + " from exiting a vehicle of type " + event.getVehicle().getType(), "EXIT_VEHICLE_WHILE_NO_PLAYER_IN_SAME_WORLD_CANCEL", entity.getUniqueId(), event.getVehicle().getUniqueId());
			event.setCancelled(true);
			return;
		}
		Player closestPlayer = optionalClosestPlayer.get();
		if (!canLetExitVehicles(closestPlayer, entity)) {
			// Cancel if the closest player is not allowed to let the entity exit vehicles
			// Disabled logging due to lag from even checking whether to log logMessagePreventDuplicatesNope("Protected a " + Locale.getEntityDescription(entity) + ", with another player (" + closestPlayer.getName() + ") closer than player with permission (owner: " + owner.getNameOrUUIDString(false) + ") at " + entity.getLocation() + " from exiting a vehicle of type " + event.getVehicle().getType(), "EXIT_VEHICLE_WHILE_ANOTHER_PLAYER_IS_CLOSER_CANCEL", entity.getUniqueId(), event.getVehicle().getUniqueId());
			event.setCancelled(true);
			return;
		}
		if (closestPlayer.getLocation().distance(entity.getLocation()) >= 30) {
			// Cancel if the closest player is too far away
			// Disabled logging due to lag from even checking whether to log logMessagePreventDuplicatesNope("Protected a " + Locale.getEntityDescription(entity) + " that is too far (" + closestPlayer.getLocation().distance(entity.getLocation()) + ") from a player with permission (owner: " + owner.getNameOrUUIDString(false) + ") at " + entity.getLocation() + " from exiting a vehicle of type " + event.getVehicle().getType(), "EXIT_VEHICLE_WHILE_OWNER_IS_TOO_FAR_AWAY", entity.getUniqueId(), event.getVehicle().getUniqueId());
			event.setCancelled(true);
			return;
		}
	}

	/**
	 * Cancel lightning striking animals (which potentially transforms them without causing damage - so could be abused by players without permissions by striking lightning nearby)
	 */
	@EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
	public void onEntityZap(EntityZapEvent event) {
		@NotNull Entity entity = event.getEntity();

		// Quick check here to see if it's a villager (even if unowned) and leveled, then we don't want it to be witchified (maybe it's old from before protections)
		if (entity instanceof Villager villager) {
			if (villager.getVillagerLevel() >= 2) {
				event.setCancelled(true);
				return;
			}
		}

		if (!StoredInformationManager.instance().isOwnedOwnableAnimal(entity)) {
			return;
		}
		// Disabled logging due to lag from even checking whether to log Optional<Player> optionalClosestPlayer = EntityUtils.getClosestPlayer(entity);
		// Disabled logging due to lag from even checking whether to log PlayerIdentifier owner = StoredInformationManager.instance().getOwnableAnimalOwner(entity).get();
//		Optional<Player> optionalClosestPlayer = EntityUtils.getClosestPlayer(entity);
//		PlayerIdentifier owner = StoredInformationManager.instance().getOwnableAnimalOwner(entity).get();
		// Disabled logging due to lag from even checking whether to log @NotNull String atFromLightningString = " at " + entity.getLocation() + " from being zapped by lightning";
		// Disabled logging due to lag from even checking whether to log @NotNull String ownedByAtFromLightningString = " owned by " + owner.getNameOrUUIDString(false) + atFromLightningString;
		// Disabled logging due to lag from even checking whether to log logMessagePreventDuplicatesNope("Protected a " + Locale.getEntityDescription(entity) + ownedByAtFromLightningString, "ZAP_CANCEL", entity.getUniqueId(), optionalClosestPlayer.map(Player::getUniqueId).orElse(null));
		event.setCancelled(true);
	}

	/**
	 * Cancel animals transforming
	 */
	@EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
	public void onEntityTransform(EntityTransformEvent event) {
		@NotNull Entity entity = event.getEntity();
		@NotNull TransformReason reason = event.getTransformReason();

		// Quick check here to see if it's a villager (even if unowned) and leveled, then we don't want it to be witchified (maybe it's old from before protections)
		if (reason == TransformReason.LIGHTNING && entity instanceof Villager villager) {
			if (villager.getVillagerLevel() >= 2) {
				event.setCancelled(true);
				return;
			}
		}

		if (!StoredInformationManager.instance().isOwnedOwnableAnimal(entity)) {
			return;
		}
		// Curing a zombie villager into a villager is allowed
		if (reason == TransformReason.CURED) {
			return;
		}
		PlayerIdentifier owner = StoredInformationManager.instance().getOwnableAnimalOwner(entity).get();
		// Disabled logging due to lag from even checking whether to log @NotNull String fromTransformationOfTypeString = " from transformation of type " + reason;
		// Disabled logging due to lag from even checking whether to log @NotNull String atFromTransformationString = " at " + entity.getLocation() + fromTransformationOfTypeString;
		// Disabled logging due to lag from even checking whether to log @NotNull String ownedByAtFromTransformationString = " owned by " + owner.getNameOrUUIDString(false) + atFromTransformationString;
		// A tadpole growing up is allowed, and a mooshroom being sheared is allowed, but we make sure to transfer the ownership to the new entity
		if (reason == TransformReason.METAMORPHOSIS || reason == TransformReason.SHEARED) {
			for (Entity transformedEntity : event.getTransformedEntities()) {
				if (isOwnableAnimalType(transformedEntity.getType())) {
					StoredInformationManager.instance().setOwnableAnimalOwner(transformedEntity, owner, reason == TransformReason.METAMORPHOSIS ? SetOwnableAnimalOwnerReason.TRANSFER_ON_METAMORPHOSIS : SetOwnableAnimalOwnerReason.TRANSFER_ON_SHEARING);
				}
			}
			return;
		}
		// Other transformations are not allowed
		// Disabled logging due to lag from even checking whether to log logMessagePreventDuplicatesNope("Protected a " + Locale.getEntityDescription(entity) + ownedByAtFromTransformationString, "TRANSFORMATION_CANCEL_DUE_TO_REASON", entity.getUniqueId(), reason);
		event.setCancelled(true);
	}

	/**
	 * Cancel damage done to animals by players or other causes
	 */
	@EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
	public void onEntityDamage_cancelDamageDoneToAnimals(EntityDamageEvent event) {
		@NotNull Entity damaged = event.getEntity();
		if (!StoredInformationManager.instance().isOwnedOwnableAnimal(damaged)) {
			return;
		}
		boolean canIgnoreDistanceToClosestPlayer = false;
		Optional<Player> optionalClosestPlayer = EntityUtils.getClosestPlayer(damaged);
		@NotNull Optional<Entity> optionalDamager = Optional.empty();
		if (event instanceof EntityDamageByEntityEvent) {
			optionalDamager = Optional.of(((EntityDamageByEntityEvent) event).getDamager());
		}
		@Nullable UUID damagerUUID = optionalDamager.map(Entity::getUniqueId).orElse(null);
		PlayerIdentifier owner = StoredInformationManager.instance().getOwnableAnimalOwner(damaged).get();
		final @NotNull Optional<Entity> finalOptionalDamager = optionalDamager;
		@NotNull Supplier<@NotNull String> ownedByAtFromDamageString = () -> {
			@NotNull String inflictedByString = finalOptionalDamager.map(damager -> " inflicted by " + damager.getType().name()).orElse("");
			@NotNull String fromDamageOfTypeString = " from damage of type " + event.getCause() + inflictedByString;
			@NotNull String atFromDamageString = " at " + damaged.getLocation() + fromDamageOfTypeString;
			return " owned by " + owner.getNameOrUUIDString(false) + atFromDamageString;
		};
		if (event.getCause() == DamageCause.CRAMMING) {
			// Cancel the event if the cause of damage is entity cramming if and only if the entity is tamed
			if (damaged instanceof Tameable tameable) {
				if (tameable.isTamed()) {
					event.setCancelled(true);
					return;
				}
			}
			logMessagePreventDuplicates(() -> "Not protecting a " + Locale.getEntityDescription(damaged) + ownedByAtFromDamageString.get() + " because this damage is never cancelled for non-tameable entities, the closest-by player is " + optionalClosestPlayer.map(closestPlayer -> closestPlayer.getName() + " at " + closestPlayer.getLocation() + " (distance: " + closestPlayer.getLocation().distance(damaged.getLocation()) + ")").orElse("<no-one>"), "DAMAGE_NOT_CANCELLED_DUE_TO_CAUSE", damaged.getUniqueId(), event.getCause(), damagerUUID, optionalClosestPlayer.map(Player::getUniqueId).orElse(null));
			return;
		}
		if (event.getCause() == DamageCause.CRAMMING || event.getCause() == DamageCause.VOID) {
			// Never cancel the event if the cause of damage is falling into the void
			logMessagePreventDuplicates(() -> "Not protecting a " + Locale.getEntityDescription(damaged) + ownedByAtFromDamageString.get() + " because this damage is never cancelled, the closest-by player is " + optionalClosestPlayer.map(closestPlayer -> closestPlayer.getName() + " at " + closestPlayer.getLocation() + " (distance: " + closestPlayer.getLocation().distance(damaged.getLocation()) + ")").orElse("<no-one>"), "DAMAGE_NOT_CANCELLED_DUE_TO_CAUSE", damaged.getUniqueId(), event.getCause(), damagerUUID, optionalClosestPlayer.map(Player::getUniqueId).orElse(null));
			return;
		}
		if (event.getCause() == DamageCause.ENTITY_SWEEP_ATTACK || event.getCause() == DamageCause.LIGHTNING || event.getCause() == DamageCause.THORNS || event.getCause() == DamageCause.SUFFOCATION || event.getCause() == DamageCause.CUSTOM) {
			// Cancel if the cause of damage is sweep attack, lightning or thorns - or custom (added custom after  __Dragonfly__'s bees kept dying of weird damage of cause CUSTOM)
			if (event.getCause() != DamageCause.SUFFOCATION && !(event.getCause() == DamageCause.CUSTOM && damaged.getType() == EntityType.BEE)) {
				// Disabled logging due to lag from even checking whether to log logMessagePreventDuplicatesNope("Protected a " + Locale.getEntityDescription(damaged) + ownedByAtFromDamageString, "DAMAGE_CANCEL_DUE_TO_CAUSE", damaged.getUniqueId(), event.getCause(), damagerUUID);
			}
			event.setCancelled(true);
			return;
		}
		if (event.getCause() == DamageCause.DRYOUT) {
			// Cancel any dryout to entities that are within a block of water
			Location location = damaged.getLocation();
			org.sucraft.common.block.BlockCoordinates blockCoordinates = org.sucraft.common.location.LocationCoordinates.Companion.getCoordinates(location).getBlockCoordinates();
			for (int dx = -1; dx <= 1; dx++) {
				for (int dy = -1; dy <= 1; dy++) {
					for (int dz = -1; dz <= 1; dz++) {
						org.sucraft.common.block.BlockCoordinates relativeBlockCoordinates = blockCoordinates.getRelative(dx, dy, dz);
						Block relativeBlock = relativeBlockCoordinates.getBlockIfChunkIsLoaded();
						if (relativeBlock == null) {
							// If a relative block is not loaded we cancel the damage because we don't know if there is water there
							event.setCancelled(true);
							return;
						}
						boolean isWater = false;
						Material relativeBlockType = relativeBlock.getType();
						switch (relativeBlockType) {
						case WATER:
						case WATER_CAULDRON:
						case BUBBLE_COLUMN:
						case KELP:
						case SEAGRASS:
						case TALL_SEAGRASS:
						case ICE:
						case FROSTED_ICE: {
							isWater = true;
							break;
						}
						default: {
							BlockData relativeBlockData = relativeBlock.getBlockData();
							if (relativeBlockData instanceof Waterlogged waterlogged) {
								if (waterlogged.isWaterlogged()) {
									isWater = true;
								}
							}
							break;
						}
						}
						if (isWater) {
							event.setCancelled(true);
							return;
						}
					}
				}
			}
		}
		if (event instanceof EntityDamageByEntityEvent) {
			Entity damager = ((EntityDamageByEntityEvent) event).getDamager();
			Player damagerPlayer = null;
			if (damager instanceof Player) {
				damagerPlayer = (Player) damager;
			} else if (damager instanceof Projectile) {
				ProjectileSource projectileSource = ((Projectile) damager).getShooter();
				if (projectileSource instanceof Player) {
					damagerPlayer = (Player) projectileSource;
				} else if (projectileSource instanceof BlockProjectileSource) {
					// Cancel if the damage was done by a projectile fired by a block
					// Disabled logging due to lag from even checking whether to log logMessagePreventDuplicatesNope("Protected a " + Locale.getEntityDescription(damaged) + " owned by " + owner.getNameOrUUIDString(false) + " at " + damaged.getLocation() + " from damage from a projectile fired from a block", "DAMAGE_FROM_BLOCK_PROJECTILE_CANCEL", damaged.getUniqueId(), damager.getUniqueId());
					event.setCancelled(true);
					return;
				}
			} else {
				// Entities renamed with a '☠' or '💀' have the rights of the last renamer while they are online, and don't have to be close to a player
				String damagerCustomName = damager.getCustomName();
				if (damagerCustomName != null && (damagerCustomName.contains("☠") || damagerCustomName.contains("💀"))) {
					Player lastRenamerPlayer = StoredInformationManager.instance().getLastRenamer(damager).flatMap(PlayerIdentifier::getOptionalPlayer).orElse(null);
					if (lastRenamerPlayer != null) {
						damagerPlayer = lastRenamerPlayer;
						canIgnoreDistanceToClosestPlayer |= damagerPlayer != null;
					}
				}
			}
			if (damagerPlayer != null && !canDamageDirectly(damagerPlayer, damaged)) {
				// Cancel if the damage was done by a player without permission (or a projectile shot by a player without permission)
				// Disabled logging due to lag from even checking whether to log logMessagePreventDuplicatesNope("Protected a " + Locale.getEntityDescription(damaged) + " owned by " + owner.getNameOrUUIDString(false) + " at " + damaged.getLocation() + " from damage done by a player without permission (" + damagerPlayer.getName() + ")", "DAMAGE_FROM_ANOTHER_PLAYER_CANCEL", damaged.getUniqueId(), damagerPlayer.getUniqueId());
				Locale.sendAttemptDamageEntityOfOtherPlayer(damagerPlayer, damaged, owner);
				event.setCancelled(true);
				return;
			} else if (damagerPlayer == null) {
				if (!isFightingFriendlyOwnableAnimalType(damaged.getType())) {
					// Cancel if the damage was done by another entity but this entity (or a projectile shot by another entity) is a non-fighting type
					// Disabled logging due to lag from even checking whether to log logMessagePreventDuplicatesNope("Protected a " + Locale.getEntityDescription(damaged) + " owned by " + owner.getNameOrUUIDString(false) + " at " + damaged.getLocation() + " from damage done by another entity (of type " + damager.getType() + (damager instanceof Projectile ? " from " + Optional.ofNullable(((Projectile) damager).getShooter()).map(shooter -> shooter.getClass().getSimpleName()).orElse("<no shooter known>") : "") + ")", "DAMAGE_BY_ANOTHER_ENTITY_CANCEL", damaged.getUniqueId(), damager.getUniqueId());
					event.setCancelled(true);
					return;
				}
			}
		}
		if (damaged instanceof Sittable) {
			if (((Sittable) damaged).isSitting()) {
				// Cancel if sitting
				// Disabled logging due to lag from even checking whether to log logMessagePreventDuplicatesNope("Protected a sitting " + Locale.getEntityDescription(damaged) + ownedByAtFromDamageString, "DAMAGE_CANCEL_WHILE_SITTING", damaged.getUniqueId(), event.getCause(), damagerUUID);
				event.setCancelled(true);
				return;
			}
		}
		if (damaged instanceof LivingEntity) {
			LivingEntity damagedLivingEntity = (LivingEntity) damaged;
			if (damagedLivingEntity.isLeashed() && (!(damagedLivingEntity.getLeashHolder() instanceof Player) || !isFightingFriendlyOwnableAnimalType(damaged.getType()))) {
				// Cancel if leashed and the leash holder is a player and the animal is a fighting friendly type
				// Disabled logging due to lag from even checking whether to log logMessagePreventDuplicatesNope("Protected a leashed " + Locale.getEntityDescription(damaged) + ownedByAtFromDamageString, "DAMAGE_CANCEL_WHILE_LEASHED", damaged.getUniqueId(), event.getCause(), damagerUUID);
				event.setCancelled(true);
				return;
			}
		}
		if (damaged.isInsideVehicle()) {
			// Cancel if inside of a vehicle
			// Disabled logging due to lag from even checking whether to log logMessagePreventDuplicatesNope("Protected a " + Locale.getEntityDescription(damaged) + " that is inside a vehicle and" + ownedByAtFromDamageString, "DAMAGE_CANCEL_WHILE_IN_VEHICLE", damaged.getUniqueId(), event.getCause(), damagerUUID);
			event.setCancelled(true);
			return;
		}
		/*Player onlineOwner = owner.getOptionalPlayer().orElse(null);
		if (onlineOwner == null) {
			// Cancel if the owner is offline
			logMessagePreventDuplicates("Protected a " + Locale.getEntityDescription(damaged) + " owned by " + owner.getNameOrUUIDString(false) + " (who is offline)" + atFromDamageString, "DAMAGE_CANCEL_WHILE_OWNER_OFFLINE", damaged.getUniqueId(), event.getCause(), damagerUUID);
			event.setCancelled(true);
			return;
		}*/
		if (damaged instanceof Vehicle) {
			boolean containsNonOwnerPassenger = false;
			boolean containsOwnerAsPassenger = false;
			for (Entity passenger : damaged.getPassengers()) {
				if (passenger instanceof Player && canLetTakeDamageWhilePlayerIsPassenger((Player) passenger, damaged)) {
					containsOwnerAsPassenger = true;
				} else {
					containsNonOwnerPassenger = true;
				}
			}
			if (containsNonOwnerPassenger && !containsOwnerAsPassenger) {
				// Cancel if the owner is not a passenger but there is a different passenger
				// Disabled logging due to lag from even checking whether to log logMessagePreventDuplicatesNope("Protected a " + Locale.getEntityDescription(damaged) + " with a passenger, but not with a passenger that has permission to let this entity take damage (owner: " + owner.getNameOrUUIDString(false) + ")," + atFromDamageString, "DAMAGE_CANCEL_DUE_TO_PASSENGER", damaged.getUniqueId(), event.getCause(), damagerUUID);
				event.setCancelled(true);
				return;
			}
		}
		if (optionalClosestPlayer.isEmpty()) {
			// Cancel if there is no player in the same world
			// Disabled logging due to lag from even checking whether to log logMessagePreventDuplicatesNope("Protected a " + Locale.getEntityDescription(damaged) + ", without a player in the same world," + ownedByAtFromDamageString, "DAMAGE_CANCEL_WHILE_NO_PLAYER_IN_SAME_WORLD", damaged.getUniqueId(), event.getCause(), damagerUUID);
			event.setCancelled(true);
			return;
		}
		Player closestPlayer = optionalClosestPlayer.get();
		if (!canLetTakeDamageWhileNearby(closestPlayer, damaged)) {
			// Cancel if the closest player is not allowed to let the entity take damage
			// Disabled logging due to lag from even checking whether to log logMessagePreventDuplicatesNope("Protected a " + Locale.getEntityDescription(damaged) + ", with another player (" + closestPlayer.getName() + ") closer than a player with permission (owner: " + owner.getNameOrUUIDString(false) + ")" + atFromDamageString, "DAMAGE_CANCEL_WHILE_ANOTHER_PLAYER_IS_CLOSER", damaged.getUniqueId(), closestPlayer.getUniqueId(), event.getCause(), damagerUUID);
			event.setCancelled(true);
			return;
		}
		if (!canIgnoreDistanceToClosestPlayer && closestPlayer.getLocation().distance(damaged.getLocation()) >= 30) {
			// Cancel if the closest player is too far away
			// Disabled logging due to lag from even checking whether to log logMessagePreventDuplicatesNope("Protected a " + Locale.getEntityDescription(damaged) + " that is too far (" + closestPlayer.getLocation().distance(damaged.getLocation()) + ") from the closest player (who has permission) (" + closestPlayer.getName() + ") (owner: " + owner.getNameOrUUIDString(false) + ")" + atFromDamageString, "DAMAGE_CANCEL_WHILE_OWNER_IS_TOO_FAR_AWAY", damaged.getUniqueId(), event.getCause(), damagerUUID);
			event.setCancelled(true);
			return;
		}
	}

	/**
	 * Resit animals if a damage event to them was cancelled
	 */
	@EventHandler(priority = EventPriority.MONITOR)
	public void onEntityDamage_resitAnimalsIfDamageCancelled(EntityDamageEvent event) {
		Entity damaged = event.getEntity();
		if (!StoredInformationManager.instance().isOwnedOwnableAnimal(damaged)) {
			return;
		}
		if (event.isCancelled()) {
			if (damaged instanceof Sittable) {
				Sittable sittable = (Sittable) damaged;
				if (sittable.isSitting()) {
					new BukkitRunnable() {

						@Override
						public void run() {
							if (!damaged.isDead() && damaged.isValid()) {
								if (!sittable.isSitting()) {
									sittable.setSitting(true);
								}
							}
						}

					}.runTaskLater(MartijnsProtectNonBlockThingsPlugin.instance(), 1);
				}
			}
		}
	}

	/**
	 * Store renames
	 */
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerNameEntity_storeAnimalRenamer(PlayerNameEntityEvent event) {
		StoredInformationManager.instance().setLastRenamer(event.getEntity(), PlayerIdentifier.getByPlayer(event.getPlayer()));
	}

	/**
	 * Log sitting
	 */
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerInteractEntity_logSitting(PlayerInteractEntityEvent event) {
		Player player = event.getPlayer();
		Entity entity = event.getRightClicked();
		if (entity instanceof Sittable) {
			Sittable sittable = (Sittable) entity;
			boolean sittingBefore = sittable.isSitting();
			SchedulerUtils.runLaterForPlayerIfStillOnline(MartijnsProtectNonBlockThingsPlugin.instance(), player, onlinePlayer -> {
				if (!entity.isDead() && entity.isValid()) {
					boolean sittingAfter = sittable.isSitting();
					if (sittingBefore != sittingAfter) {
						logger.info("Entity of type " + entity.getType() + " and custom name " + Optional.ofNullable(entity.getCustomName()).map(name -> "'" + name + "'").orElse("<none>") + " was switched " + (sittingBefore ? "from 'sitting' to 'not sitting'" : "from 'not sitting' to 'sitting'") + " by " + player.getName() + " at " + entity.getLocation());
					}
				}
			}, 5);
		}
	}

	/**
	 * Log deaths
	 */
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onEntityDeath_logAnimalDeaths(EntityDeathEvent event) {
		LivingEntity entity = event.getEntity();
		if (!StoredInformationManager.instance().isOwnedOwnableAnimal(entity)) {
			return;
		}
		PlayerIdentifier owner = StoredInformationManager.instance().getOwnableAnimalOwner(entity).get();
		Optional<Player> closestPlayer = EntityUtils.getClosestPlayer(entity);
		logger.info("Owned entity of type " + entity.getType() + " and custom name " + Optional.ofNullable(entity.getCustomName()).map(name -> "'" + name + "'").orElse("<none>") + " with owner " + owner.getNameOrUUIDString(false) + " died at " + entity.getLocation() + " of cause " + Optional.ofNullable(entity.getLastDamageCause()).map(cause -> cause.getCause() + (cause instanceof EntityDamageByEntityEvent ? " by " + (((EntityDamageByEntityEvent) cause).getDamager()) : "")).orElse("<unknown>") + ", with closest player " + closestPlayer.map(player -> player.getName() + " at distance " + player.getLocation().distance(entity.getLocation())).orElse("<none>"));
	}

	/**
	 * Log renames
	 */
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerInteractEntity_logAnimalRenames(PlayerInteractEntityEvent event) {
		if (event.getPlayer().getInventory().getItem(event.getHand()).getType() != Material.NAME_TAG) {
			return;
		}
		Entity entity = event.getRightClicked();
		if (!StoredInformationManager.instance().isOwnedOwnableAnimal(entity)) {
			return;
		}
		@Nullable Component nameBefore = entity.customName();
		PlayerIdentifier owner = StoredInformationManager.instance().getOwnableAnimalOwner(entity).get();
		Optional<String> closestPlayerName = EntityUtils.getClosestPlayer(entity).map(Player::getName);
		String executorPlayerName = event.getPlayer().getName();
		Bukkit.getScheduler().runTaskLater(MartijnsProtectNonBlockThingsPlugin.instance(), () -> {
			try {
				if (!entity.isValid() || entity.isDead()) {
					return;
				}
				@Nullable Component nameAfter = entity.customName();
				if (((nameBefore == null) ^ (nameAfter == null)) || (nameBefore != null && nameAfter != null && !nameBefore.equals(nameAfter))) {
					logger.info("Owned entity of type " + entity.getType() + " with owner " + owner.getNameOrUUIDString(false) + " was renamed at " + entity.getLocation() + " by player " + executorPlayerName + ", with closest player " + closestPlayerName.orElse("<none>") + ", from " + Optional.ofNullable(nameBefore).map(name -> "'" + name + "'").orElse("<none>") + " to " + Optional.ofNullable(nameAfter).map(name -> "'" + name + "'").orElse("<none>"));
				}
			} catch (@SuppressWarnings("unused") Exception e) {}
		}, 1L);
	}

	@Override
	public boolean shouldBeBlocked(Player player, Entity entity) {
		if (!StoredInformationManager.instance().isOwnedOwnableAnimal(entity)) {
			return false;
		}
		if (canTeleportWithThemselves(player, entity)) {
			return false;
		}
		Optional<PlayerIdentifier> optionalOwner = StoredInformationManager.instance().getOwnableAnimalOwner(entity);
		logMessagePreventDuplicates(() -> "Blocked the teleporting of a " + Locale.getEntityDescription(entity) + " owned by " + optionalOwner.map(owner -> owner.getNameOrUUIDString(false)).orElse("<no-one>") + " at " + entity.getLocation() + " done by a player without permission (" + player.getName() + ")", "TELEPORT_BY_ANOTHER_PLAYER_CANCEL", entity.getUniqueId(), player.getUniqueId());
		return true;
	}

	public boolean canDoEverything(@NotNull Player player, @NotNull Entity entity) {
		if (!StoredInformationManager.instance().isOwnedOwnableAnimal(entity)) {
			return true;
		}
		Optional<PlayerIdentifier> optionalOwner = StoredInformationManager.instance().getOwnableAnimalOwner(entity);
		if (!optionalOwner.isPresent()) {
			return true;
		}
		PlayerIdentifier owner = optionalOwner.get();
		if (owner.represents(player)) {
			return true;
		}
		PlayerTrustPeopleList trustList = TrustListsManager.instance().getPeopleList(owner);
		@Nullable TrustOptionKey<? extends OwnableAnimalTrustOptionKeyValue> key = getApplicableTrustOptionKey(entity);
		if (key == null) {
			logger.warning("While checking permission for " + player.getName() + " to handle " + EntityUtils.getPrintableEntityDescription(entity) + ", failed to get an applicable trust option key");
			return false;
		}
		return trustList.getTrustOptionOrDefault(PlayerIdentifier.getByPlayer(player), key).canDoEverything();
	}

	public boolean canLeash(@NotNull Player player, @NotNull Entity entity) {
		return canDoEverything(player, entity);
	}

	public boolean canPlayerBeDamagedBy(@NotNull Player player, @NotNull Entity entity) {
		return canDoEverything(player, entity);
	}

	public boolean canArbitrarilyInteract(@NotNull Player player, @NotNull Entity entity, @NotNull ItemStack itemUsed) {
		if (itemUsed.getType() != Material.NAME_TAG && itemUsed.getType() != Material.LEAD) {
			if (entity.getType() == EntityType.VILLAGER || entity.getType() == EntityType.WANDERING_TRADER) {
				// Allow trading of villagers and wandering traders
				return true;
			}
			if (entity.getType() == EntityType.SHEEP && itemUsed.getType() == Material.SHEARS) {
				// Allow shearing of sheep
				return true;
			}
			if ((entity.getType() == EntityType.COW || entity.getType() == EntityType.MOOSHROOM) && itemUsed.getType() == Material.BUCKET) {
				// Allow milking of cows
				return true;
			}
			if (entity.getType() == EntityType.MOOSHROOM && itemUsed.getType() == Material.BOWL) {
				// Allow milking of mooshrooms
				return true;
			}
		}
		return canDoEverything(player, entity);
	}

	public boolean canCatchWithFishingRod(@NotNull Player player, @NotNull Entity entity) {
		return canDoEverything(player, entity);
	}

	public boolean canOpenInventoryOn(@NotNull Player player, @NotNull Entity entity, @NotNull Inventory inventory) {
		if (inventory.getType() == InventoryType.MERCHANT) {
			// Allow trading of villagers and wandering traders
			return true;
		}
		return canDoEverything(player, entity);
	}

	public boolean canDestroyVehicle(@NotNull Player player, @NotNull Vehicle vehicle) {
		return canDoEverything(player, vehicle);
	}

	public boolean canDamageVehicle(@NotNull Player player, @NotNull Vehicle vehicle) {
		return canDoEverything(player, vehicle);
	}

	public boolean canCombust(@NotNull Player player, @NotNull Entity entity) {
		return canDoEverything(player, entity);
	}

	public boolean canLetEnterVehicles(@NotNull Player player, @NotNull Entity entity) {
		return canDoEverything(player, entity);
	}

	public boolean canLetExitVehicles(@NotNull Player player, @NotNull Entity entity) {
		return canDoEverything(player, entity);
	}

	public boolean canLetTakeDamageWhilePlayerIsPassenger(@NotNull Player player, @NotNull Entity entity) {
		return canDoEverything(player, entity);
	}

	public boolean canLetTakeDamageWhileNearby(@NotNull Player player, @NotNull Entity entity) {
		return canDoEverything(player, entity);
	}

	public boolean canDamageDirectly(@NotNull Player player, @NotNull Entity entity) {
		return canDoEverything(player, entity);
	}

	public boolean canTeleportWithThemselves(@NotNull Player player, @NotNull Entity entity) {
		return canDoEverything(player, entity);
	}

	public boolean canUnleashHoldingLeashHitch(@NotNull Player player, @NotNull Entity entity) {
		return canDoEverything(player, entity);
	}

}
