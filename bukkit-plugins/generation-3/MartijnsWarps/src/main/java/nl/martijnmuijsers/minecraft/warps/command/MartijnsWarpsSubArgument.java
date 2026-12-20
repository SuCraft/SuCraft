package nl.martijnmuijsers.minecraft.warps.command;

import lombok.experimental.UtilityClass;
import nl.martijnmuijsers.util.minecraft.command.SubArgument;

@UtilityClass
public class MartijnsWarpsSubArgument {
	
	public final SubArgument
	SET_WARP_CREATE = new SubArgument("create"),
	SET_WARP_ALIASES = new SubArgument("aliases"),
	SET_WARP_OVERVIEW_VISIBILITY = new SubArgument("visibility"),
	SET_WARP_DISPLAY_ORDER_INDEX = new SubArgument("index"),
	SET_WARP_DISPLAY_NAME = new SubArgument("name"),
	SET_WARP_DISPLAY_ITEM = new SubArgument("item"),
	SET_WARP_DISPLAY_LORE = new SubArgument("lore"),
	SET_WARP_LOCATION = new SubArgument("location"),
	SET_WARP_KEEP_LOADED = new SubArgument("keeploaded"),
	SET_WARP_KEEP_LOADED_RADIUS = new SubArgument("keeploadedradius");
	
	public final SubArgument[] SET_WARP = {
			SET_WARP_CREATE,
			SET_WARP_ALIASES,
			SET_WARP_OVERVIEW_VISIBILITY,
			SET_WARP_DISPLAY_ORDER_INDEX,
			SET_WARP_DISPLAY_NAME,
			SET_WARP_DISPLAY_ITEM,
			SET_WARP_DISPLAY_LORE,
			SET_WARP_LOCATION,
			SET_WARP_KEEP_LOADED,
			SET_WARP_KEEP_LOADED_RADIUS
	};
	
}
