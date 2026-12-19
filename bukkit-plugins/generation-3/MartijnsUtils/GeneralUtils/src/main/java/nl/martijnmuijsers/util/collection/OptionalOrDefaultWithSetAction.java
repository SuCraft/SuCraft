package nl.martijnmuijsers.util.collection;

import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

import org.json.JSONObject;


/**
 * This class also executes an action when the value is set
 */
public class OptionalOrDefaultWithSetAction<T> extends OptionalOrDefault<T> {
	
	protected Runnable setAction;
	
	protected OptionalOrDefaultWithSetAction(Optional<T> optionalValue, Optional<Supplier<T>> optionalDefaultValueSupplier, Runnable setAction) {
		super(optionalValue, optionalDefaultValueSupplier);
		this.setAction = setAction;
	}
	
	@Override
	public void set(T value) {
		set(value, true);
	}
	
	public void set(T value, boolean executeSetAction) {
		super.set(value);
		if (executeSetAction) {
			setAction.run();
		}
	}
	
	public void setFromJSON(JSONObject json, String key, Function<String, T> getFunction, boolean executeSetAction) {
		if (json.has(key)) {
			set(getFunction.apply(key), executeSetAction);
		}
	}
	
	public static <T> OptionalOrDefaultWithSetAction<T> of(T value, Runnable setAction) {
		return new OptionalOrDefaultWithSetAction<>(Optional.of(value), Optional.empty(), setAction);
	}
	
	public static <T> OptionalOrDefaultWithSetAction<T> empty(T defaultValue, Runnable setAction) {
		return empty(() -> defaultValue, setAction);
	}
	
	public static <T> OptionalOrDefaultWithSetAction<T> empty(Supplier<T> defaultValueSupplier, Runnable setAction) {
		return new OptionalOrDefaultWithSetAction<>(Optional.empty(), Optional.of(defaultValueSupplier), setAction);
	}
	
}
