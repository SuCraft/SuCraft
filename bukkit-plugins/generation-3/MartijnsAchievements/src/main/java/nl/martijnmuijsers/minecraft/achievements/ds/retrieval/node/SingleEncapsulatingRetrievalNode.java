package nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node;

import lombok.EqualsAndHashCode;
import lombok.Value;
import lombok.experimental.NonFinal;

@Value@NonFinal
@EqualsAndHashCode(callSuper = false)
public abstract class SingleEncapsulatingRetrievalNode extends RetrievalNode {
	
	public SingleEncapsulatingRetrievalNode(RetrievalNode innerNode) {
		this.innerNode = innerNode;
		this.innerNode.subscribe(this);
	}
	
	protected RetrievalNode innerNode;
	
	public abstract String getFormattedStringName();
	
	@Override
	public String toFormattedString(int tabs) {
		StringBuilder stringBuilder = new StringBuilder("");
		for (int i = 0; i < tabs; i++) {
			stringBuilder.append("  ");
		}
		stringBuilder.append(getFormattedStringName());
		stringBuilder.append("\n");
		stringBuilder.append(innerNode.toFormattedString(tabs + 1));
		return stringBuilder.toString();
	}
	
	@Override
	public String toCondensedString() {
		StringBuilder stringBuilder = new StringBuilder("");
		stringBuilder.append(getFormattedStringName()+"{");
		stringBuilder.append("inner="+innerNode.toCondensedString());
		stringBuilder.append(getFormattedStringName()+"}");
		return stringBuilder.toString();
	}
	
	@Override
	public String toString() {
		return super.toString();
	}
	
}
