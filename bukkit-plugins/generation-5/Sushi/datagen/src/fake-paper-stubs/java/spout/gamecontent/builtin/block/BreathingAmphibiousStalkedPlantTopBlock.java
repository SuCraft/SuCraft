package spout.gamecontent.builtin.block;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import spout.gamecontent.datadriven.block.subtypes.BlockStateFunction;

public class BreathingAmphibiousStalkedPlantTopBlock extends BreathingAmphibiousStalkedPlantBlock {

    public BreathingAmphibiousStalkedPlantTopBlock(
        final ResourceKey<Block> stalk,
        final BlockStateFunction<AABB> shape,
        final Properties properties
    ) {
        super(shape, properties);
    }

}
