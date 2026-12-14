package org.sucraft.sushi.gamecontent.item;

import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockItemTagId;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.Compostable;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import net.minecraft.world.level.storage.loot.providers.number.floats.ResolvableFloat;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.inventory.ItemType;
import org.jspecify.annotations.Nullable;
import org.sucraft.sushi.datageneration.common.CollectedFactories;
import org.sucraft.sushi.datageneration.common.DataGenerationFlag;
import org.sucraft.sushi.datageneration.common.Models;
import spout.api.SpoutRegistryKey;
import spout.api.clientview.packetmapping.itemstack.ItemStackMapping;
import spout.api.clientview.packetmapping.itemstack.registry.ItemStackMappingRegistryEntryNMS;
import spout.api.gamecontent.datadriven.item.registry.ItemTypeRegistryEntryBuilderNMS;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public final class SuCraftItemType implements ItemLike {

    public final NamespacedKey key;
    public final Identifier identifier;
    private @Nullable ItemType value;
    private @Nullable Item valueNMS;

    private @Nullable BuilderData builderData;

    public final class BuilderData {

        private BuilderData(boolean definedByCode) {
            this.definedByCode = definedByCode;
        }

        public final boolean definedByCode;
        private List<Consumer<ItemTypeRegistryEntryBuilderNMS>> itemBuilding = new ArrayList<>();
        public List<BiConsumer<SuCraftItemType, Item>> postConstruction = new ArrayList<>(1);
        public List<Supplier<List<Consumer<ItemStackMappingRegistryEntryNMS.Builder>>>> itemStackMappingBuilders = new ArrayList<>(0);
        private @Nullable Function<Item.Properties, Item> constructorForDataGeneration = Item::new;
        private List<Consumer<CollectedFactories>> dataGenerating = new ArrayList<>();
        private @Nullable Consumer<Models.CollectedFactory> dataGeneratingModel;
        private @Nullable List<TagKey<Item>> dataGeneratingTags;

    }

    public BuilderData builderData() {
        return Objects.requireNonNull(this.builderData);
    }

    public void removeBuilderData() {
        this.builderData = null;
    }

    private SuCraftItemType(Identifier identifier, boolean definedByCode) {
        this.key = new NamespacedKey(identifier.getNamespace(), identifier.getPath());
        this.identifier = identifier;
        this.builderData = new BuilderData(definedByCode);
    }

    public static SuCraftItemType create(String path) {
        return create(Identifier.fromNamespaceAndPath("sucraft", path));
    }

    public static SuCraftItemType create(NamespacedKey key) {
        return create(Identifier.fromNamespaceAndPath(key.getNamespace(), key.getKey()));
    }

    public static SuCraftItemType create(Identifier identifier) {
        return new SuCraftItemType(identifier, true);
    }

    public static SuCraftItemType createNotDefinedByCode(String path) {
        return createNotDefinedByCode(Identifier.fromNamespaceAndPath("sucraft", path));
    }

    public static SuCraftItemType createNotDefinedByCode(NamespacedKey key) {
        return createNotDefinedByCode(Identifier.fromNamespaceAndPath(key.getNamespace(), key.getKey()));
    }

    public static SuCraftItemType createNotDefinedByCode(Identifier identifier) {
        return new SuCraftItemType(identifier, false);
    }

    @Override
    public Item asItem() {
        return this.getNMS();
    }

    public TypedKey<ItemType> registryKey() {
        return TypedKey.create(RegistryKey.ITEM, this.key);
    }

    public TypedKey<ItemStackMapping> mappingRegistryKey() {
        return TypedKey.create(SpoutRegistryKey.ITEM_STACK_MAPPING, this.key);
    }

    public TypedKey<ItemStackMapping> mappingRegistryKey(int i) {
        return TypedKey.create(SpoutRegistryKey.ITEM_STACK_MAPPING, new NamespacedKey(this.key.getNamespace(), this.key.getKey() + "_" + i));
    }

    public ItemType get() {
        ItemType value = this.value;
        if (value == null) {
            value = Registry.ITEM.get(this.key);
            this.value = value;
        }
        return value;
    }

    public Item getNMS() {
        Item value = this.valueNMS;
        if (value == null) {
            if (DataGenerationFlag.isDataGeneration && this.builderData().definedByCode) {
                var key = ResourceKey.create(Registries.ITEM, this.identifier);
                var properties = new Item.Properties().setId(key);
                value = net.minecraft.core.Registry.register(
                    BuiltInRegistries.ITEM,
                    key,
                    this.builderData().constructorForDataGeneration.apply(properties)
                );
            } else {
                value = BuiltInRegistries.ITEM.getValue(this.identifier);
            }
            this.valueNMS = value;
        }
        return value;
    }

    public void applyToItemBuilder(ItemTypeRegistryEntryBuilderNMS builder) {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        this.builderData().itemBuilding.forEach(it -> it.accept(builder));
        this.builderData().itemBuilding = null;
    }

    public void applyDataGeneration(CollectedFactories factories) {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        builderData.dataGenerating.forEach(it -> it.accept(factories));
        builderData.dataGenerating = null;
        if (builderData.dataGeneratingModel != null) {
            builderData.dataGeneratingModel.accept(factories.models());
            builderData.dataGeneratingModel = null;
        }
        if (builderData.dataGeneratingTags != null) {
            for (var tag : builderData.dataGeneratingTags) {
                factories.itemTags().add(tag, this.getNMS());
            }
            builderData.dataGeneratingTags = null;
        }
    }

    public SuCraftItemType update(@Nullable Consumer<SuCraftItemType> updater) {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        if (updater != null) updater.accept(this);
        return this;
    }

    public SuCraftItemType update(@Nullable List<Consumer<SuCraftItemType>> updater) {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        if (updater != null) updater.forEach(consumer -> consumer.accept(this));
        return this;
    }

    public SuCraftItemType itemBuild(Consumer<ItemTypeRegistryEntryBuilderNMS> builderConsumer) {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        builderData.itemBuilding.add(builderConsumer);
        return this;
    }

    public SuCraftItemType blockFactory() {
        return this.itemBuild(ItemTypeRegistryEntryBuilderNMS::inheritsFromBlock);
    }

    public SuCraftItemType removePostConstruction() {
        var builderData = this.builderData();
        builderData.postConstruction = new ArrayList<>(1);
        return this;
    }

    public SuCraftItemType postConstruction(@Nullable BiConsumer<SuCraftItemType, Item> postConstruction) {
        if (postConstruction != null) {
            var builderData = this.builderData();
            builderData.postConstruction.add(postConstruction);
        }
        return this;
    }

    public SuCraftItemType properties(Supplier<Item.Properties> properties) {
        return this.itemBuild(builder -> builder.propertiesNMS(properties.get()));
    }

    public SuCraftItemType properties(Consumer<Item.Properties> properties) {
        return this.itemBuild(builder -> builder.propertiesNMS(properties));
    }

    public SuCraftItemType cookingFuel(ResourceKey<ContextIntProvider> burnTime) {
        return this.properties(properties -> properties.cookingFuel(burnTime));
    }

    public SuCraftItemType cookingFuel(ResolvableInt burnTime) {
        return this.properties(properties -> properties.component(DataComponents.COOKING_FUEL, new CookingFuel(burnTime, ResolvableFloat.fromKey(ContextFloatProviders.COOKING_DEFAULT_SPEED_MULTIPLIER))));
    }

    public SuCraftItemType compostable(ResourceKey<ContextIntProvider> layers) {
        return this.properties(properties -> properties.compostable(layers));
    }

    public SuCraftItemType compostable(ResolvableInt layers) {
        return this.properties(properties -> properties.component(DataComponents.COMPOSTABLE, new Compostable(layers)));
    }

    public List<Consumer<ItemStackMappingRegistryEntryNMS.Builder>> computeItemStackMappingBuilding() {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        var result = builderData.itemStackMappingBuilders.stream().flatMap(it -> it.get().stream()).toList();
        builderData.itemStackMappingBuilders = null;
        return result;
    }

    public SuCraftItemType itemStackMappingAddLater(Supplier<List<Consumer<ItemStackMappingRegistryEntryNMS.Builder>>> builderConsumersSupplier) {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        builderData.itemStackMappingBuilders.add(builderConsumersSupplier);
        return this;
    }

    public SuCraftItemType itemStackMappingAddLater(Function<Item, List<Consumer<ItemStackMappingRegistryEntryNMS.Builder>>> builderConsumersFunction) {
        return this.itemStackMappingAddLater(() -> builderConsumersFunction.apply(this.getNMS()));
    }

    public SuCraftItemType itemStackMappingAdd(Consumer<ItemStackMappingRegistryEntryNMS.Builder> builderConsumer) {
        return this.itemStackMappingAddLater(() -> List.of(builderConsumer));
    }

    public SuCraftItemType itemStackMappingAdd(BiConsumer<Item, ItemStackMappingRegistryEntryNMS.Builder> builderConsumer) {
        return this.itemStackMappingAdd(builder -> builderConsumer.accept(this.getNMS(), builder));
    }

    public SuCraftItemType constructorForDataGeneration(Function<Item.Properties, Item> constructor) {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        builderData.constructorForDataGeneration = constructor;
        return this;
    }

    public SuCraftItemType itemConstructorForDataGeneration() {
        return this.constructorForDataGeneration(Item::new);
    }

    public SuCraftItemType blockConstructorForDataGeneration(Supplier<Block> block) {
        return this.constructorForDataGeneration(properties -> new BlockItem(block.get(), properties));
    }

    public SuCraftItemType dataGenerate(Consumer<CollectedFactories> factoriesConsumer) {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        builderData.dataGenerating.add(factoriesConsumer);
        return this;
    }

    public SuCraftItemType dataGenerateModel(@Nullable Consumer<Models.CollectedFactory> factoryConsumer) {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        builderData.dataGeneratingModel = factoryConsumer;
        return this;
    }

    public SuCraftItemType dataGenerateModel(@Nullable BiConsumer<Models.CollectedFactory, Item> factoryAndItemConsumer) {
        return this.dataGenerateModel(factoryAndItemConsumer == null ? null : factory -> factoryAndItemConsumer.accept(factory, this.getNMS()));
    }

    public SuCraftItemType dataGenerateTag(TagKey<Item> tag) {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        if (builderData.dataGeneratingTags == null) {
            builderData.dataGeneratingTags = new ArrayList<>(1);
        }
        builderData.dataGeneratingTags.add(tag);
        return this;
    }

    public SuCraftItemType dataGenerateTag(BlockItemTagId tag) {
        return this.dataGenerateTag(tag.item());
    }

    public SuCraftItemType item() {
        return this.itemConstructorForDataGeneration();
    }

    public SuCraftItemType block(Supplier<Block> blockForDataGeneration) {
        this.blockFactory();
        return this.blockConstructorForDataGeneration(blockForDataGeneration);
    }

}
