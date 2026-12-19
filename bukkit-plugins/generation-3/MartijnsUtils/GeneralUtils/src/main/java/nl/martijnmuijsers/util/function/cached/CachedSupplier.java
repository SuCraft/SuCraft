package nl.martijnmuijsers.util.function.cached;

import java.util.function.Supplier;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CachedSupplier<T> implements Supplier<T> {
	
	protected final Supplier<T> supplier;
	protected T supplied;
	protected boolean hasBeenSupplied = false;
	
	@Override
	public T get() {
		if (!hasBeenSupplied) {
			supplied = supplier.get();
			hasBeenSupplied = true;
		}
		return supplied;
	}
	
	/**
	 * @throws NotCachedException if the content has not yet been cached
	 */
	public T getIfCached() throws NotCachedException {
		if (!hasBeenSupplied) {
			throw new NotCachedException();
		}
		return supplied;
	}
	
}
