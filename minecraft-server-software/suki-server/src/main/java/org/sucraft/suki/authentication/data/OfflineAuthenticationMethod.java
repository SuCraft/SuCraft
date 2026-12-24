package org.sucraft.suki.authentication.data;

/**
 * @param passwordEncryptionScheme The password encryption scheme used.
 */
public record OfflineAuthenticationMethod(
    PasswordEncryptionScheme passwordEncryptionScheme
) implements AuthenticationMethod {
}
