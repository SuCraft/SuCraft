package spout.gamecontent.builtin.block;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import spout.gamecontent.datadriven.block.subtypes.BlockStateFunction;

public class BreathingAmphibiousStalkedPlantStalkBlock extends BreathingAmphibiousStalkedPlantBlock {

    public BreathingAmphibiousStalkedPlantStalkBlock(final ResourceKey<Block> top, final BlockStateFunction<AABB> shape, final Properties properties) {
        super(shape, properties);
    }

    public int getMinHeight() {
        throw new UnsupportedOperationException();
    }

    public int getMaxHeight() {
        throw new UnsupportedOperationException();
    }

    public boolean canMiddleBeWater() {
        throw new UnsupportedOperationException();
    }

}
