package nl.martijnmuijsers.minecraft.warps.player.permission;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import nl.martijnmuijsers.util.minecraft.player.permission.TypicalPermission;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum MartijnsWarpsPermission implements TypicalPermission {
	
	WARP("martijnswarps.warp"),
	EDIT_WARPS("martijnswarps.editwarp");
	
	@Getter
	private final String name;
	
}
