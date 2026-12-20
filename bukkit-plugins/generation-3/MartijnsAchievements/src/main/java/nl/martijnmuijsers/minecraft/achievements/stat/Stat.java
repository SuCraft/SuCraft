package nl.martijnmuijsers.minecraft.achievements.stat;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.bukkit.entity.Player;

import lombok.Value;
import lombok.experimental.NonFinal;
import nl.martijnmuijsers.minecraft.achievements.stat.parameter.StatParameter;

@Value@NonFinal
public class Stat {
	
	public Stat(String id, List<StatParameter> parameters) {
		this.id = id;
		this.parameters = parameters;
		this.parametersByName = this.parameters.stream().collect(Collectors.toMap(StatParameter::getName, Function.identity()));
	}
	
	String id;
	transient List<StatParameter> parameters;
	transient Map<String, StatParameter> parametersByName;
	transient List<StatListener> statListeners = new ArrayList<>();
	
	public Optional<StatParameter> getParameterByName(String parameterName) {
		return Optional.ofNullable(parametersByName.get(parameterName));
	}
	
	public StatParameter getParameterOrCreateFakeParameterByName(String parameterName) {
		Optional<StatParameter> foundParameter = getParameterByName(parameterName);
		if (foundParameter.isPresent()) {
			return foundParameter.get();
		}
		StatParameter fakeParameter = new StatParameter(id, parameterName, null);
		parameters.add(fakeParameter);
		parametersByName.put(fakeParameter.getName(), fakeParameter);
		StatManager.logger.warning("Had to create a parameter for stat id '" + id + "' with name '" + parameterName + "' that is not actually defined in the configuration (but probably still exists in the database): this introduces more performance overhead than maybe is expected when seeing the configuration");
		return fakeParameter;
	}
	
	public void subscribe(StatListener statListener) {
		statListeners.add(statListener);
	}
	
	public void notifyCountsWasChanged(Player player) {
		for (StatListener statListener : statListeners) {
			statListener.statWasChanged(this, player);
		}
	}
	
}
