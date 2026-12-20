package nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.none_modifying;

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
public class ExplicitProgressNode extends RetrievalNode {
	
	public ExplicitProgressNode(RetrievalNode valueNode, RetrievalNode progressNode) {
		this.valueNode = valueNode;
		this.progressNode = progressNode;
		this.valueNode.subscribe(this);
	}
	
	RetrievalNode valueNode, progressNode;
	
	@Override
	public Optional<Object> get(Player player, Object context, boolean getSetOfPotentiallyRelevantPlayers) {
		return valueNode.get(player, context, getSetOfPotentiallyRelevantPlayers);
	}
	
	@Override
	public Progress getProgress(Player player) {
		//System.out.println("Getting explicit progress for " + player.getName() + " for achievement " + this.getOwningAchievementString());
		//System.out.println("-> Returning: " + progressNode.getProgress(player));
		return progressNode.getProgress(player);
	}
	
	public static ExplicitProgressNode parse(YAMLNode yamlNode, Optional<Class<?>> knownContextType) throws ParseException {
		
		if (!(yamlNode instanceof YAMLMap)) {
			throw new ParseException("Attempted to parse explicit progress node from non-map YAML node: " + yamlNode);
		}
		YAMLMap yamlMap = (YAMLMap) yamlNode;
		
		YAMLNode valueYAMLNode = yamlMap.get("value");
		if (valueYAMLNode == null) {
			throw new ParseException("Attempted to parse explicit progress node without a value node: " + yamlMap);
		}
		
		YAMLNode progressYAMLNode = yamlMap.get("progress");
		if (progressYAMLNode == null) {
			throw new ParseException("Attempted to parse explicit progress node without a progress node: " + yamlMap);
		}
		
		return new ExplicitProgressNode(RetrievalParser.instance().parse(valueYAMLNode, knownContextType), RetrievalParser.instance().parse(progressYAMLNode, knownContextType));
		
	}
	
	@SuppressWarnings("static-method")
	public String getFormattedStringName() {
		return "explicit progress";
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
		stringBuilder.append("/value\n");
		stringBuilder.append(valueNode.toFormattedString(tabs + 2));
		for (int i = 0; i < tabs + 1; i++) {
			stringBuilder.append("  ");
		}
		stringBuilder.append("/progress\n");
		stringBuilder.append(progressNode.toFormattedString(tabs + 2));
		return stringBuilder.toString();
	}
	
	@Override
	public String toCondensedString() {
		StringBuilder stringBuilder = new StringBuilder("");
		stringBuilder.append(getFormattedStringName()+"{");
		stringBuilder.append("value="+valueNode.toCondensedString()+",");
		stringBuilder.append("progress="+progressNode.toCondensedString()+",");
		stringBuilder.append("}");
		return stringBuilder.toString();
	}
	
	@Override
	public String toString() {
		return super.toString();
	}
	
}
