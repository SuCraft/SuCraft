package nl.martijnmuijsers.minecraft.trust.command;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum CommandName {
	
	TRUST("trust");
	
	public final String name;
	
}
