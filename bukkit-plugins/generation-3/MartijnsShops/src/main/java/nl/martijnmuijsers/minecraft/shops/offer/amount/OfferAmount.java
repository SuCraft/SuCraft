package nl.martijnmuijsers.minecraft.shops.offer.amount;

import nl.martijnmuijsers.util.collection.Pair;
import nl.martijnmuijsers.util.math.exception.CannotAddToValueException;
import nl.martijnmuijsers.util.math.exception.CannotSubtractFromValueException;
import nl.martijnmuijsers.util.math.exception.NegativeValueException;
import nl.martijnmuijsers.util.math.exception.ValueTooHighException;

public interface OfferAmount {
	
	/**
	 * @return A new offer amount, and also how much was actually added
	 * @throws NegativeValueException if the amount given is negative and that matters
	 * @throws CannotAddToValueException if this amount cannot be logically added to
	 */
	public Pair<OfferAmount, Long> add(long amount) throws NegativeValueException, CannotAddToValueException;
	
	/**
	 * @return A new offer amount, and also how much was actually subtracted
	 * @throws NegativeValueException if the amount given is negative and that matters
	 * @throws CannotSubtractFromValueException if this amount cannot be logically subtracted from
	 */
	public Pair<OfferAmount, Long> subtract(long amount) throws NegativeValueException, CannotSubtractFromValueException;
	
	public String toPascalCaseString();
	
	public String toDatabaseString();
	
	public static OfferAmount fromDatabaseString(String amount) {
		if (amount.equalsIgnoreCase(InfiniteOfferAmount.databaseString)) {
			return InfiniteOfferAmount.instance();
		}
		try {
			return FiniteOfferAmount.getThrowExceptions(Long.parseLong(amount));
		} catch (@SuppressWarnings("unused") NumberFormatException | NegativeValueException e) {
			return null;
		} catch (@SuppressWarnings("unused") ValueTooHighException e) {
			return null;
		}
	}
	
	/**
	 * @return 1 when this offer amount is greater than that given, 0 when this offer amount is equal to that given, -1 when this offer amount is smaller than that given
	 */
	public abstract int compareTo(OfferAmount amount);
	
}
