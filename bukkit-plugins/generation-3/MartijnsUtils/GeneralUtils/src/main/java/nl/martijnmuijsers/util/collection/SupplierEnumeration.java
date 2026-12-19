package nl.martijnmuijsers.util.collection;

import java.util.Enumeration;
import java.util.Iterator;
import java.util.function.Supplier;

import lombok.RequiredArgsConstructor;
import lombok.Value;

@Value
@RequiredArgsConstructor
public class SupplierEnumeration<T> implements Enumeration<T> {
	
	public SupplierEnumeration(Iterable<Supplier<T>> iterable) {
		this(iterable.iterator());
	}
	
	Iterator<Supplier<T>> iterator;
	
	@Override
	public boolean hasMoreElements() {
		return iterator.hasNext();
	}
	
	@Override
	public T nextElement() {
		return iterator.next().get();
	}
	
}
