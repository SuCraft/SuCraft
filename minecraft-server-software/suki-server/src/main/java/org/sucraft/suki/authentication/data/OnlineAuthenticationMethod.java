package org.sucraft.suki.authentication.data;

import java.util.UUID;

/**
 * @param mojangUUID The UUID of the premium Minecraft account.
 */
public record OnlineAuthenticationMethod(
    UUID mojangUUID
) implements AuthenticationMethod {
}
