package org.sucraft.suki.gamecontent.world.blockpredicate;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicateType;
import net.minecraft.world.level.levelgen.blockpredicates.StateTestingPredicate;

public class IsBlockStatePredicate extends StateTestingPredicate {

    public static final MapCodec<IsBlockStatePredicate> CODEC = RecordCodecBuilder.mapCodec(
        i -> stateTestingCodec(i)
            .and(BlockState.CODEC.fieldOf("state").forGetter(c -> c.state))
            .apply(i, IsBlockStatePredicate::new)
    );

    private final BlockState state;

    public IsBlockStatePredicate(final Vec3i offset, final BlockState state) {
        super(offset);
        this.state = state;
    }

    @Override
    protected boolean test(final BlockState state) {
        return state.equals(this.state);
    }

    @Override
    public BlockPredicateType<?> type() {
        return BlockPredicateType.IS_BLOCK_STATE_PREDICATE;
    }

}
