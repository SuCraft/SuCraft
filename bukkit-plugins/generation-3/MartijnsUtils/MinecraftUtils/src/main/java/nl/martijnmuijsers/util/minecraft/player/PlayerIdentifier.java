package nl.martijnmuijsers.util.minecraft.player;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import nl.martijnmuijsers.util.collection.Pair;
import nl.martijnmuijsers.util.minecraft.player.skin.PlayerCustomSkinManager;
import nl.martijnmuijsers.util.minecraft.string.MalformedUUIDStringException;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@EqualsAndHashCode
@ToString
public class PlayerIdentifier implements Comparable<PlayerIdentifier> {

	private final @NotNull UUID uuid;

	public @NotNull UUID getUUID() {
		return uuid;
	}

	/*
	public @NotNull HypotheticalPlayerIdentifier asHypothetical() {
		return HypotheticalPlayerIdentifier.getByUUID(uuid);
	}
	*/

	/**
	 * @return Whether there is a player represented by this hypothetical identifier that has ever played before
	 */
	public boolean exists() {
		Optional<OfflinePlayer> optionalOfflinePlayer = getOfflinePlayer(false);
		if (optionalOfflinePlayer.isEmpty()) {
			return false;
		}
		OfflinePlayer offlinePlayer = optionalOfflinePlayer.get();
		return offlinePlayer.hasPlayedBefore() || offlinePlayer.isOnline();
	}

	public @NotNull Optional<OfflinePlayer> getOfflinePlayer(boolean onlyIfExists) {
		return !onlyIfExists || exists() ? Optional.of(Bukkit.getOfflinePlayer(uuid)) : Optional.empty();
	}

	/**
	 * @return The last player name cached by Bukkit (with the correct case if the player exists), if known
	 */
	public @NotNull Optional<String> getName(boolean onlyIfExists) {
		return !onlyIfExists || exists() ? getOfflinePlayer(onlyIfExists).flatMap(offlinePlayer -> Optional.ofNullable(offlinePlayer.getName())) : Optional.empty();
	}

	/**
	 * @return The last player name cached by Bukkit (with the correct case), if known, or else a string version of the UUID
	 */
	public @NotNull String getNameOrUUIDString(boolean nameOnlyIfExists) {
		return getName(nameOnlyIfExists).orElse(getUUID().toString());
	}

	public boolean isOp() {
		return getOfflinePlayer(false).map(OfflinePlayer::isOp).orElse(false);
	}

	public boolean isOnline() {
		try {
			return getPlayer().isOnline();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {
			return false;
		}
	}

	/**
	 * @throws PlayerOfflineException if the player is offline
	 */
	public @NotNull Player getPlayer() throws PlayerOfflineException {
		Player player = Bukkit.getPlayer(uuid);
		if (player == null || !player.isOnline()) {
			throw new PlayerOfflineException();
		}
		return player;
	}

	/**
	 * @return An empty optional if the player is offline
	 */
	public @NotNull Optional<Player> getOptionalPlayer() {
		return Optional.ofNullable(Bukkit.getPlayer(uuid)).filter(Player::isOnline);
	}

	/**
	 * @return An identifier for the offline player (and if onlyIfExists: an empty optional if that player never played before)
	 */
	public static @NotNull Optional<PlayerIdentifier> getByOfflinePlayer(OfflinePlayer offlinePlayer, boolean onlyIfExists) {
		return getByUUID(offlinePlayer.getUniqueId(), onlyIfExists);
	}

	/**
	 * @return An identifier for the given UUID (and if onlyIfExists: an empty optional if that player never played before)
	 */
	public static @NotNull Optional<PlayerIdentifier> getByUUID(UUID uuid, boolean onlyIfExists) {
		return Optional.of(new PlayerIdentifier(uuid)).filter(playerIdentifier -> !onlyIfExists || playerIdentifier.exists());
	}

	/**
	 * @return An identifier for the given UUID string (and if onlyIfExists: an empty optional if that player never played before)
	 */
	public static @NotNull Optional<PlayerIdentifier> getByUUIDString(String uuidString, boolean onlyIfExists) throws MalformedUUIDStringException {
		try {
			return getByUUIDStringWithoutMandatoryException(uuidString, onlyIfExists);
		} catch (IllegalArgumentException e) {
			throw new MalformedUUIDStringException(uuidString, e);
		}
	}

	/**
	 * @return An identifier for the given UUID string (and if onlyIfExists: an empty optional if that player never played before)
	 */
	public static @NotNull Optional<PlayerIdentifier> getByUUIDStringWithoutMandatoryException(String uuidString, boolean onlyIfExists) throws IllegalArgumentException {
		return getByUUID(UUID.fromString(uuidString), onlyIfExists);
	}

	public static @NotNull PlayerIdentifier getByPlayer(Player player) {
		return new PlayerIdentifier(player.getUniqueId());
	}

	/**
	 * @param name The name of the player (may be the wrong case)
	 * @return An identifier for the player if a player identifier could be made for the given name, and an empty optional if onlyIfExists but they never played before
	 */
	public static @NotNull Optional<PlayerIdentifier> getByCaseInsensitiveName(String name, boolean onlyIfExists) {
		// Try online players
		Player player = Bukkit.getPlayerExact(name);
		if (player != null) {
			return Optional.of(PlayerIdentifier.getByPlayer(player));
		}
		// Convert the name into the correct case
		Map<String, Pair<String, UUID>> lowerCaseToOriginalCaseNamesAndUUIDs = PlayerUtils.loadLowerCaseToOriginalCasePlayerNameAndUUIDMap();
		Pair<String, UUID> pair = lowerCaseToOriginalCaseNamesAndUUIDs.get(name.toLowerCase());
		if (pair != null) {
			return getByUUID(pair.second(), onlyIfExists);
		}
		// Check offline players
		@SuppressWarnings("deprecation")
		OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(name);
		return getByOfflinePlayer(offlinePlayer, onlyIfExists);
		/*if (offlinePlayer != null) {
			if (offlinePlayer.hasPlayedBefore() || offlinePlayer.isOnline()) {
				return PlayerIdentifier.getByOfflinePlayer(offlinePlayer);
			}
		}
		return Optional.empty();*/
	}

	/**
	 * @throws HumanEntityIsNotPlayerException if the human entity is not a player
	 */
	public static @NotNull PlayerIdentifier getByHumanEntity(HumanEntity humanEntity) throws HumanEntityIsNotPlayerException {
		if (humanEntity instanceof Player) {
			return getByPlayer((Player) humanEntity);
		}
		throw new HumanEntityIsNotPlayerException();
	}

	/*public static PlayerIdentifier getByUUID(UUID uuid) {
		return new PlayerIdentifier(uuid);
	}*/

	public boolean represents(@SuppressWarnings("hiding") UUID uuid) {
		return this.uuid.equals(uuid);
	}

	public boolean represents(Player player) {
		return represents(player.getUniqueId());
	}

	public boolean represents(OfflinePlayer player) {
		return represents(player.getUniqueId());
	}

	public boolean represents(CommandSender sender) {
		if (sender instanceof Player) {
			return represents((Player) sender);
		}
		return false;
	}

	@Override
	public int compareTo(PlayerIdentifier other) {
		return uuid.compareTo(other.uuid);
	}

	/*public @NotNull Optional<String> getPlayerNameOfCustomSkin() {
		return PlayerCustomSkinManager.instance().getPlayerNameOfCustomSkinOrCached(this);
	}

	@SuppressWarnings("deprecation")
	public OfflinePlayer getPossiblyCustomSkinOfflinePlayer() {
		return getPlayerNameOfCustomSkin().map(Bukkit::getOfflinePlayer).orElse(getOfflinePlayer(false).get());
	}*/

	// public @NotNull ItemStack getHeadItemStack() {
	// 	return PlayerCustomSkinManager.instance().getPlayerHeadItemStack(this);//ItemStackBuilder.create(Material.PLAYER_HEAD).setSkullOwner(getPossiblyCustomSkinOfflinePlayer()).build();
	// }

}
