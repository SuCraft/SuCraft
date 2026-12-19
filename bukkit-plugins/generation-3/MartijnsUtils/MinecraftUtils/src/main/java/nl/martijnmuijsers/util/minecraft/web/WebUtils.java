package nl.martijnmuijsers.util.minecraft.web;

import java.io.File;

import lombok.experimental.UtilityClass;

@UtilityClass
public class WebUtils {
	
	private final String apacheServerRemotePath = "http://sucraft.org";
	private final String primaryApacheServerLocalRootPath = "/var/www/html";
	private final String secondaryApacheServerLocalRootPath = "D:/xampp/htdocs";
	private final String apacheServerDefaultSubRootPath = "sucraft";
	
	public final String getPathToLocalApacheInstance(String path, boolean inSubRoot) {
		return (new File(primaryApacheServerLocalRootPath).exists() ? primaryApacheServerLocalRootPath : secondaryApacheServerLocalRootPath) + (inSubRoot ? "/" + apacheServerDefaultSubRootPath : "") + "/" + path;
	}
	
	public final String getRemoteApachePath(String path, boolean inSubRoot) {
		return apacheServerRemotePath + (inSubRoot ? "/" + apacheServerDefaultSubRootPath : "") + "/" + path;
	}
	
}
