package org.sucraft.sushi.clientview.packetmapping.itemstack;

import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.event.RegistryEvents;
import net.kyori.adventure.key.Key;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import org.sucraft.suki.gamecontent.item.ItemClientViewCompatibility;
import spout.api.SpoutRegistryKey;
import spout.api.clientview.model.awarenesslevel.AwarenessLevel;
import spout.api.clientview.packetmapping.itemstack.registry.ItemStackMappingRegistryEntryNMS;
import spout.clientview.model.awarenesslevel.AwarenessLevels;

public final class ItemClientViewCompatibilityLoreAdder {

    private ItemClientViewCompatibilityLoreAdder() {
        throw new UnsupportedOperationException();
    }

    private static final int UNUSABLE_NAME_COLOR = 0xcacaca;
    private static final int UNUSABLE_LORE_COLOR = 0xd19090;//0xb58f8f;//0xa38989;//0xbfaeae;
    private static final int UNUSABLE_LORE_LINK_COLOR = 0x8cbbcf;//0x799aa8;//0x8da9b5;//0xaebabf;

    private static Component createRequiresComponent(String requirement) {
        return Component.literal("Get " + requirement + ":\n").append(Component.literal("/spoutcraft").withStyle(ChatFormatting.BOLD).withColor(UNUSABLE_LORE_LINK_COLOR)).withStyle(style -> style.withItalic(false).withColor(UNUSABLE_LORE_COLOR));
    }

    private static final Component REQUIRES_RESOURCE_PACK_COMPONENT = createRequiresComponent("the Spoutcraft mod,\nor the resource pack\nto fully use this item");
    private static final Component REQUIRES_CLIENT_MOD_COMPONENT = createRequiresComponent("the Spoutcraft mod\nto fully use this item");

    private static void indicateCompatibility(ItemStack itemStack, spout.clientview.model.awarenesslevel.AwarenessLevel compatibility) {
        // Re-color the name
        var name = itemStack.get(DataComponents.ITEM_NAME);
        name = name.copy().withColor(UNUSABLE_NAME_COLOR);
        itemStack.set(DataComponents.ITEM_NAME, name);
        // Add lore
        var lore = itemStack.get(DataComponents.LORE);
        if (lore == null) {
            lore = ItemLore.EMPTY;
        }
        lore = lore.withLineAdded(Component.empty());
        lore = lore.withLineAdded(compatibility == AwarenessLevels.CLIENT_MOD ? REQUIRES_CLIENT_MOD_COMPONENT : REQUIRES_RESOURCE_PACK_COMPONENT);
        itemStack.set(DataComponents.LORE, lore);
    }

    public static void register(BootstrapContext context) {
        context.getLifecycleManager().registerEventHandler(RegistryEvents.compose(SpoutRegistryKey.ITEM_STACK_MAPPING), event -> {
            event.registry().register(TypedKey.create(SpoutRegistryKey.ITEM_STACK_MAPPING, Key.key("sucraft", "vanilla_item_compatibility_lore_adder")), builder -> {
                var builderNMS = (ItemStackMappingRegistryEntryNMS.Builder) builder;
                builderNMS.setAwarenessLevel(AwarenessLevel.VANILLA);
                builderNMS.setFromNMS(BuiltInRegistries.ITEM.stream().filter(item -> !item.isVanilla()).toList());
                builderNMS.setToFunctionNMS(handle -> {
                    var mutable = handle.getMutable();
                    var compatibility = ItemClientViewCompatibility.getMinimumAwarenessLevel(handle.getOriginal().getItem());
                    indicateCompatibility(mutable, compatibility);
                });
            });
            event.registry().register(TypedKey.create(SpoutRegistryKey.ITEM_STACK_MAPPING, Key.key("sucraft", "resource_pack_item_compatibility_lore_adder")), builder -> {
                var builderNMS = (ItemStackMappingRegistryEntryNMS.Builder) builder;
                builderNMS.setAwarenessLevel(AwarenessLevel.RESOURCE_PACK);
                builderNMS.setFromAllItems();
                builderNMS.setToFunctionNMS(handle -> {
                    var compatibility = ItemClientViewCompatibility.getMinimumAwarenessLevel(handle.getOriginal().getItem());
                    if (compatibility == AwarenessLevels.CLIENT_MOD) {
                        var mutable = handle.getMutable();
                        indicateCompatibility(mutable, AwarenessLevels.CLIENT_MOD);
                    }
                });
            });
        });
    }

}
