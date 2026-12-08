package org.sucraft.sushi.datageneration.creative;

import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.world.item.Items;
import org.sucraft.sushi.datageneration.common.CollectedFactories;
import org.sucraft.sushi.datageneration.common.Recipes;

public class DebugStick {

    private DebugStick() {
        throw new UnsupportedOperationException();
    }

    public static void add(CollectedFactories factories) {
        factories.recipes().add(Recipes.start()
            .addRecipeSupplier(function ->
                () -> function.provider
                    .shapeless(RecipeCategory.DECORATIONS, Items.DEBUG_STICK)
                    .requires(Items.STICK)
                    .requires(Items.LAPIS_LAZULI)
            )
        );
    }

}
