package nl.martijnmuijsers.minecraft.shops.linkedshop;

import org.json.JSONObject;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@EqualsAndHashCode
public class LinkId {
	
	private static final int lowestNumber = 1;
	public static final String numberDatabaseKey = "number";
	
	@Getter
	private final int number;
	
	@Override
	public String toString() {
		return ""+number;
	}
	
	public static LinkId getByNumber(int number) {
		return new LinkId(number);
	}
	
	public JSONObject toJSON() {
		JSONObject json = new JSONObject();
		json.put(numberDatabaseKey, number);
		return json;
	}
	
	public static LinkId fromJSON(JSONObject json) {
		return getByNumber(json.getInt(numberDatabaseKey));
	}
	
	/**
	 * Do not access this method outside of LinkedShop or subclasses
	 */
	public static LinkId getNew() {
		int number = lowestNumber;
		while (LinkedShopManager.instance().getLinkedShopById(getByNumber(number)).isPresent()) {
			number++;
		}
		return getByNumber(number);
	}
	
}
