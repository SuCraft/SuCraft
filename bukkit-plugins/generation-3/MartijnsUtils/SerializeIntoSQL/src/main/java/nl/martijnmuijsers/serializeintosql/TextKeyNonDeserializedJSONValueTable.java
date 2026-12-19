package nl.martijnmuijsers.serializeintosql;

import java.util.function.Function;

import org.json.JSONObject;

public class TextKeyNonDeserializedJSONValueTable<LI, I> extends TextKeyJSONValueTable<LI, I, JSONObject> {

	public TextKeyNonDeserializedJSONValueTable(Database database, String tableName, Function<LI, String> lookupKeyFunction, Function<I, String> keyFunction, Function<I, JSONObject> valueSerializeFunction) {
		super(database, tableName, lookupKeyFunction, keyFunction, valueSerializeFunction, Function.identity());
	}

	public static <LI, I> TextKeyNonDeserializedJSONValueTable<LI, I> throughLookupFunction(Database database, String tableName, Function<LI, String> lookupKeyFunction, Function<I, LI> keyFunction, Function<I, JSONObject> valueSerializeFunction) {
		return new TextKeyNonDeserializedJSONValueTable<>(database, tableName, lookupKeyFunction, keyFunction.andThen(lookupKeyFunction), valueSerializeFunction);
	}

}
