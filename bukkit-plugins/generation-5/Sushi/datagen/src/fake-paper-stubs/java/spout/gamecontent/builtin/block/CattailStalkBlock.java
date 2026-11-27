package spout.gamecontent.builtin.block;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CattailStalkBlock extends BreathingAmphibiousStalkedPlantStalkBlock {

    public static final VoxelShape SHAPE = null;

    public CattailStalkBlock(final ResourceKey<Block> top, final Properties properties) {
        super(top, null, properties);
    }

}
