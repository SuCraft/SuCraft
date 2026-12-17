package org.sucraft.sushi.clientview.reminder;

import com.mojang.brigadier.Command;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;
import spout.api.clientview.model.awarenesslevel.AwarenessLevel;

public final class SpoutcraftReminder {

    private SpoutcraftReminder() {
        throw new UnsupportedOperationException();
    }

    private static final TextColor SPOUTCRAFT_TEXT_COLOR = TextColor.color(0x94dfff);
    private static final TextColor SPOUTCRAFT_LINK_COLOR = TextColor.color(0x00b3ff);
    private static final TextColor REMINDER_COLOR = TextColor.color(0xc2c2c2);
    private static final TextColor REMINDER_SPOUTCRAFT_LINK_COLOR = TextColor.color(0x92c9e0);

    private static final String SPOUTCRAFT_URL = "https://modrinth.com/mod/spout-client";

    private static final Component CANNOT_DETERMINE_CLIENT_STATUS_COMMAND_RESPONSE = Component
        .text("Could not determine your client status.")
        .color(NamedTextColor.RED);
    private static final Component USING_SPOUTCRAFT_COMMAND_RESPONSE = Component
        .text("You are using the Spoutcraft client mod, and it's working great! \\o/");
    private static final Component CLIENT_MOD_RECOMMENDATION = Component
        .text(" We strongly recommend installing the Spoutcraft client mod,")
        .appendNewline().append(Component.text(" which will unlock all the new content:"))
        .appendNewline()
        .append(Component.text(" "))
        .append(Component.text("Spoutcraft mod").color(SPOUTCRAFT_LINK_COLOR).decorate(TextDecoration.UNDERLINED).clickEvent(ClickEvent.openUrl(SPOUTCRAFT_URL)))
        .append(Component.text(" (works on Fabric and NeoForge!)"))
        .color(SPOUTCRAFT_TEXT_COLOR);
    private static final Component USING_RESOURCE_PACK_COMMAND_RESPONSE = Component
        .text("SuCraft has some really cool custom blocks!")
        .appendNewline()
        .append(CLIENT_MOD_RECOMMENDATION);
    private static final Component NOT_USING_RESOURCE_PACK_COMMAND_RESPONSE = Component
        .text("SuCraft has some really cool custom blocks!")
        .append(Component.text(" Because you didn't add the resource pack,"))
        .appendNewline()
        .append(Component.text(" blocks will appear as the closest vanilla version."))
        .appendNewline()
        .append(CLIENT_MOD_RECOMMENDATION);
    private static final Component NOT_USING_CLIENT_MOD_JOIN_REMINDER = Component
        .text("SuCraft has some really cool custom blocks! To unlock them all,")
        .appendNewline()
        .append(Component.text(" install the "))
        .append(Component.text("Spoutcraft mod").color(REMINDER_SPOUTCRAFT_LINK_COLOR).decorate(TextDecoration.UNDERLINED).clickEvent(ClickEvent.openUrl(SPOUTCRAFT_URL)))
        .append(Component.text(" (works on Fabric and NeoForge!)"))
        .color(REMINDER_COLOR);

    public static void register(JavaPlugin plugin) {

        // Register the join listener
        Bukkit.getPluginManager().registerEvents(new Listener() {

            @EventHandler
            public void onPlayerJoin(PlayerJoinEvent event) {
                var player = event.getPlayer();
                player.getScheduler().execute(plugin, () -> {
                    var clientView = player.spout$getClientView();
                    if (clientView != null) {
                        var awarenessLevel = clientView.getAwarenessLevel();
                        if (awarenessLevel != AwarenessLevel.CLIENT_MOD) {
                            player.sendMessage(NOT_USING_CLIENT_MOD_JOIN_REMINDER);
                        }
                    }
                }, null, 22L);
            }

        }, plugin);

        // Register the command
        plugin.getLifecycleManager().registerEventHandler(
            LifecycleEvents.COMMANDS,
            event -> event.registrar().register(
                Commands.literal("spoutcraft")
                    .executes(context -> {
                        var source = context.getSource();
                        if (source.getExecutor() instanceof Player player) {
                            var clientView = player.spout$getClientView();
                            AwarenessLevel awarenessLevel;
                            if (clientView == null) {
                                source.sendFailure(CANNOT_DETERMINE_CLIENT_STATUS_COMMAND_RESPONSE);
                                awarenessLevel = AwarenessLevel.VANILLA;
                            } else {
                                awarenessLevel = clientView.getAwarenessLevel();
                            }
                            if (awarenessLevel == AwarenessLevel.CLIENT_MOD) {
                                source.sendSuccess(USING_SPOUTCRAFT_COMMAND_RESPONSE);
                            } else if (awarenessLevel == AwarenessLevel.RESOURCE_PACK) {
                                source.sendSuccess(USING_RESOURCE_PACK_COMMAND_RESPONSE);
                            } else {
                                source.sendSuccess(NOT_USING_RESOURCE_PACK_COMMAND_RESPONSE);
                            }
                        } else {
                            source.sendFailure(Component.text("This command can only be executed by a player."));
                        }
                        return Command.SINGLE_SUCCESS;
                    })
                    .build(),
                "Spoutcraft client mod information command"
            )
        );

    }

}
