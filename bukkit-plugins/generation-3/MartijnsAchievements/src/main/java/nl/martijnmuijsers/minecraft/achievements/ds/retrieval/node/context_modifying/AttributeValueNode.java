package nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.context_modifying;

import java.util.Arrays;
import java.util.Optional;

import org.bukkit.attribute.Attributable;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;

import lombok.EqualsAndHashCode;
import lombok.Value;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.RetrievalParser;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.RetrievalNode;
import nl.martijnmuijsers.util.exception.ParseException;
import nl.martijnmuijsers.util.io.yaml.YAMLNode;

@Value
@EqualsAndHashCode(callSuper = false)
public class AttributeValueNode extends ContextModifyingSingleEncapsulatingRetrievalNode {
	
	public AttributeValueNode(RetrievalNode innerNode, Attribute attribute) {
		super(innerNode);
		this.attribute = attribute;
	}
	
	Attribute attribute;
	
	@Override
	public Optional<Object> get(Player player, Object context, boolean getSetOfPotentiallyRelevantPlayers) {
		if (!(context instanceof Attributable)) {
			return Optional.empty();
		}
		Double newContext = ((Attributable) context).getAttribute(attribute).getValue();
		return innerNode.get(player, newContext, getSetOfPotentiallyRelevantPlayers);
	}
	
	public static AttributeValueNode parse(String attributeName, YAMLNode innerYAMLNode) throws ParseException {
		Attribute attribute = null;
		try {
			attribute = Attribute.valueOf(attributeName);
		} catch (IllegalArgumentException e) {
			throw new ParseException("Attempted to parse get attribute value node with an attribute name ('" + attributeName + "') that is not defined (should be one of: " + Arrays.toString(Attribute.values()) + "): " + innerYAMLNode, e);
		}
		return new AttributeValueNode(RetrievalParser.instance().parse(innerYAMLNode, Optional.of(Double.class)), attribute);
	}
	
	@Override
	public String getFormattedStringName() {
		return "getAttributeValue(" + attribute.name() + ")";
	}
	
	@Override
	public String toString() {
		return super.toString();
	}
	
}
