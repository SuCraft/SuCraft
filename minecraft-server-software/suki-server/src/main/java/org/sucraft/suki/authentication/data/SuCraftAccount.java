package org.sucraft.suki.authentication.data;

import net.minecraft.core.UUIDUtil;
import java.util.UUID;

/**
 * An immutable SuCraft account.
 *
 * @param username The case-sensitive player name.
 * @param authenticationMethod The authentication method configured for the player.
 */
public record SuCraftAccount<A extends AuthenticationMethod>(
    String username,
    A authenticationMethod
) {

    /**
     * @return The in-game UUID of the player.
     */
    public UUID getSuCraftUUID() {
        return UUIDUtil.createOfflinePlayerUUID(this.username);
    }

}
