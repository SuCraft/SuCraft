package nl.martijnmuijsers.minecraft.shops.offer;

import org.json.JSONObject;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@EqualsAndHashCode
public class OfferId {
	
	private static final int lowestNumber = 1;
	public static final String numberDatabaseKey = "number";
	
	@Getter
	private final int number;
	
	@Override
	public String toString() {
		return ""+number;
	}
	
	public String toHashtagString() {
		return "#"+toString();
	}
	
	public static OfferId getByNumber(int number) {
		return new OfferId(number);
	}
	
	public JSONObject toJSON() {
		JSONObject json = new JSONObject();
		json.put(numberDatabaseKey, number);
		return json;
	}
	
	public static OfferId fromJSON(JSONObject json) {
		return getByNumber(json.getInt(numberDatabaseKey));
	}
	
	/**
	 * Do not access this method outside of Offer or subclasses
	 */
	public static OfferId getNew() {
		int number = lowestNumber;
		while (true) {
			try {
				OfferManager.instance().getOfferById(getByNumber(number));
				number++;
			} catch (@SuppressWarnings("unused") NoSuchOfferException e) {
				break;
			}
		}
		return getByNumber(number);
	}
	
}
