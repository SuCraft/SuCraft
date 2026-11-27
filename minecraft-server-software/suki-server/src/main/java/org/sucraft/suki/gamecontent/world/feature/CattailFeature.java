package org.sucraft.suki.gamecontent.world.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.IntProviders;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.material.Fluids;
import org.jspecify.annotations.Nullable;
import spout.gamecontent.builtin.block.CattailStalkBlock;
import spout.gamecontent.builtin.block.CattailTopBlock;
import java.util.Objects;

public record CattailFeature(
    IntProvider count,
    IntProvider height,
    float fluffyChance
) implements Feature {

    public static final MapCodec<CattailFeature> CODEC = RecordCodecBuilder.mapCodec(
        i -> i.group(
                IntProviders.codec(1, 3).optionalFieldOf("count", new ConstantInt(1)).forGetter(CattailFeature::count),
                IntProviders.codec(2, 4096).optionalFieldOf("height", new ConstantInt(2)).forGetter(CattailFeature::height),
                Codec.floatRange(0f, 1f).optionalFieldOf("fluffy_chance", 0f).forGetter(CattailFeature::fluffyChance)
            )
            .apply(i, CattailFeature::new)
    );

    private static @Nullable CattailStalkBlock cachedBlock;

    @Override
    public MapCodec<CattailFeature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos origin) {
        var block = cachedBlock;
        if (block == null) {
            block = Objects.requireNonNull((CattailStalkBlock) BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("sucraft", "cattail_stalk")));
            cachedBlock = block;
        }
        if (!block.canBottomBePlacedAt(level, origin)) {
            return false;
        }
        int count = this.count.sample(random);
        int height = this.height.sample(random);
        boolean fluffy = random.nextFloat() < this.fluffyChance;
        var bottomStateToPlace = block.defaultBlockState().setValue(CattailStalkBlock.COUNT, count);
        block.placeBottomAt(level, origin, bottomStateToPlace);
        BlockPos topPos = block.getTopPos(level, origin);
        if (topPos != null) {
            if (height > 2) {
                var mutablePos = new BlockPos.MutableBlockPos();
                mutablePos.set(topPos);
                var nonBottomState = bottomStateToPlace.setValue(CattailStalkBlock.BOTTOM, false);
                for (int y = 2; y < height; y++) {
                    level.setBlock(
                        mutablePos,
                        nonBottomState.setValue(CattailStalkBlock.WATERLOGGED, level.getFluidState(mutablePos).is(Fluids.WATER)),
                        Block.UPDATE_CLIENTS
                    );
                    mutablePos.move(0, 1, 0);
                }
                level.setBlock(
                    mutablePos,
                    cachedBlock.getTop().defaultBlockState().setValue(CattailTopBlock.COUNT, count).setValue(CattailTopBlock.FLUFFY, fluffy),
                    Block.UPDATE_CLIENTS
                );
            } else if (fluffy) {
                level.setBlock(
                    topPos,
                    cachedBlock.getTop().defaultBlockState().setValue(CattailTopBlock.COUNT, count).setValue(CattailTopBlock.FLUFFY, true),
                    Block.UPDATE_CLIENTS
                );
            }
        }
        return true;
    }

}
