package org.sucraft.sushi.datageneration.common;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;
import java.util.function.Consumer;
import java.util.function.Supplier;

public interface Models {

    interface CollectedFactory {

        void addBlock(BlockStateModelGenerator generator);

        void addBlockFamily(
            Supplier<Block> fullBlock,
            Supplier<@Nullable TexturedModel> fullBlockModel,
            Supplier<@Nullable Object> fullBlockModelCustomGenerator,
            Supplier<@Nullable Block> slab,
            Supplier<@Nullable Block> stairs,
            Supplier<@Nullable Block> wall,
            Supplier<@Nullable Block> fence,
            Supplier<@Nullable Block> fenceGate,
            Supplier<@Nullable Block> button,
            Supplier<@Nullable Block> pressurePlate
        );

        void addBlockTrivialCube(Block block);

        void addBlockLeaves(Block block);

        void addBlockTintedLeaves(Block block, int tintColor);

        void addBlockCubeColumn(Block block);

        void addBlockCubeColumn(Block block, @Nullable Block side, @Nullable Block end);

        void addBlockCubeColumn(Block block, @Nullable Identifier side, @Nullable Identifier end);

        void addBlockCubeBottomTop(Block block);

        void addBlockCubeBottomTop(Block block, @Nullable Identifier side, @Nullable Identifier bottom, @Nullable Identifier top);

        void addBlockCrossNotTinted(Block block);

        void addBlockCross(Block block, BlockModelGenerators.PlantType plantType);

        void addBlockSlab(Block slab);

        void addBlockStairs(Block stairs);

        void addBlockWall(Block wall);

        void addBlockFence(Block fence);

        void addBlockFenceGate(Block fenceGate);

        void addBlockButton(Block button);

        void addBlockPressurePlate(Block pressurePlate);

        void addBlockLeafLitter(Block block, boolean tinted);

        void addItem(ItemModelGenerator generator);

    }

    interface BlockStateModelGenerator extends Consumer<BlockModelGenerators> {
    }

    interface ItemModelGenerator extends Consumer<ItemModelGenerators> {
    }

}
