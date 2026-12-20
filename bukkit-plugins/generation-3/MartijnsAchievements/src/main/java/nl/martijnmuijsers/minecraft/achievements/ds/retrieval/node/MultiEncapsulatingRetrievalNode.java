package nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node;

import java.util.List;

import lombok.EqualsAndHashCode;
import lombok.Value;
import lombok.experimental.NonFinal;

@NonFinal@Value
@EqualsAndHashCode(callSuper = false)
public abstract class MultiEncapsulatingRetrievalNode extends RetrievalNode {
	
	public MultiEncapsulatingRetrievalNode(List<RetrievalNode> innerNodes) {
		this.innerNodes = innerNodes;
		for (RetrievalNode innerNode : this.innerNodes) {
			innerNode.subscribe(this);
		}
	}
	
	protected List<RetrievalNode> innerNodes;
	
	public abstract String getFormattedStringName();
	
	@Override
	public String toFormattedString(int tabs) {
		StringBuilder stringBuilder = new StringBuilder("");
		for (int i = 0; i < tabs; i++) {
			stringBuilder.append("  ");
		}
		stringBuilder.append(getFormattedStringName());
		stringBuilder.append("\n");
		stringBuilder.append(getInnerNodesFormattedString(tabs + 1));
		return stringBuilder.toString();
	}
	
	public String getInnerNodesFormattedString(int tabs) {
		StringBuilder stringBuilder = new StringBuilder("");
		for (RetrievalNode innerNode : innerNodes) {
			for (int i = 0; i < tabs; i++) {
				stringBuilder.append("  ");
			}
			stringBuilder.append("-\n");
			stringBuilder.append(innerNode.toFormattedString(tabs + 1));
		}
		return stringBuilder.toString();
	}
	
	@Override
	public String toCondensedString() {
		StringBuilder stringBuilder = new StringBuilder("");
		stringBuilder.append(getFormattedStringName()+"{");
		stringBuilder.append("inner=["+getInnerNodesCondensedString()+"]");
		stringBuilder.append("}");
		return stringBuilder.toString();
	}
	
	public String getInnerNodesCondensedString() {
		StringBuilder stringBuilder = new StringBuilder("");
		for (RetrievalNode innerNode : innerNodes) {
			stringBuilder.append(innerNode.toCondensedString());
			stringBuilder.append(",");
		}
		return stringBuilder.toString();
	}
	
	@Override
	public String toString() {
		return super.toString();
	}
	
}
