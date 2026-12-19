package nl.martijnmuijsers.util.collection;

import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

import org.json.JSONObject;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;


/**
 * This class is a mutable optional value with a default fallback value (that is supplied on demand)
 */
@AllArgsConstructor(access = AccessLevel.PROTECTED)
public class OptionalOrDefault<T> {
	
	protected Optional<T> optionalValue;
	protected Optional<Supplier<T>> optionalDefaultValueSupplier;
	
	public T get() {
		if (optionalValue.isPresent()) {
			return optionalValue.get();
		}
		return optionalDefaultValueSupplier.get().get();
	}
	
	public T orElse(T alternative) {
		if (optionalValue.isPresent()) {
			return optionalValue.get();
		}
		return alternative;
	}
	
	/**
	 * @return whether the optional value is present (returns false if get() has to get the default value)
	 */
	public boolean isPresent() {
		return optionalValue.isPresent();
	}
	
	public void set(T value) {
		this.optionalValue = Optional.of(value);
		this.optionalDefaultValueSupplier = null;
	}
	
	/**
	 * Sets this value, but only if the key is present in the JSON object
	 */
	public void setFromJSON(JSONObject json, String key, BiFunction<JSONObject, String, T> getFunction) {
		if (json.has(key)) {
			set(getFunction.apply(json, key));
		}
	}
	
	/**
	 * Puts this value into the JSON object only if this value is present
	 */
	public void putIntoJSON(JSONObject json, String key) {
		putIntoJSON(json, key, Function.identity());
	}
	
	/**
	 * Puts this value into the JSON object only if this value is present
	 */
	public <U> void putIntoJSON(JSONObject json, String key, Function<T, U> preStorageTranslationFunction) {
		if (isPresent()) {
			json.put(key, preStorageTranslationFunction.apply(get()));
		}
	}
	
	public static <T> OptionalOrDefault<T> of(T value) {
		return new OptionalOrDefault<>(Optional.of(value), Optional.empty());
	}
	
	public static <T> OptionalOrDefault<T> empty(T defaultValue) {
		return empty(() -> defaultValue);
	}
	
	public static <T> OptionalOrDefault<T> empty(Supplier<T> defaultValueSupplier) {
		return new OptionalOrDefault<>(Optional.empty(), Optional.of(defaultValueSupplier));
	}
	
}
