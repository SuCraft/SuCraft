package org.sucraft.suki.gamecontent.world.feature.treedecorator;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
import org.jspecify.annotations.Nullable;
import spout.gamecontent.builtin.block.LongHangingPlantBlock;
import spout.gamecontent.builtin.block.LongPlantPart;

public class WisteriaDecorator extends TreeDecorator {

    public static final MapCodec<WisteriaDecorator> CODEC = RecordCodecBuilder.mapCodec(
        i -> i.group(
                Codec.floatRange(0.0F, 1.0F).fieldOf("place_probability").forGetter(d -> d.placeProbability),
                Codec.floatRange(0.0F, 1.0F).fieldOf("extend_probability").forGetter(d -> d.extendProbability)
            )
            .apply(i, WisteriaDecorator::new)
    );

    private static @Nullable Block WISTERIA;

    private final float placeProbability;
    private final float extendProbability;

    public WisteriaDecorator(final float placeProbability, final float extendProbability) {
        this.placeProbability = placeProbability;
        this.extendProbability = extendProbability;
    }

    @Override
    protected TreeDecoratorType<?> type() {
        return TreeDecoratorType.WISTERIA;
    }

    @Override
    public void place(final TreeDecorator.Context context) {
        context.leaves().forEach(pos -> {
            this.addWisteriaBelow(context, pos);
        });
        context.logs().forEach(pos -> {
            this.addWisteriaBelow(context, pos);
        });
    }

    private void addWisteriaBelow(final TreeDecorator.Context context, final BlockPos pos) {
        var mutablePos = pos.mutable();
        mutablePos.move(0, -1, 0);
        // Determine if we will place wisteria at all
        if (context.isAir(mutablePos)) {
            RandomSource random = context.random();
            if (random.nextFloat() < this.placeProbability) {
                if (WISTERIA == null) {
                    WISTERIA = BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("sucraft", "wisteria"));
                }
                var mutablePos2 = mutablePos.mutable();
                boolean first = true;
                while (true) {
                    // Determine if we will place another wisteria afterward
                    mutablePos2.move(0, -1, 0);
                    if (context.isAir(mutablePos2) && random.nextFloat() < this.extendProbability) {
                        // Add a top or middle
                        context.setBlock(mutablePos, WISTERIA.defaultBlockState().setValue(LongHangingPlantBlock.PART, first ? LongPlantPart.TOP : LongPlantPart.MIDDLE));
                        mutablePos.move(0, -1, 0);
                        first = false;
                        continue;
                    } else {
                        // Add a single or bottom
                        context.setBlock(mutablePos, WISTERIA.defaultBlockState().setValue(LongHangingPlantBlock.PART, first ? LongPlantPart.SINGLE : LongPlantPart.BOTTOM));
                        break;
                    }
                }
            }
        }
    }

}
