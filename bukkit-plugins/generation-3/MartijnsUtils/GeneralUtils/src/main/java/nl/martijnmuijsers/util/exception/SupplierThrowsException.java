package nl.martijnmuijsers.util.exception;

import java.util.function.Supplier;

@FunctionalInterface
public interface SupplierThrowsException<T, E extends Throwable> {
	
	public T get() throws E;
	
	public default Supplier<OrException<T, E>> getOrExceptionSupplier() {
		return () -> OrException.of(this);
	}
	
}
