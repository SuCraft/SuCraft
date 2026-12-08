package spout.gamecontent.builtin.block;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import spout.gamecontent.datadriven.block.subtypes.BlockStateFunction;
import java.util.Optional;

public class CattailStalkBlock extends BreathingAmphibiousStalkedPlantStalkBlock {

    public static final VoxelShape SHAPE = null;

    public CattailStalkBlock(
        final ResourceKey<Block> top,
        final BlockStateFunction<AABB> shape,
        final Optional<Boolean> canBottomBeAir,
        final Optional<Boolean> canBottomBeWater,
        final Optional<Boolean> canMiddleBeAir,
        final Optional<Boolean> canMiddleBeWater,
        final Optional<Integer> minHeight,
        final Optional<Integer> maxHeight,
        final Properties properties
    ) {
        super(
            top,
            shape,
            canBottomBeAir,
            canBottomBeWater,
            canMiddleBeAir,
            canMiddleBeWater,
            minHeight,
            maxHeight,
            properties
        );
    }

}
