package nl.martijnmuijsers.util.function;

import java.util.function.Function;

import lombok.experimental.UtilityClass;

@UtilityClass
public class FunctionUtils {
	
	public <I, O> Function<I, O> getNull() {
		return input -> null;
	}
	
}
