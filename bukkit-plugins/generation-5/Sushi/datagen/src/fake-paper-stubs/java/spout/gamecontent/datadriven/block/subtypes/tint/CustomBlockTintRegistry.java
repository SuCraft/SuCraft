package spout.gamecontent.datadriven.block.subtypes.tint;

import net.minecraft.world.level.block.Block;
import java.util.List;

public interface CustomBlockTintRegistry {

    static void set(Block block, BlockTint tint) {
        throw new UnsupportedOperationException();
    }

    static void set(Block block, List<BlockTint> tints) {
        throw new UnsupportedOperationException();
    }

}
