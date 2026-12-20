package nl.martijnmuijsers.minecraft.teleport.command;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum CommandName {
	
	CALL("call"),
	BRING("bring"),
	TELEPORT("tp"),
	TELEPORT_HERE("tphere"),
	BLOCK_TELEPORTS("blocktp"),
	ALLOW_ALL_CALLS("allowallcalls"),
	TELEPORT_TO_LAST_LOGOUT_LOCATION("tplast"),
	PUT("put");
	
	public final String name;
	
}
