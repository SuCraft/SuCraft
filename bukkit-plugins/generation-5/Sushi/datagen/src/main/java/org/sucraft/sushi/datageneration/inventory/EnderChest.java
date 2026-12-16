package org.sucraft.sushi.datageneration.inventory;

import net.minecraft.world.level.block.Blocks;
import org.sucraft.sushi.datageneration.common.CollectedFactories;

public final class EnderChest {

    private EnderChest() {
        throw new UnsupportedOperationException();
    }

    public static void add(CollectedFactories factories) {
        // Ender chests always drop themselves
        factories.blockLootTables().add(provider ->
            provider.dropSelf(Blocks.ENDER_CHEST)
        );
    }

}
