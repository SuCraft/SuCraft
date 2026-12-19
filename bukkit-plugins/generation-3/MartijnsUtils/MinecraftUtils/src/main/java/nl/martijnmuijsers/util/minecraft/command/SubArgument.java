package nl.martijnmuijsers.util.minecraft.command;

import lombok.Getter;

public class SubArgument {
	
	public SubArgument(String name, String... aliases) {
		this.name = name;
		this.aliases = aliases;
	}
	
	@Getter
	private final String name;
	@Getter
	private final String[] aliases;
	
}
