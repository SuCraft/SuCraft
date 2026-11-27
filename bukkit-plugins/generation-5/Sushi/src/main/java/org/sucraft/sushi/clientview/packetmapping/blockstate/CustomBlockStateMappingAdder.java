package org.sucraft.sushi.clientview.packetmapping.blockstate;

import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import java.util.Arrays;
import org.sucraft.sushi.gamecontent.block.SuCraftBlocks;
import spout.api.SpoutRegistryEvents;
import spout.api.clientview.packetmapping.blockstate.registry.BlockStateMappingRegistryEntryNMS;

public final class CustomBlockStateMappingAdder {

    private CustomBlockStateMappingAdder() {
        throw new UnsupportedOperationException();
    }

    public static void register(BootstrapContext context) {
        context.getLifecycleManager().registerEventHandler(SpoutRegistryEvents.BLOCK_STATE_MAPPING.compose(), event -> {
            Arrays.stream(SuCraftBlocks.types()).forEach(block -> {
                var builderData = block.builderData();
                if (builderData.blockStateMappingBuilders != null) {
                    for (int i = 0; i < builderData.blockStateMappingBuilders.size(); i++) {
                        int finalI = i;
                        event.registry().register(builderData.blockStateMappingBuilders.size() == 1 ? block.mappingRegistryKey() : block.mappingRegistryKey(i), builder -> {
                            block.applyToBlockStateMappingBuilder((BlockStateMappingRegistryEntryNMS.Builder) builder, finalI);
                        });
                    }
                    builderData.blockStateMappingBuilders = null;
                }
            });
        });
    }

}
