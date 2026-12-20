package nl.martijnmuijsers.minecraft.warps.command;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum CommandName {
	
	WARP("warp"),
	SET_WARP("setwarp"),
	REMOVE_WARP("removewarp"),
	SPAWN("spawn");
	
	public final String name;
	
}
