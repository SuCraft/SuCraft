package org.sucraft.suki.authentication.data;

/**
 * An authentication method configured for a player:
 * either offline (password) or online (premium Minecraft account).
 */
public sealed interface AuthenticationMethod permits OfflineAuthenticationMethod, OnlineAuthenticationMethod {
}
