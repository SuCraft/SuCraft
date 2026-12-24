package org.sucraft.suki.authentication.hook;

import com.mojang.authlib.services.response.NameAndId;
import net.minecraft.server.network.ServerLoginPacketListenerImpl;
import org.jspecify.annotations.Nullable;
import org.sucraft.suki.authentication.data.SuCraftAccount;
import org.sucraft.suki.authentication.data.SuCraftAccounts;
import org.sucraft.suki.authentication.data.OfflineAuthenticationMethod;
import org.sucraft.suki.authentication.data.OnlineAuthenticationMethod;
import org.sucraft.suki.authentication.util.uuid.OfflineUUIDUtil;
import org.sucraft.suki.authentication.util.uuid.OnlineUUIDUtil;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.function.BiConsumer;
import java.util.logging.Logger;

/**
 * The hook for the serverbound login start ("hello") packet.
 */
public final class HandleHelloHook {

    private HandleHelloHook() {
        throw new UnsupportedOperationException();
    }

    private static CompletableFuture<? extends Result> withKnowledgeOfMojangProfile(
        ServerLoginPacketListenerImpl packetListener,
        Logger logger,
        String requestedUsername,
        ExecutorService asyncExecutor,
        BiConsumer<@Nullable NameAndId, CompletableFuture<Result>> profileConsumer
    ) {
        CompletableFuture<Result> future = new CompletableFuture<>();
        asyncExecutor.submit(() -> {
            // Look up if a Mojang profile for this username exists
            try {
                var lookupResponse = OnlineUUIDUtil.getOnlineNameAndUUID(requestedUsername);
                if (lookupResponse != null && lookupResponse.id() != null && lookupResponse.name() != null) {
                    // A profile exists
                    profileConsumer.accept(new NameAndId(lookupResponse.id(), lookupResponse.name()), future);
                } else if (lookupResponse == null) {
                    // No such account exists
                    profileConsumer.accept(null, future);
                } else {
                    packetListener.disconnect("Server error while contacting Microsoft authentication servers.\n\nIf this keeps happening, contact @martijnmuijsers on Discord");
                    logger.log(java.util.logging.Level.SEVERE, "Unknown profile lookup response format when requesting Mojang profile for \"" + requestedUsername + "\": " + lookupResponse);
                    future.complete(KickedResult.INSTANCE);
                }
            } catch (Exception e) {
                // Error while getting profile
                packetListener.disconnect("Could not contact Microsoft authentication servers.\nPlease try joining again.\n\nIf this keeps happening, check online if other people are complaining about the Microsoft authentication servers, for example on: https://reddit.com/r/Minecraft/new\nIf they are working, but this keeps happening, contact @martijnmuijsers on Discord");
                logger.log(java.util.logging.Level.WARNING, "Could not get proper response from authentication servers while processing hello packet from \"" + requestedUsername + "\"", e);
                future.complete(KickedResult.INSTANCE);
            }
        });
        return future;
    }

    public static CompletableFuture<? extends Result> onHandleHello(
        ServerLoginPacketListenerImpl packetListener,
        Logger logger,
        @Nullable UUID requestedUUID,
        String requestedUsername,
        ExecutorService asyncExecutor
    ) {

        // Check for null UUID
        if (requestedUUID == null) {
            // This should not happen normally: it is now required, but Paper still treats it as optional in a bit of code
            packetListener.disconnect("Login packet did not contain a UUID.\n\nIf this keeps happening, contact @martijnmuijsers on Discord");
            logger.log(java.util.logging.Level.WARNING, "Hello packet from \"" + requestedUsername + "\" did not contain UUID");
            return KickedResult.INSTANCE_FUTURE;
        }

        // Check if a SuCraft account with the username already exists
        var account = SuCraftAccounts.getAccountForPlayerName(requestedUsername);
        if (account != null) {
            switch (account.authenticationMethod()) {
                case OnlineAuthenticationMethod _ -> {
                    // Start online login
                    return CompletableFuture.completedFuture(new StartOnlineLoginResult((SuCraftAccount<OnlineAuthenticationMethod>) account));
                }
                case OfflineAuthenticationMethod _ -> {
                    // Check if the client certainly intends to log in using an offline account
                    if (OfflineUUIDUtil.matchesOfflineUUID(requestedUsername, requestedUUID)) {
                        // Start offline login
                        return CompletableFuture.completedFuture(new StartOfflineLoginResult((SuCraftAccount<OfflineAuthenticationMethod>) account));
                    }
                    // Result depends on the Mojang profile for the requested username
                    return withKnowledgeOfMojangProfile(
                        packetListener,
                        logger,
                        requestedUsername,
                        asyncExecutor,
                        (mojangProfile, future) -> {
                            if (mojangProfile == null) {
                                // No Mojang profile exists, so continue with the offline login
                                future.complete(new StartOfflineLoginResult((SuCraftAccount<OfflineAuthenticationMethod>) account));
                                return;
                            }
                            // A Mojang profile for the requested username exists
                            var sucraftOnlineAccountByMojangUUID = SuCraftAccounts.getAccountForOnlineUUID(mojangProfile.id());
                            if (sucraftOnlineAccountByMojangUUID == null) {
                                // No online account exists, or it doesn't match the requested UUID, so target the offline SuCraft account
                                future.complete(new StartOfflineLoginResult(
                                    (SuCraftAccount<OfflineAuthenticationMethod>) account,
                                    mojangProfile.id().equals(requestedUUID) // Check if the connecting user appears to claim they are the owner of the Mojang profile
                                ));
                                return;
                            }
                            // An account for that premium account exists
                            if (requestedUsername.toLowerCase(Locale.ROOT).equals(sucraftOnlineAccountByMojangUUID.username().toLowerCase(Locale.ROOT))) {
                                // Since the SuCraft account with the requested username uses offline authentication, and the SuCraft account found by the Mojang UUID uses online authentication, they cannot be the same, and as such the found online SuCraft account must have a different username
                                // So, this shouldn't be able to happen
                                packetListener.disconnect("Server error while processing login packet.\n\nIf this keeps happening, contact @martijnmuijsers on Discord");
                                logger.log(java.util.logging.Level.WARNING, "Username equals where it shouldn't: requested username is \"" + requestedUsername + "\" and looked up online account username is \"" + sucraftOnlineAccountByMojangUUID.username() + "\"");
                                future.complete(KickedResult.INSTANCE);
                                return;
                            }
                            if (requestedUUID.equals(sucraftOnlineAccountByMojangUUID.authenticationMethod().mojangUUID())) {
                                // Start the online login for the found SuCraft account with online authentication
                                future.complete(new StartOnlineLoginResult(sucraftOnlineAccountByMojangUUID));
                                return;
                            }
                            // The requested UUID does not match that of the found online SuCraft account - but we expect it to match if online authentication is the client's intention, so we will assume the target is the offline SuCraft account now
                        }
                    );
                }
                default -> {
                    packetListener.disconnect("Server error while processing login packet.\n\nIf this keeps happening, contact @martijnmuijsers on Discord");
                    logger.log(java.util.logging.Level.WARNING, "Unexpected authorization method type while processing hello packet from \"" + requestedUsername + "\": " + account.authenticationMethod().getClass().getName());
                    return KickedResult.INSTANCE_FUTURE;
                }
            }
        }

        // Result depends on the Mojang profile for the requested username
        return withKnowledgeOfMojangProfile(
            packetListener,
            logger,
            requestedUsername,
            asyncExecutor,
            (mojangProfile, future) -> {
                if (mojangProfile == null) {
                    // No such profile exists: start offline registration
                    future.complete(new StartOfflineRegistrationResult(requestedUsername));
                    return;
                }
                // A Mojang profile for the requested username exists
                var sucraftOnlineAccountByMojangUUID = SuCraftAccounts.getAccountForOnlineUUID(mojangProfile.id());
                if (sucraftOnlineAccountByMojangUUID != null) {
                    // An account for that premium account exists
                    // Start the online login for the found SuCraft account with online authentication
                    future.complete(new StartOnlineLoginResult(sucraftOnlineAccountByMojangUUID));
                    return;
                }
                // No relevant SuCraft accounts exist (offline nor online)
                // Check if the client certainly intends to log in using an offline account
                if (OfflineUUIDUtil.matchesOfflineUUID(requestedUsername, requestedUUID)) {
                    // Start offline registration
                    future.complete(new StartOfflineRegistrationResult(requestedUsername));
                    return;
                }
                // Otherwise, start registration using the Mojang profile
                future.complete(new StartOnlineRegistrationResult(mojangProfile));
            }
        );

    }

    public sealed interface Result permits KickedResult, StartOfflineRegistrationResult, StartOfflineLoginResult, StartOnlineRegistrationResult, StartOnlineLoginResult {

        default boolean willDoMojangProfileAuthentication() {
            return false;
        }

    }

    public record KickedResult() implements Result {

        public static final KickedResult INSTANCE = new KickedResult();
        public static final CompletableFuture<KickedResult> INSTANCE_FUTURE = CompletableFuture.completedFuture(INSTANCE);

    }

    public record StartOfflineRegistrationResult(
        String username
    ) implements Result {
    }

    public record StartOfflineLoginResult(
        SuCraftAccount<OfflineAuthenticationMethod> account,
        boolean clientClaimsToBeOwnerOfMojangProfileWithRequestedUsername
    ) implements Result {

        public StartOfflineLoginResult(SuCraftAccount<OfflineAuthenticationMethod> account) {
            this(account, false);
        }

    }

    public record StartOnlineRegistrationResult(
        NameAndId mojangProfile
    ) implements Result {

        @Override
        public boolean willDoMojangProfileAuthentication() {
            return true;
        }

    }

    public record StartOnlineLoginResult(
        SuCraftAccount<OnlineAuthenticationMethod> account
    ) implements Result {

        @Override
        public boolean willDoMojangProfileAuthentication() {
            return true;
        }

    }

}
