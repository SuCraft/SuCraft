package nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.context_modifying;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.entity.Player;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.RetrievalParser;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.RetrievalNode;
import nl.martijnmuijsers.util.exception.ParseException;
import nl.martijnmuijsers.util.io.yaml.YAMLNode;

@Value
@EqualsAndHashCode(callSuper = false)
public class StaticContextNode extends ContextModifyingSingleEncapsulatingRetrievalNode {
	
	@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
	@RequiredArgsConstructor
	@Getter
	public static enum StaticContext {
		
		SERVER("server", Bukkit::getServer, Optional.of(Server.class));
		
		String name;
		Supplier<Object> getter;
		Optional<Class<?>> knownOutputType;
		
		public static final Map<String, StaticContext> valuesByName;
		static {
			valuesByName = new HashMap<>();
			for (StaticContext staticContext : values()) {
				valuesByName.put(staticContext.getName(), staticContext);
			}
		}
		
	}
	
	public StaticContextNode(RetrievalNode innerNode, StaticContext staticContext) {
		super(innerNode);
		this.staticContext = staticContext;
	}
	
	StaticContext staticContext;
	
	@Override
	public Optional<Object> get(Player player, Object context, boolean getSetOfPotentiallyRelevantPlayers) {
		//System.out.println("Getting static context " + staticContext.getName() + " and calling " + innerNode.getClass().getSimpleName());
		return innerNode.get(player, staticContext.getGetter().get(), getSetOfPotentiallyRelevantPlayers);
	}
	
	public static StaticContextNode parse(String staticContextName, YAMLNode innerYAMLNode) throws ParseException {
		StaticContext staticContext = StaticContext.valuesByName.get(staticContextName);
		if (staticContext == null) {
			throw new ParseException("Attempted to parse static context node with a name ('" + staticContextName + "') that is not defined (should be one of: " + Arrays.toString(StaticContext.values()) + "): " + innerYAMLNode);
		}
		return new StaticContextNode(RetrievalParser.instance().parse(innerYAMLNode, staticContext.getKnownOutputType()), staticContext);
	}
	
	@Override
	public String getFormattedStringName() {
		return "static(" + staticContext.getName() + ")";
	}
	
	@Override
	public String toString() {
		return super.toString();
	}
	
}
