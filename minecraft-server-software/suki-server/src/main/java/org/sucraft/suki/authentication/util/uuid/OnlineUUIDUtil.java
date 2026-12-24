package org.sucraft.suki.authentication.util.uuid;

import com.mojang.authlib.exceptions.MinecraftClientHttpException;
import com.mojang.authlib.services.MinecraftServicesProfileRepository;
import com.mojang.authlib.services.response.NameAndId;
import net.minecraft.server.MinecraftServer;
import org.jspecify.annotations.Nullable;
import java.net.URI;
import java.net.URL;
import java.util.Objects;

public final class OnlineUUIDUtil {

    private OnlineUUIDUtil() {
        throw new UnsupportedOperationException();
    }

    private static URL createProfileLookupByNameUrl(String name) throws Exception {
        return new URI(
            "https",
            "api.minecraftservices.com",
            "/minecraft/profile/lookup/name/" + name,
            null
        ).toURL();
    }

    /**
     * @return The online name and UUID for the case-insensitive player name,
     * or null if there is no such account.
     * @throws AuthServerException If there was an issue resolving the query.
     *
     * @see MinecraftServicesProfileRepository#findProfileByName
     */
    public static @Nullable NameAndId getOnlineNameAndUUID(String name) throws AuthServerException {
        var repository = (MinecraftServicesProfileRepository) MinecraftServer.getServer().services().profileRepository();
        try {
            return Objects.requireNonNull(repository.client.get(createProfileLookupByNameUrl(MinecraftServicesProfileRepository.normalizeName(name)), NameAndId.class));
        } catch (final Exception e) {
            if (e instanceof MinecraftClientHttpException minecraftClientHttpException) {
                var response = minecraftClientHttpException.getResponse().orElse(null);
                if (response != null && response.errorMessage() != null && response.errorMessage().startsWith("Couldn't find any profile with name")) {
                    return null;
                }
            }
            throw new AuthServerException("Auth server issue while resolving online name and UUID for case-insensitive player name \"" + name + "\"", e);
        }
    }

    // /**
    //  * @return Whether the given {@code uuid} matches the online UUID for the given {@code name}.
    //  * @throws AuthServerException If there was an issue resolving the query.
    //  */
    // public static boolean matchesOnlineUUID(String name, UUID uuid) throws AuthServerException {
    //     return uuid.equals(getOnlineUUID(name));
    // }

}
