package nl.martijnmuijsers.minecraft.shops.offer.amount;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import nl.martijnmuijsers.util.collection.Pair;
import nl.martijnmuijsers.util.math.MathUtils;
import nl.martijnmuijsers.util.math.exception.NegativeValueException;
import nl.martijnmuijsers.util.math.exception.ValueTooHighException;

@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode
public class FiniteOfferAmount implements OfferAmount {
	
	private static final long maxOfferAmount = 1000000000; //TODO make configurable
	
	public static final FiniteOfferAmount ZERO = new FiniteOfferAmount(0);
	public static final FiniteOfferAmount ONE = new FiniteOfferAmount(1);
	public static final FiniteOfferAmount MAX = new FiniteOfferAmount(maxOfferAmount);
	
	@Getter
	private final long amount;
	
	@Override
	public Pair<OfferAmount, Long> add(@SuppressWarnings("hiding") long amount) throws NegativeValueException {
		MathUtils.throwExceptionIfNegative(amount);
		long newAmount = MathUtils.safelyAdd(this.amount, amount, maxOfferAmount);
		return new Pair<>(new FiniteOfferAmount(newAmount), newAmount-this.amount);
	}
	
	@Override
	public Pair<OfferAmount, Long> subtract(@SuppressWarnings("hiding") long amount) throws NegativeValueException {
		MathUtils.throwExceptionIfNegative(amount);
		long newAmount = MathUtils.safelySubtract(this.amount, amount, 0);
		return new Pair<>(new FiniteOfferAmount(newAmount), this.amount-newAmount);
	}
	
	@Override
	public String toString() {
		return ""+amount;
	}
	
	@Override
	public String toPascalCaseString() {
		return toString();
	}
	
	@Override
	public String toDatabaseString() {
		return ""+amount;
	}
	
	@Override
	public int compareTo(@SuppressWarnings("hiding") OfferAmount amount) {
		if (amount instanceof InfiniteOfferAmount) {
			return -1;
		}
		return Long.compare(this.amount, ((FiniteOfferAmount) amount).amount);
	}
	
	/**
	 * @return ZERO if amount < 0, MAX if amount > maxAmountOfferAmount
	 */
	public static FiniteOfferAmount getClamped(long amount) {
		if (amount < 0) {
			return ZERO;
		}
		if (amount > maxOfferAmount) {
			return MAX;
		}
		return new FiniteOfferAmount(amount);
	}
	
	/**
	 * @throws NegativeValueException if the amount given is negative
	 * @throws ValueTooHighException if the amount given is higher than allowed
	 */
	public static FiniteOfferAmount getThrowExceptions(long amount) throws NegativeValueException, ValueTooHighException {
		if (amount < 0) {
			throw new NegativeValueException();
		}
		if (amount > maxOfferAmount) {
			throw new ValueTooHighException();
		}
		return new FiniteOfferAmount(amount);
	}
	
}
