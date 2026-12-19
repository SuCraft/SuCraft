package nl.martijnmuijsers.util.exception;

import java.util.Optional;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class OrException<T, E extends Throwable> {
	
	@Getter
	private final Optional<T> value;
	@Getter
	private final Optional<E> exception;
	
	public void throwException() throws E {
		if (exception.isPresent()) {
			throw exception.get();
		}
	}
	
	public static <T, E extends Throwable> OrException<T, E> ofValue(T value) {
		return new OrException<>(Optional.of(value), Optional.empty());
	}
	
	public static <T, E extends Throwable> OrException<T, E> ofException(E exception) {
		return new OrException<>(Optional.empty(), Optional.of(exception));
	}
	
	@SuppressWarnings("unchecked")
	public static <T, E extends Throwable> OrException<T, E> of(SupplierThrowsException<T, E> runnable) {
		try {
			return ofValue(runnable.get());
		} catch (Throwable e) {
			return ofException((E) e);
		}
	}
	
}
