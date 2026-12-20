package nl.martijnmuijsers.minecraft.teleport.player.permission;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import nl.martijnmuijsers.util.minecraft.player.permission.TypicalPermission;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum MartijnsTeleportPermission implements TypicalPermission {
	
	CALL("martijnsteleport.call"),
	BRING("martijnsteleport.bring"),
	TELEPORT("martijnsteleport.tp"),
	TELEPORT_OTHER("martijnsteleport.tp.other"),
	BLOCK_TELEPORTS("martijnsteleport.blocktp"),
	OVERRIDE_BLOCK_TELEPORTS("martijnsteleport.blocktp.override"),
	ALLOW_ALL_CALLS("martijnsteleport.allowallcalls"),
	TELEPORT_LAST_LOGOUT_LOCATION("martijnsteleport.tplast"),
	PUT("martijnsteleport.put"),
	TELEPORT_COORDINATES("martijnsteleport.tp.coords"),
	IGNORE_TELEPORTING_TO_PLAYER_THAT_IS_BLOCKING_TELEPORTS_MESSAGE("martijnsteleports.ignore_teleporting_to_blocking_message"),
	CAN_BE_TELEPORTED_TO_WITHOUT_SHOULD_USE_CALL_MESSAGE("martijnsteleports.does_not_cause_use_call_message"),
	IGNORE_SHOULD_USE_CALL_MESSAGE("martijnsteleports.ignore_should_use_call_message");
	
	@Getter
	private final String name;
	
}
