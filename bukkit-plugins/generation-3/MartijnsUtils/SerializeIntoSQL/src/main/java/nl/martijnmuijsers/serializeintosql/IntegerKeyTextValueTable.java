package nl.martijnmuijsers.serializeintosql;

import java.util.function.Function;

public class IntegerKeyTextValueTable<LI, I, O> extends Table<LI, I, O, Integer, String> {

	public IntegerKeyTextValueTable(Database database, String tableName, Function<LI, Integer> lookupKeyFunction, Function<I, Integer> keyFunction, Function<I, String> valueSerializeFunction, Function<String, O> valueDeserializeFunction) {
		super(database, tableName, lookupKeyFunction, keyFunction, valueSerializeFunction, valueDeserializeFunction, SQLDataType.INTEGER, SQLDataType.TEXT);
	}

}
