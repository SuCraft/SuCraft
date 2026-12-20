package nl.martijnmuijsers.minecraft.achievements.achievement.progress;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

@EqualsAndHashCode(callSuper = true)
@ToString
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
@Getter
public class MultiProgress extends Progress {
	
	protected MultiProgress(Optional<String> name, List<Progress> subprogresses) {
		super(name);
		this.subprogresses = subprogresses;
	}
	
	List<Progress> subprogresses;
	
	@Override
	public boolean isInteresting() {
		if (subprogresses.isEmpty()) {
			return false;
		}
		if (subprogresses.size() == 1) {
			return subprogresses.get(0).isInteresting();
		}
		return true;
	}
	
	@Override
	public MultiProgress rename(@SuppressWarnings("hiding") Optional<String> name) {
		return new MultiProgress(name, subprogresses);
	}
	
	public static MultiProgress withoutName(List<Progress> subprogresses) {
		return new MultiProgress(Optional.empty(), subprogresses);
	}
	
	@Override
	public Progress mergeAsValue(Progress o) {
		int newSize = Math.max(subprogresses.size(), (o instanceof MultiProgress) ? ((MultiProgress) o).subprogresses.size() : 1);
		MultiProgress broadcastedThis = this.broadcast(newSize);
		MultiProgress broadcastedOther = o.broadcast(newSize);
		if (broadcastedThis == null || broadcastedOther == null) {
			return null;
		}
		List<Progress> newSubprogresses = new ArrayList<>();
		for (int i = 0; i < broadcastedThis.subprogresses.size(); i++) {
			newSubprogresses.add(broadcastedThis.subprogresses.get(i).mergeAsValue(broadcastedOther.subprogresses.get(i)));
		}
		return new MultiProgress(name, newSubprogresses);
	}
	
	@Override
	public MultiProgress broadcast(int size) {
		if (subprogresses.size() == 1) {
			List<Progress> newSubprogresses = new ArrayList<>();
			for (int i = 0; i < size; i++) {
				newSubprogresses.add(subprogresses.get(0));
			}
			return new MultiProgress(name, newSubprogresses);
		} else if (subprogresses.size() == size) {
			return this;
		}
		return null;
	}
	
	@Override
	public MultiProgress invert() {
		List<Progress> newSubprogresses = new ArrayList<>();
		for (Progress subprogress : subprogresses) {
			Progress invertedSubprogress = subprogress.invert();
			if (invertedSubprogress == null) {
				return null;
			}
			newSubprogresses.add(invertedSubprogress);
		}
		return new MultiProgress(name, newSubprogresses);
	}
	
}
