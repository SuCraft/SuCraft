package nl.martijnmuijsers.minecraft.shops.economy;

import java.util.Optional;

import org.bukkit.ChatColor;
import org.jetbrains.annotations.Nullable;
import org.json.JSONObject;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import nl.martijnmuijsers.minecraft.shops.offer.amount.FiniteOfferAmount;
import nl.martijnmuijsers.util.collection.Pair;
import nl.martijnmuijsers.util.math.MathUtils;
import nl.martijnmuijsers.util.math.exception.NegativeValueException;
import nl.martijnmuijsers.util.math.exception.ValueTooHighException;
import nl.martijnmuijsers.util.math.exception.ValueTooPreciseException;

@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode
public class Money {
	
	public static final String centsDatabaseKey = "cents";
	
	public static final long maxOfferPriceCents = 1000000000; //TODO make configurable
	
	public static final Money ZERO = new Money(0);
	public static final Money ONE = new Money(100);
	public static final Money ONE_TENTH = new Money(10);
	public static final Money MAX_OFFER_PRICE = new Money(maxOfferPriceCents);
	
	public static final double doublePrecisionEpsilon = 0.000000001;
	
	@Getter
	protected final long cents;
	
	public double doubleValue() {
		return ((double) cents)/100;
	}
	
	@Override
	public String toString() {
		return toString(",");
	}
	
	public String toString(@Nullable String givenThousandSeparator) {
		String thousandSeparator = Optional.ofNullable(givenThousandSeparator).orElse("");
		long centPart = cents%100;
		String centPartString = "";
		if (centPart != 0) {
			centPartString += ".";
			if (centPart%10 == 0) {
				centPartString += centPart/10;
			} else {
				if (centPart < 10) {
					centPartString += "0";
				}
				centPartString += centPart;
			}
		}
		long wholePart = cents/100;
		String wholePartString;
		if (wholePart == 0) {
			wholePartString = "0";
		} else {
			wholePartString = "";
			while (true) {
				long thisWholePart = wholePart%1000;
				wholePart = wholePart/1000;
				wholePartString = thisWholePart + wholePartString;
				if (wholePart == 0) {
					break;
				}
				if (thisWholePart < 100) {
					wholePartString = "0" + wholePartString;
					if (thisWholePart < 10) {
						wholePartString = "0" + wholePartString;
					}
				}
				wholePartString = thousandSeparator + wholePartString;
			}
		}
		return wholePartString+centPartString;
	}
	
	public String toStringWithPossiblyCurrency() {
		return toStringWithPossiblyCurrency("");
	}
	
	public String toStringWithPossiblyCurrency(ChatColor currencyChatColor) {
		return toStringWithCurrency("" + currencyChatColor);//TODO Make configurable for cases
	}
	
	public String toStringWithPossiblyCurrency(String currencyChatColor) {
		return toStringWithCurrency(currencyChatColor);//TODO Make configurable for cases
	}
	
	public String toStringWithCurrency() {
		return toStringWithCurrency("");
	}
	
	public String toStringWithCurrency(ChatColor currencyChatColor) {
		return toStringWithCurrency("" + currencyChatColor);
	}
	
	public String toStringWithCurrency(String currencyChatColor) {
		return toString()+" "+currencyChatColor+getFittingCurrencyStringSuffixAbbreviated();
		//return toString()+" "+getFittingCurrencyStringSuffixFull();
		//return getFittingCurrencyStringPrefix()+" "+toString();
	}
	
	public String getFittingCurrencyStringPrefix() {
		if (equals(Money.ONE)) {
			return EconomyManager.getSingularCurrencyStringPrefix();
		}
		return EconomyManager.getPluralCurrencyStringPrefix();
	}
	
	public String getFittingCurrencyStringSuffixAbbreviated() {
		if (equals(Money.ONE)) {
			return EconomyManager.getSingularCurrencyStringSuffixAbbreviated();
		}
		return EconomyManager.getPluralCurrencyStringSuffixAbbreviated();
	}
	
	public String getFittingCurrencyStringSuffixFull() {
		if (equals(Money.ONE)) {
			return EconomyManager.getSingularCurrencyStringSuffixFull();
		}
		return EconomyManager.getPluralCurrencyStringSuffixFull();
	}
	
	/**
	 * @return 1 when this offer price is greater than that given, 0 when this offer price is equal to that given, -1 when this offer price is smaller than that given
	 */
	public int compareTo(Money money) {
		return Long.compare(this.cents, money.cents);
	}
	
	/**
	 * @return A new money amount, and also how many cents were actually added
	 */
	public Pair<Money, Long> addNonOfferPrice(Money money) {
		return addNonOfferPrice(money.getCents());
	}
	
	/**
	 * @return A new offer price, and also how many cents were actually added
	 * @throws NegativeValueException if the price given is negative
	 */
	public Pair<Money, Long> addOfferPrice(Money price) throws NegativeValueException {
		return addOfferPrice(price.getCents());
	}
	
	/**
	 * @return A new money amount, and also how many cents were actually subtracted
	 */
	public Pair<Money, Long> subtractNonOfferPrice(Money money) {
		return subtractNonOfferPrice(money.getCents());
	}
	
	/**
	 * @return A new offer price, and also how many cents were actually subtracted
	 * @throws NegativeValueException if the price given is negative
	 */
	public Pair<Money, Long> subtractOfferPrice(Money price) throws NegativeValueException {
		return subtractOfferPrice(price.getCents());
	}
	
	/**
	 * @return A new money amount, and also how many cents were actually added
	 */
	public Pair<Money, Long> addNonOfferPrice(@SuppressWarnings("hiding") long cents) {
		long newCents = MathUtils.safelyAdd(this.cents, cents);
		return new Pair<>(new Money(newCents), newCents-this.cents);
	}
	
	/**
	 * @return A new offer price, and also how many cents were actually added
	 * @throws NegativeValueException if the number of cents given is negative
	 */
	public Pair<Money, Long> addOfferPrice(@SuppressWarnings("hiding") long cents) throws NegativeValueException {
		MathUtils.throwExceptionIfNegative(cents);
		long newCents = MathUtils.safelyAdd(this.cents, cents, maxOfferPriceCents);
		return new Pair<>(new Money(newCents), newCents-this.cents);
	}
	
	/**
	 * @return A new money amount, and also how many cents were actually subtracted
	 */
	public Pair<Money, Long> subtractNonOfferPrice(@SuppressWarnings("hiding") long cents) {
		long newCents = MathUtils.safelySubtract(this.cents, cents);
		return new Pair<>(new Money(newCents), this.cents-newCents);
	}
	
	/**
	 * @return A new offer price, and also how many cents were actually subtracted
	 * @throws NegativeValueException if the number of cents given is negative
	 */
	public Pair<Money, Long> subtractOfferPrice(@SuppressWarnings("hiding") long cents) throws NegativeValueException {
		MathUtils.throwExceptionIfNegative(cents);
		long newCents = MathUtils.safelySubtract(this.cents, cents, 0);
		return new Pair<>(new Money(newCents), this.cents-newCents);
	}
	
	/**
	 * @deprecated The floor operation will lose information if care is not taken, do not use
	 */
	@Deprecated
	public long divideOfferPriceFlooredAndPossiblyLimited(Money price) {
		return getOfferPriceFlooredAndPossiblyZeroAfterNegativeAndPossiblyMaxed(doubleValue()/price.doubleValue()).getCents();
	}
	
	/**
	 * @return This money amount multiplied by the given amount (this may turn out higher than the normally allowed offer price)
	 */
	public Money multiplyUnsafeNonOfferPrice(long factor) {
		return new Money(cents*factor);
	}
	
	/**
	 * @return This price multiplied by the given amount (this may turn out higher than the normally allowed offer price)
	 * @throws NegativeValueException if the amount given is negative
	 */
	public Money multiplyUnsafeOfferPrice(long factor) throws NegativeValueException {
		MathUtils.throwExceptionIfNegative(factor);
		return new Money(cents*factor);
	}
	
	/**
	 * @return This money amount multiplied by the given amount (this may turn out higher than the normally allowed offer price)
	 */
	public Money multiplyUnsafeNonOfferPrice(FiniteOfferAmount factor) {
		return multiplyUnsafeNonOfferPrice(factor.getAmount());
	}
	
	/**
	 * @return This price multiplied by the given amount (this may turn out higher than the normally allowed offer price)
	 */
	public Money multiplyUnsafeOfferPrice(FiniteOfferAmount factor) {
		try {
			return multiplyUnsafeOfferPrice(factor.getAmount());
		} catch (@SuppressWarnings("unused") NegativeValueException e) {}
		return null;
	}
	
	public static Money getNonOfferPrice(long cents) {
		return new Money(cents);
	}
	
	/**
	 * @throws NegativeValueException if the price given is negative
	 * @throws ValueTooHighException if the price given is higher than allowed
	 */
	public static Money getOfferPrice(long cents) throws NegativeValueException, ValueTooHighException {
		if (cents < 0) {
			throw new NegativeValueException();
		}
		if (cents > maxOfferPriceCents) {
			throw new ValueTooHighException();
		}
		return new Money(cents);
	}
	
	/**
	 * @throws ValueTooHighException if the price given is higher than possible (within the range of the long type)
	 * @throws ValueTooPreciseException if the price given is too precise (more than 2 decimals)
	 */
	public static Money getNonOfferPrice(double price) throws ValueTooHighException, ValueTooPreciseException {
		double priceCents = price*100;
		if (priceCents > Long.MAX_VALUE) {
			throw new ValueTooHighException();
		}
		long integerPriceCents = (long) priceCents;
		if (Math.abs(priceCents-integerPriceCents) > doublePrecisionEpsilon) {
			throw new ValueTooPreciseException();
		}
		return getNonOfferPrice(integerPriceCents);
	}
	
	/**
	 * @throws ValueTooHighException if the price given is higher than possible (within the range of the long type)
	 */
	public static Money getNonOfferPriceRoundedAndPossiblyMaxed(double price) {
		double priceCents = price*100;
		if (priceCents > Long.MAX_VALUE) {
			priceCents = Long.MAX_VALUE;
		}
		long integerPriceCents = Math.round(priceCents);
		return getNonOfferPrice(integerPriceCents);
	}
	
	/**
	 * @throws ValueTooHighException if the price given is higher than possible (within the range of the long type)
	 * @deprecated The floor operation will lose information if care is not taken, do not use
	 */
	@Deprecated
	public static Money getNonOfferPriceFlooredAndPossiblyMaxed(double price) {
		double priceCents = price*100;
		if (priceCents > Long.MAX_VALUE) {
			priceCents = Long.MAX_VALUE;
		}
		long integerPriceCents = (long) priceCents;
		return getNonOfferPrice(integerPriceCents);
	}
	
	/**
	 * @throws NegativeValueException if the price given is negative
	 * @throws ValueTooHighException if the price given is higher than allowed
	 * @throws ValueTooPreciseException if the price given is too precise (more than 2 decimals)
	 */
	public static Money getOfferPrice(double price) throws NegativeValueException, ValueTooHighException, ValueTooPreciseException {
		if (price < 0) {
			throw new NegativeValueException();
		}
		double priceCents = price*100;
		if (priceCents > Long.MAX_VALUE) {
			throw new ValueTooHighException();
		}
		long integerPriceCents = (long) priceCents;
		if (Math.abs(priceCents-integerPriceCents) > doublePrecisionEpsilon) {
			throw new ValueTooPreciseException();
		}
		return getOfferPrice(integerPriceCents);
	}
	
	public static Money getOfferPriceRoundedAndPossiblyZeroAfterNegativeAndPossiblyMaxed(double price) {
		try {
			return getOfferPrice(Math.round(price*100));
		} catch (@SuppressWarnings("unused") NegativeValueException e) {
			return ZERO;
		} catch (@SuppressWarnings("unused") ValueTooHighException e) {
			return MAX_OFFER_PRICE;
		}
	}
	
	/**
	 * @deprecated The floor operation will lose information if care is not taken, do not use
	 */
	@Deprecated
	public static Money getOfferPriceFlooredAndPossiblyZeroAfterNegativeAndPossiblyMaxed(double price) {
		try {
			return getOfferPrice((long) (price*100));
		} catch (@SuppressWarnings("unused") NegativeValueException e) {
			return ZERO;
		} catch (@SuppressWarnings("unused") ValueTooHighException e) {
			return MAX_OFFER_PRICE;
		}
	}
	
	public static Money min(Money price1, Money price2) {
		if (price1.compareTo(price2) > 0) {
			return price2;
		}
		return price1;
	}
	
	public JSONObject toJSON() {
		JSONObject json = new JSONObject();
		json.put(centsDatabaseKey, cents);
		return json;
	}
	
	public static Money fromJSONNonOfferPrice(JSONObject json) {
		return Money.getNonOfferPrice(json.getLong(centsDatabaseKey));
	}
	
	public static Money fromJSONOfferPrice(JSONObject json) throws NegativeValueException, ValueTooHighException {
		return Money.getOfferPrice(json.getLong(centsDatabaseKey));
	}
	
}
