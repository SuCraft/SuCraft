package nl.martijnmuijsers.serializeintosql;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum SQLDataType {

	TEXT("TEXT", (statement, index, value) -> statement.setString(index, (String) value), (result, index) -> result.getString(index)),
	INTEGER("INTEGER", (statement, index, value) -> statement.setInt(index, (Integer) value), (result, index) -> result.getLong(index));

	public final String name;
	public final SetStatementParameterConsumer setStatementParameterConsumer;
	public final GetResultCellFunction getResultCellFunction;

	@FunctionalInterface
	public static interface SetStatementParameterConsumer {

	    public void accept(PreparedStatement statement, int index, Object value) throws SQLException;

	}

	@FunctionalInterface
	public static interface GetResultCellFunction {

	    public Object apply(ResultSet result, int index) throws SQLException;

	}

}
