package nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_modifying;

import java.util.Optional;

import org.bukkit.entity.Player;

import lombok.EqualsAndHashCode;
import lombok.Value;
import nl.martijnmuijsers.minecraft.achievements.achievement.progress.Progress;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.RetrievalParser;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.RetrievalNode;
import nl.martijnmuijsers.util.exception.ParseException;
import nl.martijnmuijsers.util.io.yaml.YAMLMap;
import nl.martijnmuijsers.util.io.yaml.YAMLNode;

@Value
@EqualsAndHashCode(callSuper = false)
public class UseAndIgnoreNode extends RetrievalNode {
	
	public UseAndIgnoreNode(RetrievalNode useNode, RetrievalNode ignoreNode) {
		this.useNode = useNode;
		this.ignoreNode = ignoreNode;
		this.useNode.subscribe(this);
		this.ignoreNode.subscribe(this);
	}
	
	RetrievalNode useNode, ignoreNode;
	
	@Override
	public Optional<Object> get(Player player, Object context, boolean getSetOfPotentiallyRelevantPlayers) {
		return useNode.get(player, context, getSetOfPotentiallyRelevantPlayers);
	}
	
	@Override
	public Progress getProgress(Player player) {
		return useNode.getProgress(player);
	}
	
	public static UseAndIgnoreNode parse(YAMLNode yamlNode, Optional<Class<?>> knownContextType) throws ParseException {
		
		if (!(yamlNode instanceof YAMLMap)) {
			throw new ParseException("Attempted to parse use and ignore node from non-map YAML node: " + yamlNode);
		}
		YAMLMap yamlMap = (YAMLMap) yamlNode;
		
		YAMLNode useYAMLNode = yamlMap.get("use");
		if (useYAMLNode == null) {
			throw new ParseException("Attempted to parse use and ignore node without a use node: " + yamlMap);
		}
		
		YAMLNode ignoreYAMLNode = yamlMap.get("ignore");
		if (ignoreYAMLNode == null) {
			throw new ParseException("Attempted to parse use and ignore node without an ignore node: " + yamlMap);
		}
		
		return new UseAndIgnoreNode(RetrievalParser.instance().parse(useYAMLNode, knownContextType), RetrievalParser.instance().parse(ignoreYAMLNode, knownContextType));
		
	}
	
	@SuppressWarnings("static-method")
	public String getFormattedStringName() {
		return "use and ignore";
	}
	
	@Override
	public String toFormattedString(int tabs) {
		StringBuilder stringBuilder = new StringBuilder("");
		for (int i = 0; i < tabs; i++) {
			stringBuilder.append("  ");
		}
		stringBuilder.append(getFormattedStringName()+"\n");
		for (int i = 0; i < tabs + 1; i++) {
			stringBuilder.append("  ");
		}
		stringBuilder.append("/use\n");
		stringBuilder.append(useNode.toFormattedString(tabs + 2));
		for (int i = 0; i < tabs + 1; i++) {
			stringBuilder.append("  ");
		}
		stringBuilder.append("/ignore\n");
		stringBuilder.append(ignoreNode.toFormattedString(tabs + 2));
		return stringBuilder.toString();
	}
	
	@Override
	public String toCondensedString() {
		StringBuilder stringBuilder = new StringBuilder("");
		stringBuilder.append(getFormattedStringName()+"{");
		stringBuilder.append("use="+useNode.toCondensedString()+",");
		stringBuilder.append("ignore="+ignoreNode.toCondensedString()+",");
		stringBuilder.append("}");
		return stringBuilder.toString();
	}
	
	@Override
	public String toString() {
		return super.toString();
	}
	
}
