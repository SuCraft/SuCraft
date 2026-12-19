package nl.martijnmuijsers.util.collection;

import lombok.experimental.UtilityClass;

@UtilityClass
public class EnumUtils {
	
	@SuppressWarnings("unchecked")
	public <E extends Enum<E>> E getPrevious(E e) {
		Enum<E>[] elements = e.getClass().getEnumConstants();
		int nextI = e.ordinal()-1;
		if (nextI == -1) {
			nextI = elements.length-1;
		}
		return (E) (elements[nextI]);
	}
	
	@SuppressWarnings("unchecked")
	public <E extends Enum<E>> E getNext(E e) {
		Enum<E>[] elements = e.getClass().getEnumConstants();
		int nextI = e.ordinal()+1;
		if (nextI == elements.length) {
			nextI = 0;
		}
		return (E) (elements[nextI]);
	}
	
}
