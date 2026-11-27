package spout.gamecontent.builtin.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import spout.gamecontent.datadriven.block.subtypes.BlockStateFunction;

public class BreathingAmphibiousStalkedPlantBlock extends Block implements BonemealableBlock {

    public BreathingAmphibiousStalkedPlantBlock(final BlockStateFunction<AABB> shape, final Properties properties) {
        super(properties);
    }

    @Override
    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state, final BonemealSource source) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource source) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource source) {
        throw new UnsupportedOperationException();
    }

    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos) {
        throw new UnsupportedOperationException();
    }

}
