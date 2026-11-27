package org.sucraft.sushi.datageneration.flora;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import org.sucraft.sushi.datageneration.common.CollectedFactories;
import org.sucraft.sushi.gamecontent.common.SpoutBlockTags;

public final class Cattail {

    private Cattail() {
        throw new UnsupportedOperationException();
    }

    public static void add(CollectedFactories factories) {
        // Allow cattails to be placed on blocks supporting vegetation, and on clay
        factories.blockTags().add(SpoutBlockTags.SUPPORTS_AMPHIBIOUS_STALKED_PLANTS, BlockTags.SUPPORTS_DRY_VEGETATION);
        factories.blockTags().add(SpoutBlockTags.SUPPORTS_AMPHIBIOUS_STALKED_PLANTS, Blocks.CLAY);
    }

}
