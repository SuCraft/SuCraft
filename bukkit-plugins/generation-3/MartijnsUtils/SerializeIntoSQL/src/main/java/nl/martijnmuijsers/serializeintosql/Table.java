package nl.martijnmuijsers.serializeintosql;

import java.io.IOException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

import lombok.RequiredArgsConstructor;
import nl.martijnmuijsers.util.exception.ExceptionUtils;

/**
 * @param <LI> The type that you want to be able to lookup table rows by (any type for which you provide key serialization)
 * @param <I> The type that you want to save as table rows (any type for which you provide key and value serialization)
 * @param <O> The type that you want to read table rows as (any type for which you provide value deserialization)
 * @param <K> The Java type that corresponds to the SQL data type of the key column (such as String or Long)
 * @param <V> The Java type that corresponds to the SQL data type of the value columN (such as String or Long)
 */
@RequiredArgsConstructor
public class Table<LI, I, O, K, V> implements AbstractTableWithRowLookup<LI, I, O> {

	private static final String keyColumnName = "key";
	private static final String valueColumnName = "value";

	public final Database database;
	public final String tableName;
	public final Function<LI, K> lookupKeyFunction;
	public final Function<I, K> keyFunction;
	public final Function<I, V> valueSerializeFunction;
	public final Function<V, O> valueDeserializeFunction;
	public final SQLDataType keySQLDataType;
	public final SQLDataType valueSQLDataType;

	@Override
	public String getNameInDatabase() {
		return database.name + "/" + tableName;
	}

	/**
	 * This is a blocking method
	 */
	@Override
	public void createIfNotExists() throws IOException, SQLException {
		PreparedStatement statement = database.connectIfNotConnected().prepareStatement(
				"CREATE TABLE IF NOT EXISTS " + tableName + " (" +
				"\"" + keyColumnName + "\" " + keySQLDataType.name + " NOT NULL," +
				"\"" + valueColumnName + "\" " + valueSQLDataType + " NOT NULL," +
				"PRIMARY KEY(\"" + keyColumnName + "\")" +
				");"
		);
		database.runOnDatabaseInteractionThreadBlockingThrowsException(statement::executeUpdate);
	}

	/**
	 * This is a non-blocking method
	 */
	@Override
	public void deleteRow(I obj, Consumer<? super IOException> ioExceptionConsumer, Consumer<? super SQLException> sqlExceptionConsumer) {
		deleteRowByKey(keyFunction.apply(obj), ioExceptionConsumer, sqlExceptionConsumer);
	}

	/**
	 * This is a non-blocking method
	 */
	@Override
	public void deleteRowByLookup(LI obj, Consumer<? super IOException> ioExceptionConsumer, Consumer<? super SQLException> sqlExceptionConsumer) {
		deleteRowByKey(lookupKeyFunction.apply(obj), ioExceptionConsumer, sqlExceptionConsumer);
	}

	/**
	 * This is a non-blocking method
	 */
	public void deleteRowByKey(K sqlKey, Consumer<? super IOException> ioExceptionConsumer, Consumer<? super SQLException> sqlExceptionConsumer) {
		ExceptionUtils.tryExceptIOAndSQL(() -> {
			PreparedStatement statement = database.connectIfNotConnected().prepareStatement("DELETE FROM " + tableName + " WHERE " + keyColumnName + " = ?;");
			keySQLDataType.setStatementParameterConsumer.accept(statement, 1, sqlKey);
			database.runOnDatabaseInteractionThread(() -> ExceptionUtils.tryExceptSQL(statement::executeUpdate, sqlExceptionConsumer));
		}, ioExceptionConsumer, sqlExceptionConsumer);
	}

	/**
	 * This is a non-blocking method
	 */
	@Override
	public void saveRow(I obj, Consumer<? super IOException> ioExceptionConsumer, Consumer<? super SQLException> sqlExceptionConsumer) {
		K sqlKey = keyFunction.apply(obj);
		saveRowWithCustomKey(sqlKey, obj, ioExceptionConsumer, sqlExceptionConsumer);
	}

	/**
	 * This is a non-blocking method
	 * @deprecated Because should only be accessed as a subroutine of saveRow)
	 */
	@Deprecated
	private void saveRowWithCustomKey(K sqlKey, I obj, Consumer<? super IOException> ioExceptionConsumer, Consumer<? super SQLException> sqlExceptionConsumer) {
		ExceptionUtils.tryExceptIOAndSQL(() -> {
			V sqlValue = valueSerializeFunction.apply(obj);
			PreparedStatement statement = database.connectIfNotConnected().prepareStatement("REPLACE INTO " + tableName + " VALUES(?, ?);");
			keySQLDataType.setStatementParameterConsumer.accept(statement, 1, sqlKey);
			keySQLDataType.setStatementParameterConsumer.accept(statement, 2, sqlValue);
			database.runOnDatabaseInteractionThread(() -> ExceptionUtils.tryExceptSQL(statement::executeUpdate, sqlExceptionConsumer));
		}, ioExceptionConsumer, sqlExceptionConsumer);
	}

	/**
	 * This is a blocking method
	 */
	@SuppressWarnings("unchecked")
	public Optional<V> getRowSQLValue(K sqlKey) throws IOException, SQLException {
		PreparedStatement statement = database.connectIfNotConnected().prepareStatement("SELECT * FROM " + tableName + " WHERE " + keyColumnName + " = ?;");
		keySQLDataType.setStatementParameterConsumer.accept(statement, 1, sqlKey);
		try (ResultSet result = database.runOnDatabaseInteractionThreadBlockingReturnsValueThrowsException(statement::executeQuery)) {
			if (result.next()) {
				return Optional.of((V) valueSQLDataType.getResultCellFunction.apply(result, 2));
			}
			return Optional.empty();
		}
	}

	/**
	 * This is a blocking method
	 */
	@Override
	public Optional<O> getRowValueByLookup(LI obj) throws IOException, SQLException {
		return getRowValue(lookupKeyFunction.apply(obj));
	}

	/**
	 * This is a blocking method
	 * @deprecated Because should only be accessed as a subroutine of getRowValueByLookup)
	 */
	@Deprecated
	public Optional<O> getRowValue(K sqlKey) throws IOException, SQLException {
		return getRowSQLValue(sqlKey).map(valueDeserializeFunction);
	}

	/**
	 * This is a blocking method
	 */
	@Override
	@SuppressWarnings("unchecked")
	public List<O> getAllRowValues() throws IOException, SQLException {
		List<O> rows = new ArrayList<>();
		Statement statement = database.connectIfNotConnected().createStatement();
		try (ResultSet result = database.runOnDatabaseInteractionThreadBlockingReturnsValueThrowsException(() -> statement.executeQuery("SELECT * FROM " + tableName))) {
			while (result.next()) {
				rows.add(valueDeserializeFunction.apply((V) valueSQLDataType.getResultCellFunction.apply(result, 2)));
			}
		}
		return rows;
	}

}
