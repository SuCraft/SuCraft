package nl.martijnmuijsers.minecraft.rewardtokens.command;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum CommandName {
	
	REWARDS("rewards"),
	SEE_OTHER_TOKENS("seetokens"),
	ADD_TOKENS("addtokens"),
	SUBTRACT_TOKENS("addtokens");
	
	public final String name;
	
}
