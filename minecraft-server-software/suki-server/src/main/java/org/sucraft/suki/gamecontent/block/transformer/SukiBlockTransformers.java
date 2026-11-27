package org.sucraft.suki.gamecontent.block.transformer;

import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.component.BlockTransformers;

/**
 * Analogous to {@link BlockTransformers}.
 */
public final class SukiBlockTransformers {

    private SukiBlockTransformers() {
        throw new UnsupportedOperationException();
    }

    public static final ResourceKey<BlockTransformer> SHEARS = createKey("shears");
    public static final ResourceKey<BlockTransformer> SWORD = createKey("sword");

    public static final ResourceKey<BlockTransformer> BLACK_DYE = createKey("black_dye");
    public static final ResourceKey<BlockTransformer> BLUE_DYE = createKey("blue_dye");
    public static final ResourceKey<BlockTransformer> BROWN_DYE = createKey("brown_dye");
    public static final ResourceKey<BlockTransformer> CYAN_DYE = createKey("cyan_dye");
    public static final ResourceKey<BlockTransformer> GRAY_DYE = createKey("gray_dye");
    public static final ResourceKey<BlockTransformer> GREEN_DYE = createKey("green_dye");
    public static final ResourceKey<BlockTransformer> LIGHT_BLUE_DYE = createKey("light_blue_dye");
    public static final ResourceKey<BlockTransformer> LIGHT_GRAY_DYE = createKey("light_gray_dye");
    public static final ResourceKey<BlockTransformer> LIME_DYE = createKey("lime_dye");
    public static final ResourceKey<BlockTransformer> MAGENTA_DYE = createKey("magenta_dye");
    public static final ResourceKey<BlockTransformer> ORANGE_DYE = createKey("orange_dye");
    public static final ResourceKey<BlockTransformer> PINK_DYE = createKey("pink_dye");
    public static final ResourceKey<BlockTransformer> PURPLE_DYE = createKey("purple_dye");
    public static final ResourceKey<BlockTransformer> RED_DYE = createKey("red_dye");
    public static final ResourceKey<BlockTransformer> WHITE_DYE = createKey("white_dye");
    public static final ResourceKey<BlockTransformer> YELLOW_DYE = createKey("yellow_dye");

    private static ResourceKey<BlockTransformer> createKey(final String name) {
        return ResourceKey.create(Registries.BLOCK_TRANSFORMER, Identifier.fromNamespaceAndPath("sucraft", name));
    }

}
