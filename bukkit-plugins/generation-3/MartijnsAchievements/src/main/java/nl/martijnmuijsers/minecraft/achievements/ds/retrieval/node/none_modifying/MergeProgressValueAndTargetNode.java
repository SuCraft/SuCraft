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
public class MergeProgressValueAndTargetNode extends RetrievalNode {
	
	public MergeProgressValueAndTargetNode(RetrievalNode valueNode, RetrievalNode targetNode) {
		this.valueNode = valueNode;
		this.targetNode = targetNode;
		this.valueNode.subscribe(this);
		this.targetNode.subscribe(this);
	}
	
	RetrievalNode valueNode, targetNode;
	
	@Override
	public Optional<Object> get(Player player, Object context, boolean getSetOfPotentiallyRelevantPlayers) {
		return valueNode.get(player, context, getSetOfPotentiallyRelevantPlayers);
	}
	
	@Override
	public Progress getProgress(Player player) {
		//System.out.println("Getting merged progress for " + player.getName() + " for achievement " + this.getOwningAchievementString() + " using " + valueNode.getClass().getSimpleName() + " and " + targetNode.getClass().getSimpleName());
		Progress valueProgress = valueNode.getProgress(player);
		Progress targetProgress = targetNode.getProgress(player);
		if (valueProgress == null || targetProgress == null) {
			return null;
		}
		//System.out.println("-> Merge node got: " + valueProgress + " / " + targetProgress);
		return valueProgress.mergeAsValue(targetProgress);
	}
	
	public static MergeProgressValueAndTargetNode parse(YAMLNode yamlNode, Optional<Class<?>> knownContextType) throws ParseException {
		
		if (!(yamlNode instanceof YAMLMap)) {
			throw new ParseException("Attempted to parse merge progress value and target node from non-map YAML node: " + yamlNode);
		}
		YAMLMap yamlMap = (YAMLMap) yamlNode;
		
		YAMLNode valueYAMLNode = yamlMap.get("value");
		if (valueYAMLNode == null) {
			throw new ParseException("Attempted to parse merge progress value and target node without a value node: " + yamlMap);
		}
		
		YAMLNode targetYAMLNode = yamlMap.get("target");
		if (targetYAMLNode == null) {
			throw new ParseException("Attempted to parse merge progress value and target node without a target node: " + yamlMap);
		}
		
		return new MergeProgressValueAndTargetNode(RetrievalParser.instance().parse(valueYAMLNode, knownContextType), RetrievalParser.instance().parse(targetYAMLNode, knownContextType));
		
	}
	
	@SuppressWarnings("static-method")
	public String getFormattedStringName() {
		return "merge progress value and target";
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
		stringBuilder.append("/target\n");
		stringBuilder.append(targetNode.toFormattedString(tabs + 2));
		return stringBuilder.toString();
	}
	
	@Override
	public String toCondensedString() {
		StringBuilder stringBuilder = new StringBuilder("");
		stringBuilder.append(getFormattedStringName()+"{");
		stringBuilder.append("value="+valueNode.toCondensedString()+",");
		stringBuilder.append("target="+targetNode.toCondensedString()+",");
		stringBuilder.append("}");
		return stringBuilder.toString();
	}
	
	@Override
	public String toString() {
		return super.toString();
	}
	
}
