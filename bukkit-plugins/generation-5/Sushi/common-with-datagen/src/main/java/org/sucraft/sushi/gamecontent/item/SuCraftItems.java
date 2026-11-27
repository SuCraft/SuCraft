package org.sucraft.sushi.gamecontent.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import org.bukkit.inventory.ItemType;
import org.sucraft.sushi.gamecontent.block.PlatformDependent;
import org.sucraft.sushi.gamecontent.block.SuCraftBlockType;
import org.sucraft.sushi.gamecontent.block.SuCraftBlocks;
import spout.gamecontent.builtin.item.BreathingAmphibiousStalkedPlantItem;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Stream;

public final class SuCraftItems {

    private SuCraftItems() {
        throw new UnsupportedOperationException();
    }

    // Flora / Cattail

    public static final SuCraftItemType CATTAIL = itemType("cattail")
        .itemBuild(builder -> builder.factoryNMS(properties -> new BreathingAmphibiousStalkedPlantItem(SuCraftBlocks.CATTAIL_STALK.getNMS(), properties)))
        .properties(Item.Properties::useBlockDescriptionPrefix)
        .dataGenerateModel((factory, item) ->
            factory.addItem(generators ->
                PlatformDependent.ItemModelGenerators.generateFlatItem(generators, item)
            )
        ).itemStackMappingAdd((item, builder) -> {
            builder.setFromNMS(item);
            builder.setToNMS(Items.DYED_CANDLE.brown());
        })
        .compostable(ContextIntProviders.COMPOSTABLE_LOW);

    // Flora / Oats

    public static final SuCraftItemType SWAMP_OATS = itemType("swamp_oats")
        .itemBuild(builder -> builder.factoryNMS(properties -> new BreathingAmphibiousStalkedPlantItem(SuCraftBlocks.SWAMP_OATS_STALK.getNMS(), properties)))
        .properties(Item.Properties::useBlockDescriptionPrefix)
        .dataGenerateModel((factory, item) ->
            factory.addItem(generators ->
                PlatformDependent.ItemModelGenerators.generateFlatItem(generators, item)
            )
        ).itemStackMappingAdd((item, builder) -> {
            builder.setFromNMS(item);
            builder.setToNMS(Items.BEETROOT_SEEDS);
        })
        .compostable(ContextIntProviders.COMPOSTABLE_LOW)
        .cookingFuel(ContextIntProviders.COOKING_TIME_DRY_PLANTS);

    // Flora / Water lilies

    public static final SuCraftItemType LOTUS_PISTILS = itemType("lotus_pistils")
        .dataGenerateModel((factory, item) ->
            factory.addItem(generators ->
                PlatformDependent.ItemModelGenerators.generateFlatItem(generators, item)
            )
        ).itemStackMappingAdd((item, builder) -> {
            builder.setFromNMS(item);
            builder.setToNMS(Items.SPIDER_EYE);
        })
        .compostable(ContextIntProviders.COMPOSTABLE_LOW);

    private static SuCraftItemType itemType(String path) {
        return SuCraftItemType.create(path);
    }

    private static ItemType[] values;
    private static Item[] valuesNMS;
    private static SuCraftItemType[] types;

    public static ItemType[] values() {
        if (values == null) {
            values = Arrays.stream(types())
                .map(SuCraftItemType::get).toArray(ItemType[]::new);
        }
        return values;
    }

    public static Item[] valuesNMS() {
        if (valuesNMS == null) {
            valuesNMS = Arrays.stream(types())
                .map(SuCraftItemType::getNMS).toArray(Item[]::new);
        }
        return valuesNMS;
    }

    public static SuCraftItemType[] types() {
        if (types == null) {
            Stream<SuCraftItemType> declared = Arrays.stream(SuCraftItems.class.getDeclaredFields())
                .filter(field ->
                    Modifier.isPublic(field.getModifiers()) &&
                        Modifier.isStatic(field.getModifiers()) &&
                        Modifier.isFinal(field.getModifiers()) &&
                        field.getType() == SuCraftItemType.class)
                .map(field -> {
                    field.trySetAccessible();
                    try {
                        return (SuCraftItemType) field.get(null);
                    } catch (IllegalAccessException e) {
                        throw new RuntimeException(e);
                    }
                });
            Stream<SuCraftItemType> forBlocks = Arrays.stream(SuCraftBlocks.types())
                .map(SuCraftBlockType::itemType).filter(Objects::nonNull);
            types = Stream.concat(declared, forBlocks).toArray(SuCraftItemType[]::new);
        }
        return types;
    }

}
