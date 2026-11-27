package spout.gamecontent.datadriven.block.subtypes;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import java.util.function.Function;
import java.util.function.Supplier;

public interface BlockStateFunction<T> {

    record Single<T>(T value) implements BlockStateFunction<T> {
    }

    final class ByProperties<T> implements BlockStateFunction<T> {
    }

    static <T> BlockStateFunction<T> wrap(Supplier<Block> block, Function<BlockState, T> function) {
        throw new UnsupportedOperationException();
    }

}
