package org.sucraft.sushi.datageneration.organic;

import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.world.item.Items;
import org.sucraft.sushi.datageneration.common.CollectedFactories;
import org.sucraft.sushi.datageneration.common.Recipes;
import org.sucraft.sushi.gamecontent.block.SuCraftBlocks;

public final class Paper {

    private Paper() {
        throw new UnsupportedOperationException();
    }

    public static void add(CollectedFactories factories) {
        // Add paper packing and unpacking recipes
        var paperBlock = SuCraftBlocks.PAPER_BLOCK.fullBlockItemNMS();
        factories.recipes().add(Recipes.start()
            .addRecipeSupplier(function -> () -> function.provider
                .shapeless(RecipeCategory.BUILDING_BLOCKS, paperBlock)
                .requires(Items.PAPER, 9)
            )
        );
        factories.recipes().add(Recipes.start()
            .addRecipeSupplier(function -> Recipes.RecipeSupplier.withSuffix(
                    () -> function.provider
                        .shapeless(RecipeCategory.BUILDING_BLOCKS, Items.PAPER, 9)
                        .requires(paperBlock),
                    "_from_block"
                )
            )
        );
    }

}
