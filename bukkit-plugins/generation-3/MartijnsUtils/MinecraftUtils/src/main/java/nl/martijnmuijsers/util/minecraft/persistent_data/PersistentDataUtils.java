package nl.martijnmuijsers.util.minecraft.persistent_data;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.bukkit.NamespacedKey;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataHolder;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import lombok.experimental.UtilityClass;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.string.MalformedUUIDStringException;

@UtilityClass
public class PersistentDataUtils {
	
	private static Logger logger = null;
	private static Logger getLogger() {
		if (logger == null) {
			logger = new Logger(false, "Utils / Persistent data");
		}
		return logger;
	}
	
	public void remove(PersistentDataContainer container, NamespacedKey namespacedKey) {
		container.remove(namespacedKey);
	}
	
	public void remove(PersistentDataHolder holder, NamespacedKey namespacedKey) {
		remove(holder.getPersistentDataContainer(), namespacedKey);
	}
	
	public Optional<Long> getLong(PersistentDataContainer container, NamespacedKey namespacedKey) {
		return Optional.ofNullable(container.getOrDefault(namespacedKey, PersistentDataType.LONG, null));
	}
	
	public Optional<Long> getLong(PersistentDataHolder holder, NamespacedKey namespacedKey) {
		return getLong(holder.getPersistentDataContainer(), namespacedKey);
	}
	
	public void setLong(PersistentDataContainer container, NamespacedKey namespacedKey, long value) {
		container.set(namespacedKey, PersistentDataType.LONG, value);
	}
	
	public void setLong(PersistentDataHolder holder, NamespacedKey namespacedKey, long value) {
		setLong(holder.getPersistentDataContainer(), namespacedKey, value);
	}
	
	public Optional<String> getString(PersistentDataContainer container, NamespacedKey namespacedKey) {
		return Optional.ofNullable(container.getOrDefault(namespacedKey, PersistentDataType.STRING, null));
	}
	
	public Optional<String> getString(PersistentDataHolder holder, NamespacedKey namespacedKey) {
		return getString(holder.getPersistentDataContainer(), namespacedKey);
	}
	
	public void setString(PersistentDataContainer container, NamespacedKey namespacedKey, String value) {
		container.set(namespacedKey, PersistentDataType.STRING, value);
	}
	
	public void setString(PersistentDataHolder holder, NamespacedKey namespacedKey, String value) {
		setString(holder.getPersistentDataContainer(), namespacedKey, value);
	}
	
	public @NotNull Optional<UUID> getUUID(@NotNull PersistentDataContainer container, @NotNull NamespacedKey namespacedKey) {
		return getString(container, namespacedKey).flatMap(uuidString -> {
			try {
				return Optional.of(UUID.fromString(uuidString));
			} catch (@SuppressWarnings("unused") IllegalArgumentException e) {}
			return Optional.empty();
		});
	}
	
	public @NotNull Optional<UUID> getUUID(@NotNull PersistentDataHolder holder, @NotNull NamespacedKey namespacedKey) {
		return getUUID(holder.getPersistentDataContainer(), namespacedKey);
	}
	
	public void setUUID(@NotNull PersistentDataContainer container, @NotNull NamespacedKey namespacedKey, @NotNull UUID uuid) {
		setString(container, namespacedKey, uuid.toString());
	}
	
	public void setUUID(@NotNull PersistentDataHolder holder, @NotNull NamespacedKey namespacedKey, @NotNull UUID uuid) {
		setUUID(holder.getPersistentDataContainer(), namespacedKey, uuid);
	}
	
	public @NotNull Optional<JSONObject> getJSONObject(@NotNull PersistentDataContainer container, @NotNull NamespacedKey namespacedKey) {
		return getString(container, namespacedKey).flatMap(jsonObjectString -> {
			try {
				return Optional.of(new JSONObject(jsonObjectString));
			} catch (@SuppressWarnings("unused") JSONException e) {}
			return Optional.empty();
		});
	}
	
	public @NotNull Optional<JSONObject> getJSONObject(@NotNull PersistentDataHolder holder, @NotNull NamespacedKey namespacedKey) {
		return getJSONObject(holder.getPersistentDataContainer(), namespacedKey);
	}
	
	public void setJSONObject(@NotNull PersistentDataContainer container, @NotNull NamespacedKey namespacedKey, @NotNull JSONObject value) {
		setString(container, namespacedKey, value.toString());
	}
	
	public void setJSONObject(@NotNull PersistentDataHolder holder, @NotNull NamespacedKey namespacedKey, @NotNull JSONObject value) {
		setJSONObject(holder.getPersistentDataContainer(), namespacedKey, value);
	}
	
	public @NotNull Optional<JSONArray> getJSONArray(@NotNull PersistentDataContainer container, @NotNull NamespacedKey namespacedKey) {
		return getString(container, namespacedKey).flatMap(jsonObjectString -> {
			try {
				return Optional.of(new JSONArray(jsonObjectString));
			} catch (@SuppressWarnings("unused") JSONException e) {}
			return Optional.empty();
		});
	}
	
	public @NotNull Optional<JSONArray> getJSONArray(@NotNull PersistentDataHolder holder, @NotNull NamespacedKey namespacedKey) {
		return getJSONArray(holder.getPersistentDataContainer(), namespacedKey);
	}
	
	public void setJSONArray(@NotNull PersistentDataContainer container, @NotNull NamespacedKey namespacedKey, @NotNull JSONArray value) {
		setString(container, namespacedKey, value.toString());
	}
	
	public void setJSONArray(@NotNull PersistentDataHolder holder, @NotNull NamespacedKey namespacedKey, @NotNull JSONArray value) {
		setJSONArray(holder.getPersistentDataContainer(), namespacedKey, value);
	}
	
	public @NotNull Optional<? extends List<@NotNull UUID>> getUUIDList(@NotNull PersistentDataContainer container, @NotNull NamespacedKey namespacedKey) {
		return getJSONArray(container, namespacedKey).flatMap(json -> {
			@NotNull List<@NotNull UUID> uuids = new ArrayList<>();
			for (Object uuidObject : json) {
				if (uuidObject instanceof String) {
					try {
						uuids.add(UUID.fromString((String) uuidObject));
					} catch (@SuppressWarnings("unused") IllegalArgumentException e) {
						return Optional.empty();
					}
				}
			}
			return Optional.of(uuids);
		});
	}
	
	public @NotNull Optional<? extends List<@NotNull UUID>> getUUIDList(@NotNull PersistentDataHolder holder, @NotNull NamespacedKey namespacedKey) {
		return getUUIDList(holder.getPersistentDataContainer(), namespacedKey);
	}
	
	public void setUUIDList(@NotNull PersistentDataContainer container, @NotNull NamespacedKey namespacedKey, @NotNull List<@NotNull UUID> uuids) {
		@NotNull JSONArray json = new JSONArray();
		{
			for (@NotNull UUID uuid : uuids) {
				json.put(uuid.toString());
			}
		}
		setJSONArray(container, namespacedKey, json);
	}
	
	public void setUUIDList(@NotNull PersistentDataHolder holder, @NotNull NamespacedKey namespacedKey, @NotNull List<@NotNull UUID> uuids) {
		setUUIDList(holder.getPersistentDataContainer(), namespacedKey, uuids);
	}
	
	public <E extends Enum<E>> @NotNull Optional<E> getEnum(@NotNull PersistentDataContainer container, @NotNull NamespacedKey namespacedKey, @NotNull Class<E> type) {
		return getString(container, namespacedKey).flatMap(uuidString -> {
			try {
				return Optional.of(Enum.valueOf(type, uuidString));
			} catch (@SuppressWarnings("unused") IllegalArgumentException e) {}
			return Optional.empty();
		});
	}
	
	public <E extends Enum<E>> @NotNull Optional<E> getEnum(@NotNull PersistentDataHolder holder, @NotNull NamespacedKey namespacedKey, @NotNull Class<E> type) {
		return getEnum(holder.getPersistentDataContainer(), namespacedKey, type);
	}
	
	public <E extends Enum<E>> void setEnum(@NotNull PersistentDataContainer container, @NotNull NamespacedKey namespacedKey, @NotNull E value) {
		setString(container, namespacedKey, value.name());
	}
	
	public <E extends Enum<E>> void setEnum(@NotNull PersistentDataHolder holder, @NotNull NamespacedKey namespacedKey, @NotNull E value) {
		setEnum(holder.getPersistentDataContainer(), namespacedKey, value);
	}
	
	public Optional<PlayerIdentifier> getPlayerIdentifier(PersistentDataContainer container, NamespacedKey namespacedKey) {
		return getString(container, namespacedKey).flatMap(uuidString -> {
			try {
				return PlayerIdentifier.getByUUIDString(uuidString, false);
			} catch (MalformedUUIDStringException e) {
				getLogger().warning("Could not parse a UUID from a string value '" + uuidString + "' for the key '" + namespacedKey + "' of a persistent data container: " + container);
				e.printStackTrace();
			}
			return Optional.empty();
		});
	}
	
	public Optional<PlayerIdentifier> getPlayerIdentifier(PersistentDataHolder holder, NamespacedKey namespacedKey) {
		return getPlayerIdentifier(holder.getPersistentDataContainer(), namespacedKey);
	}
	
	public void setPlayerIdentifier(PersistentDataContainer container, NamespacedKey namespacedKey, PlayerIdentifier playerIdentifier) {
		setString(container, namespacedKey, playerIdentifier.getUUID().toString());
	}
	
	public void setPlayerIdentifier(PersistentDataHolder holder, NamespacedKey namespacedKey, PlayerIdentifier playerIdentifier) {
		setPlayerIdentifier(holder.getPersistentDataContainer(), namespacedKey, playerIdentifier);
	}
	
	public Optional<Boolean> getBoolean(PersistentDataContainer container, NamespacedKey namespacedKey) {
		return Optional.ofNullable(container.getOrDefault(namespacedKey, PersistentDataType.BYTE, null)).map(value -> value == 1);
	}
	
	public Optional<Boolean> getBoolean(PersistentDataHolder holder, NamespacedKey namespacedKey) {
		return getBoolean(holder.getPersistentDataContainer(), namespacedKey);
	}
	
	public void setBoolean(PersistentDataContainer container, NamespacedKey namespacedKey, boolean value) {
		container.set(namespacedKey, PersistentDataType.BYTE, (byte) (value ? 1 : 0));
	}
	
	public void setBoolean(PersistentDataHolder holder, NamespacedKey namespacedKey, boolean value) {
		setBoolean(holder.getPersistentDataContainer(), namespacedKey, value);
	}
	
	public boolean getTag(PersistentDataContainer container, NamespacedKey namespacedKey) {
		return getBoolean(container, namespacedKey).orElse(false);
	}
	
	public boolean getTag(PersistentDataHolder holder, NamespacedKey namespacedKey) {
		return getTag(holder.getPersistentDataContainer(), namespacedKey);
	}
	
	public void setTag(PersistentDataContainer container, NamespacedKey namespacedKey) {
		setBoolean(container, namespacedKey, true);
	}
	
	public void setTag(PersistentDataHolder holder, NamespacedKey namespacedKey) {
		setTag(holder.getPersistentDataContainer(), namespacedKey);
	}
	
}
