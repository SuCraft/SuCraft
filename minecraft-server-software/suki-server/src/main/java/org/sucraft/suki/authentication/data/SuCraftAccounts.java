package org.sucraft.suki.authentication.data;

import org.jspecify.annotations.Nullable;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantLock;

public final class SuCraftAccounts {

    private SuCraftAccounts() {
        throw new UnsupportedOperationException();
    }

    private static final ReentrantLock lock = new ReentrantLock();

    /**
     * This method is thread-safe.
     *
     * @return The existing account for the given (case-insensitive) name, or null if there is none.
     */
    public static @Nullable SuCraftAccount<?> getAccountForPlayerName(String name) {
        lock.lock();
        try {
            return null; // TODO
        } finally {
            lock.unlock();
        }
    }

    /**
     * This method is thread-safe.
     *
     * @return The existing account that has the given UUID as its
     * {@link OnlineAuthenticationMethod#mojangUUID}, or null if there is none.
     */
    public static @Nullable SuCraftAccount<OnlineAuthenticationMethod> getAccountForOnlineUUID(UUID uuid) {
        lock.lock();
        try {
            return null; // TODO
        } finally {
            lock.unlock();
        }
    }

}
