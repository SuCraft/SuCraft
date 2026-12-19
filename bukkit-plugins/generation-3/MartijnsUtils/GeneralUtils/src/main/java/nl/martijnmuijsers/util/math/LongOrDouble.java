package nl.martijnmuijsers.util.math;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import nl.martijnmuijsers.util.io.yaml.YAMLValue;
import nl.martijnmuijsers.util.string.StringUtils;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Getter@Accessors(fluent = true)
public class LongOrDouble implements Comparable<LongOrDouble> {
	
	public static final double epsilon = 1e-8;
	
	public static final LongOrDouble
	ZERO = new LongOrDouble(0L),
	ONE = new LongOrDouble(1L),
	NAN = new LongOrDouble(Double.NaN);
	
	long longValue;
	double doubleValue;
	
	public LongOrDouble(long value) {
		this.longValue = value;
		this.doubleValue = value;
	}
	
	public LongOrDouble(double value) {
		this.doubleValue = value;
		if (Double.isNaN(doubleValue)) {
			this.longValue = 0;
		} else {
			this.longValue = Math.round(value);
		}
	}
	
	public boolean isLong() {
		if (isNaN()) {
			return false;
		}
		return Math.abs(longValue-doubleValue) < epsilon;
	}
	
	public boolean isNaN() {
		return Double.isNaN(doubleValue);
	}
	
	public double value() {
		if (isLong()) {
			return longValue;
		}
		return doubleValue;
	}
	
	public LongOrDouble add(LongOrDouble o) {
		if (isLong() && o.isLong()) {
			return new LongOrDouble(longValue+o.longValue);
		}
		return new LongOrDouble(value()+o.value());
	}
	
	public LongOrDouble subtract(LongOrDouble o) {
		if (isLong() && o.isLong()) {
			return new LongOrDouble(longValue-o.longValue);
		}
		return new LongOrDouble(value()-o.value());
	}
	
	public LongOrDouble multiply(LongOrDouble o) {
		if (isLong() && o.isLong()) {
			return new LongOrDouble(longValue*o.longValue);
		}
		return new LongOrDouble(value()*o.value());
	}
	
	public LongOrDouble divide(LongOrDouble o) {
		if (isLong() && o.isLong()) {
			return new LongOrDouble(longValue/o.longValue);
		}
		return new LongOrDouble(value()/o.value());
	}
	
	public String toUnformattedString() {
		if (isLong()) {
			return longValue+"";
		}
		return doubleValue+"";
	}
	
	@Override
	public String toString() {
		return StringUtils.format(value());
		/*if (isLong()) {
			return longValue+"";
		}
		return doubleValue+"";*/
	}
	
	public String toString(int maxFractionDigits) {
		return StringUtils.format(value(), maxFractionDigits);
		/*if (isLong()) {
			return longValue+"";
		}
		return StringUtils.format(doubleValue, maxFractionalDigits);*/
	}
	
	public String toString(int maxFractionDigits, boolean useGrouping) {
		return StringUtils.format(value(), maxFractionDigits, useGrouping);
	}
	
	@Override
	public int hashCode() {
		return (int) longValue;
	}
	
	@Override
	public boolean equals(@Nullable Object obj) {
		if (!(obj instanceof LongOrDouble)) {
			return false;
		}
		LongOrDouble o = (LongOrDouble) obj;
		if (isLong() && o.isLong()) {
			return longValue == o.longValue;
		}
		return value() == o.value();
	}
	
	@Override
	public int compareTo(@NotNull LongOrDouble o) {
		if (isLong() && o.isLong()) {
			return Long.compare(longValue, o.longValue);
		}
		return Double.compare(value(), o.value());
	}
	
	/**
	 * @return null if the object is not a valid long or double
	 */
	public static @Nullable LongOrDouble fromObject(@Nullable Object obj) {
		if (obj instanceof LongOrDouble) {
			return (LongOrDouble) obj;
		}
		if (obj instanceof Number) {
			if (obj instanceof Byte || obj instanceof Short || obj instanceof Integer || obj instanceof Long) {
				return new LongOrDouble(((Number) obj).longValue());
			}
			return new LongOrDouble(((Number) obj).doubleValue());
		}
		if (obj instanceof String) {
			return fromString((String) obj);
		}
		if (obj instanceof YAMLValue) {
			return fromObject(((YAMLValue) obj).getValue());
		}
		return null;
	}
	
	/**
	 * @return null if the string is not a valid long or double
	 */
	public static @Nullable LongOrDouble fromString(@Nullable String str) {
		try {
			return new LongOrDouble(Long.parseLong(str));
		} catch (@SuppressWarnings("unused") Exception e) {}
		try {
			return new LongOrDouble(Double.parseDouble(str));
		} catch (@SuppressWarnings("unused") Exception e) {}
		return null;
	}
	
	public static @NotNull LongOrDouble max(@NotNull LongOrDouble a, @NotNull LongOrDouble b) {
		if (a.isNaN() || b.isNaN()) {
			return NAN;
		}
		if (a.isLong() && b.isLong()) {
			return new LongOrDouble(Math.max(a.longValue(), b.longValue()));
		}
		return new LongOrDouble(Math.max(a.value(), b.value()));
	}
	
}
