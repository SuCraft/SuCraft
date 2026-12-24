package org.sucraft.suki.authentication.util.uuid;

/**
 * An exception for when something goes wrong when contacting the Mojang authentication servers.
 */
public class AuthServerException extends Exception {

    public AuthServerException(String message, Throwable cause) {
        super(message, cause);
    }

}
