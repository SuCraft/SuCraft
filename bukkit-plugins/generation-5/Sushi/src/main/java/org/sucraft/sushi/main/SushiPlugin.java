package org.sucraft.sushi.main;

import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.sucraft.sushi.clientview.reminder.SpoutcraftReminder;
import org.sucraft.sushi.gamecontent.block.SuCraftBlocks;
import org.sucraft.sushi.gamecontent.item.ReplaceOldItemsInInventories;
import org.sucraft.sushi.gamecontent.item.SuCraftItems;
import org.sucraft.sushi.gamecontent.recipe.AutomaticRecipeAdder;
import org.sucraft.sushi.gamecontent.recipe.AutomaticRecipeAdvancementAdder;
import java.util.logging.Logger;

public final class SushiPlugin extends JavaPlugin {

    private static SushiPlugin instance;
    private static Logger logger;
    private static ComponentLogger componentLogger;
    private static boolean hasEnablingStarted;

    public static SushiPlugin get() {
        return instance;
    }

    public static Logger getPluginLogger() {
        return logger;
    }

    public static ComponentLogger getPluginComponentLogger() {
        return componentLogger;
    }

    public static boolean hasEnablingStarted() {
        return hasEnablingStarted;
    }

    @Override
    public void onEnable() {
        // Don't do anything else if the server doesn't support Spout
        if (!CheckSpout.checkSpout()) return;

        // Store instance statically
        instance = this;
        logger = this.getLogger();
        componentLogger = this.getComponentLogger();
        hasEnablingStarted = true;

        // Register commands
        SpoutcraftReminder.register(this);

        // Register events
        Bukkit.getPluginManager().registerEvents(new ReplaceOldItemsInInventories(), this);

        // Run initializers
        AutomaticRecipeAdder.run();
        AutomaticRecipeAdvancementAdder.run();

        // Remove builder data from blocks and items
        for (var block : SuCraftBlocks.types()) {
            block.removeBuilderData();
        }
        for (var item : SuCraftItems.types()) {
            item.removeBuilderData();
        }

        // Log to console
        getLogger().info(getName() + " is enabled!");
    }

}
