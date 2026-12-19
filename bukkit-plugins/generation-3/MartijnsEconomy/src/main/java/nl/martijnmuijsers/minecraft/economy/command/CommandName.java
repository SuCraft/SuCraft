package nl.martijnmuijsers.minecraft.economy.command;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum CommandName {
	
	MONEY("money"),
	PAY("pay");
	
	public final String name;
	
}
