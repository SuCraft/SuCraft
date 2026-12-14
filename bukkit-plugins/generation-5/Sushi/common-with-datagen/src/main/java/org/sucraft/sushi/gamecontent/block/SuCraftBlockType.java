package org.sucraft.sushi.gamecontent.block;

import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockItemTagId;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.BasePressurePlateBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LeafLitterBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LilyPadBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoulFireBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TallFlowerBlock;
import net.minecraft.world.level.block.TintedParticleLeavesBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.UntintedParticleLeavesBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.sounds.AmbientLeavesBlockSoundPlayer;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.block.BlockType;
import org.bukkit.inventory.ItemType;
import org.jspecify.annotations.Nullable;
import org.sucraft.sushi.datageneration.common.BlockLootTables;
import org.sucraft.sushi.datageneration.common.CollectedFactories;
import org.sucraft.sushi.datageneration.common.DataGenerationFlag;
import org.sucraft.sushi.datageneration.common.Models;
import org.sucraft.sushi.gamecontent.common.CBlockItemTags;
import org.sucraft.sushi.gamecontent.common.SpoutBlockItemTags;
import org.sucraft.sushi.gamecontent.item.SuCraftItemType;
import org.sucraft.sushi.gamecontent.item.SuCraftItems;
import spout.api.SpoutRegistryKey;
import spout.api.clientview.packetmapping.blockstate.BlockStateMapping;
import spout.api.clientview.packetmapping.blockstate.macro.registry.BlockStateMappingMacroRegistryEntryBuilderNMS;
import spout.api.clientview.packetmapping.blockstate.registry.BlockStateMappingRegistryEntryNMS;
import spout.api.gamecontent.datadriven.block.registry.BlockTypeRegistryEntryBuilderNMS;
import spout.clientview.packetmapping.blockstate.macro.BlockStateMappingMacro;
import spout.clientview.packetmapping.blockstate.macro.FromToBlockMacro;
import spout.clientview.packetmapping.blockstate.macro.FromToBlockStateMacro;
import spout.clientview.packetmapping.blockstate.macro.LeavesMacro;
import spout.clientview.packetmapping.blockstate.macro.SlabMacro;
import spout.clientview.packetmapping.blockstate.macro.type.BlockStateMappingMacroType;
import spout.clientview.packetmapping.blockstate.macro.type.BlockStateMappingMacroTypes;
import spout.gamecontent.builtin.block.BroadFlowerBlock;
import spout.gamecontent.datadriven.block.subtypes.tint.BlockTint;
import spout.gamecontent.datadriven.block.subtypes.tint.BlockTintTypes;
import spout.gamecontent.datadriven.block.subtypes.tint.CustomBlockTintRegistry;
import spout.gamecontent.datadriven.block.subtypes.tint.UnitBlockTintType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntSupplier;
import java.util.function.Supplier;import java.util.stream.Stream;

public final class SuCraftBlockType implements ItemLike {

    public final NamespacedKey key;
    public final Identifier identifier;
    private @Nullable SuCraftItemType item;
    private @Nullable BlockType value;
    private @Nullable Block valueNMS;

    public @Nullable BuilderData builderData;

    public final class BuilderData {

        private BuilderData(boolean definedByCode) {
            this.definedByCode = definedByCode;
        }

        public final boolean definedByCode;
        private List<Consumer<BlockTypeRegistryEntryBuilderNMS>> blockBuilding = new ArrayList<>();
        public List<BiConsumer<SuCraftBlockType, Block>> postConstruction = new ArrayList<>(1);
        public @Nullable List<BlockTint> blockTints;
        public List<Supplier<List<Consumer<BlockStateMappingMacroRegistryEntryBuilderNMS>>>> blockStateMappingMacroBuilding = new ArrayList<>(1);
        public List<Supplier<List<Consumer<BlockStateMappingRegistryEntryNMS.Builder>>>> blockStateMappingBuilders = new ArrayList<>(0);
        private @Nullable Function<BlockBehaviour.Properties, Block> constructorForDataGeneration = Block::new;
        private List<Consumer<CollectedFactories>> dataGenerating = new ArrayList<>();
        private @Nullable Consumer<Models.CollectedFactory> dataGeneratingModel;
        private @Nullable Consumer<BlockLootTables.CollectedFactory> dataGeneratingBlockLootTable;
        private @Nullable List<TagKey<Block>> dataGeneratingTags;
        private boolean tryAutomaticFullBlockTags;
        private boolean skipAutomaticBookshelfTag;
        private boolean skipAutomaticBlocksMotionNoLeavesTag;
        private boolean tryAutomaticSlabTags;
        private boolean skipAutomaticSlabTag;
        private boolean tryAutomaticStairsTags;
        private boolean skipAutomaticStairsTag;
        private boolean tryAutomaticWallTags;
        private boolean skipAutomaticWallTag;
        private boolean tryAutomaticFenceTags;
        private boolean skipAutomaticFenceTag;
        private boolean tryAutomaticFenceGateTags;
        private boolean skipAutomaticFenceGateTag;
        private boolean tryAutomaticButtonTags;
        private boolean skipAutomaticButtonTag;
        private boolean tryAutomaticPressurePlateTags;
        private boolean skipAutomaticPressurePlateTag;

    }

    private SuCraftBlockType(Identifier identifier, boolean item, boolean definedByCode, boolean itemDefinedByCode) {
        this.key = new NamespacedKey(identifier.getNamespace(), identifier.getPath());
        this.identifier = Identifier.fromNamespaceAndPath(key.namespace(), key.value());
        if (item) {
            if (itemDefinedByCode) {
                this.item = SuCraftItemType.create(identifier);
                this.item.block(this::getNMS);
            } else {
                this.item = SuCraftItemType.createNotDefinedByCode(identifier);
            }
        }
        this.builderData = new BuilderData(definedByCode);
    }

    public BuilderData builderData() {
        return Objects.requireNonNull(this.builderData);
    }

    public void removeBuilderData() {
        this.builderData = null;
    }

    public static SuCraftBlockType create(String path) {
        return create(Identifier.fromNamespaceAndPath("sucraft", path));
    }

    public static SuCraftBlockType create(NamespacedKey key) {
        return create(Identifier.fromNamespaceAndPath(key.getNamespace(), key.getKey()));
    }

    public static SuCraftBlockType create(Identifier identifier) {
        return new SuCraftBlockType(identifier, true, true, true);
    }

    public static SuCraftBlockType createWithoutItem(String path) {
        return createWithoutItem(Identifier.fromNamespaceAndPath("sucraft", path));
    }

    public static SuCraftBlockType createWithoutItem(NamespacedKey key) {
        return createWithoutItem(Identifier.fromNamespaceAndPath(key.getNamespace(), key.getKey()));
    }

    public static SuCraftBlockType createWithoutItem(Identifier identifier) {
        return new SuCraftBlockType(identifier, false, true, true);
    }

    public static SuCraftBlockType createNotDefinedByCode(String path) {
        return createNotDefinedByCode(path, false);
    }

    public static SuCraftBlockType createNotDefinedByCode(NamespacedKey key) {
        return createNotDefinedByCode(key, false);
    }

    public static SuCraftBlockType createNotDefinedByCode(Identifier identifier) {
        return createNotDefinedByCode(identifier, false);
    }

    public static SuCraftBlockType createNotDefinedByCode(String path, boolean itemDefinedByCode) {
        return createNotDefinedByCode(Identifier.fromNamespaceAndPath("sucraft", path), itemDefinedByCode);
    }

    public static SuCraftBlockType createNotDefinedByCode(NamespacedKey key, boolean itemDefinedByCode) {
        return createNotDefinedByCode(Identifier.fromNamespaceAndPath(key.getNamespace(), key.getKey()), itemDefinedByCode);
    }

    public static SuCraftBlockType createNotDefinedByCode(Identifier identifier, boolean itemDefinedByCode) {
        return new SuCraftBlockType(identifier, true, false, itemDefinedByCode);
    }

    public static SuCraftBlockType createNotDefinedByCodeWithoutItem(String path) {
        return createNotDefinedByCode(Identifier.fromNamespaceAndPath("sucraft", path));
    }

    public static SuCraftBlockType createNotDefinedByCodeWithoutItem(NamespacedKey key) {
        return createNotDefinedByCode(Identifier.fromNamespaceAndPath(key.getNamespace(), key.getKey()));
    }

    public static SuCraftBlockType createNotDefinedByCodeWithoutItem(Identifier identifier) {
        return new SuCraftBlockType(identifier, false, false, false);
    }

    @Override
    public Item asItem() {
        return Objects.requireNonNull(this.itemNMS());
    }

    public TypedKey<BlockType> registryKey() {
        return TypedKey.create(RegistryKey.BLOCK, this.key);
    }

    public TypedKey<BlockStateMapping> mappingRegistryKey() {
        return TypedKey.create(SpoutRegistryKey.BLOCK_STATE_MAPPING, this.key);
    }

    public TypedKey<BlockStateMapping> mappingRegistryKey(int i) {
        return TypedKey.create(SpoutRegistryKey.BLOCK_STATE_MAPPING, new NamespacedKey(this.key.getNamespace(), this.key.getKey() + "_" + i));
    }

    public TypedKey<spout.api.clientview.packetmapping.blockstate.macro.BlockStateMappingMacro> mappingMacroRegistryKey() {
        return TypedKey.create(SpoutRegistryKey.BLOCK_STATE_MAPPING_MACRO, this.key);
    }

    public BlockType get() {
        BlockType value = this.value;
        if (value == null) {
            value = Registry.BLOCK.get(this.key);
            this.value = value;
        }
        return value;
    }

    public Block getNMS() {
        Block value = this.valueNMS;
        if (value == null) {
            if (DataGenerationFlag.isDataGeneration && this.builderData().definedByCode) {
                var key = ResourceKey.create(Registries.BLOCK, this.identifier);
                var properties = BlockBehaviour.Properties.of().setId(key);
                value = net.minecraft.core.Registry.register(
                    BuiltInRegistries.BLOCK,
                    key,
                    this.builderData().constructorForDataGeneration.apply(properties)
                );
            } else {
                value = BuiltInRegistries.BLOCK.getValue(this.identifier);
            }
            this.valueNMS = value;
        }
        return value;
    }

    public @Nullable ItemType item() {
        return this.item != null ? this.item.get() : null;
    }

    public @Nullable Item itemNMS() {
        return this.item != null ? this.item.getNMS() : null;
    }

    public @Nullable SuCraftItemType itemType() {
        return this.item;
    }

    public void applyToBlockBuilder(BlockTypeRegistryEntryBuilderNMS builder) {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        builderData.blockBuilding.forEach(it -> it.accept(builder));
        builderData.blockBuilding = null;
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
        if (builderData.dataGeneratingBlockLootTable != null) {
            builderData.dataGeneratingBlockLootTable.accept(factories.blockLootTables());
            builderData.dataGeneratingBlockLootTable = null;
        }
        if (builderData.dataGeneratingTags != null) {
            for (var tag : builderData.dataGeneratingTags) {
                factories.blockTags().add(tag, this.getNMS());
            }
            builderData.dataGeneratingTags = null;
        }
        if (builderData.tryAutomaticFullBlockTags) {
            if (!builderData.skipAutomaticBookshelfTag) {
                if (this.key.getKey().contains("bookshelf")) {
                    factories.blockTags().add(CBlockItemTags.BOOKSHELVES.block(), this.getNMS());
                    if (this.item != null) {
                        this.item.dataGenerateTag(CBlockItemTags.BOOKSHELVES);
                    }
                }
            }
            if (!builderData.skipAutomaticBlocksMotionNoLeavesTag) {
                Block block = this.getNMS();
                if (!(block instanceof LeavesBlock)) {
                    factories.blockTags().add(BlockTags.BLOCKS_MOTION_NO_LEAVES, block);
                }
            }
        }
        if (builderData.tryAutomaticSlabTags) {
            if (!builderData.skipAutomaticSlabTag) {
                factories.blockTags().add(BlockTags.SLABS, this.getNMS());
                if (this.item != null) {
                    this.item.dataGenerateTag(BlockItemTags.SLABS);
                }
            }
        }
        if (builderData.tryAutomaticStairsTags) {
            if (!builderData.skipAutomaticStairsTag) {
                factories.blockTags().add(BlockTags.STAIRS, this.getNMS());
                if (this.item != null) {
                    this.item.dataGenerateTag(BlockItemTags.STAIRS);
                }
            }
        }
        if (builderData.tryAutomaticWallTags) {
            if (!builderData.skipAutomaticWallTag) {
                factories.blockTags().add(BlockTags.WALLS, this.getNMS());
                if (this.item != null) {
                    this.item.dataGenerateTag(BlockItemTags.WALLS);
                }
            }
        }
        if (builderData.tryAutomaticFenceTags) {
            if (!builderData.skipAutomaticFenceTag) {
                factories.blockTags().add(BlockTags.FENCES, this.getNMS());
                if (this.item != null) {
                    this.item.dataGenerateTag(BlockItemTags.FENCES);
                }
            }
        }
        if (builderData.tryAutomaticFenceGateTags) {
            if (!builderData.skipAutomaticFenceGateTag) {
                factories.blockTags().add(BlockTags.FENCE_GATES, this.getNMS());
                if (this.item != null) {
                    this.item.dataGenerateTag(BlockItemTags.FENCE_GATES);
                }
            }
        }
        if (builderData.tryAutomaticButtonTags) {
            if (!builderData.skipAutomaticButtonTag) {
                factories.blockTags().add(BlockTags.BUTTONS, this.getNMS());
                if (this.item != null) {
                    this.item.dataGenerateTag(BlockItemTags.BUTTONS);
                }
            }
        }
        if (builderData.tryAutomaticPressurePlateTags) {
            if (!builderData.skipAutomaticPressurePlateTag) {
                factories.blockTags().add(BlockTags.PRESSURE_PLATES, this.getNMS());
            }
        }
    }

    public SuCraftBlockType update(@Nullable Consumer<SuCraftBlockType> updater) {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        if (updater != null) updater.accept(this);
        return this;
    }

    public SuCraftBlockType update(@Nullable List<Consumer<SuCraftBlockType>> updater) {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        if (updater != null) updater.forEach(consumer -> consumer.accept(this));
        return this;
    }

    public SuCraftBlockType updateItem(@Nullable Consumer<SuCraftItemType> updater) {
        if (this.item != null) this.item.update(updater);
        return this;
    }

    public SuCraftBlockType updateItem(@Nullable List<Consumer<SuCraftItemType>> updater) {
        if (this.item != null) this.item.update(updater);
        return this;
    }

    public SuCraftBlockType blockBuild(Consumer<BlockTypeRegistryEntryBuilderNMS> builderConsumer) {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        builderData.blockBuilding.add(builderConsumer);
        return this;
    }

    public SuCraftBlockType slabFactory() {
        return this.blockBuild(BlockTypeRegistryEntryBuilderNMS::inheritsFromSlab);
    }

    public SuCraftBlockType stairsFactory(Supplier<BlockState> baseState) {
        return this.blockBuild(builder -> builder.factoryNMS(properties -> new StairBlock(baseState.get(), properties)));
    }

    public SuCraftBlockType wallFactory() {
        return this.blockBuild(builder -> builder.factoryNMS(WallBlock::new));
    }

    public SuCraftBlockType fenceFactory() {
        return this.blockBuild(builder -> builder.factoryNMS(FenceBlock::new));
    }

    public SuCraftBlockType fenceGateFactory(Supplier<WoodType> woodType) {
        return this.blockBuild(builder -> builder.factoryNMS(properties -> new FenceGateBlock(woodType.get(), properties)));
    }

    public SuCraftBlockType buttonFactory(Supplier<BlockSetType> blockSetType, IntSupplier ticksToStayPressed) {
        return this.blockBuild(builder -> builder.factoryNMS(properties -> new ButtonBlock(blockSetType.get(), ticksToStayPressed.getAsInt(), properties)));
    }

    public SuCraftBlockType pressurePlateFactory(Supplier<BlockSetType> blockSetType) {
        return this.blockBuild(builder -> builder.factoryNMS(properties -> new PressurePlateBlock(blockSetType.get(), properties)));
    }

    public SuCraftBlockType removePostConstruction() {
        var builderData = this.builderData();
        builderData.postConstruction = new ArrayList<>(1);
        return this;
    }

    public SuCraftBlockType postConstruction(@Nullable BiConsumer<SuCraftBlockType, Block> postConstruction) {
        if (postConstruction != null) {
            var builderData = this.builderData();
            builderData.postConstruction.add(postConstruction);
        }
        return this;
    }

    public SuCraftBlockType blockTint(List<BlockTint> tints) {
        return this.postConstruction((_, block) -> CustomBlockTintRegistry.set(block, tints));
    }

    public SuCraftBlockType blockTint(BlockTint tint) {
        return this.postConstruction((_, block) -> CustomBlockTintRegistry.set(block, tint));
    }

    public SuCraftBlockType blockTint(UnitBlockTintType tintType) {
        return this.blockTint(tintType.tint);
    }

    public SuCraftBlockType flammable(int igniteOdds, int burnOdds) {
        return this.postConstruction((_, block) -> ((FireBlock) Blocks.FIRE).setFlammable(block, igniteOdds, burnOdds));
    }

    public SuCraftBlockType flammableLikeBookshelf() {
        return this.flammable(30, 20);
    }

    public SuCraftBlockType flammableLikeFlower() {
        return this.flammable(60, 100);
    }

    public SuCraftBlockType flammableLikeHay() {
        return this.flammable(60, 20);
    }

    public SuCraftBlockType flammableLikeLeaves() {
        return this.flammable(30, 60);
    }

    public SuCraftBlockType flammableLikeLog() {
        return this.flammable(5, 5);
    }

    public SuCraftBlockType flammableLikePlanks() {
        return this.flammable(5, 20);
    }

    public SuCraftBlockType properties(Supplier<BlockBehaviour.Properties> properties) {
        return this.blockBuild(builder -> builder.propertiesNMS(properties.get()));
    }

    public SuCraftBlockType properties(Consumer<BlockBehaviour.Properties> properties) {
        return this.blockBuild(builder -> builder.propertiesNMS(properties));
    }

    public SuCraftBlockType propertiesLegacy(Block block) {
        return this.properties(() -> BlockBehaviour.Properties.ofLegacyCopy(block));
    }

    public SuCraftBlockType propertiesFull(Block block) {
        return this.properties(() -> BlockBehaviour.Properties.ofFullCopy(block));
    }

    public List<Consumer<BlockStateMappingMacroRegistryEntryBuilderNMS>> computeBlockStateMappingMacroBuilding() {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        var result = builderData.blockStateMappingMacroBuilding.stream().flatMap(it -> it.get().stream()).toList();
        builderData.blockStateMappingMacroBuilding = null;
        return result;
    }

    public SuCraftBlockType blockStateMappingMacroBuildLater(Supplier<List<Consumer<BlockStateMappingMacroRegistryEntryBuilderNMS>>> builderConsumersSupplier) {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        builderData.blockStateMappingMacroBuilding.add(builderConsumersSupplier);
        return this;
    }

    public SuCraftBlockType blockStateMappingMacroBuildLater(Function<Block, List<Consumer<BlockStateMappingMacroRegistryEntryBuilderNMS>>> builderConsumersFunction) {
        return this.blockStateMappingMacroBuildLater(() -> builderConsumersFunction.apply(this.getNMS()));
    }

    public SuCraftBlockType blockStateMappingMacroBuild(Consumer<BlockStateMappingMacroRegistryEntryBuilderNMS> builderConsumer) {
        return this.blockStateMappingMacroBuildLater(() -> List.of(builderConsumer));
    }

    public SuCraftBlockType macro(Supplier<BlockStateMappingMacro> macro) {
        return this.blockStateMappingMacroBuild(builder -> builder.set(macro.get()));
    }

    public SuCraftBlockType fromToBlockMacro(BlockStateMappingMacroType type, Block fallback) {
        return this.macro(() -> new FromToBlockMacro(
            type,
            true,
            true,
            true,
            true,
            true,
            null,
            null,
            null,
            SuCraftBlockType.this.getNMS(),
            fallback
        ));
    }

    public SuCraftBlockType fromDefaultStateToBlockStateMacro(BlockStateMappingMacroType type, BlockState fallback) {
        return this.macro(() -> new FromToBlockStateMacro(
            type,
            true,
            true,
            true,
            true,
            true,
            null,
            null,
            null,
            SuCraftBlockType.this.getNMS().defaultBlockState(),
            fallback
        ));
    }

    public SuCraftBlockType leavesMacro(Block fallback) {
        return this.macro(() -> new LeavesMacro(
            BlockStateMappingMacroTypes.LEAVES,
            true,
            true,
            true,
            true,
            true,
            null,
            null,
            null,
            SuCraftBlockType.this.getNMS(),
            fallback,
            null
        ));
    }

    public SuCraftBlockType slabMacro(BlockStateMappingMacroType type, Block fallback, @Nullable BlockState fullBlockFallbackBlockState) {
        return this.macro(() -> new SlabMacro(
            type,
            true,
            true,
            true,
            true,
            true,
            null,
            null,
            null,
            SuCraftBlockType.this.getNMS(),
            fallback,
            fullBlockFallbackBlockState
        ));
    }

    public List<Consumer<BlockStateMappingRegistryEntryNMS.Builder>> computeBlockStateMappingBuilding() {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        var result = builderData.blockStateMappingBuilders.stream().flatMap(it -> it.get().stream()).toList();
        builderData.blockStateMappingBuilders = null;
        return result;
    }

    public SuCraftBlockType blockStateMappingAddLater(Supplier<List<Consumer<BlockStateMappingRegistryEntryNMS.Builder>>> builderConsumersSupplier) {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        builderData.blockStateMappingBuilders.add(builderConsumersSupplier);
        return this;
    }

    public SuCraftBlockType blockStateMappingAddLater(Function<Block, List<Consumer<BlockStateMappingRegistryEntryNMS.Builder>>> builderConsumersFunction) {
        return this.blockStateMappingAddLater(() -> builderConsumersFunction.apply(this.getNMS()));
    }

    public SuCraftBlockType blockStateMappingAdd(Consumer<BlockStateMappingRegistryEntryNMS.Builder> builderConsumer) {
        return this.blockStateMappingAddLater(() -> List.of(builderConsumer));
    }

    public SuCraftBlockType blockStateMappingAdd(BiConsumer<Block, BlockStateMappingRegistryEntryNMS.Builder> builderConsumer) {
        return this.blockStateMappingAdd(builder -> builderConsumer.accept(this.getNMS(), builder));
    }

    public SuCraftBlockType constructorForDataGeneration(Function<BlockBehaviour.Properties, Block> constructor) {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        builderData.constructorForDataGeneration = constructor;
        return this;
    }

    public SuCraftBlockType blockConstructorForDataGeneration() {
        return this.constructorForDataGeneration(Block::new);
    }

    public SuCraftBlockType slabConstructorForDataGeneration() {
        return this.constructorForDataGeneration(SlabBlock::new);
    }

    public SuCraftBlockType stairsConstructorForDataGeneration(Supplier<BlockState> base) {
        return this.constructorForDataGeneration(properties -> new StairBlock(base.get(), properties));
    }

    public SuCraftBlockType wallConstructorForDataGeneration() {
        return this.constructorForDataGeneration(WallBlock::new);
    }

    public SuCraftBlockType fenceConstructorForDataGeneration() {
        return this.constructorForDataGeneration(FenceBlock::new);
    }

    public SuCraftBlockType fenceGateConstructorForDataGeneration() {
        return this.constructorForDataGeneration(properties -> new FenceGateBlock(WoodType.OAK, properties));
    }

    public SuCraftBlockType buttonConstructorForDataGeneration() {
        return this.constructorForDataGeneration(properties -> new ButtonBlock(BlockSetType.STONE, 1, properties));
    }

    public SuCraftBlockType pressurePlateConstructorForDataGeneration() {
        return this.constructorForDataGeneration(properties -> new PressurePlateBlock(BlockSetType.STONE, properties));
    }

    public SuCraftBlockType dataGenerate(Consumer<CollectedFactories> factoriesConsumer) {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        builderData.dataGenerating.add(factoriesConsumer);
        return this;
    }

    public SuCraftBlockType dataGenerateModel(@Nullable Consumer<Models.CollectedFactory> factoryConsumer) {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        builderData.dataGeneratingModel = factoryConsumer;
        return this;
    }

    public SuCraftBlockType dataGenerateModel(@Nullable BiConsumer<Models.CollectedFactory, Block> factoryAndBlockConsumer) {
        return this.dataGenerateModel(factoryAndBlockConsumer == null ? null : factory -> factoryAndBlockConsumer.accept(factory, this.getNMS()));
    }

    public SuCraftBlockType dataGenerateModelForBlock(Models.BlockStateModelGenerator generatorsConsumer) {
        return this.dataGenerateModel(factory -> factory.addBlock(generatorsConsumer));
    }

    public SuCraftBlockType dataGenerateBlockLootTable(@Nullable Consumer<BlockLootTables.CollectedFactory> factoryConsumer) {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        builderData.dataGeneratingBlockLootTable = factoryConsumer;
        return this;
    }

    public SuCraftBlockType dataGenerateBlockLootTable(BiConsumer<Block, BlockLootTables.CollectedFactory> consumer) {
        return this.dataGenerateBlockLootTable(factory -> consumer.accept(this.getNMS(), factory));
    }

    public SuCraftBlockType dataGenerateBlockLootTableForDrop(Supplier<ItemLike> item) {
        return this.dataGenerateBlockLootTable(factory -> factory.add(provider -> provider.dropOther(this.getNMS(), item.get())));
    }

    public SuCraftBlockType dataGenerateBlockLootTableForDropSelf() {
        return this.dataGenerateBlockLootTable(factory -> factory.add(provider -> provider.dropSelf(this.getNMS())));
    }

    public SuCraftBlockType dataGenerateBlockLootTableForDropSelfSlab() {
        return this.dataGenerateBlockLootTable(factory -> factory.add(provider -> provider.add(this.getNMS(), provider::createSlabItemTable)));
    }

    public SuCraftBlockType dataGenerateTagUnsafe(Object... tags) {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        if (tags.length != 0) {
            for (var tag : tags) {
                if (tag instanceof TagKey tagKey) {
                    if (((TagKey<?>) tag).registry().equals(Registries.BLOCK)) {
                        this.dataGenerateTag(tagKey);
                    } else if (((TagKey<?>) tag).registry().equals(Registries.ITEM)) {
                        this.dataGenerateItemTag(tagKey);
                    }
                } else if (tag instanceof BlockItemTagId tagId) {
                    this.dataGenerateTag(tagId);
                }
            }
        }
        return this;
    }

    public SuCraftBlockType dataGenerateTag(TagKey<Block> tag) {
        return this.dataGenerateTag(new TagKey[]{tag});
    }

    public SuCraftBlockType dataGenerateTag(TagKey<Block>... tags) {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        if (tags.length != 0) {
            if (builderData.dataGeneratingTags == null) {
                builderData.dataGeneratingTags = new ArrayList<>(1);
            }
            builderData.dataGeneratingTags.addAll(Arrays.asList(tags));
        }
        return this;
    }

    public SuCraftBlockType dataGenerateItemTag(TagKey<Item> tag) {
        return this.dataGenerateItemTag(new TagKey[]{tag});
    }

    public SuCraftBlockType dataGenerateItemTag(TagKey<Item>... tags) {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        if (tags.length != 0 && this.item != null) {
            for (var tag : tags) {
                this.item.dataGenerateTag(tag);
            }
        }
        return this;
    }

    public SuCraftBlockType dataGenerateTag(BlockItemTagId... tags) {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        if (tags.length != 0) {
            for (var tag : tags) {
                this.dataGenerateTag(tag.block());
                if (this.item != null) {
                    this.item.dataGenerateTag(tag.item());
                }
            }
        }
        return this;
    }

    public SuCraftBlockType mineableWithAxe() {
        return this.dataGenerateTag(BlockTags.MINEABLE_WITH_AXE);
    }

    public SuCraftBlockType mineableWithHoe() {
        return this.dataGenerateTag(BlockTags.MINEABLE_WITH_HOE);
    }

    public SuCraftBlockType mineableWithPickaxe() {
        return this.dataGenerateTag(BlockTags.MINEABLE_WITH_PICKAXE);
    }

    public SuCraftBlockType mineableWithShovel() {
        return this.dataGenerateTag(BlockTags.MINEABLE_WITH_SHOVEL);
    }

    public SuCraftBlockType tryAutomaticFullBlockTags() {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        builderData.tryAutomaticFullBlockTags = true;
        return this;
    }

    public SuCraftBlockType skipAutomaticBookshelfTag() {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        builderData.skipAutomaticBookshelfTag = true;
        return this;
    }

    public SuCraftBlockType skipAutomaticBlocksMotionNoLeavesTag() {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        builderData.skipAutomaticBlocksMotionNoLeavesTag = true;
        return this;
    }

    public SuCraftBlockType tryAutomaticSlabTags() {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        builderData.tryAutomaticSlabTags = true;
        return this;
    }

    public SuCraftBlockType skipAutomaticSlabTag() {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        builderData.skipAutomaticSlabTag = true;
        return this;
    }

    public SuCraftBlockType tryAutomaticStairsTags() {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        builderData.tryAutomaticStairsTags = true;
        return this;
    }

    public SuCraftBlockType skipAutomaticStairsTag() {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        builderData.skipAutomaticStairsTag = true;
        return this;
    }

    public SuCraftBlockType tryAutomaticWallTags() {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        builderData.tryAutomaticWallTags = true;
        return this;
    }

    public SuCraftBlockType skipAutomaticWallTag() {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        builderData.skipAutomaticWallTag = true;
        return this;
    }

    public SuCraftBlockType tryAutomaticFenceTags() {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        builderData.tryAutomaticFenceTags = true;
        return this;
    }

    public SuCraftBlockType skipAutomaticFenceTag() {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        builderData.skipAutomaticFenceTag = true;
        return this;
    }

    public SuCraftBlockType tryAutomaticFenceGateTags() {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        builderData.tryAutomaticFenceGateTags = true;
        return this;
    }

    public SuCraftBlockType skipAutomaticFenceGateTag() {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        builderData.skipAutomaticFenceGateTag = true;
        return this;
    }

    public SuCraftBlockType tryAutomaticButtonTags() {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        builderData.tryAutomaticButtonTags = true;
        return this;
    }

    public SuCraftBlockType skipAutomaticButtonTag() {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        builderData.skipAutomaticButtonTag = true;
        return this;
    }

    public SuCraftBlockType tryAutomaticPressurePlateTags() {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        builderData.tryAutomaticPressurePlateTags = true;
        return this;
    }

    public SuCraftBlockType skipAutomaticPressurePlateTag() {
        var builderData = this.builderData();
        if (!builderData.definedByCode) {
            throw new IllegalStateException();
        }
        builderData.skipAutomaticPressurePlateTag = true;
        return this;
    }

    public SuCraftBlockType itemProperties(Supplier<Item.Properties> properties) {
        return this.updateItem(item -> item.properties(properties));
    }

    public SuCraftBlockType itemProperties(Consumer<Item.Properties> properties) {
        return this.updateItem(item -> item.properties(properties));
    }

    public SuCraftBlockType cookingFuel(ResourceKey<ContextIntProvider> burnTime) {
        return this.updateItem(item -> item.cookingFuel(burnTime));
    }

    public SuCraftBlockType cookingFuel(ResolvableInt burnTime) {
        return this.updateItem(item -> item.cookingFuel(burnTime));
    }

    public SuCraftBlockType compostable(ResourceKey<ContextIntProvider> layers) {
        return this.updateItem(item -> item.compostable(layers));
    }

    public SuCraftBlockType compostable(ResolvableInt layers) {
        return this.updateItem(item -> item.compostable(layers));
    }

    public SuCraftBlockType fullBlock(Block propertiesFrom, Block fallback) {
        this.propertiesFull(propertiesFrom);
        this.fromToBlockMacro(BlockStateMappingMacroTypes.FULL_BLOCK, fallback);
        this.blockConstructorForDataGeneration();
        this.dataGenerateModel(factory -> factory.addBlockTrivialCube(this.getNMS()));
        this.dataGenerateBlockLootTableForDropSelf();
        return this.tryAutomaticFullBlockTags();
    }

    public SuCraftBlockType fullBlock(Block propertiesFromAndFallback) {
        return this.fullBlock(propertiesFromAndFallback, propertiesFromAndFallback);
    }

    public SuCraftBlockType barrel(Block base) {
        this.blockBuild(builder -> builder.factoryNMS(BarrelBlock::new));
        this.propertiesFull(Blocks.BARREL);
        this.properties(properties -> properties.mapColor(base.defaultMapColor()));
        this.fromToBlockMacro(BlockStateMappingMacroTypes.BARREL, Blocks.BARREL);
        this.constructorForDataGeneration(BarrelBlock::new);
        this.dataGenerateModel((factory, block) -> factory.addBlock(generators -> PlatformDependent.BlockModelGenerators.addBarrel(generators, block)));
        this.dataGenerateBlockLootTableForDropSelf();
        this.dataGenerateTag(BlockTags.GUARDED_BY_PIGLINS);
        this.dataGenerateTag(CBlockItemTags.BARRELS);
        return this.tryAutomaticFullBlockTags();
    }

    public SuCraftBlockType woodenBarrel(Block planks) {
        this.barrel(planks);
        this.mineableWithAxe();
        this.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS);
        return this.dataGenerateTag(CBlockItemTags.BARRELS_WOODEN);
    }

    public SuCraftBlockType door(Supplier<Block> base, Supplier<BlockSetType> blockSetType, Block propertiesFrom, Block fallback) {
        this.blockBuild(builder -> builder.factoryNMS(properties -> new DoorBlock(blockSetType.get(), properties)));
        this.propertiesFull(propertiesFrom);
        this.properties(properties -> properties.mapColor(base.get().defaultMapColor()));
        this.fromToBlockMacro(BlockStateMappingMacroTypes.DOOR, fallback);
        this.constructorForDataGeneration(properties -> new DoorBlock(BlockSetType.DEFAULT_WOOD, properties));
        this.dataGenerateModel(factory ->
            factory.addBlock(generators ->
                generators.createDoor(this.getNMS())
            )
        );
        this.dataGenerateBlockLootTable(factory ->
            factory.add(provider ->
                provider.add(this.getNMS(), provider::createDoorTable)
            )
        );
        this.dataGenerateTag(BlockItemTags.DOORS);
        return this;
    }

    public SuCraftBlockType woodenDoor(Supplier<Block> planks, Supplier<BlockSetType> blockSetType, Block fallback, boolean fuel) {
        this.door(planks, blockSetType, Blocks.OAK_DOOR, fallback);
        this.mineableWithAxe();
        if (fuel) {
            this.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_LARGE);
        }
        return this.dataGenerateTag(BlockItemTags.WOODEN_DOORS);
    }

    public SuCraftBlockType woodenDoor(Supplier<Block> planks, Supplier<BlockSetType> blockSetType, Block fallback) {
        return this.woodenDoor(planks, blockSetType, fallback, true);
    }

    public SuCraftBlockType trapdoor(Supplier<Block> base, Supplier<BlockSetType> blockSetType, Block propertiesFrom, Block fallback) {
        this.blockBuild(builder -> builder.factoryNMS(properties -> new TrapDoorBlock(blockSetType.get(), properties)));
        this.propertiesFull(propertiesFrom);
        this.properties(properties -> properties.mapColor(base.get().defaultMapColor()));
        this.fromToBlockMacro(BlockStateMappingMacroTypes.TRAPDOOR, fallback);
        this.constructorForDataGeneration(properties -> new TrapDoorBlock(BlockSetType.DEFAULT_WOOD, properties));
        this.dataGenerateModel(factory ->
            factory.addBlock(generators ->
                generators.createTrapdoor(this.getNMS())
            )
        );
        this.dataGenerateBlockLootTableForDropSelf();
        this.dataGenerateTag(BlockItemTags.TRAPDOORS);
        return this;
    }

    public SuCraftBlockType woodenTrapdoor(Supplier<Block> planks, Supplier<BlockSetType> blockSetType, Block fallback, boolean fuel) {
        this.trapdoor(planks, blockSetType, Blocks.OAK_TRAPDOOR, fallback);
        this.mineableWithAxe();
        if (fuel) {
            this.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS);
        }
        return this.dataGenerateTag(BlockItemTags.WOODEN_TRAPDOORS);
    }

    public SuCraftBlockType woodenTrapdoor(Supplier<Block> planks, Supplier<BlockSetType> blockSetType, Block fallback) {
        return this.woodenTrapdoor(planks, blockSetType, fallback, true);
    }

    public SuCraftBlockType soulFire(Block fallback) {
        this.blockBuild(builder -> builder.factoryNMS(SoulFireBlock::new));
        this.propertiesFull(Blocks.SOUL_FIRE);
        this.fromDefaultStateToBlockStateMacro(BlockStateMappingMacroTypes.SOUL_FIRE, fallback.defaultBlockState());
        this.constructorForDataGeneration(SoulFireBlock::new);
        this.dataGenerateModel(factory ->
            factory.addBlock(generators ->
                PlatformDependent.BlockModelGenerators.createSoulFire(generators, this.getNMS())
            )
        );
        this.dataGenerateTag(BlockTags.FIRE, BlockTags.DANGEROUS_FOR_TELEPORTATION);
        return this;
    }

    public SuCraftBlockType flower(Function<BlockBehaviour.Properties, Block> constructor, Block fallback) {
        this.blockBuild(builder -> builder.factoryNMS(constructor));
        this.propertiesFull(Blocks.ALLIUM);
        this.fromToBlockMacro(BlockStateMappingMacroTypes.SUGAR_CANE, fallback);
        this.constructorForDataGeneration(properties -> new FlowerBlock(null, properties));
        this.dataGenerateModel(factory -> {
            factory.addBlockCrossNotTinted(this.getNMS());
            factory.addBlock(generators ->
                generators.registerSimpleItemModel(this.itemNMS(), BlockModelGenerators.PlantType.NOT_TINTED.createItemModelUsingBlockTexture(generators, this.getNMS()))
            );
        });
        this.dataGenerateBlockLootTableForDropSelf();
        this.dataGenerateTag(BlockItemTags.SMALL_FLOWERS);
        this.dataGenerateTag(BlockTags.BEE_ATTRACTIVE);
        this.dataGenerateTag(BlockTags.WASHED_AWAY_BY_FLUIDS);
        this.dataGenerateItemTag(ItemTags.BEE_FOOD);
        this.flammableLikeFlower();
        this.compostable(ContextIntProviders.COMPOSTABLE_LOW);
        return this;
    }

    public SuCraftBlockType flower(Holder<MobEffect> suspiciousStewEffect, float effectSeconds, Block fallback, boolean broad) {
        return this.flower(properties -> broad ? new BroadFlowerBlock(suspiciousStewEffect, effectSeconds, properties) : new FlowerBlock(suspiciousStewEffect, effectSeconds, properties), fallback);
    }

    public SuCraftBlockType flower(SuspiciousStewEffects suspiciousStewEffects, Block fallback, boolean broad) {
        return this.flower(properties -> broad ? new BroadFlowerBlock(suspiciousStewEffects, properties) : new FlowerBlock(suspiciousStewEffects, properties), fallback);
    }

    public SuCraftBlockType flower(Block fallback, boolean broad) {
        return this.flower(((FlowerBlock) fallback).getSuspiciousEffects(), fallback, broad);
    }

    public SuCraftBlockType doubleFlower(Function<BlockBehaviour.Properties, Block> constructor, Block fallback) {
        this.blockBuild(builder -> builder.factoryNMS(constructor));
        this.propertiesFull(Blocks.LILAC);
        this.fromToBlockMacro(BlockStateMappingMacroTypes.SUGAR_CANE, fallback);
        this.constructorForDataGeneration(TallFlowerBlock::new);
        this.dataGenerateModel((factory, block) ->
            factory.addBlock(generators ->
                generators.createDoublePlantWithDefaultItem(block, BlockModelGenerators.PlantType.NOT_TINTED)
            )
        );
        this.dataGenerateBlockLootTable(factory ->
            factory.add(provider ->
                provider.add(this.getNMS(), block -> provider.createSinglePropConditionTable(block, DoublePlantBlock.HALF, DoubleBlockHalf.LOWER))
            )
        );
        this.dataGenerateTag(BlockItemTags.FLOWERS);
        this.dataGenerateTag(BlockTags.REPLACEABLE_BY_TREES);
        this.dataGenerateTag(BlockTags.REPLACEABLE_BY_MUSHROOMS);
        this.dataGenerateTag(BlockTags.BEE_ATTRACTIVE);
        this.dataGenerateTag(BlockTags.WASHED_AWAY_BY_FLUIDS);
        this.dataGenerateItemTag(ItemTags.BEE_FOOD);
        this.flammableLikeFlower();
        this.compostable(ContextIntProviders.COMPOSTABLE_LOW);
        return this;
    }

    public SuCraftBlockType doubleFlower(Block fallback) {
        return this.doubleFlower(TallFlowerBlock::new, fallback);
    }

    public SuCraftBlockType ladder(Supplier<Block> base) {
        this.blockBuild(builder -> builder.factoryNMS(LadderBlock::new));
        this.propertiesFull(Blocks.LADDER);
        this.properties(properties -> properties.mapColor(base.get().defaultMapColor()));
        this.fromToBlockMacro(BlockStateMappingMacroTypes.LADDER, Blocks.LADDER);
        this.constructorForDataGeneration(LadderBlock::new);
        this.dataGenerateModel((factory, block) -> factory.addBlock(generators -> PlatformDependent.BlockModelGenerators.addLadder(generators, block)));
        this.dataGenerateBlockLootTableForDropSelf();
        this.dataGenerateTag(SpoutBlockItemTags.LADDERS);
        return this.tryAutomaticFullBlockTags();
    }

    public SuCraftBlockType woodenLadder(Supplier<Block> planks, boolean fuel) {
        this.ladder(planks);
        this.mineableWithAxe();
        if (fuel) {
            this.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS);
        }
        return this.dataGenerateTag(SpoutBlockItemTags.LADDERS_WOODEN);
    }

    public SuCraftBlockType woodenLadder(Supplier<Block> planks) {
        return this.woodenLadder(planks, true);
    }

    public SuCraftBlockType leaves(Function<BlockBehaviour.Properties, Block> constructor, Function<BlockBehaviour.Properties, Block> constructorForDataGeneration, @Nullable Integer tintColor, Block propertiesFrom, Block fallback, MapColor mapColor, @Nullable ResourceKey<BlockSoundSet> blockSoundSet, Supplier<Block> sapling, float @Nullable [] saplingChances) {
        this.blockBuild(builder -> builder.factoryNMS(constructor));
        this.propertiesFull(propertiesFrom);
        this.properties(properties -> {
            properties.mapColor(mapColor);
            properties.sound(blockSoundSet != null ? blockSoundSet : BlockSoundSets.GRASS);
        });
        this.leavesMacro(fallback);
        this.constructorForDataGeneration(constructorForDataGeneration);
        this.dataGenerateModel(factory -> {
            if (tintColor == null) {
                factory.addBlockLeaves(this.getNMS());
            } else {
                factory.addBlockTintedLeaves(this.getNMS(), tintColor);
            }
        });
        this.dataGenerateBlockLootTable(factory -> factory.add(provider -> provider.add(this.getNMS(), block -> provider.createLeavesDrops(block, sapling.get(), saplingChances != null ? saplingChances : FabricBlockLootSubProvider.NORMAL_LEAVES_SAPLING_CHANCES))));
        this.dataGenerateTag(BlockItemTags.LEAVES);
        this.flammableLikeLeaves();
        this.compostable(ContextIntProviders.COMPOSTABLE_LOW);
        return this;
    }

    public SuCraftBlockType untintedLeaves(@Nullable Block propertiesFrom, Block fallback, @Nullable Float leafParticleChance, ParticleOptions leafParticle, @Nullable Supplier<AmbientLeavesBlockSoundPlayer> ambientLeavesBlockSoundPlayer, MapColor mapColor, @Nullable ResourceKey<BlockSoundSet> blockSoundSet, Supplier<Block> sapling, float @Nullable [] saplingChances) {
        return this.leaves(properties -> new UntintedParticleLeavesBlock(leafParticleChance != null ? leafParticleChance : 0.01f, leafParticle, ambientLeavesBlockSoundPlayer != null ? Optional.of(ambientLeavesBlockSoundPlayer.get()) : Optional.empty(), properties), properties -> new UntintedParticleLeavesBlock(0, null, Optional.empty(), properties), null, propertiesFrom != null ? propertiesFrom : Blocks.CHERRY_LEAVES, fallback, mapColor, blockSoundSet, sapling, saplingChances);
    }

    public SuCraftBlockType tintedLeaves(int tintColor, @Nullable Block propertiesFrom, Block fallback, @Nullable Float leafParticleChance, MapColor mapColor, @Nullable ResourceKey<BlockSoundSet> blockSoundSet, Supplier<Block> sapling, float @Nullable [] saplingChances) {
        this.leaves(properties -> new TintedParticleLeavesBlock(leafParticleChance != null ? leafParticleChance : 0.01f, properties), properties -> new UntintedParticleLeavesBlock(0, null, Optional.empty(), properties), tintColor, propertiesFrom != null ? propertiesFrom : Blocks.CHERRY_LEAVES, fallback, mapColor, blockSoundSet, sapling, saplingChances);
        this.blockTint(BlockTintTypes.FOLIAGE);
        return this;
    }

    public SuCraftBlockType leafLitter(Block fallback, boolean tinted) {
        this.blockBuild(builder -> builder.factoryNMS(LeafLitterBlock::new));
        this.propertiesFull(Blocks.LEAF_LITTER);
        this.constructorForDataGeneration(LeafLitterBlock::new);
        this.dataGenerateModel(factory ->
            factory.addBlockLeafLitter(this.getNMS(), tinted)
        );
        this.dataGenerateBlockLootTable((block, factory) -> factory.add(provider -> provider.add(block, provider::createSegmentedBlockDrops)));
        this.blockStateMappingAddLater(block ->
            block.getStateDefinition().getPossibleStates().stream().map(state -> (Consumer<BlockStateMappingRegistryEntryNMS.Builder>) (builder -> {
                builder.setFromNMS(state);
                builder.setToNMS(fallback.defaultBlockState().withPropertiesOf(state));
            })).toList()
        );
        this.updateItem(itemType ->
            itemType.itemStackMappingAdd((item, builder) -> {
                builder.setFromNMS(item);
                builder.setToNMS(Items.LEAF_LITTER);
            })
        );
        this.dataGenerateTag(BlockTags.WASHED_AWAY_BY_FLUIDS, BlockTags.REPLACEABLE, BlockTags.REPLACEABLE_BY_TREES, BlockTags.REPLACEABLE_BY_MUSHROOMS, BlockTags.INSIDE_STEP_SOUND_BLOCKS);
        this.compostable(ContextIntProviders.COMPOSTABLE_LOW);
        this.cookingFuel(ContextIntProviders.COOKING_TIME_DRY_PLANTS);
        this.flammableLikeFlower();
        return this;
    }

    public SuCraftBlockType leafLitter() {
        return this.leafLitter(Blocks.LEAF_LITTER, false);
    }

    public SuCraftBlockType lotusLilyPad() {
        this.blockBuild(builder -> builder.factoryNMS(LotusLilyPadBlock::new));
        this.propertiesFull(Blocks.LILY_PAD);
        this.blockTint(BlockTintTypes.LILY_PAD);
        this.blockStateMappingAdd((block, builder) -> {
            builder.setFromEveryStateOfNMS(block);
            builder.setToNMS(Blocks.LILY_PAD.defaultBlockState());
        });
        this.constructorForDataGeneration(LilyPadBlock::new);
        this.dataGenerateBlockLootTable((block, factory) ->
            factory.add(provider ->
                provider.add(block, self -> LootTable.lootTable()
                    .withPool(provider.applyExplosionCondition(Items.LILY_PAD, LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add(LootItem.lootTableItem(Items.LILY_PAD))))
                    .withPool(provider.applyExplosionCondition(SuCraftItems.LOTUS_PISTILS.getNMS(), LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add(LootItem.lootTableItem(SuCraftItems.LOTUS_PISTILS.getNMS()))))
                )
            )
        );
        this.dataGenerateTag(BlockTags.WASHED_AWAY_BY_FLUIDS, BlockTags.FROG_PREFER_JUMP_TO, BlockTags.INSIDE_STEP_SOUND_BLOCKS, BlockTags.BEE_ATTRACTIVE, SuCraftBlockTags.GROWN_LILY_PADS);
        return this;
    }

    public SuCraftBlockType sapling(@Nullable BiFunction<TreeGrower, BlockBehaviour.Properties, Block> constructor, Supplier<TreeGrower> treeGrower, Block fallback, boolean fuel) {
        this.blockBuild(builder -> builder.factoryNMS(properties -> constructor != null ? constructor.apply(treeGrower.get(), properties) : new SaplingBlock(treeGrower.get(), properties)));
        this.propertiesFull(Blocks.OAK_SAPLING);
        this.fromToBlockMacro(BlockStateMappingMacroTypes.SAPLING, fallback);
        this.constructorForDataGeneration(properties -> new SaplingBlock(null, properties));
        this.dataGenerateModel(factory -> {
            factory.addBlockCrossNotTinted(this.getNMS());
            factory.addBlock(generators ->
                generators.registerSimpleItemModel(this.itemNMS(), BlockModelGenerators.PlantType.NOT_TINTED.createItemModelUsingBlockTexture(generators, this.getNMS()))
            );
        });
        this.dataGenerateBlockLootTableForDropSelf();
        this.dataGenerateTag(BlockItemTags.SAPLINGS);
        this.compostable(ContextIntProviders.COMPOSTABLE_LOW);
        if (fuel) {
            this.cookingFuel(ContextIntProviders.COOKING_TIME_DRY_PLANTS);
        }
        return this;
    }

    public SuCraftBlockType slab(Block propertiesFrom, Block fallback, @Nullable BlockState fallbackBlockState) {
        this.slabFactory();
        this.propertiesFull(propertiesFrom);
        this.slabMacro(BlockStateMappingMacroTypes.SLAB, fallback, fallbackBlockState);
        this.slabConstructorForDataGeneration();
        this.dataGenerateModel(factory -> factory.addBlockSlab(this.getNMS()));
        this.dataGenerateBlockLootTableForDropSelfSlab();
        return this.tryAutomaticSlabTags();
    }

    public SuCraftBlockType slab(Block propertiesFromAndFallback, @Nullable BlockState fallbackBlockState) {
        return this.slab(propertiesFromAndFallback, propertiesFromAndFallback, fallbackBlockState);
    }

    public SuCraftBlockType slab(Block propertiesFromAndFallback, Block fallbackBlock) {
        return this.slab(propertiesFromAndFallback, propertiesFromAndFallback, fallbackBlock.defaultBlockState());
    }

    public SuCraftBlockType slab(Block propertiesFromAndFallback) {
        return this.slab(propertiesFromAndFallback, propertiesFromAndFallback, null);
    }

    public SuCraftBlockType stairs(Supplier<BlockState> base, Block propertiesFrom, Block fallback) {
        this.stairsFactory(base);
        this.propertiesFull(propertiesFrom);
        this.fromToBlockMacro(BlockStateMappingMacroTypes.STAIRS, fallback);
        this.stairsConstructorForDataGeneration(base);
        this.dataGenerateModel(factory -> factory.addBlockStairs(this.getNMS()));
        this.dataGenerateBlockLootTableForDropSelf();
        return this.tryAutomaticStairsTags();
    }

    public SuCraftBlockType stairs(Supplier<Block> base, Block propertiesFromAndFallback) {
        return this.stairs(() -> base.get().defaultBlockState(), propertiesFromAndFallback, propertiesFromAndFallback);
    }

    public SuCraftBlockType wall(Block propertiesFrom, Block fallback) {
        this.wallFactory();
        this.propertiesFull(propertiesFrom);
        this.fromToBlockMacro(BlockStateMappingMacroTypes.WALL, fallback);
        this.wallConstructorForDataGeneration();
        this.dataGenerateModel(factory -> factory.addBlockWall(this.getNMS()));
        this.dataGenerateBlockLootTableForDropSelf();
        return this.tryAutomaticWallTags();
    }

    public SuCraftBlockType wall(Block propertiesFromAndFallback) {
        return this.wall(propertiesFromAndFallback, propertiesFromAndFallback);
    }

    public SuCraftBlockType fence(Block propertiesFrom, Block fallback) {
        this.fenceFactory();
        this.propertiesFull(propertiesFrom);
        this.fromToBlockMacro(BlockStateMappingMacroTypes.FENCE, fallback);
        this.fenceConstructorForDataGeneration();
        this.dataGenerateModel(factory -> factory.addBlockFence(this.getNMS()));
        this.dataGenerateBlockLootTableForDropSelf();
        return this.tryAutomaticFenceTags();
    }

    public SuCraftBlockType fence(Block propertiesFromAndFallback) {
        return this.fence(propertiesFromAndFallback, propertiesFromAndFallback);
    }

    public SuCraftBlockType fenceGate(Supplier<WoodType> woodType, Block propertiesFrom, Block fallback) {
        this.fenceGateFactory(woodType);
        this.propertiesFull(propertiesFrom);
        this.fromToBlockMacro(BlockStateMappingMacroTypes.FENCE_GATE, fallback);
        this.fenceGateConstructorForDataGeneration();
        this.dataGenerateModel(factory -> factory.addBlockFenceGate(this.getNMS()));
        this.dataGenerateBlockLootTableForDropSelf();
        return this.tryAutomaticFenceGateTags();
    }

    public SuCraftBlockType fenceGate(Supplier<WoodType> woodType, Block propertiesFromAndFallback) {
        return this.fenceGate(woodType, propertiesFromAndFallback, propertiesFromAndFallback);
    }

    public SuCraftBlockType button(Supplier<BlockSetType> blockSetType, IntSupplier ticksToStayPressed, Block propertiesFrom, Block fallback) {
        this.buttonFactory(blockSetType, ticksToStayPressed);
        this.propertiesFull(propertiesFrom);
        this.fromToBlockMacro(BlockStateMappingMacroTypes.BUTTON, fallback);
        this.buttonConstructorForDataGeneration();
        this.dataGenerateModel(factory -> factory.addBlockButton(this.getNMS()));
        this.dataGenerateBlockLootTableForDropSelf();
        return this.tryAutomaticButtonTags();
    }

    public SuCraftBlockType button(Supplier<BlockSetType> blockSetType, IntSupplier ticksToStayPressed, Block propertiesFromAndFallback) {
        return this.button(blockSetType, ticksToStayPressed, propertiesFromAndFallback, propertiesFromAndFallback);
    }

    public SuCraftBlockType pressurePlate(Supplier<BlockSetType> blockSetType, Block propertiesFrom, Block fallback) {
        this.pressurePlateFactory(blockSetType);
        this.propertiesFull(propertiesFrom);
        this.fromToBlockMacro(BlockStateMappingMacroTypes.PRESSURE_PLATE, fallback);
        this.pressurePlateConstructorForDataGeneration();
        this.dataGenerateModel(factory -> factory.addBlockPressurePlate(this.getNMS()));
        this.dataGenerateBlockLootTableForDropSelf();
        return this.tryAutomaticPressurePlateTags();
    }

    public SuCraftBlockType pressurePlate(Supplier<BlockSetType> blockSetType, Block propertiesFromAndFallback) {
        return this.pressurePlate(blockSetType, propertiesFromAndFallback, propertiesFromAndFallback);
    }

    public static @Nullable WoodType deriveWoodType(Block block) {
        if (block instanceof FenceGateBlock fenceGate) {
            return fenceGate.type;
        }
        return null;
    }

    public static @Nullable BlockSetType deriveBlockSetType(Block block) {
        if (block instanceof ButtonBlock button) {
            return button.type;
        }
        if (block instanceof BasePressurePlateBlock pressurePlate) {
            return pressurePlate.type;
        }
        return null;
    }

}
