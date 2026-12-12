package org.sucraft.sushi.clientview.packetmapping.itemstack;

import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import java.util.Arrays;
import io.papermc.paper.registry.event.RegistryEvents;
import org.sucraft.sushi.gamecontent.item.SuCraftItems;
import spout.api.SpoutRegistryKey;
import spout.api.clientview.packetmapping.itemstack.registry.ItemStackMappingRegistryEntryNMS;

public final class CustomItemStackMappingAdder {

    private CustomItemStackMappingAdder() {
        throw new UnsupportedOperationException();
    }

    public static void register(BootstrapContext context) {
        context.getLifecycleManager().registerEventHandler(RegistryEvents.compose(SpoutRegistryKey.ITEM_STACK_MAPPING), event ->
            Arrays.stream(SuCraftItems.types()).forEach(item -> {
                if (item.builderData().itemStackMappingBuilders != null) {
                    var building = item.computeItemStackMappingBuilding();
                    for (int i = 0; i < building.size(); i++) {
                        int finalI = i;
                        event.registry().register(building.size() == 1 ? item.mappingRegistryKey() : item.mappingRegistryKey(i), builder -> {
                            building.get(finalI).accept((ItemStackMappingRegistryEntryNMS.Builder) builder);
                        });
                    }
                }
            })
        );
    }

}
