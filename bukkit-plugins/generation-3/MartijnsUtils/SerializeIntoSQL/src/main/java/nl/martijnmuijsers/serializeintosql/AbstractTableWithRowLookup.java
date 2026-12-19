package nl.martijnmuijsers.serializeintosql;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * @param <LI> The type that you want to be able to lookup table rows by (any type for which you provide key serialization)
 * @param <I> The type that you want to save as table rows (any type for which you provide key and value serialization)
 * @param <O> The type that you want to read table rows as (any type for which you provide value deserialization)
 */
public interface AbstractTableWithRowLookup<LI, I, O> extends AbstractTable<I, O> {

	public default void deleteRowByLookup(LI obj, Consumer<? super Exception> exceptionConsumer) {
		deleteRowByLookup(obj, exceptionConsumer, exceptionConsumer);
	}

	public void deleteRowByLookup(LI obj, Consumer<? super IOException> ioExceptionConsumer, Consumer<? super SQLException> sqlExceptionConsumer);

	public Optional<O> getRowValueByLookup(LI obj) throws IOException, SQLException;

}
