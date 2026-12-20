package nl.martijnmuijsers.minecraft.shops.offer.amount;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import nl.martijnmuijsers.util.collection.Pair;
import nl.martijnmuijsers.util.math.exception.CannotAddToValueException;
import nl.martijnmuijsers.util.math.exception.CannotSubtractFromValueException;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
@EqualsAndHashCode
public class InfiniteOfferAmount implements OfferAmount {
	
	public static final String databaseString = "infinite";
	
	private static InfiniteOfferAmount instance;
	public static InfiniteOfferAmount instance() {
		if (instance == null) {
			instance = new InfiniteOfferAmount();
		}
		return instance;
	}
	
	@Override
	public String toString() {
		return "\u221E";
	}
	
	@Override
	public String toPascalCaseString() {
		return toString();
	}
	
	@Override
	public String toDatabaseString() {
		return databaseString;
	}
	
	@Override
	public Pair<OfferAmount, Long> add(long amount) throws CannotAddToValueException {
		throw new CannotAddToValueException();
	}
	
	@Override
	public Pair<OfferAmount, Long> subtract(long amount) throws CannotSubtractFromValueException {
		throw new CannotSubtractFromValueException();
	}
	
	@Override
	public int compareTo(OfferAmount amount) {
		if (amount instanceof InfiniteOfferAmount) {
			return 0;
		}
		return 1;
	}
	
}
