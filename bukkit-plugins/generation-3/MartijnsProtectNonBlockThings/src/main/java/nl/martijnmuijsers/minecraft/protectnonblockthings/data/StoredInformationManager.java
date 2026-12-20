package nl.martijnmuijsers.minecraft.protectnonblockthings.data;

import java.util.Optional;

import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.ChestBoat;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Hanging;
import org.bukkit.entity.Tameable;
import org.jetbrains.annotations.Nullable;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;
import net.md_5.bungee.api.ChatColor;
import nl.martijnmuijsers.minecraft.protectnonblockthings.entity.OwnableAnimalListener;
import nl.martijnmuijsers.minecraft.protectnonblockthings.locale.Locale;
import nl.martijnmuijsers.minecraft.protectnonblockthings.main.MartijnsProtectNonBlockThingsPlugin;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.persistent_data.PersistentDataUtils;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

public class StoredInformationManager {

	private static StoredInformationManager instance;
	public static StoredInformationManager instance() {
		if (instance == null) {
			instance = new StoredInformationManager();
		}
		return instance;
	}

	public final NamespacedKey hangingOwnerPersistentDataNamespacedKey = MartijnsProtectNonBlockThingsPlugin.instance().getNamespacedKey("hanging_owner");
	public final NamespacedKey armorStandOwnerPersistentDataNamespacedKey = MartijnsProtectNonBlockThingsPlugin.instance().getNamespacedKey("armor_stand_owner");
	public final NamespacedKey minecartOwnerPersistentDataNamespacedKey = MartijnsProtectNonBlockThingsPlugin.instance().getNamespacedKey("minecart_owner");
	public final NamespacedKey animalOwnerPersistentDataNamespacedKey = MartijnsProtectNonBlockThingsPlugin.instance().getNamespacedKey("animal_owner");
	public final NamespacedKey villagerLastTraderPersistentDataNamespacedKey = MartijnsProtectNonBlockThingsPlugin.instance().getNamespacedKey("last_trader");
	public final NamespacedKey entityLastRenamerPersistentDataNamespacedKey = MartijnsProtectNonBlockThingsPlugin.instance().getNamespacedKey("last_renamer");

	public static Logger logger;

	private StoredInformationManager() {
		logger = new Logger(MartijnsProtectNonBlockThingsPlugin.instance(), "Stored information");
		logger.info(Logger.initializingText);
	}

	public Optional<PlayerIdentifier> getGeneralOwner(Entity entity) {
		if (entity instanceof Hanging) {
			return getHangingOwner((Hanging) entity);
		} else if (entity instanceof ArmorStand) {
			return getArmorStandOwner((ArmorStand) entity);
		} else if (OwnableAnimalListener.instance().isOwnableAnimalType(entity.getType())) {
			return getOwnableAnimalOwner(entity);
		}
		return Optional.empty();
	}

	public boolean setGeneralOwner(Entity entity, PlayerIdentifier owner, @Nullable SetOwnableAnimalOwnerReason reason) {
		if (entity instanceof Hanging) {
			return setHangingOwner((Hanging) entity, owner);
		} else if (entity instanceof ArmorStand) {
			return setArmorStandOwner((ArmorStand) entity, owner);
		} else if (OwnableAnimalListener.instance().isOwnableAnimalType(entity.getType())) {
			return setOwnableAnimalOwner(entity, owner, reason);
		}
		return false;
	}

	public Optional<PlayerIdentifier> getHangingOwner(Hanging hanging) {
		return PersistentDataUtils.getPlayerIdentifier(hanging, hangingOwnerPersistentDataNamespacedKey);
	}

	public boolean setHangingOwner(Hanging hanging, PlayerIdentifier owner) {
		PersistentDataUtils.setPlayerIdentifier(hanging, hangingOwnerPersistentDataNamespacedKey, owner);
		return true;
	}

	public Optional<PlayerIdentifier> getArmorStandOwner(ArmorStand armorStand) {
		return PersistentDataUtils.getPlayerIdentifier(armorStand, armorStandOwnerPersistentDataNamespacedKey);
	}

	public boolean setArmorStandOwner(ArmorStand armorStand, PlayerIdentifier owner) {
		PersistentDataUtils.setPlayerIdentifier(armorStand, armorStandOwnerPersistentDataNamespacedKey, owner);
		return true;
	}

	public Optional<PlayerIdentifier> getTameableOwner(Tameable tameable) {
		return Optional.ofNullable(tameable.getOwner()).filter(owner -> owner instanceof OfflinePlayer).flatMap(owner -> PlayerIdentifier.getByOfflinePlayer((OfflinePlayer) owner, false));
	}

	public boolean setTameableOwner(Tameable tameable, OfflinePlayer owner) {
		tameable.setOwner(owner);
		return true;
	}

	public boolean setTameableOwner(Tameable tameable, PlayerIdentifier owner) {
		return owner.getOfflinePlayer(true).map(ownerOfflinePlayer -> setTameableOwner(tameable, ownerOfflinePlayer)).orElse(false);
	}

	@RequiredArgsConstructor@Getter
	public static enum SetOwnableAnimalOwnerReasonType {

		ACQUISITION(true, true),
		TRANSFER(false, true);

		@Accessors(fluent = true)
		private final boolean isSentToPlayerInChat;

		@Accessors(fluent = true)
		private final boolean isLoggedToConsole;

	}

	@RequiredArgsConstructor@Getter
	public static enum SetOwnableAnimalOwnerReason {

		ACQUIRE_ON_SPAWN_DUE_TO_TRUST(SetOwnableAnimalOwnerReasonType.ACQUISITION),
		ACQUIRE_ON_SPAWN_FROM_BUCKET(SetOwnableAnimalOwnerReasonType.ACQUISITION),
		ACQUIRE_BY_BREEDING(SetOwnableAnimalOwnerReasonType.ACQUISITION),
		ACQUIRE_BY_LEVELING(SetOwnableAnimalOwnerReasonType.ACQUISITION),
		ACQUIRE_BY_PLACING_VEHICLE(SetOwnableAnimalOwnerReasonType.ACQUISITION),
		ACQUIRE_BY_TAMING(SetOwnableAnimalOwnerReasonType.ACQUISITION),
		ACQUIRE_BY_TRIGGERING_LOVE_MODE(SetOwnableAnimalOwnerReasonType.ACQUISITION),
		ACQUIRE_BY_LEASHING(SetOwnableAnimalOwnerReasonType.ACQUISITION),
		ACQUIRE_BY_NAMING(SetOwnableAnimalOwnerReasonType.ACQUISITION),
		ACQUIRE_BY_RIDING(SetOwnableAnimalOwnerReasonType.ACQUISITION),
		ACQUIRE_ON_BUILD(SetOwnableAnimalOwnerReasonType.ACQUISITION),
		TRANSFER_ON_METAMORPHOSIS(SetOwnableAnimalOwnerReasonType.TRANSFER),
		TRANSFER_ON_SHEARING(SetOwnableAnimalOwnerReasonType.TRANSFER);

		private final SetOwnableAnimalOwnerReasonType type;

	}

	public boolean isOwnedOwnableAnimal(Entity entity) {
		return getOwnableAnimalOwner(entity).isPresent();
	}

	public Optional<PlayerIdentifier> getOwnableAnimalOwner(Entity entity) {
		if (entity instanceof Tameable) {
			return getTameableOwner((Tameable) entity);
		}
		EntityType type = entity.getType();
		if (type == EntityType.CHEST_MINECART || type == EntityType.FURNACE_MINECART || type == EntityType.HOPPER_MINECART || entity instanceof ChestBoat) {
			return PersistentDataUtils.getPlayerIdentifier(entity, minecartOwnerPersistentDataNamespacedKey);
		}
		if (OwnableAnimalListener.instance().isOwnableAnimalType(type)) {
			return PersistentDataUtils.getPlayerIdentifier(entity, animalOwnerPersistentDataNamespacedKey);
		}
		return Optional.empty();
	}

	public boolean setOwnableAnimalOwnerIfNotOwned(Entity entity, PlayerIdentifier owner, @Nullable SetOwnableAnimalOwnerReason reason) {
		if (!isOwnedOwnableAnimal(entity)) {
			return setOwnableAnimalOwner(entity, owner, reason);
		}
		return false;
	}

	public boolean setOwnableAnimalOwner(Entity entity, PlayerIdentifier owner, @Nullable SetOwnableAnimalOwnerReason reason) {
		if (entity instanceof Tameable) {
			return setTameableOwner((Tameable) entity, owner);
		}
		try {
			if (reason.getType().isSentToPlayerInChat()) {
				try {
					owner.getPlayer().sendMessage(ChatColor.GRAY + "From now on you are the owner of that " + Locale.getEntityDescription(entity) + " :)");
				} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
			}
			if (reason.getType().isLoggedToConsole()) {
				logger.info("A " + Locale.getEntityDescription(entity) + " at " + entity.getLocation() + " has been protected for " + owner.getNameOrUUIDString(false) + " because of reason: " + reason);
			}
		} catch (@SuppressWarnings("unused") Exception e) {}
		EntityType type = entity.getType();
		if (type == EntityType.CHEST_MINECART || type == EntityType.FURNACE_MINECART || type == EntityType.HOPPER_MINECART || entity instanceof ChestBoat) {
			PersistentDataUtils.setPlayerIdentifier(entity, minecartOwnerPersistentDataNamespacedKey, owner);
			return true;
		}
		if (OwnableAnimalListener.instance().isOwnableAnimalType(type)) {
			PersistentDataUtils.setPlayerIdentifier(entity, animalOwnerPersistentDataNamespacedKey, owner);
			return true;
		}
		return false;
	}

	public Optional<PlayerIdentifier> getLastRenamer(Entity entity) {
		return PersistentDataUtils.getPlayerIdentifier(entity, entityLastRenamerPersistentDataNamespacedKey);
	}

	public void setLastRenamer(Entity entity, PlayerIdentifier renamer) {
		PersistentDataUtils.setPlayerIdentifier(entity, entityLastRenamerPersistentDataNamespacedKey, renamer);
	}

}
