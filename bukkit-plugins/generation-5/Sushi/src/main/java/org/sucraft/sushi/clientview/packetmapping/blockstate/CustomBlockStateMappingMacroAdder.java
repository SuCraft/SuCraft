package org.sucraft.sushi.clientview.packetmapping.blockstate;

import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.registry.event.RegistryEvents;
import org.sucraft.sushi.gamecontent.block.SuCraftBlocks;
import spout.api.SpoutRegistryKey;
import spout.api.clientview.packetmapping.blockstate.macro.registry.BlockStateMappingMacroRegistryEntryBuilderNMS;
import java.util.Arrays;

public final class CustomBlockStateMappingMacroAdder {

    private CustomBlockStateMappingMacroAdder() {
        throw new UnsupportedOperationException();
    }

    public static void register(BootstrapContext context) {
        context.getLifecycleManager().registerEventHandler(RegistryEvents.compose(SpoutRegistryKey.BLOCK_STATE_MAPPING_MACRO), event ->
            Arrays.stream(SuCraftBlocks.types()).forEach(block -> {
                var builderData = block.builderData();
                if (builderData.blockStateMappingMacroBuilding != null && !builderData.blockStateMappingMacroBuilding.isEmpty()) {
                    event.registry().register(block.mappingMacroRegistryKey(), builder ->
                        block.computeBlockStateMappingMacroBuilding().forEach(it -> it.accept((BlockStateMappingMacroRegistryEntryBuilderNMS) builder))
                    );
                }
            })
        );
    }

}
