package nl.martijnmuijsers.serializeintosql;

import java.util.function.Function;

public class TextKeyTextValueTable<LI, I, O> extends Table<LI, I, O, String, String> {

	public TextKeyTextValueTable(Database database, String tableName, Function<LI, String> lookupKeyFunction, Function<I, String> keyFunction, Function<I, String> valueSerializeFunction, Function<String, O> valueDeserializeFunction) {
		super(database, tableName, lookupKeyFunction, keyFunction, valueSerializeFunction, valueDeserializeFunction, SQLDataType.TEXT, SQLDataType.TEXT);
	}

}
