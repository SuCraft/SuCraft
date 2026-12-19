package nl.martijnmuijsers.util.collection;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Spliterator;
import java.util.stream.Stream;

public interface ImmutableList<E> extends Iterable<E> {
	
	// Query Operations
	
	int size();
	
	boolean isEmpty();
	
	boolean contains(Object o);
	
	@Override
	Iterator<E> iterator();
	
	Object[] toArray();
	
	<T> T[] toArray(T[] a);
	
	// Bulk Operations
	
	boolean containsAll(Collection<?> c);
	
	// Comparison and hashing
	
	@Override
	boolean equals(Object o);
	
	@Override
	int hashCode();
	
	// Positional Access Operations
	
	E get(int index);
	
	// Search Operations
	
	int indexOf(Object o);
	
	int lastIndexOf(Object o);
	
	// List Iterators
	
    ListIterator<E> listIterator();
    
    ListIterator<E> listIterator(int index);
    
    // View
    
    List<E> subList(int fromIndex, int toIndex);
    
    @Override
	Spliterator<E> spliterator();
    
    Stream<E> stream();
	
}
