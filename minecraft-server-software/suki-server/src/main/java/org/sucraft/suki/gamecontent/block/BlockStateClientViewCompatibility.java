package org.sucraft.suki.gamecontent.block;

import it.unimi.dsi.fastutil.ints.Int2BooleanOpenHashMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import spout.clientview.model.ClientViewImpl;
import spout.clientview.model.awarenesslevel.AwarenessLevel;
import spout.clientview.model.awarenesslevel.AwarenessLevels;
import spout.clientview.packetmapping.blockstate.apply.BlockStateInPacketMapper;
import spout.clientview.packetmapping.blockstate.apply.BlockStateMappingsApplicationContext;

public final class BlockStateClientViewCompatibility {

    private BlockStateClientViewCompatibility() {
        throw new UnsupportedOperationException();
    }

    private static final Int2BooleanOpenHashMap blockStateHasResourcePackMapping = new Int2BooleanOpenHashMap();
    private static final Int2BooleanOpenHashMap blockHasResourcePackMappingForEveryState = new Int2BooleanOpenHashMap();

    public static void populate() {
        var mapper = BlockStateInPacketMapper.get();
        var clientView = ClientViewImpl.getSimulatedForAwarenessLevel(AwarenessLevels.RESOURCE_PACK);
        var context = new BlockStateMappingsApplicationContext(clientView);
        Block.BLOCK_STATE_REGISTRY.forEach(state -> {
            var mapped = mapper.applyWithNonNullContext(state, context);
            var mappedMapped = mapper.applyWithNonNullContext(mapped, context);
            blockStateHasResourcePackMapping.put(state.indexInBlockStateRegistry, !mapped.equals(mappedMapped));
        });
        BuiltInRegistries.BLOCK.forEach(block ->
            blockHasResourcePackMappingForEveryState.put(block.indexInBlockRegistry, block.getStateDefinition().getPossibleStates().stream().allMatch(state -> blockStateHasResourcePackMapping.get(state.indexInBlockStateRegistry)))
        );
    }

    public static AwarenessLevel getMinimumAwarenessLevel(BlockState state) {
        if (state.isVanilla()) {
            return AwarenessLevels.VANILLA;
        }
        return blockStateHasResourcePackMapping.get(state.indexInBlockStateRegistry) ? AwarenessLevels.RESOURCE_PACK : AwarenessLevels.CLIENT_MOD;
    }

    public static AwarenessLevel getMinimumAwarenessLevel(Block block) {
        if (block.isVanilla()) {
            return AwarenessLevels.VANILLA;
        }
        return blockHasResourcePackMappingForEveryState.get(block.indexInBlockRegistry) ? AwarenessLevels.RESOURCE_PACK : AwarenessLevels.CLIENT_MOD;
    }

}
