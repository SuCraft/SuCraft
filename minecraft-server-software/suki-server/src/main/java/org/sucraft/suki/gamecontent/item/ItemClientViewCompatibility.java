package org.sucraft.suki.gamecontent.item;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import org.sucraft.suki.gamecontent.block.BlockStateClientViewCompatibility;
import spout.clientview.model.awarenesslevel.AwarenessLevel;
import spout.clientview.model.awarenesslevel.AwarenessLevels;

public final class ItemClientViewCompatibility {

    private ItemClientViewCompatibility() {
        throw new UnsupportedOperationException();
    }

    public static void populate() {
        // No need to check anything
    }

    public static AwarenessLevel getMinimumAwarenessLevel(Item item) {
        if (item.isVanilla()) {
            return AwarenessLevels.VANILLA;
        }
        if (item instanceof BlockItem blockItem) {
            return BlockStateClientViewCompatibility.getMinimumAwarenessLevel(blockItem.getBlock());
        }
        return AwarenessLevels.RESOURCE_PACK;
    }

}
