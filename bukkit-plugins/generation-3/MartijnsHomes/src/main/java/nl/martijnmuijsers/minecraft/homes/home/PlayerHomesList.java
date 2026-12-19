package nl.martijnmuijsers.minecraft.homes.home;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Stream;

import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONObject;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.string.MalformedUUIDStringException;
import nl.martijnmuijsers.util.minecraft.world.LocationCoordinates;
import nl.martijnmuijsers.util.time.TimeUtils;

@RequiredArgsConstructor
public class PlayerHomesList {
	
	static final String playerDatabaseKey = "player";
	static final String slotsDatabaseKey = "slots";
	static final String numbersOrderedByLastUseDatabaseKey = "last_used";
	
	@Getter
	private final PlayerIdentifier playerIdentifier;
	@Getter
	private final List<HomeSlot> slots;
	@Getter
	private final List<Integer> numbersOrderedByLastUse;
	
	public void addSlots(@SuppressWarnings("hiding") int slots) {
		for (int i = 0; i < slots; i++) {
			this.slots.add(new UnsetHomeSlot(playerIdentifier, this.slots.size()+1));
		}
	}
	
	public int getNumberOfSlots() {
		return slots.size();
	}
	
	public Stream<SetHomeSlot> getSetHomesStream() {
		return slots.stream().filter(home -> home.isSet()).map(home -> (SetHomeSlot) home);
	}
	
	public boolean hasSetHomes() {
		for (HomeSlot slot : slots) {
			if (slot.isSet()) {
				return true;
			}
		}
		return false;
	}
	
	/**
	 * This method should only be accessed from UnsetHomeSlot.set
	 */
	void setUnsetSlot(int number, LocationCoordinates locationCoordinates) {
		if (number <= 0 || number > getNumberOfSlots()) {
			return;
		}
		slots.set(number-1, new SetHomeSlot(playerIdentifier, number, TimeUtils.getUnixEpochTime(), Optional.empty(), locationCoordinates));
	}
	
	/**
	 * @param number The slot number in the range 1 to getNumberOfSlots() (inclusive)
	 * @return An empty optional if the number is out of range, else always a home slot
	 */
	public Optional<? extends HomeSlot> getSlotByNumber(int number) {
		if (number <= 0 || number > getNumberOfSlots()) {
			return Optional.empty();
		}
		return Optional.of(slots.get(number-1));
	}
	
	public Optional<? extends SetHomeSlot> getSlotByFullNameIgnoreCase(String homeName) {
		for (HomeSlot slot : slots) {
			if (slot.isSet()) {
				SetHomeSlot setSlot = (SetHomeSlot) slot;
				if (setSlot.hasName()) {
					if (setSlot.getName().get().equalsIgnoreCase(homeName)) {
						return Optional.of(setSlot);
					}
				}
			}
		}
		return Optional.empty();
	}
	
	public Optional<? extends SetHomeSlot> getSlotByNamePrefixIgnoreCase(String homeName) {
		for (HomeSlot slot : slots) {
			if (slot.isSet()) {
				SetHomeSlot setSlot = (SetHomeSlot) slot;
				if (setSlot.hasName()) {
					if (setSlot.getName().get().toLowerCase().startsWith(homeName.toLowerCase())) {
						return Optional.of(setSlot);
					}
				}
			}
		}
		return Optional.empty();
	}
	
	/**
	 * Attempts to find a home by a given string: first tries if the string represents a number, else tries to find an exact name match, else tries to find a name prefix match
	 */
	public Optional<? extends HomeSlot> getSlotByGivenString(String givenString, boolean tryByNamePrefix) {
		try {
			int number = Integer.parseInt(givenString);
			Optional<? extends HomeSlot> slotByNumber = getSlotByNumber(number);
			if (slotByNumber.isPresent()) {
				return slotByNumber;
			}
		} catch (@SuppressWarnings("unused") Exception e) {}
		Optional<? extends SetHomeSlot> slotByFullName = getSlotByFullNameIgnoreCase(givenString);
		if (slotByFullName.isPresent()) {
			return slotByFullName;
		}
		if (tryByNamePrefix) {
			Optional<? extends SetHomeSlot> slotByNamePrefix = getSlotByNamePrefixIgnoreCase(givenString);
			if (slotByNamePrefix.isPresent()) {
				return slotByNamePrefix;
			}
		}
		return Optional.empty();
	}
	
	public List<Integer> getHomeNumbersOrderedByLastUse() {
		return numbersOrderedByLastUse;
	}
	
	/**
	 * @return -1 if the home {@param number} was never used (or at least never used after the introduction of this list).
	 * A return value of 0 means the given number was the last home number to be used.
	 */
	public int getLastUseIndexOfHomeNumber(int number) {
		return numbersOrderedByLastUse.indexOf(number);
	}
	
	/**
	 * @return Whether the given {@param number} is one of the {@param topAmount} most recently used home numbers.
	 */
	public boolean isHomeNumberOneOfMostRecentlyUsed(int number, int topAmount) {
		return getLastUseIndexOfHomeNumber(number) < topAmount;
	}
	
	public void setMostRecentlyUsedHomeNumber(int number) {
		int index = numbersOrderedByLastUse.indexOf(number);
		if (index != -1) {
			numbersOrderedByLastUse.remove(index);
		}
		numbersOrderedByLastUse.add(0, number);
	}
	
	JSONObject toJSON() {
		JSONObject json = new JSONObject();
		json.put(playerDatabaseKey, playerIdentifier.getUUID().toString());
		JSONArray slotsJSON = new JSONArray();
		for (HomeSlot slot : slots) {
			slotsJSON.put(slot.toJSON());
		}
		json.put(slotsDatabaseKey, slotsJSON);
		JSONArray numbersOrderedByLastUseJSON = new JSONArray();
		for (int number : numbersOrderedByLastUse) {
			numbersOrderedByLastUseJSON.put(number);
		}
		json.put(numbersOrderedByLastUseDatabaseKey, numbersOrderedByLastUseJSON);
		return json;
	}
	
	static @NotNull PlayerHomesList fromJSON(JSONObject json) {
		String uuidString = json.getString(playerDatabaseKey);
		PlayerIdentifier playerIdentifier;
		try {
			playerIdentifier = PlayerIdentifier.getByUUIDString(uuidString, false).get();
		} catch (MalformedUUIDStringException e) {
			// Cannot happen unless database has been corrupted
			HomesManager.logger.severe("Could not parse a UUID from a string value '" + uuidString + "' for a homes list: some data has been discarded!");
			e.printStackTrace();
			return null;
		} catch (NoSuchElementException e) {
			// Cannot happen unless database has been corrupted
			HomesManager.logger.severe("Could not create a player identifier for the UUID '" + uuidString + "' for a homes list: some data has been discarded!");
			e.printStackTrace();
			return null;
		}
		List<HomeSlot> slots = new ArrayList<>();
		JSONArray slotsJSON = json.getJSONArray(slotsDatabaseKey);
		for (int i = 0; i < slotsJSON.length(); i++) {
			slots.add(null);
		}
		for (Object slotObject : slotsJSON) {
			JSONObject slotJSON = (JSONObject) slotObject;
			HomeSlot slot = HomeSlot.fromJSON(slotJSON, playerIdentifier);
			slots.set(slot.getNumber()-1, slot);
		}
		List<Integer> numbersOrderedByLastUse = new ArrayList<>();
		if (json.has(numbersOrderedByLastUseDatabaseKey)) {
			JSONArray numbersOrderedByLastUseJSON = json.getJSONArray(numbersOrderedByLastUseDatabaseKey);
			for (int i = 0; i < numbersOrderedByLastUseJSON.length(); i++) {
				numbersOrderedByLastUse.add(numbersOrderedByLastUseJSON.getInt(i));
			}
		}
		return new PlayerHomesList(playerIdentifier, slots, numbersOrderedByLastUse);
	}
	
	public static PlayerHomesList createEmpty(PlayerIdentifier playerIdentifier) {
		List<HomeSlot> slots = new ArrayList<>();
		slots.add(new UnsetHomeSlot(playerIdentifier, 1));
		return new PlayerHomesList(playerIdentifier, slots, new ArrayList<>());
	}
	
}
