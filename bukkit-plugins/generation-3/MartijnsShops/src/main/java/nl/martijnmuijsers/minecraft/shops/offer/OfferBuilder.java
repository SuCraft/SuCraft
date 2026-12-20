package nl.martijnmuijsers.minecraft.shops.offer;

import java.util.NoSuchElementException;

import org.json.JSONObject;

import lombok.AccessLevel;
import lombok.Getter;
import nl.martijnmuijsers.minecraft.shops.economy.Money;
import nl.martijnmuijsers.util.math.exception.NegativeValueException;
import nl.martijnmuijsers.util.math.exception.ValueTooHighException;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.string.MalformedUUIDStringException;

/**
 * Do not access this class or subclasses outside of OfferManager
 */
public abstract class OfferBuilder {
	
	@Getter(AccessLevel.PACKAGE)
	protected OfferId id;
	@Getter(AccessLevel.PACKAGE)
	protected OfferType type;
	@Getter(AccessLevel.PACKAGE)
	protected Money price;
	@Getter(AccessLevel.PACKAGE)
	protected PlayerIdentifier owner;
	
	OfferBuilder() {}
	
	OfferBuilder(OfferId id, OfferType type, Money price, PlayerIdentifier owner) {
		this.id = id;
		this.type = type;
		this.price = price;
		this.owner = owner;
	}
	
	public OfferBuilder setPrice(Money price) {
		this.price = price;
		return this;
	}
	
	public OfferBuilder setOwner(PlayerIdentifier owner) {
		this.owner = owner;
		return this;
	}
	
	abstract Offer build();
	
	OfferBuilder setJSON(JSONObject json) {
		this.id = OfferId.fromJSON(json.getJSONObject(Offer.idDatabaseKey));
		this.type = OfferType.valueOf(json.getString(Offer.typeDatabaseKey));
		try {
			setPrice(Money.fromJSONOfferPrice(json.getJSONObject(Offer.priceDatabaseKey)));
		} catch (NegativeValueException | ValueTooHighException e) {
			e.printStackTrace();
		}
		String uuidString = json.getString(Offer.ownerDatabaseKey);
		@SuppressWarnings("hiding")
		PlayerIdentifier owner;
		try {
			owner = PlayerIdentifier.getByUUIDString(uuidString, false).get();
		} catch (MalformedUUIDStringException e) {
			// Cannot happen unless database has been corrupted
			OfferManager.instance().getLogger().severe("Could not parse a UUID from a string value '" + uuidString + "' for an offer: some data has been discarded!");
			e.printStackTrace();
			return null;
		} catch (NoSuchElementException e) {
			// Cannot happen unless database has been corrupted
			OfferManager.instance().getLogger().severe("Could not create a player identifier for the UUID '" + uuidString + "' for an offer: some data has been discarded!");
			e.printStackTrace();
			return null;
		}
		return setOwner(owner);
	}
	
}
