package nl.martijnmuijsers.minecraft.achievements.stat.parameter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import lombok.EqualsAndHashCode;
import nl.martijnmuijsers.util.collection.Pair;

@EqualsAndHashCode
public class FilledInStatParameterValues {
	
	public static final Comparator<Pair<StatParameter, StatParameterValue>> pairComparator = Pair.naturalOrderComparator(true);
	
	public FilledInStatParameterValues(List<Pair<StatParameter, StatParameterValue>> list) {
		this.list = new ArrayList<>(list);
		Collections.sort(this.list, pairComparator);
		for (int i = 0; i < list.size()-1; i++) {
			if (list.get(i).first().equals(list.get(i+1).first())) {
				throw new IllegalArgumentException("Instantiated filled in parameter values where a parameter occured more than once");
			}
		}
	}
	
	private final List<Pair<StatParameter, StatParameterValue>> list;
	
	public List<Pair<StatParameter, StatParameterValue>> getList() {
		return Collections.unmodifiableList(list);
	}
	
	public Optional<StatParameterValue> getValue(StatParameter parameter) {
		for (Pair<StatParameter, StatParameterValue> parameterWithValue : list) {
			if (parameterWithValue.first().equals(parameter)) {
				return Optional.of(parameterWithValue.second());
			}
		}
		return Optional.empty();
	}
	
	public boolean fulfills(FilledInStatParameterValues requiredFilledInParameterValues) {
		for (Pair<StatParameter, StatParameterValue> parameterWithValue : requiredFilledInParameterValues.getList()) {
			if (!parameterWithValue.second().isCatchAll()) {
				Optional<StatParameterValue> optionalValue = getValue(parameterWithValue.first());
				if (!optionalValue.isPresent() || !optionalValue.get().equals(parameterWithValue.second())) {
					return false;
				}
			}
		}
		return true;
	}
	
	@Override
	public String toString() {
		return getList().stream().map(pair -> pair.first().getName()+"="+pair.second()).collect(Collectors.toList()).toString();
	}
	
}
