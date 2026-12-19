package nl.martijnmuijsers.minecraft.homes.player.permission;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import nl.martijnmuijsers.util.minecraft.player.permission.TypicalPermission;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum MartijnsHomesPermission implements TypicalPermission {
	
	HOME("martijnshomes.home"),
	HOME_OTHER("martijnshomes.home.other"),
	HOME_MARTIJN("martijnshomes.home.martijn"),
	SET_HOME("martijnshomes.sethome"),
	SET_HOME_OTHER("martijnshomes.sethome.other"),
	SET_HOME_MARTIJN("martijnshomes.sethome.martijn"),
	NAME_HOME("martijnshomes.namehome"),
	LIST_HOMES("martijnshomes.homes"),
	LIST_HOMES_OTHER("martijnshomes.homes.other"),
	LIST_HOMES_MARTIJN("martijnshomes.homes.martijn"),
	NO_HOME_SET_DELAY("martijnshomes.nohomesetdelay");
	
	@Getter
	private final String name;
	
}
