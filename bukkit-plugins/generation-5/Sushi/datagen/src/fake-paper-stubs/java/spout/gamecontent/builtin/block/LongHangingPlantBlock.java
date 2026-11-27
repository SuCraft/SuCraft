package spout.gamecontent.builtin.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.AABB;
import spout.gamecontent.datadriven.block.subtypes.BlockStateFunction;

public class LongHangingPlantBlock extends Block {

    public static final EnumProperty<LongPlantPart> PART = EnumProperty.create("part", LongPlantPart.class);

    public LongHangingPlantBlock(final BlockStateFunction<AABB> shape, boolean requiresTint, final Properties properties) {
        super(properties);
    }

}
