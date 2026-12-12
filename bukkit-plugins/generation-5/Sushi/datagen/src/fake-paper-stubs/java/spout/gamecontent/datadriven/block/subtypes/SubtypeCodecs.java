package spout.gamecontent.datadriven.block.subtypes;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import net.minecraft.world.level.block.state.properties.BlockSetType;

public interface SubtypeCodecs {

    Codec<BlockSetType> BLOCK_SET_TYPE_CODEC = new Codec<>() {

        @Override
        public <T> DataResult<Pair<BlockSetType, T>> decode(final DynamicOps<T> dynamicOps, final T t) {
            return DataResult.error(() -> "Unsupported");
        }

        @Override
        public <T> DataResult<T> encode(final BlockSetType value, final DynamicOps<T> dynamicOps, final T t) {
            throw new UnsupportedOperationException();
        }

    };

}
