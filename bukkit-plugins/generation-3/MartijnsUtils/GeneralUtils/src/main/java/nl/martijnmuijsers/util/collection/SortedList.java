package nl.martijnmuijsers.util.collection;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;

public class SortedList<E> extends ArrayList<E> {
	
	private static final long serialVersionUID = 8951992173254183450L;
	
	protected final Comparator<E> comparator;
	
	public SortedList(Comparator<E> comparator) {
		super();
		this.comparator = comparator;
	}
	
	public SortedList(Collection<? extends E> c, Comparator<E> comparator) {
		super(c);
		this.comparator = comparator;
		sort();
	}
	
	public SortedList(int initialCapacity, Comparator<E> comparator) {
		super(initialCapacity);
		this.comparator = comparator;
	}
	
	@Override
	public boolean add(E e) {
		if (super.add(e)) {
			sort();
			return true;
		}
		return false;
	}
	
	@Override
	public void add(int index, E element) {
		super.add(index, element);
		sort();
	}
	
	@Override
	public boolean addAll(Collection<? extends E> c) {
		if (super.addAll(c)) {
			sort();
			return true;
		}
		return false;
	}
	
	@Override
	public boolean addAll(int index, Collection<? extends E> c) {
		if (super.addAll(index, c)) {
			sort();
			return true;
		}
		return false;
	}
	
	@Override
	public boolean remove(Object o) {
		if (super.remove(o)) { 
			sort();
			return true;
		}
		return false;
	}
	
	@Override
	public E remove(int index) {
		E removed = super.remove(index);
		sort();
		return removed;
	}
	
	@Override
	public boolean removeAll(Collection<?> c) {
		if (super.removeAll(c)) {
			sort();
			return true;
		}
		return false;
	}
	
	@Override
	public void removeRange(int fromIndex, int toIndex) {
		super.removeRange(fromIndex, toIndex);
		sort();
	}
	
	@Override
	public boolean retainAll(Collection<?> c) {
		if (super.retainAll(c)) {
			sort();
			return true;
		}
		return false;
	}
	
	@Override
	public E set(int index, E element) {
		E replaced = super.set(index, element);
		sort();
		return replaced;
	}
	
	@Override
	public SortedList<E> clone() {
		return new SortedList<>(this, comparator);
	}
	
	public void sort() {
		Collections.sort(this, comparator);
	}
	
}
