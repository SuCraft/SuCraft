package nl.martijnmuijsers.util.function;

import java.util.function.Consumer;

import lombok.Value;

@Value
public class FunctionalChainer<T> {
	
	T value;
	
	public FunctionalChainer<T> apply(Consumer<T> consumer) {
		consumer.accept(value);
		return this;
	}
	
	@SafeVarargs
	public static <T> T inline(T value, Consumer<T>... consumers) {
		for (Consumer<T> consumer : consumers) {
			consumer.accept(value);
		}
		return value;
	}
	
}
