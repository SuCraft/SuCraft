package org.sucraft.suki.authentication.util.uuid;

import net.minecraft.core.UUIDUtil;
import java.util.UUID;

public final class OfflineUUIDUtil {

    private OfflineUUIDUtil() {
        throw new UnsupportedOperationException();
    }

    /**
     * @param name A valid username.
     * @return Whether the given {@code uuid} matches the offline UUID for the given {@code name}.
     */
    public static boolean matchesOfflineUUID(String name, UUID uuid) {
        return uuid.equals(UUIDUtil.createOfflinePlayerUUID(name));
    }

}
