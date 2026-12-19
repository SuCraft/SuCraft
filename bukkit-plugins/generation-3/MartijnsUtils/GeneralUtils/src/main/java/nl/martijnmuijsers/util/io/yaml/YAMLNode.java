package nl.martijnmuijsers.util.io.yaml;

public interface YAMLNode {
	
	public YAMLNode merge(YAMLNode otherYAMLNode);
	
	public default String toFormattedString() {
		return toFormattedString(0);
	}
	
	public String toFormattedString(int tabs);
	
}
