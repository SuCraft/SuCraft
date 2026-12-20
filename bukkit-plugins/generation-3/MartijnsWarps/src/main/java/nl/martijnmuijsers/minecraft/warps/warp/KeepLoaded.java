package nl.martijnmuijsers.minecraft.warps.warp;

public enum KeepLoaded {
	
	/**
	 * Always keep a radius around this warp loaded.
	 */
	ALWAYS,
	/**
	 * Keep a radius around this warp loaded after it has been used once in the server session.
	 * 
	 * The chunks may no longer stay loaded if this warp's keep loaded settings or location are changed: then someone must use the warp afterwards
	 * to load it again.
	 */
	IF_USED,
	/**
	 * Do not specially keep a radius around this warp loaded.
	 */
	NEVER;
	
}
