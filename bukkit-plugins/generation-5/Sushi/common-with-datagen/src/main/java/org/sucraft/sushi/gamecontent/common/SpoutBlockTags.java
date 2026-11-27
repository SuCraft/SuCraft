package org.sucraft.sushi.gamecontent.common;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public final class SpoutBlockTags {

    private SpoutBlockTags() {
        throw new UnsupportedOperationException();
    }

    public static final TagKey<Block> SUPPORTS_AMPHIBIOUS_STALKED_PLANTS = create("supports_amphibious_stalked_plants");

    private static TagKey<Block> create(final String name) {
        return TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("spout", name));
    }

}
