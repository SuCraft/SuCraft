package spout.gamecontent.builtin.block;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;
import spout.gamecontent.datadriven.block.subtypes.BlockStateFunction;

public class CattailTopBlock extends BreathingAmphibiousStalkedPlantTopBlock {

    public static final IntegerProperty COUNT = null;
    public static final BooleanProperty FLUFFY = null;

    public CattailTopBlock(
        final ResourceKey<Block> stalk,
        final BlockStateFunction<AABB> shape,
        final Properties properties
    ) {
        super(stalk, shape, properties);
    }

}
