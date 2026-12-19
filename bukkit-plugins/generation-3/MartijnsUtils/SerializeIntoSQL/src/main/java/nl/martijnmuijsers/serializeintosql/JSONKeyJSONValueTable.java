package nl.martijnmuijsers.serializeintosql;

import java.util.function.Function;

import org.json.JSONObject;

public class JSONKeyJSONValueTable<LI, I, O> extends TextKeyJSONValueTable<LI, I, O> {

	public JSONKeyJSONValueTable(Database database, String tableName, Function<LI, JSONObject> lookupKeyFunction, Function<I, JSONObject> keyFunction, Function<I, JSONObject> valueSerializeFunction, Function<JSONObject, O> valueDeserializeFunction) {
		super(database, tableName, lookupKeyFunction.andThen(JSONObject::toString), keyFunction.andThen(JSONObject::toString), valueSerializeFunction, valueDeserializeFunction);
	}

}
