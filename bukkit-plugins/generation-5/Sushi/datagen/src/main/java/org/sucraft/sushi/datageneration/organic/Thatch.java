package org.sucraft.sushi.datageneration.organic;

import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.world.item.Items;
import org.sucraft.sushi.datageneration.common.CollectedFactories;
import org.sucraft.sushi.datageneration.common.Recipes;
import org.sucraft.sushi.gamecontent.block.SuCraftBlocks;

public final class Thatch {

    private Thatch() {
        throw new UnsupportedOperationException();
    }

    public static void add(CollectedFactories factories) {
        // Add thatch crafting and uncrafting recipes
        var thatchBlock = SuCraftBlocks.THATCH.fullBlockItemNMS();
        factories.recipes().add(Recipes.start()
            .addRecipeSupplier(function -> () -> function.provider
                .shaped(RecipeCategory.BUILDING_BLOCKS, thatchBlock)
                .pattern("WW")
                .pattern("WW")
                .define('W', Items.WHEAT)
            )
        );
        factories.recipes().add(Recipes.start()
            .addRecipeSupplier(function -> Recipes.RecipeSupplier.withSuffix(
                    () -> function.provider
                        .shapeless(RecipeCategory.BUILDING_BLOCKS, Items.WHEAT, 4)
                        .requires(thatchBlock),
                    "_from_thatch"
                )
            )
        );
    }

}
