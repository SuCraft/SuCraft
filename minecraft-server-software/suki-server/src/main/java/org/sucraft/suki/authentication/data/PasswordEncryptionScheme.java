package org.sucraft.suki.authentication.data;

public enum PasswordEncryptionScheme {

    /**
     * Used by accounts created in 2011-2014.
     */
    OLD_XAUTH,
    /**
     * Used by accounts created in 2015-2026.
     */
    AUTHME_XAUTH,
    /**
     * Used by accounts created in 2027 and later.
     */
    AUTHME_ARGON2ID;

}
