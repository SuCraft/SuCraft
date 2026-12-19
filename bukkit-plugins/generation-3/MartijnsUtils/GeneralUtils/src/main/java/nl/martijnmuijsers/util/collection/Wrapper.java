package nl.martijnmuijsers.util.collection;

import java.util.function.Supplier;

import org.jetbrains.annotations.NotNull;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Wrapper<T> {

	T value;

	public @NotNull Supplier<T> getValueSupplier() {
		return this::getValue;
	}

}
