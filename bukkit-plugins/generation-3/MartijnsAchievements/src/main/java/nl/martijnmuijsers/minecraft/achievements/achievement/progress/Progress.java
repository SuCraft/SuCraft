package nl.martijnmuijsers.minecraft.achievements.achievement.progress;

import java.util.Collection;
import java.util.Optional;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import nl.martijnmuijsers.util.math.LongOrDouble;

@Value@NonFinal@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class Progress {
	
	@Getter
	Optional<String> name;
	
	public abstract boolean isInteresting();
	
	public abstract Progress rename(@SuppressWarnings("hiding") Optional<String> name);
	
	/**
	 * @return null if something goes wrong (like sizes don't match properly)
	 */
	public abstract Progress mergeAsValue(Progress o);
	
	/**
	 * @return null if something goes wrong (like sizes don't match properly)
	 */
	public abstract MultiProgress broadcast(int size);
	
	/**
	 * @return null if something goes wrong (like there is no target value)
	 */
	public abstract Progress invert();
	
	public static SingleProgress sum(Collection<Progress> progresses) {
		//System.out.println("Summing progresses: " + progresses);
		if (progresses.isEmpty()) {
			return null;
		}
		LongOrDouble value = LongOrDouble.ZERO;
		LongOrDouble target = LongOrDouble.ZERO;
		for (Progress progress : progresses) {
			if (progress == null) {
				return null;
			}
			if (!(progress instanceof SingleProgress)) {
				progress = sum(((MultiProgress) progress).getSubprogresses());
			}
			if (progress == null) {
				return null;
			}
			SingleProgress singleProgress = (SingleProgress) progress;
			value = value.add(singleProgress.getValue());
			target = target.add(singleProgress.getTarget());
		}
		return new SingleProgress(Optional.empty(), value, target);
	}
	
}
