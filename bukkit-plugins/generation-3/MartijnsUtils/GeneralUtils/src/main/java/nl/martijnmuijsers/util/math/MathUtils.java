package nl.martijnmuijsers.util.math;

import java.math.BigInteger;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;

import org.jetbrains.annotations.NotNull;

import lombok.experimental.UtilityClass;
import nl.martijnmuijsers.util.collection.Pair;
import nl.martijnmuijsers.util.math.exception.NegativeValueException;
import nl.martijnmuijsers.util.math.exception.NonpositiveValueException;

@UtilityClass
public final class MathUtils {
	
	public final double epsilon = 1e-6;
	
	public final BigInteger
	longMinValueBigInteger = BigInteger.valueOf(Long.MIN_VALUE),
	longMaxValueBigInteger = BigInteger.valueOf(Long.MAX_VALUE);
	
	public boolean wouldAdditionOverflow(long a, long b) {
		return wouldAdditionOverflowLongRange(BigInteger.valueOf(a), BigInteger.valueOf(b));
	}
	
	public boolean wouldAdditionOverflowLongRange(BigInteger a, BigInteger b) {
		return isInLongRange(a.add(b));
	}
	
	public boolean wouldSubtractionOverflow(long a, long b) {
		return wouldSubtractionOverflowLongRange(BigInteger.valueOf(a), BigInteger.valueOf(b));
	}
	
	public boolean wouldSubtractionOverflowLongRange(BigInteger a, BigInteger b) {
		return isInLongRange(a.subtract(b));
	}
	
	public boolean isInLongRange(BigInteger bigInteger) {
		return bigInteger.compareTo(longMinValueBigInteger) >= 0 && bigInteger.compareTo(longMaxValueBigInteger) <= 0;
	}
	
	public boolean isSmallerThanLongMinValue(BigInteger bigInteger) {
		return bigInteger.compareTo(longMinValueBigInteger) < 0;
	}
	
	public boolean isGreaterThanLongMaxValue(BigInteger bigInteger) {
		return bigInteger.compareTo(longMaxValueBigInteger) > 0;
	}
	
	/**
	 * @return The correct answer to max(min(value, Long.MAX_VALUE), Long.MIN_VALUE)
	 */
	public long getClosestLong(BigInteger value) {
		return max(min(value, longMaxValueBigInteger), longMinValueBigInteger).longValue();
	}
	
	public BigInteger min(BigInteger firstValue, BigInteger... otherValues) {
		BigInteger min = firstValue;
		for (BigInteger otherValue : otherValues) {
			if (min.compareTo(otherValue) > 0) {
				min = otherValue;
			}
		}
		return min;
	}
	

	public BigInteger max(BigInteger firstValue, BigInteger... otherValues) {
		BigInteger max = firstValue;
		for (BigInteger otherValue : otherValues) {
			if (max.compareTo(otherValue) < 0) {
				max = otherValue;
			}
		}
		return max;
	}
	
	/**
	 * @return The correct answer to max(min(a+b, Long.MAX_VALUE), Long.MIN_VALUE)
	 */
	public long safelyAdd(long a, long b) {
		return safelyAddLongRange(BigInteger.valueOf(a), BigInteger.valueOf(b));
	}
	
	/**
	 * @return The correct answer to max(min(a+b, Long.MAX_VALUE, max), Long.MIN_VALUE)
	 */
	public long safelyAdd(long a, long b, long max) {
		return Math.min(safelyAdd(a, b), max);
	}
	
	/**
	 * @return The correct answer to max(min(a+b, Long.MAX_VALUE), Long.MIN_VALUE)
	 */
	public long safelyAddLongRange(BigInteger a, BigInteger b) {
		return getClosestLong(a.add(b));
	}

	/**
	 * @return The correct answer to max(min(a-b, Long.MAX_VALUE), Long.MIN_VALUE)
	 */
	public long safelySubtract(long a, long b) {
		return safelySubtractLongRange(BigInteger.valueOf(a), BigInteger.valueOf(b));
	}
	
	/**
	 * @return The correct answer to max(min(a+b, Long.MAX_VALUE), Long.MIN_VALUE, min)
	 */
	public long safelySubtract(long a, long b, long min) {
		return Math.max(safelySubtract(a, b), min);
	}
	
	/**
	 * @return The correct answer to max(min(a-b, Long.MAX_VALUE), Long.MIN_VALUE)
	 */
	public long safelySubtractLongRange(BigInteger a, BigInteger b) {
		return getClosestLong(a.subtract(b));
	}
	
	/**
	 * @throws NonpositiveValueException if the given value is nonpositive
	 */
	public void throwExceptionIfNonpositive(long value) throws NonpositiveValueException {
		if (value <= 0) {
			throw new NonpositiveValueException();
		}
	}
	
	/**
	 * @throws NegativeValueException if the given value is negative
	 */
	public void throwExceptionIfNegative(long value) throws NegativeValueException {
		if (value < 0) {
			throw new NegativeValueException();
		}
	}
	
	public boolean isDivisable(long a, long b) {
		return (a/b)*b == a;
	}
	
	public DecimalFormat createAmericanDecimalFormat(String formatString) {
		DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.getDefault());
		symbols.setDecimalSeparator('.');
		symbols.setGroupingSeparator(',');
		return new DecimalFormat(formatString, symbols);
	}
	
	public int positiveModInt(int x, int mod) {
		int value = x % mod;
		return value < 0 ? value + mod : value;
	}
	
	public long positiveModLong(long x, long mod) {
		long value = x % mod;
		return value < 0 ? value + mod : value;
	}
	
	public boolean isPowerOf(long x, long base) {
		long usedX = x < 0 ? -x : x;
		long usedBase = base < 0 ? -base : base;
		if (usedBase == 0) {
			return usedX == 0;
		}
		if (usedX == 0) {
			return false;
		}
		long reducedX = usedX;
		while (true) {
			if (reducedX == 1) {
				return true;
			}
			if (reducedX % usedBase == 0) {
				reducedX /= usedBase;
				continue;
			}
			return false;
		}
	}
	
	public long gcd(long a, long b) {
		if (b == 0) {
			return a;
		}
		return gcd(b, a%b);
	}
	
	/**
	 * Interpolates the given value according to the points
	 * @param x
	 * @param points Pairs of floating-point values, each signifying an (x, y) point, which must be sorted in ascending order of x
	 * @return The y-value, either an interpolation between two points based on the given x, or the y of the first or last point if the x is out of range
	 */
	public double interpolateLinear(double x, @NotNull List<@NotNull Pair<@NotNull Double, @NotNull Double>> points) {
		// i will be the index of the second point
		for (int i = 0; i < points.size(); i++) {
			if (points.get(i).first() >= x) {
				if (i == 0) {
					return points.get(i).second();
				}
				double interpolation = (x - points.get(i - 1).first()) / (points.get(i).first() - points.get(i - 1).first());
				return interpolation * points.get(i).second() + (1 - interpolation) * points.get(i - 1).second();
			}
		}
		return points.get(points.size() - 1).second();
	}
	
}
