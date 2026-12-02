package org.sucraft.sushi.datageneration.organic;

import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.world.item.Items;
import org.sucraft.sushi.datageneration.common.CollectedFactories;
import org.sucraft.sushi.datageneration.common.Recipes;
import org.sucraft.sushi.gamecontent.block.SuCraftBlocks;

public final class NetherWart {

    private NetherWart() {
        throw new UnsupportedOperationException();
    }

    public static void add(CollectedFactories factories) {
        // Add button crafting recipe
        factories.recipes().add(Recipes.start()
            .addStonecutting(SuCraftBlocks.NETHER_WART_BLOCK.buttonItemNMS(), Items.NETHER_WART_BLOCK)
        );
        // Add pressure plate crafting recipe
        factories.recipes().add(Recipes.start()
            .addRecipeSupplier(function -> () -> function.provider
                .shaped(RecipeCategory.BUILDING_BLOCKS, SuCraftBlocks.NETHER_WART_BLOCK.pressurePlateItemNMS())
                .pattern("BB")
                .define('B', Items.NETHER_WART_BLOCK)
            )
        );
    }

}
