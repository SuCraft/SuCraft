package nl.martijnmuijsers.util.minecraft.player.resource_pack;

import lombok.experimental.UtilityClass;
import nl.martijnmuijsers.util.minecraft.web.WebUtils;

@UtilityClass
public class ResourcePackUtils {
	
	public final String
	// SETTING - Parent folder for resource pack archive
	resourcePackArchivePlacementFolderOnApachePath = null,
	// SETTING - Resource pack name
	resourcePackName = "SuCraft",
	// DEDUCED - Resource pack archive
	resourcePackArchiveOnApachePath = (resourcePackArchivePlacementFolderOnApachePath == null ? "" : resourcePackArchivePlacementFolderOnApachePath+"/")+resourcePackName+".zip";
	
	public String getDefaultResourcePackPathToLocalApacheInstance() {
		return WebUtils.getPathToLocalApacheInstance(resourcePackArchiveOnApachePath, true);
	}
	
	public String getDefaultResourcePackRemoteApachePath() {
		return WebUtils.getRemoteApachePath(resourcePackArchiveOnApachePath, true);
	}
	
	private byte[] cachedHash = null;
	/**
	 * Removed due to using general server resource pack with custom blocks and items
	 */
//	@Nullable
//	public byte[] getDefaultResourcePackHash(boolean useCachedIfPresent) {
//		if (cachedHash == null || !useCachedIfPresent) {
//			try {
//				cachedHash = FileUtils.getSHA1Hash(new File(getDefaultResourcePackPathToLocalApacheInstance()));
//			} catch (IOException e) {
//				System.out.println("Exception while caching resource pack archive hash:");
//				e.printStackTrace();
//			}
//		}
//		return cachedHash;
//	}
//	
//	public void setDefaultResourcePack(Player player) {
//		byte[] hash = getDefaultResourcePackHash(true);
//		//System.out.println("Sending resource pack '" + getDefaultResourcePackRemoteApachePath() + "' to '" + player.getName() + "' (hash '" + FileUtils.getSHA1HashChecksum(hash) + "')");
//		player.setResourcePack(getDefaultResourcePackRemoteApachePath(), hash);
//	}
	
}
