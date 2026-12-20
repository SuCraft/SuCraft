package nl.martijnmuijsers.minecraft.achievements.stat.parameter;

import lombok.Value;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.RetrievalNode;

@Value
public class StatParameter implements Comparable<StatParameter> {
	
	String statId;
	String name;
	transient RetrievalNode getter;
	
	public boolean isReal() {
		return getter != null;
	}
	
	@Override
	public int compareTo(StatParameter o) {
		int statIdCompare = statId.compareTo(o.statId);
		if (statIdCompare != 0) {
			return statIdCompare;
		}
		return name.compareTo(o.name);
	}
	
}
