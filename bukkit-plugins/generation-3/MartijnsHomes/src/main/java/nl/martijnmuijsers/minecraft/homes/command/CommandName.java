package nl.martijnmuijsers.minecraft.homes.command;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum CommandName {
	
	HOME("home"),
	SET_HOME("sethome"),
	LIST_HOMES("homes"),
	NAME_HOME("namehome"),
	GRANT_HOMES("granthomes");
	
	public final String name;
	
}
