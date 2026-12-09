package org.sucraft.sushi.gamecontent.item;

import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.registry.TypedKey;
import net.kyori.adventure.key.Key;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.equipment.Equippable;
import spout.api.SpoutRegistryEvents;
import spout.api.SpoutRegistryKey;
import spout.api.clientview.packetmapping.itemstack.registry.ItemStackMappingRegistryEntryNMS;

public final class BannersInHeadSlotItemMapping {

    private BannersInHeadSlotItemMapping() {
        throw new UnsupportedOperationException();
    }

    /**
     * Registers an item mapping that will make clients aware that banners can be equipped
     * into the head slot.
     */
    public static void register(BootstrapContext context) {
        // context.getLifecycleManager().registerEventHandler(SpoutRegistryEvents.ITEM_STACK_MAPPING.compose(), event ->
        //     event.registry().register(
        //         TypedKey.create(SpoutRegistryKey.ITEM_STACK_MAPPING, Key.key("sucraft", "make_banners_equippable")),
        //         builder -> {
        //             var builderNMS = (ItemStackMappingRegistryEntryNMS.Builder) builder;
        //             builderNMS.everyAwarenessLevel();
        //             var items = BuiltInRegistries.ITEM.stream().filter(it -> it instanceof BannerItem).toList();
        //             System.out.println("Registering for items: " + items.stream().map(it -> it.keyInItemRegistry).toList());
        //             builderNMS.setFromNMS(items);
        //             builderNMS.setToFunctionNMS(handle -> {
        //                 System.out.println("Modifying " + handle.getImmutable().getItem().keyInItemRegistry);
        //                 handle.getMutable().set(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.HEAD).setEquipSound(net.minecraft.core.Holder.direct(SoundEvents.WOOL_PLACE)).build());
        //                 System.out.println("Modified " + handle.getImmutable().get(DataComponents.EQUIPPABLE));
        //             });
        //         }
        //     )
        // );
    }

}
