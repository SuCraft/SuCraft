package nl.martijnmuijsers.serializeintosql;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.function.Consumer;

/**
 * @param <I> The type that you want to save as table rows (any type for which you provide key and value serialization)
 * @param <O> The type that you want to read table rows as (any type for which you provide value deserialization)
 */
public interface AbstractTable<I, O> {

	public String getNameInDatabase();

	public void createIfNotExists() throws IOException, SQLException;

	public default void deleteRow(I obj, Consumer<? super Exception> exceptionConsumer) {
		deleteRow(obj, exceptionConsumer, exceptionConsumer);
	}

	public void deleteRow(I obj, Consumer<? super IOException> ioExceptionConsumer, Consumer<? super SQLException> sqlExceptionConsumer);

	public default void saveRow(I obj, Consumer<? super Exception> exceptionConsumer) {
		saveRow(obj, exceptionConsumer, exceptionConsumer);
	}

	public void saveRow(I obj, Consumer<? super IOException> ioExceptionConsumer, Consumer<? super SQLException> sqlExceptionConsumer);

	public List<O> getAllRowValues() throws IOException, SQLException;

}
