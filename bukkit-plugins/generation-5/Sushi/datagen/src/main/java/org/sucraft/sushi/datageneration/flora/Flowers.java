package org.sucraft.sushi.datageneration.flora;

import java.util.List;
import it.unimi.dsi.fastutil.Pair;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.world.item.Items;
import org.apache.commons.lang3.tuple.Triple;
import org.sucraft.sushi.datageneration.common.CollectedFactories;
import org.sucraft.sushi.datageneration.common.Recipes;
import org.sucraft.sushi.gamecontent.block.SuCraftBlocks;
import org.sucraft.sushi.gamecontent.item.SuCraftItems;

public final class Flowers {

    private Flowers() {
        throw new UnsupportedOperationException();
    }

    public static void add(CollectedFactories factories) {
        // Dye recipes
        List.of(
            Triple.of(1, SuCraftBlocks.FRINGED_LAVENDER.itemNMS(), Items.DYE.purple()),
            Triple.of(1, SuCraftBlocks.TWISTED_LAVENDER.itemNMS(), Items.DYE.purple()),
            Triple.of(1, SuCraftBlocks.TALL_LAVENDER.itemNMS(), Items.DYE.purple()),
            Triple.of(1, SuCraftBlocks.WHITE_FRINGED_LAVENDER.itemNMS(), Items.DYE.white()),
            Triple.of(1, SuCraftBlocks.WHITE_TWISTED_LAVENDER.itemNMS(), Items.DYE.white()),
            Triple.of(1, SuCraftBlocks.WHITE_TALL_LAVENDER.itemNMS(), Items.DYE.white()),
            Triple.of(1, SuCraftBlocks.SHORT_ASTILBE.itemNMS(), Items.DYE.pink()),
            Triple.of(1, SuCraftBlocks.ASTILBE.itemNMS(), Items.DYE.pink()),
            Triple.of(1, SuCraftBlocks.TALL_ASTILBE.itemNMS(), Items.DYE.pink()),
            Triple.of(1, SuCraftBlocks.BLUEBELL.itemNMS(), Items.DYE.blue()),
            Triple.of(1, SuCraftBlocks.BLUE_HYDRANGEA.itemNMS(), Items.DYE.lightBlue()),
            Triple.of(1, SuCraftBlocks.PINK_ROSE_BUSH.itemNMS(), Items.DYE.pink()),
            Triple.of(1, SuCraftBlocks.WHITE_ROSE_BUSH.itemNMS(), Items.DYE.white()),
            Triple.of(1, SuCraftItems.CATTAIL.getNMS(), Items.DYE.brown()),
            Triple.of(1, SuCraftBlocks.WISTERIA.itemNMS(), Items.DYE.purple()),
            Triple.of(4, SuCraftBlocks.WISTERIA_LITTER.itemNMS(), Items.DYE.purple()),
            Triple.of(1, SuCraftBlocks.BLUSHING_LILIES.itemNMS(), Items.DYE.pink()),
            Triple.of(1, SuCraftBlocks.BROWN_BANKSIA.itemNMS(), Items.DYE.brown()),
            Triple.of(1, SuCraftBlocks.ORANGE_BANKSIA.itemNMS(), Items.DYE.orange()),
            Triple.of(1, SuCraftBlocks.SEPIA_BANKSIA.itemNMS(), Items.DYE.brown()),
            Triple.of(1, SuCraftBlocks.YELLOW_BANKSIA.itemNMS(), Items.DYE.orange())
        ).forEach(triple -> factories.recipes().add(Recipes.start()
            .addRecipeSupplier(function -> Recipes.RecipeSupplier.withSuffix(
                () -> function.provider
                    .shapeless(RecipeCategory.MISC, triple.getRight())
                    .requires(triple.getMiddle(), triple.getLeft()),
                "_from_" + triple.getMiddle().builtInRegistryHolder().key().identifier().getPath())
            )
        ));
    }

}
