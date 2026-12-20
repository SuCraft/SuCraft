package nl.martijnmuijsers.minecraft.achievements.stat;

import java.util.List;

import lombok.EqualsAndHashCode;
import lombok.Value;
import nl.martijnmuijsers.minecraft.achievements.stat.parameter.StatParameter;

@Value
@EqualsAndHashCode(callSuper = true)
public class FakeStat extends Stat {
	
	public FakeStat(String id, List<StatParameter> parameters) {
		super(id, parameters);
	}
	
}
