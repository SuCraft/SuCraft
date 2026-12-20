package nl.martijnmuijsers.minecraft.shops.linkedshop;

import org.bukkit.entity.Player;
import org.json.JSONObject;

import lombok.Getter;
import nl.martijnmuijsers.minecraft.shops.offer.Offer;

public abstract class LinkedShop {
	
	public static final String linkIdDatabaseKey = "link_id";
	public static final String linkedTypeDatabaseKey = "linked_type";
	public static final String offerIdDatabaseKey = "offer_id";
	
	/**
	 * Do not access this constructor outside of a subclass constructor
	 */
	protected LinkedShop(LinkId id, LinkedType linkedType, Offer offer) {
		this.id = id;
		this.linkedType = linkedType;
		this.offer = offer;
	}
	
	@Getter
	protected LinkId id;
	@Getter
	protected LinkedType linkedType;
	@Getter
	protected Offer offer;
	
	public abstract String getLocationLoreLine(Player viewer);
	
	public JSONObject toJSON() {
		JSONObject json = new JSONObject();
		json.put(linkIdDatabaseKey, id.toJSON());
		json.put(linkedTypeDatabaseKey, linkedType.name());
		json.put(offerIdDatabaseKey, offer.getId().toJSON());
		return json;
	}
	
	@Override
	public int hashCode() {
		return id.hashCode();
	}
	
	@Override
	public boolean equals(Object obj) {
		if (obj instanceof LinkedShop) {
			return ((LinkedShop) obj).id.equals(id);
		}
		return false;
	}
	
}
