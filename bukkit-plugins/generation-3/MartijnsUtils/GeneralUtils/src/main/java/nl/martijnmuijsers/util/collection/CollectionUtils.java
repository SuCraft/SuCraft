package nl.martijnmuijsers.util.collection;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

import lombok.experimental.UtilityClass;

@UtilityClass
public final class CollectionUtils {
	
	public <T> ArrayList<T> toArrayList(T[] array) {
		ArrayList<T> arrayList = new ArrayList<>(array.length);
		for (T object : array) {
			arrayList.add(object);
		}
		return arrayList;
	}
	
	public <T> T pickRandom(T[] array) {
		return array[(int) (Math.random()*array.length)];
	}
	
	public <T extends Comparable<T>> List<T> getSorted(Collection<T> collection) {
		List<T> list = new ArrayList<>(collection);
		Collections.sort(list);
		return list;
	}
	
	public <T> List<T> getSorted(Collection<T> collection, Comparator<T> comparator) {
		List<T> list = new ArrayList<>(collection);
		Collections.sort(list, comparator);
		return list;
	}
	
	public <T> T getPrevious(List<T> list, T element) {
		for (int i = 0; i < list.size(); i++) {
			if (list.get(i).equals(element)) {
				return list.get(i == 0 ? list.size() - 1 : i - 1); 
			}
		}
		return null;
	}
	
	public <T> T getNext(List<T> list, T element) {
		for (int i = 0; i < list.size(); i++) {
			if (list.get(i).equals(element)) {
				return list.get(i == list.size() - 1 ? 0 : i + 1); 
			}
		}
		return null;
	}
	
	/**
	 * @param startIndex Inclusive start index
	 * @param endIndex Exclusive end index
	 */
	public <T> List<T> safeSubList(List<T> list, int startIndex, int endIndex) {
		int usedStartIndex = startIndex;
		int usedEndIndex = endIndex;
		if (usedStartIndex < 0) {
			usedStartIndex = 0;
		}
		if (usedStartIndex >= list.size()) {
			return Collections.emptyList();
		}
		if (usedEndIndex <= 0) {
			return Collections.emptyList();
		}
		if (usedEndIndex > list.size()) {
			usedEndIndex = list.size();
		}
		if (usedEndIndex <= usedStartIndex) {
			return Collections.emptyList();
		}
		return list.subList(usedStartIndex, usedEndIndex);
	}
	
	/**
	 * @param startIndex Inclusive start index
	 * @param endIndex Exclusive end index
	 */
	public <T> T[] safeSubArray(T[] array, int startIndex, int endIndex, Function<Integer, T[]> arrayConstructor) {
		int usedStartIndex = startIndex;
		int usedEndIndex = endIndex;
		if (usedStartIndex < 0) {
			usedStartIndex = 0;
		}
		if (usedStartIndex >= array.length) {
			return arrayConstructor.apply(0);
		}
		if (usedEndIndex <= 0) {
			return arrayConstructor.apply(0);
		}
		if (usedEndIndex > array.length) {
			usedEndIndex = array.length;
		}
		if (usedEndIndex <= usedStartIndex) {
			return arrayConstructor.apply(0);
		}
		return Arrays.copyOfRange(array, usedStartIndex, usedEndIndex);
	}
	
}
