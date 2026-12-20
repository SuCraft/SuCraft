package nl.martijnmuijsers.minecraft.votes.command;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum CommandName {
	
	VOTE_INFO("vote");
	
	public final String name;
	
}
