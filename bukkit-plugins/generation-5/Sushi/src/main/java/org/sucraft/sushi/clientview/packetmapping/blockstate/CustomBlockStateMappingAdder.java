package org.sucraft.sushi.clientview.packetmapping.blockstate;

import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import java.util.Arrays;
import io.papermc.paper.registry.event.RegistryEvents;
import org.sucraft.sushi.gamecontent.block.SuCraftBlocks;
import spout.api.SpoutRegistryKey;
import spout.api.clientview.packetmapping.blockstate.registry.BlockStateMappingRegistryEntryNMS;

public final class CustomBlockStateMappingAdder {

    private CustomBlockStateMappingAdder() {
        throw new UnsupportedOperationException();
    }

    public static void register(BootstrapContext context) {
        context.getLifecycleManager().registerEventHandler(RegistryEvents.compose(SpoutRegistryKey.BLOCK_STATE_MAPPING), event ->
            Arrays.stream(SuCraftBlocks.types()).forEach(block -> {
                if (block.builderData().blockStateMappingBuilders != null) {
                    var building = block.computeBlockStateMappingBuilding();
                    for (int i = 0; i < building.size(); i++) {
                        int finalI = i;
                        event.registry().register(building.size() == 1 ? block.mappingRegistryKey() : block.mappingRegistryKey(i), builder -> {
                            building.get(finalI).accept((BlockStateMappingRegistryEntryNMS.Builder) builder);
                        });
                    }
                }
            })
        );
    }

}
