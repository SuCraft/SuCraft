package nl.martijnmuijsers.minecraft.achievements.achievement.progress;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.jetbrains.annotations.Nullable;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;
import nl.martijnmuijsers.util.math.LongOrDouble;

@EqualsAndHashCode(callSuper = true)
@ToString
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
@Getter
public class SingleProgress extends Progress {
	
	protected SingleProgress(Optional<String> name, LongOrDouble value, LongOrDouble target) {
		super(name);
		LongOrDouble valueNotLargerThanTarget = value;
		if (!target.isNaN()) {
			if (value.compareTo(target) > 0) {
				valueNotLargerThanTarget = target;
			}
		}
		this.value = valueNotLargerThanTarget;
		this.target = target;
	}
	
	LongOrDouble value, target;
	
	@Override
	public boolean isInteresting() {
		return (!(value.equals(LongOrDouble.ZERO) && target.equals(LongOrDouble.ONE)));
	}
	
	@Override
	public SingleProgress rename(@SuppressWarnings("hiding") Optional<String> name) {
		return new SingleProgress(name, value, target);
	}
	
	public static SingleProgress withoutName(LongOrDouble value, LongOrDouble target) {
		return new SingleProgress(Optional.empty(), value, target);
	}
	
	public static SingleProgress bySingleValue(LongOrDouble value) {
		return withoutName(value, LongOrDouble.NAN);
	}
	
	public static SingleProgress bySingleValue(long value) {
		return bySingleValue(new LongOrDouble(value));
	}
	
	public static SingleProgress bySingleValue(double value) {
		return bySingleValue(new LongOrDouble(value));
	}
	
	/**
	 * @return null if value is not a valid number
	 */
	public static @Nullable SingleProgress bySingleValue(@Nullable Object value) {
		//System.out.println("Getting single value from '" + value + "' (" + ((value == null) ? "null" : value.getClass().getName()) + ")");
		LongOrDouble number = LongOrDouble.fromObject(value);
		if (number == null) {
			return null;
		}
		return bySingleValue(number);
	}
	
	@Override
	public Progress mergeAsValue(Progress o) {
		if (o instanceof MultiProgress) {
			return broadcast(((MultiProgress) o).subprogresses.size()).mergeAsValue(o);
		}
		return new SingleProgress(name, value, ((SingleProgress) o).value);
	}
	
	@Override
	public MultiProgress broadcast(int size) {
		List<Progress> subprogresses = new ArrayList<>();
		for (int i = 0; i < size; i++) {
			subprogresses.add(this);
		}
		return new MultiProgress(name, subprogresses);
	}
	
	@Override
	public SingleProgress invert() {
		if (value.isNaN()) {
			return null;
		}
		return new SingleProgress(name, target.subtract(value), target);
	}
	
}
