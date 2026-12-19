package nl.martijnmuijsers.serializeintosql;

import java.util.function.Function;

import org.json.JSONObject;

public class TextKeyJSONValueTable<LI, I, O> extends TextKeyTextValueTable<LI, I, O> {

	public TextKeyJSONValueTable(Database database, String tableName, Function<LI, String> lookupKeyFunction, Function<I, String> keyFunction, Function<I, JSONObject> valueSerializeFunction, Function<JSONObject, O> valueDeserializeFunction) {
		super(database, tableName, lookupKeyFunction, keyFunction, valueSerializeFunction.andThen(JSONObject::toString), valueDeserializeFunction.compose(JSONObject::new));
	}

	public static <LI, I, O> TextKeyJSONValueTable<LI, I, O> throughLookupFunction(Database database, String tableName, Function<LI, String> lookupKeyFunction, Function<I, LI> keyFunction, Function<I, JSONObject> valueSerializeFunction, Function<JSONObject, O> valueDeserializeFunction) {
		return new TextKeyJSONValueTable<>(database, tableName, lookupKeyFunction, keyFunction.andThen(lookupKeyFunction), valueSerializeFunction, valueDeserializeFunction);
	}

}
