package org.sucraft.sushi.gamecontent.block;

import com.google.gson.JsonPrimitive;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.JsonOps;
import it.unimi.dsi.fastutil.booleans.Boolean2ObjectFunction;
import net.minecraft.advancements.predicates.StatePropertiesPredicate;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.ColoredFallingBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.FrogspawnBlock;
import net.minecraft.world.level.block.InfestedBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.TallSeagrassBlock;
import net.minecraft.world.level.block.sounds.AmbientLeavesBlockSoundPlayer;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.MatchBlock;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.minecraft.world.phys.AABB;
import org.bukkit.block.BlockType;
import org.jspecify.annotations.Nullable;
import org.sucraft.sushi.datageneration.common.DataGenerationFlag;
import org.sucraft.sushi.datageneration.common.Models;
import org.sucraft.sushi.gamecontent.common.Family;
import org.sucraft.sushi.gamecontent.common.SpoutBlockTags;
import org.sucraft.sushi.gamecontent.common.SuCraftBlockItemTags;
import org.sucraft.sushi.gamecontent.item.SuCraftItems;
import org.sucraft.sushi.gamecontent.technical.SuCraftContextIntProviders;
import org.sucraft.sushi.gamecontent.worldgen.tree.SuCraftTreeGrowers;
import spout.api.clientview.packetmapping.blockstate.registry.BlockStateMappingRegistryEntryNMS;
import spout.gamecontent.builtin.block.BreathingAmphibiousStalkedPlantStalkBlock;
import spout.gamecontent.builtin.block.BreathingAmphibiousStalkedPlantTopBlock;
import spout.gamecontent.builtin.block.CattailStalkBlock;
import spout.gamecontent.builtin.block.CattailTopBlock;
import spout.gamecontent.builtin.block.ColoredFallingSlabBlock;
import spout.gamecontent.builtin.block.ColoredFallingStairBlock;
import spout.gamecontent.builtin.block.ConcretePowderSlabBlock;
import spout.gamecontent.builtin.block.ConcretePowderStairBlock;
import spout.gamecontent.builtin.block.LongHangingPlantBlock;
import spout.gamecontent.builtin.block.LongPlantPart;
import spout.gamecontent.builtin.block.SandSlabBlock;
import spout.gamecontent.builtin.block.SandStairBlock;
import spout.gamecontent.datadriven.block.subtypes.BlockStateFunction;
import spout.gamecontent.datadriven.block.subtypes.SubtypeCodecs;
import spout.gamecontent.datadriven.block.subtypes.tint.BlockTintTypes;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

@SuppressWarnings("unused")
public final class SuCraftBlocks {

    private SuCraftBlocks() {
        throw new UnsupportedOperationException();
    }

    // Fire

    @SuppressWarnings("DuplicateBranchesInSwitch")
    public static final Family.DyeColor<SuCraftBlockType> DYED_FIRE =
        new Family.DyeColor<>(dyeColor ->
            blockTypeWithoutItem(dyeColor.getSerializedName() + "_fire")
                .soulFire(switch (dyeColor) {
                    case BLACK -> Blocks.SOUL_FIRE;
                    case BLUE -> Blocks.SOUL_FIRE;
                    case BROWN -> Blocks.FIRE;
                    case CYAN -> Blocks.SOUL_FIRE;
                    case GRAY -> Blocks.SOUL_FIRE;
                    case GREEN -> Blocks.SOUL_FIRE;
                    case LIGHT_BLUE -> Blocks.SOUL_FIRE;
                    case LIGHT_GRAY -> Blocks.SOUL_FIRE;
                    case LIME -> Blocks.SOUL_FIRE;
                    case MAGENTA -> Blocks.SOUL_FIRE;
                    case ORANGE -> Blocks.FIRE;
                    case PINK -> Blocks.FIRE;
                    case PURPLE -> Blocks.SOUL_FIRE;
                    case RED -> Blocks.FIRE;
                    case WHITE -> Blocks.SOUL_FIRE;
                    case YELLOW -> Blocks.FIRE;
                })
        );

    // Flora / Astilbe

    public static final SuCraftBlockType SHORT_ASTILBE = blockType("short_astilbe")
        .flower(Blocks.ALLIUM, true);

    public static final SuCraftBlockType ASTILBE = blockType("astilbe")
        .flower(Blocks.ALLIUM, true);

    public static final SuCraftBlockType TALL_ASTILBE = blockType("tall_astilbe")
        .doubleFlower(Blocks.LILAC)
        .dataGenerateModel((factory, block) ->
            factory.addBlock(generators -> {
                generators.registerSimpleFlatItemModel(block, "_bottom");
                generators.createDoublePlant(block, BlockModelGenerators.PlantType.NOT_TINTED);
            })
        );

    // Flora / Banksia

    private static SuCraftBlockType banksia(String color) {
        return blockType(color + "_banksia")
            .doubleFlower(Blocks.TALL_GRASS)
            .dataGenerateModel((Consumer<Models.CollectedFactory>) null)
            .blockTint(BlockTintTypes.DOUBLE_TALL_GRASS);
    }

    public static final SuCraftBlockType BROWN_BANKSIA = banksia("brown");
    public static final SuCraftBlockType ORANGE_BANKSIA = banksia("orange");
    public static final SuCraftBlockType SEPIA_BANKSIA = banksia("sepia");
    public static final SuCraftBlockType YELLOW_BANKSIA = banksia("yellow");

    // Flora / Bluebell

    public static final SuCraftBlockType BLUEBELL = blockType("bluebell")
        .flower(Blocks.BLUE_ORCHID, true);

    // Flora / Cattail

    public static final SuCraftBlockType CATTAIL_STALK = blockTypeWithoutItem("cattail_stalk")
        .blockBuild(builder -> builder.factoryNMS(properties -> new CattailStalkBlock(
            ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("sucraft", "cattail_top")),
            new BlockStateFunction.Single<>(new AABB(2.0D, 0.0D, 2.0D, 14.0D, 16.0D, 14.0D)),
            Optional.empty(),
            Optional.empty(),
            Optional.empty(),
            Optional.empty(),
            Optional.empty(),
            Optional.empty(),
            properties
        )))
        .properties(() -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.PLANT)
            .noCollision()
            .instabreak()
            .sound(BlockSoundSets.GRASS)
            .pushReaction(PushReaction.POPPED)
            .offsetType(BlockBehaviour.OffsetType.XZ)
        ).blockStateMappingAddLater(block ->
            BlockStateProperties.WATERLOGGED.getPossibleValues().stream().map(waterlogged -> (Consumer<BlockStateMappingRegistryEntryNMS.Builder>) (builder -> {
                builder.setFromNMS(block.getStateDefinition().getPossibleStates().stream().filter(state -> state.getValue(BlockStateProperties.WATERLOGGED) == waterlogged).toList());
                builder.setToNMS(Blocks.STAINED_GLASS_PANE.green().defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, waterlogged));
            })).toList()
        )
        .flammableLikeFlower();

    public static final SuCraftBlockType CATTAIL_TOP = blockTypeWithoutItem("cattail_top")
        .blockBuild(builder -> builder.factoryNMS(properties -> new CattailTopBlock(
            ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("sucraft", "cattail_stalk")),
            new BlockStateFunction.Single<>(new AABB(2.0D, 0.0D, 2.0D, 14.0D, 13.0D, 14.0D)),
            properties
        ) {

            @Override
            public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource source) {
                super.performBonemeal(level, random, pos, state, source);
                popResource(level, pos, new ItemStack(SuCraftItems.CATTAIL));
            }

        }))
        .properties(() -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.PLANT)
            .noCollision()
            .instabreak()
            .sound(BlockSoundSets.GRASS)
            .pushReaction(PushReaction.POPPED)
            .offsetType(BlockBehaviour.OffsetType.XZ)
        ).blockStateMappingAddLater(block ->
            CattailTopBlock.COUNT.getPossibleValues().stream().flatMap(count ->
                CattailTopBlock.FLUFFY.getPossibleValues().stream().map(fluffy -> (Consumer<BlockStateMappingRegistryEntryNMS.Builder>) (builder -> {
                    builder.setFromNMS(block.getStateDefinition().getPossibleStates().stream().filter(state -> state.getValue(CattailTopBlock.COUNT) == count && state.getValue(CattailTopBlock.FLUFFY) == fluffy).toList());
                    builder.setToNMS((fluffy ? Blocks.CANDLE : Blocks.DYED_CANDLE.brown()).defaultBlockState().setValue(CandleBlock.WATERLOGGED, false).setValue(CandleBlock.CANDLES, count).setValue(CandleBlock.LIT, false));
                }))
            ).toList()
        )
        .dataGenerateTag(BlockTags.WASHED_AWAY_BY_FLUIDS)
        .flammableLikeFlower();

    // Flora / Duckweed

    public static final SuCraftBlockType DUCKWEED = blockType("duckweed")
        .blockBuild(builder -> builder.factoryNMS(properties -> new FrogspawnBlock(properties) {

            @Override
            protected void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
            }

            @Override
            protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
                if (!this.canSurvive(state, level, pos)) {
                    level.destroyBlock(pos, true);
                }
            }

        }))
        .propertiesFull(Blocks.FROGSPAWN)
        .blockStateMappingAdd((block, builder) -> {
            builder.setFromNMS(block.defaultBlockState());
            // builder.setToNMS(Blocks.GLOW_LICHEN.defaultBlockState().setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(Direction.DOWN), true));
            builder.setToNMS(Blocks.AIR.defaultBlockState());
        })
        .updateItem(itemType -> {
            itemType.itemStackMappingAdd((item, builder) -> {
                builder.setFromNMS(item);
                builder.setToNMS(Items.GLOW_LICHEN);
            });
        })
        .constructorForDataGeneration(FrogspawnBlock::new)
        .dataGenerateModel((factory, block) -> {
            factory.addBlock(generators -> {
                generators.registerSimpleFlatItemModel(block, "");
            });
        })
        .dataGenerateBlockLootTableForDropSelf()
        .dataGenerateTag(BlockTags.WASHED_AWAY_BY_FLUIDS, BlockTags.REPLACEABLE, BlockTags.REPLACEABLE_BY_TREES, BlockTags.REPLACEABLE_BY_MUSHROOMS)
        .compostable(ContextIntProviders.COMPOSTABLE_LOW);

    // Flora / Hydrangea

    public static final SuCraftBlockType BLUE_HYDRANGEA = blockType("blue_hydrangea")
        .doubleFlower(Blocks.PEONY)
        .dataGenerateModel((factory, block) ->
            factory.addBlock(generators -> {
                generators.createDoublePlant(block, BlockModelGenerators.PlantType.NOT_TINTED);
            })
        ).updateItem(itemType ->
            itemType.dataGenerateModel((factory, item) ->
                factory.addItem(generators ->
                    PlatformDependent.ItemModelGenerators.generateFlatItem(generators, item)
                )
            )
        );

    // Flora / Lavender

    public static final SuCraftBlockType FRINGED_LAVENDER = blockType("fringed_lavender")
        .flower(Blocks.ALLIUM, true);

    public static final SuCraftBlockType TWISTED_LAVENDER = blockType("twisted_lavender")
        .flower(Blocks.PINK_TULIP, true);

    public static final SuCraftBlockType TALL_LAVENDER = blockType("tall_lavender")
        .doubleFlower(Blocks.LILAC);

    public static final SuCraftBlockType WHITE_FRINGED_LAVENDER = blockType("white_fringed_lavender")
        .flower(Blocks.LILY_OF_THE_VALLEY, true);

    public static final SuCraftBlockType WHITE_TWISTED_LAVENDER = blockType("white_twisted_lavender")
        .flower(Blocks.WHITE_TULIP, true);

    public static final SuCraftBlockType WHITE_TALL_LAVENDER = blockType("white_tall_lavender")
        .doubleFlower(Blocks.PEONY);

    // Flora / Swamp oats

    public static final SuCraftBlockType SWAMP_OATS_STALK = blockTypeWithoutItem("swamp_oats_stalk")
        .blockBuild(builder -> builder.factoryNMS(properties -> new BreathingAmphibiousStalkedPlantStalkBlock(
            ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("sucraft", "swamp_oats_top")),
            new BlockStateFunction.Single<>(new AABB(0.0D, 0.0D, -2.0D, 21.0D, 16.0D, 19.0D)),
            Optional.empty(),
            Optional.empty(),
            Optional.empty(),
            Optional.of(false),
            Optional.of(3),
            Optional.of(3),
            properties
        )))
        .properties(() -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.PLANT)
            .noCollision()
            .instabreak()
            .sound(BlockSoundSets.GRASS)
            .pushReaction(PushReaction.POPPED)
            .offsetType(BlockBehaviour.OffsetType.XZ)
        ).blockStateMappingAddLater(block ->
            BlockStateProperties.WATERLOGGED.getPossibleValues().stream().map(waterlogged -> (Consumer<BlockStateMappingRegistryEntryNMS.Builder>) (builder -> {
                builder.setFromNMS(block.getStateDefinition().getPossibleStates().stream().filter(state -> state.getValue(BlockStateProperties.WATERLOGGED) == waterlogged).toList());
                builder.setToNMS(waterlogged ? Blocks.TALL_SEAGRASS.defaultBlockState().setValue(TallSeagrassBlock.HALF, DoubleBlockHalf.LOWER) : Blocks.TALL_DRY_GRASS.defaultBlockState());
            })).toList()
        )
        .flammableLikeFlower();

    public static final SuCraftBlockType SWAMP_OATS_TOP = blockTypeWithoutItem("swamp_oats_top")
        .blockBuild(builder -> builder.factoryNMS(properties -> new BreathingAmphibiousStalkedPlantTopBlock(
            ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("sucraft", "swamp_oats_stalk")),
            new BlockStateFunction.Single<>(new AABB(0.0D, 0.0D, -2.0D, 21.0D, 13.0D, 19.0D)),
            properties
        ) {

            @Override
            public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos) {
                return true;
            }

            @Override
            public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource source) {
                popResource(level, pos, new ItemStack(SuCraftItems.SWAMP_OATS));
            }

        }))
        .properties(() -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.PLANT)
            .noCollision()
            .instabreak()
            .sound(BlockSoundSets.GRASS)
            .pushReaction(PushReaction.POPPED)
            .offsetType(BlockBehaviour.OffsetType.XZ)
        )
        .blockStateMappingAddLater(block -> List.of(
            builder -> {
                builder.setFromEveryStateOfNMS(block);
                builder.setToNMS(Blocks.TALL_DRY_GRASS.defaultBlockState());
            })
        )
        .dataGenerateBlockLootTableForDrop(SuCraftItems.SWAMP_OATS::getNMS)
        .dataGenerateTag(BlockTags.WASHED_AWAY_BY_FLUIDS)
        .flammableLikeFlower();

    // Flora / Roses

    public static final SuCraftBlockType PINK_ROSE_BUSH = blockType("pink_rose_bush")
        .doubleFlower(Blocks.PEONY);

    public static final SuCraftBlockType WHITE_ROSE_BUSH = blockType("white_rose_bush")
        .doubleFlower(Blocks.PEONY);

    // Flora / Rose gold lilies

    public static final SuCraftBlockType BLUSHING_LILIES = blockType("blushing_lilies")
        .blockBuild(builder -> builder.factoryNMS(properties -> new FrogspawnBlock(properties) {

            @Override
            protected void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
            }

            @Override
            protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
                if (!this.canSurvive(state, level, pos)) {
                    level.destroyBlock(pos, true);
                }
            }

            public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
                return true;
            }

            public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
                return true;
            }

            public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource source) {
                popResource(level, pos, new ItemStack(this));
            }

        }))
        .propertiesFull(Blocks.FROGSPAWN)
        .blockStateMappingAdd((block, builder) -> {
            builder.setFromNMS(block.defaultBlockState());
            builder.setToNMS(Blocks.AIR.defaultBlockState());
        })
        .updateItem(itemType -> {
            itemType.itemStackMappingAdd((item, builder) -> {
                builder.setFromNMS(item);
                builder.setToNMS(Items.PINK_TULIP);
            });
        })
        .constructorForDataGeneration(FrogspawnBlock::new)
        .dataGenerateBlockLootTableForDropSelf()
        .dataGenerateTag(BlockTags.WASHED_AWAY_BY_FLUIDS, BlockTags.REPLACEABLE, BlockTags.REPLACEABLE_BY_TREES, BlockTags.REPLACEABLE_BY_MUSHROOMS)
        .compostable(ContextIntProviders.COMPOSTABLE_LOW);

    // Flora / Water lilies

    public static final SuCraftBlockType BLUE_LOTUS_LILY_PAD = blockTypeWithoutItem("blue_lotus_lily_pad")
        .lotusLilyPad();

    public static final SuCraftBlockType PINK_LOTUS_LILY_PAD = blockTypeWithoutItem("pink_lotus_lily_pad")
        .lotusLilyPad();

    public static final SuCraftBlockType WHITE_LOTUS_LILY_PAD = blockTypeWithoutItem("white_lotus_lily_pad")
        .lotusLilyPad();

    public static final SuCraftBlockType YELLOW_LOTUS_LILY_PAD = blockTypeWithoutItem("yellow_lotus_lily_pad")
        .lotusLilyPad();

    // Flora / Wisteria

    public static final SuCraftBlockType WISTERIA = blockType("wisteria")
        .update(blockType -> blockType.blockBuild(builder -> builder.factoryNMS(properties -> new LongHangingPlantBlock(BlockStateFunction.wrap(() -> blockType.getNMS(), (Function<BlockState, AABB>) (state -> new AABB(2.0D, state.getValue(LongHangingPlantBlock.PART) == LongPlantPart.BOTTOM ? 4.0D : 0.0D, 2.0D, 14.0D, 16.0D, 14.0D))), properties))))
        .properties(() -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.PLANT)
            .noCollision()
            .instabreak()
            .sound(BlockSoundSets.GRASS)
            .pushReaction(PushReaction.POPPED)
            .offsetType(BlockBehaviour.OffsetType.NONE)
        )
        .dataGenerateBlockLootTableForDropSelf()
        .blockTint(BlockTintTypes.FOLIAGE)
        .blockStateMappingAddLater(block -> List.of(
            builder -> {
                builder.setFromEveryStateOfNMS(block);
                builder.setToNMS(Blocks.LILAC.defaultBlockState().setValue(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER));
            })
        )
        .updateItem(itemType ->
            itemType.itemStackMappingAdd((item, builder) -> {
                builder.setFromNMS(item);
                builder.setToNMS(Items.LILAC);
            })
        )
        .dataGenerateTag(BlockTags.WASHED_AWAY_BY_FLUIDS)
        .dataGenerateTag(BlockTags.BEE_ATTRACTIVE)
        .dataGenerateTag(BlockItemTags.FLOWERS)
        .dataGenerateItemTag(ItemTags.BEE_FOOD)
        .compostable(ContextIntProviders.COMPOSTABLE_MEDIUM)
        .flammableLikeFlower();

    public static final SuCraftBlockType WISTERIA_LITTER = blockType("wisteria_litter")
        .leafLitter();

    public static final SuCraftBlockType WISTERIA_OAK_SAPLING = blockType("wisteria_oak_sapling")
        .sapling(null, () -> SuCraftTreeGrowers.WISTERIA_OAK, Blocks.OAK_SAPLING, true);

    public static final SuCraftBlockType WISTERIA_OAK_LEAVES = blockType("wisteria_oak_leaves")
        .tintedLeaves(
            FoliageColor.FOLIAGE_DEFAULT,
            Blocks.OAK_LEAVES,
            Blocks.FLOWERING_AZALEA_LEAVES,
            null,
            MapColor.PLANT,
            null,
            WISTERIA_OAK_SAPLING::getNMS,
            null
        ).dataGenerateModel((Consumer<Models.CollectedFactory>) null);

    // Mineral / Amethyst

    public static final BlockSet.WithSlabAndStairsAndWallAndButtonAndPressurePlate AMETHYST_BLOCK =
        BlockSet.builder("amethyst_block").mineableWithPickaxe().tag(BlockTags.CRYSTAL_SOUND_BLOCKS).nonVolatileShapeTag(BlockTags.VIBRATION_RESONATORS)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.AMETHYST_BLOCK)
            .slab().slabFallback(Blocks.WOOL_SLAB.purple())
            .stairs().stairsFallback(Blocks.WOOL_STAIRS.purple())
            .stoneWall().wallFallback(Blocks.CINNABAR_WALL)
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.CRIMSON_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.CRIMSON_PRESSURE_PLATE)
            .build();

    // Mineral / Coal

    public static final BlockSet.WithSlabAndStairsAndWallAndButtonAndPressurePlate COAL_BLOCK =
        BlockSet.builder("coal_block").mineableWithPickaxe()
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.COAL_BLOCK)
            .slab().slabFallback(Blocks.BLACKSTONE_SLAB).slabFinalizer(SuCraftBlockType::flammableLikeLog).slabFinalizer(type -> type.cookingFuel(SuCraftContextIntProviders.COOKING_TIME_COAL_SLABS))
            .stairs().stairsFallback(Blocks.BLACKSTONE_STAIRS).stairsFinalizer(SuCraftBlockType::flammableLikeLog).stairsFinalizer(type -> type.cookingFuel(ContextIntProviders.COOKING_TIME_COAL_BLOCK))
            .stoneWall().wallFallback(Blocks.BLACKSTONE_WALL).wallFinalizer(SuCraftBlockType::flammableLikeLog).wallFinalizer(type -> type.cookingFuel(ContextIntProviders.COOKING_TIME_COAL_BLOCK))
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.POLISHED_BLACKSTONE_BUTTON).buttonFinalizer(type -> type.cookingFuel(SuCraftContextIntProviders.COOKING_TIME_COAL_ITEMS_EXTRA_SMALL))
            .stonePressurePlate().pressurePlateFallback(Blocks.POLISHED_BLACKSTONE_PRESSURE_PLATE).pressurePlateFinalizer(type -> type.cookingFuel(ContextIntProviders.COOKING_TIME_COAL_BLOCK))
            .build();

    public static final BlockSet.WithFullBlockAndSlabAndStairsAndWallAndButtonAndPressurePlate CHARCOAL_BLOCK =
        BlockSet.builder("charcoal_block").mineableWithPickaxe()
            .fullBlock().vanilla(Blocks.COAL_BLOCK).fullBlockItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_REGULAR).fullBlockFinalizer(SuCraftBlockType::flammableLikeLog).fullBlockFinalizer(type -> type.cookingFuel(ContextIntProviders.COOKING_TIME_COAL_BLOCK))
            .slab().slabFallback(Blocks.BLACKSTONE_SLAB).slabFinalizer(SuCraftBlockType::flammableLikeLog).slabFinalizer(type -> type.cookingFuel(SuCraftContextIntProviders.COOKING_TIME_COAL_SLABS))
            .stairs().stairsFallback(Blocks.BLACKSTONE_STAIRS).stairsFinalizer(SuCraftBlockType::flammableLikeLog).stairsFinalizer(type -> type.cookingFuel(ContextIntProviders.COOKING_TIME_COAL_BLOCK))
            .stoneWall().wallFallback(Blocks.BLACKSTONE_WALL).wallFinalizer(SuCraftBlockType::flammableLikeLog).wallFinalizer(type -> type.cookingFuel(ContextIntProviders.COOKING_TIME_COAL_BLOCK))
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.POLISHED_BLACKSTONE_BUTTON).buttonFinalizer(type -> type.cookingFuel(SuCraftContextIntProviders.COOKING_TIME_COAL_ITEMS_EXTRA_SMALL))
            .stonePressurePlate().pressurePlateFallback(Blocks.POLISHED_BLACKSTONE_PRESSURE_PLATE).pressurePlateFinalizer(type -> type.cookingFuel(ContextIntProviders.COOKING_TIME_COAL_BLOCK))
            .build();

    // Mineral - Copper

    public static final BlockSet.WithSlabAndStairsAndWallAndButtonAndPressurePlate RAW_COPPER_BLOCK =
        BlockSet.builder("raw_copper_block").mineableWithPickaxe()
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.RAW_COPPER_BLOCK)
            .slab().slabFallback(Blocks.CUT_COPPER_SLAB.waxed().exposed())
            .stairs().stairsFallback(Blocks.CUT_COPPER_STAIRS.waxed().exposed())
            .stoneWall().wallFallback(Blocks.RED_SANDSTONE_WALL)
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.ACACIA_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.ACACIA_PRESSURE_PLATE)
            .build();

    // Mineral - Diamond

    public static final BlockSet.WithSlabAndStairsAndWallAndButtonAndPressurePlate DIAMOND_BLOCK =
        BlockSet.builder("diamond_block").mineableWithPickaxe()
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.DIAMOND_BLOCK)
            .slab().slabFallback(Blocks.PRISMARINE_BRICK_SLAB)
            .stairs().stairsFallback(Blocks.PRISMARINE_BRICK_STAIRS).stairsTag(BlockTags.BEACON_BASE_BLOCKS)
            .stoneWall().wallFallback(Blocks.PRISMARINE_WALL).wallTag(BlockTags.BEACON_BASE_BLOCKS)
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.WARPED_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.WARPED_PRESSURE_PLATE)
            .build();

    // Mineral - Emerald

    public static final BlockSet.WithSlabAndStairsAndWallAndButtonAndPressurePlate EMERALD_BLOCK =
        BlockSet.builder("emerald_block").mineableWithPickaxe()
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.EMERALD_BLOCK)
            .slab().slabFallback(Blocks.CUT_COPPER_SLAB.waxed().oxidized())
            .stairs().stairsFallback(Blocks.CUT_COPPER_STAIRS.waxed().oxidized()).stairsTag(BlockTags.BEACON_BASE_BLOCKS)
            .stoneWall().wallFallback(Blocks.PRISMARINE_WALL).wallTag(BlockTags.BEACON_BASE_BLOCKS)
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.WARPED_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.WARPED_PRESSURE_PLATE)
            .build();

    // Mineral / Flint

    private static void finalizeFlintBlockProperties(BlockBehaviour.Properties properties) {
        properties.instrument(Blocks.NETHERITE_BLOCK.properties().instrument);
        properties.sound(BlockSoundSets.METAL);
        properties.mapColor(MapColor.COLOR_GRAY);
        properties.strength(3.5f, 6.0f);
        PlatformDependent.BlockBehaviourProperties.setRequiresCorrectToolForDrops(properties, false);
    }

    public static final BlockSet.WithFullBlockAndSlabAndStairs FLINT_BLOCK =
        BlockSet.builder("flint_block").mineableWithPickaxe()
            .fullBlock().vanilla(Blocks.DEEPSLATE_TILES).fullBlockModelProvider(block -> TexturedModel.CUBE_BOTTOM_TOP.get(block).updateTextures(mappings ->
                mappings.put(TextureSlot.BOTTOM, TextureMapping.getBlockTexture(block))
            ))
            .slab()
            .stairs()
            .stoneWall()
            .propertiesFinalizer(SuCraftBlocks::finalizeFlintBlockProperties)
            .build();

    public static final BlockSet.WithFullBlockAndSlabAndStairs FLINT_TILES =
        BlockSet.builder("flint_tiles").mineableWithPickaxe()
            .fullBlock().vanilla(Blocks.DEEPSLATE_TILES)
            .slab()
            .stairs()
            .stoneWall()
            .propertiesFinalizer(SuCraftBlocks::finalizeFlintBlockProperties)
            .build();

    public static final BlockSet.WithFullBlockAndSlabAndStairs FLINT_PILLAR;

    static {
        var definedByCode =
            BlockSet.builder("flint_pillar").mineableWithPickaxe()
                .fullBlockOnlyForDataGeneration().vanilla(Blocks.POLISHED_BASALT)
                .fullBlockModelProvider(block -> TexturedModel.COLUMN.get(block).updateTextures(mappings ->
                    mappings.put(TextureSlot.END, TextureMapping.getBlockTexture(block, "_top"))
                ))
                .slab().slabFallback(Blocks.DEEPSLATE_TILE_SLAB)
                .stairs().stairsFallback(Blocks.DEEPSLATE_TILE_STAIRS)
                .propertiesFinalizer(SuCraftBlocks::finalizeFlintBlockProperties)
                .build();
        FLINT_PILLAR = new BlockSet.IndirectImpl(
            () -> ifInitializingElse(definedByCode.fullBlockType(), blockTypeNotDefinedByCode("flint_pillar")),
            definedByCode::slabType,
            definedByCode::stairsType,
            null,
            null,
            null,
            null,
            null
        );
    }

    // Mineral - Gold

    public static final BlockSet.WithSlabAndStairsAndWallAndButtonAndPressurePlate GOLD_BLOCK =
        BlockSet.builder("gold_block").mineableWithPickaxe().tag(BlockTags.GUARDED_BY_PIGLINS).itemTag(ItemTags.PIGLIN_LOVED)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.GOLD_BLOCK)
            .slab().slabFallback(Blocks.POLISHED_SULFUR_SLAB)
            .stairs().stairsFallback(Blocks.POLISHED_SULFUR_STAIRS).stairsTag(BlockTags.BEACON_BASE_BLOCKS)
            .stoneWall().wallFallback(Blocks.POLISHED_SULFUR_WALL).wallTag(BlockTags.BEACON_BASE_BLOCKS)
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.BAMBOO_BUTTON)
            // No pressure plate: light weighted pressure plate already exists
            .build();

    public static final BlockSet.WithSlabAndStairsAndWallAndButtonAndPressurePlate RAW_GOLD_BLOCK =
        BlockSet.builder("raw_gold_block").mineableWithPickaxe().tag(BlockTags.GUARDED_BY_PIGLINS).itemTag(ItemTags.PIGLIN_LOVED)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.RAW_GOLD_BLOCK)
            .slab().slabFallback(Blocks.SULFUR_SLAB)
            .stairs().stairsFallback(Blocks.SULFUR_STAIRS)
            .stoneWall().wallFallback(Blocks.SULFUR_WALL)
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.OAK_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.OAK_PRESSURE_PLATE)
            .build();

    // Mineral - Gunpowder

    public static final BlockSet.WithFullBlockAndSlabAndStairsAndWallAndButtonAndPressurePlate GUNPOWDER_BLOCK =
        BlockSet.builder("gunpowder_block").mineableWithShovel()
            .fullBlock().vanilla(Blocks.CONCRETE_POWDER.lightGray())
            .slab().slabFallback(Blocks.ANDESITE_SLAB)
            .stairs().stairsFallback(Blocks.ANDESITE_STAIRS)
            .wall().wallFallback(Blocks.ANDESITE_WALL)
            .button().blockSetType(BlockSetType.STONE).buttonFallback(Blocks.STONE_BUTTON)
            .pressurePlate().pressurePlateFallback(Blocks.STONE_PRESSURE_PLATE)
            .build();

    // Mineral - Iron

    public static final BlockSet.WithSlabAndStairsAndWallAndButtonAndPressurePlate IRON_BLOCK =
        BlockSet.builder("iron_block").mineableWithPickaxe()
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.IRON_BLOCK)
            .slab().slabFallback(Blocks.POLISHED_DIORITE_SLAB)
            .stairs().stairsFallback(Blocks.POLISHED_DIORITE_STAIRS).stairsTag(BlockTags.BEACON_BASE_BLOCKS)
            .stoneWall().wallFallback(Blocks.DIORITE_WALL).wallTag(BlockTags.BEACON_BASE_BLOCKS)
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.PALE_OAK_BUTTON)
            // No pressure plate: heavy weighted pressure plate already exists
            .build();

    public static final BlockSet.WithSlabAndStairsAndWallAndButtonAndPressurePlate RAW_IRON_BLOCK =
        BlockSet.builder("raw_iron_block").mineableWithPickaxe()
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.RAW_IRON_BLOCK)
            .slab().slabFallback(Blocks.GRANITE_SLAB)
            .stairs().stairsFallback(Blocks.GRANITE_STAIRS)
            .stoneWall().wallFallback(Blocks.GRANITE_WALL)
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.JUNGLE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.JUNGLE_PRESSURE_PLATE)
            .build();

    // Mineral - Lapis lazuli

    public static final BlockSet.WithSlabAndStairsAndWallAndButtonAndPressurePlate LAPIS_BLOCK =
        BlockSet.builder("lapis_block").mineableWithPickaxe()
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.LAPIS_BLOCK)
            .shapeIdentifierSuffixFunction(suffix -> "s" + suffix)
            .slab().slabFallback(Blocks.WOOL_SLAB.blue())
            .stairs().stairsFallback(Blocks.WOOL_STAIRS.blue())
            .stoneWall().wallFallback(Blocks.PRISMARINE_WALL)
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.WARPED_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.WARPED_PRESSURE_PLATE)
            .build();

    // Mineral - Netherite

    public static final BlockSet.WithSlabAndStairsAndWallAndButtonAndPressurePlate NETHERITE_BLOCK =
        BlockSet.builder("netherite_block").mineableWithPickaxe()
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.NETHERITE_BLOCK)
            .slab().slabFallback(Blocks.DEEPSLATE_BRICK_SLAB)
            .stairs().stairsFallback(Blocks.DEEPSLATE_BRICK_STAIRS).stairsTag(BlockTags.BEACON_BASE_BLOCKS)
            .stoneWall().wallFallback(Blocks.DEEPSLATE_BRICK_WALL).wallTag(BlockTags.BEACON_BASE_BLOCKS)
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.POLISHED_BLACKSTONE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.POLISHED_BLACKSTONE_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithSlabAndStairs ANCIENT_DEBRIS =
        BlockSet.builder("ancient_debris").mineableWithPickaxe()
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.ANCIENT_DEBRIS)
            .fullBlockModelProvider(block -> TexturedModel.COLUMN.get(block).updateTextures(mappings -> {
                mappings.put(TextureSlot.END, TextureMapping.getBlockTexture(Blocks.ANCIENT_DEBRIS, "_top"));
                mappings.put(TextureSlot.SIDE, TextureMapping.getBlockTexture(Blocks.ANCIENT_DEBRIS, "_side"));
            }))
            .shapeIdentifierSuffixFunction(suffix -> "s" + suffix)
            .slab().slabFallback(Blocks.NETHER_BRICK_SLAB)
            .stairs().stairsFallback(Blocks.NETHER_BRICK_STAIRS)
            // .stoneWall().wallFallback(Blocks.NETHER_BRICK_WALL)
            // .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.MANGROVE_BUTTON)
            // .stonePressurePlate().pressurePlateFallback(Blocks.MANGROVE_PRESSURE_PLATE)
            .build();

    // Organic - Bone

    public static final BlockSet.WithSlabAndStairs BONE_BLOCK =
        BlockSet.builder("bone_block").mineableWithPickaxe()
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.BONE_BLOCK)
            .fullBlockModelProvider(block -> TexturedModel.COLUMN.get(block).updateTextures(mappings -> {
                mappings.put(TextureSlot.END, TextureMapping.getBlockTexture(Blocks.BONE_BLOCK, "_top"));
                mappings.put(TextureSlot.SIDE, TextureMapping.getBlockTexture(Blocks.BONE_BLOCK, "_side"));
            }))
            .slab().slabFallback(Blocks.SMOOTH_QUARTZ_SLAB)
            .stairs().stairsFallback(Blocks.SMOOTH_QUARTZ_STAIRS)
            .build();

    public static final BlockSet.WithFullBlockAndSlabAndStairs WITHER_BONE_BLOCK =
        BlockSet.builder("wither_bone_block").mineableWithPickaxe()
            .fullBlock().vanilla(Blocks.BONE_BLOCK).fallback(Blocks.CONCRETE.gray()).fullBlockItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_REGULAR)
            .fullBlockBlockBuild(builder -> builder.factoryNMS(RotatedPillarBlock::new))
            .fullBlockConstructorForDataGeneration(RotatedPillarBlock::new)
            .fullBlockModelProvider(block -> TexturedModel.COLUMN.get(block))
            .fullBlockModelCustomGenerator(PlatformDependent.BlockModelGenerators::createColumnGenerator)
            .slab().slabFallback(Blocks.CONCRETE_SLAB.gray())
            .stairs().stairsFallback(Blocks.CONCRETE_STAIRS.gray())
            .build();

    // Organic / Hay

    public static final BlockSet.WithSlabAndStairs HAY_BLOCK =
        BlockSet.builder("hay_block").mineableWithHoe()
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.HAY_BLOCK)
            .fullBlockModelProvider(block -> TexturedModel.COLUMN.get(block).updateTextures(mappings -> {
                mappings.put(TextureSlot.END, TextureMapping.getBlockTexture(Blocks.HAY_BLOCK, "_top"));
                mappings.put(TextureSlot.SIDE, TextureMapping.getBlockTexture(Blocks.HAY_BLOCK, "_side"));
            }))
            .slab().slabFallback(Blocks.OAK_SLAB).slabFinalizer(SuCraftBlockType::flammableLikeHay).slabFinalizer(type -> type.compostable(ContextIntProviders.COMPOSTABLE_LOW))
            .stairs().stairsFallback(Blocks.OAK_STAIRS).stairsFinalizer(SuCraftBlockType::flammableLikeHay).stairsItemTag(ItemTags.LLAMA_FOOD).stairsItemTag(ItemTags.HORSE_FOOD).stairsItemTag(ItemTags.LLAMA_TEMPT_ITEMS).stairsFinalizer(type -> type.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM_HIGH))
            // .wall().wallFallback(Blocks.SULFUR_WALL).wallFinalizer(SuCraftBlockType::flammableLikeHay).wallItemTag(ItemTags.LLAMA_FOOD).wallItemTag(ItemTags.HORSE_FOOD).wallItemTag(ItemTags.LLAMA_TEMPT_ITEMS).stairsFinalizer(type -> type.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM_HIGH))
            // .button().blockSetType(BlockSetType.OAK).buttonFallback(Blocks.OAK_BUTTON).buttonFinalizer(type -> type.compostable(ContextIntProviders.COMPOSTABLE_LOW_MEDIUM))
            // .pressurePlate().pressurePlateFallback(Blocks.OAK_PRESSURE_PLATE).pressurePlateFinalizer(type -> type.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM_HIGH))
            .build();

    public static final BlockSet.WithFullBlockAndSlabAndStairsAndWallAndButtonAndPressurePlate THATCH =
        BlockSet.builder("thatch").mineableWithHoe()
            .fullBlock().vanilla(Blocks.HAY_BLOCK).fullBlockFinalizer(SuCraftBlockType::flammableLikeHay)
            .slab().slabFallback(Blocks.OAK_SLAB).slabFinalizer(SuCraftBlockType::flammableLikeHay)
            .stairs().stairsFallback(Blocks.OAK_STAIRS).stairsFinalizer(SuCraftBlockType::flammableLikeHay)
            .wall().wallFallback(Blocks.SULFUR_WALL).wallFinalizer(SuCraftBlockType::flammableLikeHay)
            .button().blockSetType(BlockSetType.DEFAULT_WOOD).buttonFallback(Blocks.OAK_BUTTON)
            .pressurePlate().pressurePlateFallback(Blocks.OAK_PRESSURE_PLATE)
            .build();

    // Organic - Paper

    public static final BlockSet.WithFullBlockAndSlabAndStairs PAPER_BLOCK =
        BlockSet.builder("paper_block").tag(BlockItemTags.DAMPENS_VIBRATIONS).tag(BlockTags.SHEARS_MAJOR_BREAKING_SPEED)
            .fullBlock().vanilla(Blocks.WOOL.white()).fullBlockFinalizer(SuCraftBlockType::flammableLikeLeaves).fullBlockFinalizer(type -> type.cookingFuel(ContextIntProviders.COOKING_TIME_WOOL))
            .fullBlockBlockBuild(builder -> builder.factoryNMS(RotatedPillarBlock::new))
            .fullBlockConstructorForDataGeneration(RotatedPillarBlock::new)
            .fullBlockModelProvider(block -> TexturedModel.COLUMN.get(block))
            .fullBlockModelCustomGenerator(PlatformDependent.BlockModelGenerators::createColumnGenerator)
            .slab().slabFinalizer(SuCraftBlockType::flammableLikeLeaves).slabFinalizer(type -> type.cookingFuel(ContextIntProviders.COOKING_TIME_WOOL_SLABS))
            .stairs().stairsFinalizer(SuCraftBlockType::flammableLikeLeaves).stairsFinalizer(type -> type.cookingFuel(ContextIntProviders.COOKING_TIME_WOOL))
            .build();

    // Organic / Wart

    public static final BlockSet.WithSlabAndStairsAndButtonAndPressurePlate NETHER_WART_BLOCK =
        BlockSet.builder("nether_wart_block").mineableWithHoe()
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.NETHER_WART_BLOCK)
            .slab().slabFallback(Blocks.RED_NETHER_BRICK_SLAB).slabFinalizer(type -> type.compostable(ContextIntProviders.COMPOSTABLE_LOW))
            .stairs().stairsFallback(Blocks.RED_NETHER_BRICK_STAIRS).stairsFinalizer(type -> type.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM_HIGH))
            .button().blockSetType(BlockSetType.STONE).buttonFallback(Blocks.MANGROVE_BUTTON).buttonFinalizer(type -> type.compostable(ContextIntProviders.COMPOSTABLE_LOW_MEDIUM))
            .pressurePlate().pressurePlateFallback(Blocks.MANGROVE_PRESSURE_PLATE).pressurePlateFinalizer(type -> type.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM_HIGH))
            .build();

    public static final BlockSet.WithSlabAndStairsAndButtonAndPressurePlate WARPED_WART_BLOCK =
        BlockSet.builder("warped_wart_block").mineableWithHoe()
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.WARPED_WART_BLOCK)
            .slab().slabFallback(Blocks.WOOL_SLAB.cyan()).slabFinalizer(type -> type.compostable(ContextIntProviders.COMPOSTABLE_LOW))
            .stairs().stairsFallback(Blocks.WOOL_STAIRS.cyan()).stairsFinalizer(type -> type.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM_HIGH))
            .button().blockSetType(BlockSetType.STONE).buttonFallback(Blocks.WARPED_BUTTON).buttonFinalizer(type -> type.compostable(ContextIntProviders.COMPOSTABLE_LOW_MEDIUM))
            .pressurePlate().pressurePlateFallback(Blocks.WARPED_PRESSURE_PLATE).pressurePlateFinalizer(type -> type.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM_HIGH))
            .build();

    // Soil / Clay

    public static final BlockSet.WithSlabAndStairsAndWallAndButtonAndPressurePlate CLAY =
        BlockSet.builder("clay").mineableWithShovel().nonVolatileShapeTag(BlockTags.SUPPORTS_AZALEA).nonVolatileShapeTag(BlockTags.SUPPORTS_SMALL_DRIPLEAF).nonVolatileShapeTag(BlockTags.SUPPORTS_MANGROVE_PROPAGULE).nonVolatileShapeTag(SpoutBlockTags.SUPPORTS_AMPHIBIOUS_STALKED_PLANTS)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.CLAY)
            .slab().slabFallback(Blocks.ANDESITE_SLAB)
            .slabFinalizer(type -> type.dataGenerateBlockLootTable(factory -> factory.add(provider -> provider.add(type.getNMS(),
                block -> LootTable.lootTable()
                    // Silk Touch: drop the block itself
                    .withPool(
                        LootPool.lootPool()
                            .when(provider.hasSilkTouch())
                            .setRolls(ContextIntProviders.exactly(1))
                            .add(LootItem.lootTableItem(block).apply(
                                SetItemCountFunction.setCount(ContextIntProviders.exactly(2)).when(
                                    MatchBlock.blockMatches(BuiltInRegistries.BLOCK, block,
                                        StatePropertiesPredicate.Builder.properties()
                                            .hasProperty(SlabBlock.TYPE, SlabType.DOUBLE)
                                    )
                                )
                            ))
                    )
                    // Otherwise: drop clay balls
                    .withPool(
                        LootPool.lootPool()
                            .when(provider.doesNotHaveSilkTouch())
                            .setRolls(ContextIntProviders.exactly(1))
                            .add(LootItem.lootTableItem(Items.CLAY_BALL).apply(
                                SetItemCountFunction.setCount(ContextIntProviders.exactly(4)).when(
                                    MatchBlock.blockMatches(BuiltInRegistries.BLOCK, block,
                                        StatePropertiesPredicate.Builder.properties()
                                            .hasProperty(SlabBlock.TYPE, SlabType.DOUBLE)
                                    )
                                )
                            ).apply(
                                SetItemCountFunction.setCount(ContextIntProviders.exactly(2)).when(
                                    MatchBlock.blockMatches(BuiltInRegistries.BLOCK, block,
                                        StatePropertiesPredicate.Builder.properties()
                                            .hasProperty(SlabBlock.TYPE, SlabType.DOUBLE)
                                    ).invert()
                                )
                            ))
                    )
            ))))
            .stairs().stairsFallback(Blocks.ANDESITE_STAIRS).stairsFinalizer(type -> type.dataGenerateBlockLootTable(factory -> factory.add(provider -> provider.add(type.getNMS(),
                block -> provider.createSingleItemTableWithSilkTouch(block, Items.CLAY_BALL, ContextIntProviders.exactly(4))
            ))))
            .wall().wallFallback(Blocks.ANDESITE_WALL).wallFinalizer(type -> type.dataGenerateBlockLootTable(factory -> factory.add(provider -> provider.add(type.getNMS(),
                block -> provider.createSingleItemTableWithSilkTouch(block, Items.CLAY_BALL, ContextIntProviders.exactly(4))
            ))))
            .button().buttonFallback(Blocks.STONE_BUTTON).blockSetType(BlockSetType.STONE)
            .pressurePlate().pressurePlateFallback(Blocks.STONE_PRESSURE_PLATE)
            .build();

    // Soil / Dirt

    public static final BlockSet.WithSlabAndStairsAndButtonAndPressurePlate DIRT =
        BlockSet.builder("dirt").mineableWithShovel().nonVolatileShapeTag(BlockTags.SUPPORTS_BAMBOO).nonVolatileShapeTag(BlockTags.SUPPORTS_BIG_DRIPLEAF).nonVolatileShapeTag(BlockTags.SUPPORTS_SUGAR_CANE).nonVolatileShapeTag(BlockTags.SUPPORTS_VEGETATION)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.DIRT)
            .slab().slabFallback(Blocks.MUD_BRICK_SLAB)
            .stairs().stairsFallback(Blocks.MUD_BRICK_STAIRS)
            .button().buttonFallback(Blocks.JUNGLE_BUTTON).blockSetType(BlockSetType.STONE)
            .pressurePlate().pressurePlateFallback(Blocks.JUNGLE_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithFullBlockAndSlabAndStairsAndWallAndButtonAndPressurePlate DIRT_BRICKS =
        BlockSet.builder("dirt_bricks").mineableWithShovel()
            .fullBlock().vanilla(Blocks.DIRT)
            .nonVolatileShapeTag(BlockTags.AZALEA_GROWS_ON).nonVolatileShapeTag(BlockTags.SUPPORTS_BAMBOO).nonVolatileShapeTag(BlockTags.SUPPORTS_BIG_DRIPLEAF).nonVolatileShapeTag(BlockTags.SUPPORTS_SUGAR_CANE).nonVolatileShapeTag(BlockTags.SUPPORTS_VEGETATION)
            .slab().slabFallback(Blocks.MUD_BRICK_SLAB)
            .stairs().stairsFallback(Blocks.MUD_BRICK_STAIRS)
            .stoneWall().wallFallback(Blocks.MUD_BRICK_WALL)
            /*.stoneFence().fenceFallback(Blocks.JUNGLE_FENCE)*/
            .button().buttonFallback(Blocks.JUNGLE_BUTTON).blockSetType(BlockSetType.STONE)
            .pressurePlate().pressurePlateFallback(Blocks.JUNGLE_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithSlabAndStairsAndButtonAndPressurePlate COARSE_DIRT =
        BlockSet.builder("coarse_dirt").mineableWithShovel().nonVolatileShapeTag(BlockTags.SUPPORTS_BAMBOO).nonVolatileShapeTag(BlockTags.SUPPORTS_BIG_DRIPLEAF).nonVolatileShapeTag(BlockTags.SUPPORTS_SUGAR_CANE).nonVolatileShapeTag(BlockTags.SUPPORTS_VEGETATION)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.COARSE_DIRT)
            .slab().slabFallback(Blocks.MUD_BRICK_SLAB)
            .stairs().stairsFallback(Blocks.MUD_BRICK_STAIRS)
            .button().buttonFallback(Blocks.SPRUCE_BUTTON).blockSetType(BlockSetType.STONE)
            .pressurePlate().pressurePlateFallback(Blocks.SPRUCE_PRESSURE_PLATE)
            .build();

    // Soil - Gravel

    public static final BlockSet.WithSlabAndStairs GRAVEL =
        BlockSet.builder("gravel").mineableWithShovel().nonVolatileShapeTag(BlockTags.SUPPORTS_BAMBOO).nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.GRAVEL)
            .slab().slabFactoryConstructor(properties -> new ColoredFallingSlabBlock(((ColoredFallingBlock) Blocks.GRAVEL).dustColor, properties)).slabFallback(Blocks.ANDESITE_SLAB)
            .stairs().stairsFactoryConstructor((properties, baseState) -> new ColoredFallingStairBlock(baseState, ((ColoredFallingBlock) Blocks.GRAVEL).dustColor, properties)).stairsFallback(Blocks.ANDESITE_STAIRS)
            .build();

    // Soil / Moss

    public static final BlockSet.WithSlabAndStairsAndButtonAndPressurePlate MOSS_BLOCK =
        BlockSet.builder("moss_block").mineableWithHoe().nonVolatileShapeTag(BlockTags.SNIFFER_EGG_HATCH_BOOST).nonVolatileShapeTag(BlockTags.SUPPORTS_BIG_DRIPLEAF).nonVolatileShapeTag(BlockTags.SUPPORTS_SMALL_DRIPLEAF).nonVolatileShapeTag(BlockTags.SUPPORTS_VEGETATION)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.MOSS_BLOCK)
            .shapeIdentifierSuffixFunction(suffix -> "s" + suffix)
            .slab().slabFallback(Blocks.WOOL_SLAB.green()).slabFinalizer(type -> type.compostable(ContextIntProviders.COMPOSTABLE_LOW))
            .stairs().stairsFallback(Blocks.WOOL_STAIRS.green()).stairsFinalizer(type -> type.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM))
            .button().blockSetType(BlockSetType.STONE).buttonFallback(Blocks.WARPED_BUTTON).buttonFinalizer(type -> type.compostable(ContextIntProviders.COMPOSTABLE_LOW))
            .pressurePlate().pressurePlateFallback(Blocks.WARPED_PRESSURE_PLATE).pressurePlateFinalizer(type -> type.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM))
            .build();

    public static final BlockSet.WithSlabAndStairsAndButtonAndPressurePlate PALE_MOSS_BLOCK =
        BlockSet.builder("pale_moss_block").mineableWithHoe().nonVolatileShapeTag(BlockTags.SNIFFER_EGG_HATCH_BOOST).nonVolatileShapeTag(BlockTags.SUPPORTS_BIG_DRIPLEAF).nonVolatileShapeTag(BlockTags.SUPPORTS_SMALL_DRIPLEAF).nonVolatileShapeTag(BlockTags.SUPPORTS_VEGETATION)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.PALE_MOSS_BLOCK)
            .shapeIdentifierSuffixFunction(suffix -> "s" + suffix)
            .slab().slabFallback(Blocks.WOOL_SLAB.lightGray()).slabFinalizer(type -> type.compostable(ContextIntProviders.COMPOSTABLE_LOW))
            .stairs().stairsFallback(Blocks.WOOL_STAIRS.lightGray()).stairsFinalizer(type -> type.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM))
            .button().blockSetType(BlockSetType.STONE).buttonFallback(Blocks.POPLAR_BUTTON).buttonFinalizer(type -> type.compostable(ContextIntProviders.COMPOSTABLE_LOW))
            .pressurePlate().pressurePlateFallback(Blocks.POPLAR_PRESSURE_PLATE).pressurePlateFinalizer(type -> type.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM))
            .build();

    // Soil - Mud

    public static final BlockSet.WithSlabAndStairsAndWallAndButtonAndPressurePlate PACKED_MUD =
        BlockSet.builder("packed_mud").mineableWithPickaxe()
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.PACKED_MUD)
            .slab().slabFallback(Blocks.MUD_BRICK_SLAB)
            .stairs().stairsFallback(Blocks.MUD_BRICK_STAIRS)
            .stoneWall().wallFallback(Blocks.MUD_BRICK_WALL)
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.JUNGLE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.JUNGLE_PRESSURE_PLATE)
            .build();

    public static final SuCraftBlockType CHISELED_MUD_BRICKS = blockType("chiseled_mud_bricks")
        .fullBlock(Blocks.MUD_BRICKS)
        .mineableWithPickaxe()
        .dataGenerateItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY);

    // Soil - Netherrack

    public static final BlockSet.WithSlabAndStairs NETHERRACK =
        BlockSet.builder("netherrack").mineableWithPickaxe().nonVolatileShapeTag(BlockTags.SUPPORTS_WITHER_ROSE).nonVolatileShapeTag(BlockTags.INFINIBURN_OVERWORLD)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.NETHERRACK)
            .slab().slabFallback(Blocks.RED_NETHER_BRICK_SLAB)
            .stairs().stairsFallback(Blocks.RED_NETHER_BRICK_STAIRS)
            .stoneWall().wallFallback(Blocks.RED_NETHER_BRICK_WALL)
            .stoneButton(BlockSetType.POLISHED_BLACKSTONE).buttonFallback(Blocks.MANGROVE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.MANGROVE_PRESSURE_PLATE)
            .build();

    // Soil - Peat

    public static final BlockSet.WithFullBlockAndSlabAndStairsAndWallAndButtonAndPressurePlate PEAT =
        BlockSet.builder("peat").mineableWithShovel()
            .nonVolatileShapeTag(BlockTags.SUPPORTS_VEGETATION)
            .nonVolatileShapeTag(BlockTags.SUPPORTS_BAMBOO)
            .nonVolatileShapeTag(BlockTags.AZALEA_GROWS_ON)
            .nonVolatileShapeTag(BlockTags.SUPPORTS_SUGAR_CANE)
            .nonVolatileShapeTag(BlockTags.SUPPORTS_BIG_DRIPLEAF)
            .fullBlock().vanilla(Blocks.PACKED_MUD).fullBlockFinalizer(SuCraftBlockType::flammableLikeFlower).fullBlockFinalizer(type -> type.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS)).fullBlockFinalizer(type -> type.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM))
            .propertiesFinalizer(properties -> properties.mapColor(MapColor.PODZOL))
            .slab().slabFallback(Blocks.MUD_BRICK_SLAB).slabFinalizer(SuCraftBlockType::flammableLikeFlower).slabFinalizer(type -> type.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS)).slabFinalizer(type -> type.compostable(ContextIntProviders.COMPOSTABLE_LOW))
            .stairs().stairsFallback(Blocks.MUD_BRICK_STAIRS).stairsFinalizer(SuCraftBlockType::flammableLikeFlower).stairsFinalizer(type -> type.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS)).stairsFinalizer(type -> type.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM))
            .wall().wallFallback(Blocks.MUD_BRICK_WALL).wallFinalizer(SuCraftBlockType::flammableLikeFlower).wallFinalizer(type -> type.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS)).wallFinalizer(type -> type.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM))
            .button().blockSetType(BlockSetType.STONE).buttonFallback(Blocks.DARK_OAK_BUTTON).buttonFinalizer(type -> type.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_EXTRA_SMALL)).buttonFinalizer(type -> type.compostable(ContextIntProviders.COMPOSTABLE_LOW))
            .pressurePlate().pressurePlateFallback(Blocks.DARK_OAK_PRESSURE_PLATE).pressurePlateFinalizer(type -> type.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS)).pressurePlateFinalizer(type -> type.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM))
            .build();

    public static final SuCraftBlockType SMOULDERING_PEAT = blockType("smouldering_peat")
        .fullBlock(Blocks.PACKED_MUD).mineableWithShovel()
        .properties(properties -> {
            properties.lightLevel(_ -> 3);
            properties.mapColor(MapColor.PODZOL);
        })
        .dataGenerateBlockLootTable((block, factory) -> factory.add(provider -> provider.add(block, self -> provider.createSingleItemTableWithSilkTouch(self, PEAT.fullBlockNMS()))))
        .flammableLikeFlower()
        .cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS)
        .compostable(ContextIntProviders.COMPOSTABLE_MEDIUM)
        .dataGenerateTag(BlockTags.SUPPORTS_VEGETATION)
        .dataGenerateTag(BlockTags.SUPPORTS_BAMBOO)
        .dataGenerateTag(BlockTags.AZALEA_GROWS_ON)
        .dataGenerateTag(BlockTags.SUPPORTS_SUGAR_CANE)
        .dataGenerateTag(BlockTags.SUPPORTS_BIG_DRIPLEAF);

    // Soil - Red sand

    public static final BlockSet.WithSlabAndStairs RED_SAND =
        BlockSet.builder("red_sand").mineableWithShovel().nonVolatileShapeTag(BlockTags.TRIGGERS_AMBIENT_DESERT_DRY_VEGETATION_BLOCK_SOUNDS).nonVolatileShapeTag(BlockTags.TRIGGERS_AMBIENT_DESERT_SAND_BLOCK_SOUNDS).nonVolatileShapeTag(BlockTags.ARMADILLO_SPAWNABLE_ON).nonVolatileShapeTag(BlockTags.AZALEA_GROWS_ON).nonVolatileShapeTag(BlockTags.SUPPORTS_SUGAR_CANE).nonVolatileShapeTag(BlockTags.SUPPORTS_BAMBOO).nonVolatileShapeTag(BlockTags.CAMEL_SAND_STEP_SOUND_BLOCKS).nonVolatileShapeTag(BlockTags.SUPPORTS_DRY_VEGETATION).nonVolatileShapeTag(BlockTags.SUPPORTS_CACTUS).nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.RED_SAND)
            .slab().slabFactoryConstructor(properties -> new SandSlabBlock(((ColoredFallingBlock) Blocks.RED_SAND).dustColor, properties)).slabFallback(Blocks.RED_SANDSTONE_SLAB)
            .stairs().stairsFactoryConstructor((properties, baseState) -> new SandStairBlock(baseState, ((ColoredFallingBlock) Blocks.RED_SAND).dustColor, properties)).stairsFallback(Blocks.RED_SANDSTONE_STAIRS)
            .build();

    // public static final BlockSet.WithButtonAndPressurePlate RED_SANDSTONE =
    //     BlockSet.builder("red_sandstone").mineableWithPickaxe()
    //         .fullBlockOnlyForDataGeneration().vanilla(Blocks.RED_SANDSTONE)
    //         .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.ACACIA_BUTTON)
    //         .stonePressurePlate().pressurePlateFallback(Blocks.ACACIA_PRESSURE_PLATE)
    //         .build();

    public static final BlockSet.WithStairs CUT_RED_SANDSTONE =
        BlockSet.builder("cut_red_sandstone").mineableWithPickaxe()
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.CUT_RED_SANDSTONE)
            .stairs().stairsFallback(Blocks.RED_SANDSTONE_STAIRS)
            // .stoneWall().wallFallback(Blocks.RED_SANDSTONE_WALL)
            // .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.ACACIA_BUTTON)
            // .stonePressurePlate().pressurePlateFallback(Blocks.ACACIA_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithWallAndButtonAndPressurePlate SMOOTH_RED_SANDSTONE =
        BlockSet.builder("smooth_red_sandstone").mineableWithPickaxe()
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.SMOOTH_RED_SANDSTONE).fullBlockModelProvider(block -> TexturedModel.CUBE.get(block).updateTextures(mappings -> {
                mappings.put(TextureSlot.ALL, TextureMapping.getBlockTexture(Blocks.RED_SANDSTONE, "_top"));
                mappings.put(TextureSlot.WALL, TextureMapping.getBlockTexture(Blocks.RED_SANDSTONE, "_top"));
            }))
            .stoneWall().wallFallback(Blocks.RED_SANDSTONE_WALL)
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.ACACIA_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.ACACIA_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithFullBlockAndSlabAndStairsAndWallAndButtonAndPressurePlate ROUGH_RED_SANDSTONE =
        BlockSet.builder("rough_red_sandstone").mineableWithPickaxe()
            .fullBlock().vanilla(Blocks.RED_SANDSTONE).fullBlockModelProvider(block -> TexturedModel.CUBE.get(block).updateTextures(mappings -> {
                mappings.put(TextureSlot.ALL, TextureMapping.getBlockTexture(Blocks.RED_SANDSTONE, "_bottom"));
                mappings.put(TextureSlot.WALL, TextureMapping.getBlockTexture(Blocks.RED_SANDSTONE, "_bottom"));
            })).fullBlockItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY)
            .slab()
            .stairs()
            .stoneWall()
            /*.stoneFence().fenceFallback(Blocks.ACACIA_FENCE)*/
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.ACACIA_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.ACACIA_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithFullBlockAndSlabAndStairsAndWallAndButtonAndPressurePlate RED_SANDSTONE_BRICKS =
        BlockSet.builder("red_sandstone_bricks").mineableWithPickaxe()
            .fullBlock().vanilla(Blocks.RED_SANDSTONE).fullBlockItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY)
            .slab()
            .stairs()
            .stoneWall()
            /*.stoneFence().fenceFallback(Blocks.ACACIA_FENCE)*/
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.ACACIA_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.ACACIA_PRESSURE_PLATE)
            .build();

    // Soil - Sand

    public static final BlockSet.WithSlabAndStairs SAND =
        BlockSet.builder("sand").mineableWithShovel().nonVolatileShapeTag(BlockTags.TRIGGERS_AMBIENT_DESERT_DRY_VEGETATION_BLOCK_SOUNDS).nonVolatileShapeTag(BlockTags.TRIGGERS_AMBIENT_DESERT_SAND_BLOCK_SOUNDS).nonVolatileShapeTag(BlockTags.ARMADILLO_SPAWNABLE_ON).nonVolatileShapeTag(BlockTags.AZALEA_GROWS_ON).nonVolatileShapeTag(BlockTags.SUPPORTS_SUGAR_CANE).nonVolatileShapeTag(BlockTags.SUPPORTS_BAMBOO).nonVolatileShapeTag(BlockTags.CAMEL_SAND_STEP_SOUND_BLOCKS).nonVolatileShapeTag(BlockTags.SUPPORTS_DRY_VEGETATION).nonVolatileShapeTag(BlockTags.SUPPORTS_CACTUS).nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.SAND)
            .slab().slabFactoryConstructor(properties -> new SandSlabBlock(((ColoredFallingBlock) Blocks.SAND).dustColor, properties)).slabFallback(Blocks.SANDSTONE_SLAB)
            .stairs().stairsFactoryConstructor((properties, baseState) -> new SandStairBlock(baseState, ((ColoredFallingBlock) Blocks.SAND).dustColor, properties)).stairsFallback(Blocks.SANDSTONE_STAIRS)
            .build();

    // public static final BlockSet.WithButtonAndPressurePlate SANDSTONE =
    //     BlockSet.builder("sandstone").mineableWithPickaxe()
    //         .fullBlockOnlyForDataGeneration().vanilla(Blocks.SANDSTONE)
    //         .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.BIRCH_BUTTON)
    //         .stonePressurePlate().pressurePlateFallback(Blocks.BIRCH_PRESSURE_PLATE)
    //         .build();

    public static final BlockSet.WithStairs CUT_SANDSTONE =
        BlockSet.builder("cut_sandstone").mineableWithPickaxe()
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.CUT_SANDSTONE)
            .stairs().stairsFallback(Blocks.SANDSTONE_STAIRS)
            // .stoneWall().wallFallback(Blocks.SANDSTONE_WALL)
            // .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.BIRCH_BUTTON)
            // .stonePressurePlate().pressurePlateFallback(Blocks.BIRCH_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithWallAndButtonAndPressurePlate SMOOTH_SANDSTONE =
        BlockSet.builder("smooth_sandstone").mineableWithPickaxe()
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.SMOOTH_SANDSTONE).fullBlockModelProvider(block -> TexturedModel.CUBE.get(block).updateTextures(mappings -> {
                mappings.put(TextureSlot.ALL, TextureMapping.getBlockTexture(Blocks.SANDSTONE, "_top"));
                mappings.put(TextureSlot.WALL, TextureMapping.getBlockTexture(Blocks.SANDSTONE, "_top"));
            }))
            .stoneWall().wallFallback(Blocks.SANDSTONE_WALL)
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.BIRCH_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.BIRCH_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithFullBlockAndSlabAndStairsAndWallAndButtonAndPressurePlate ROUGH_SANDSTONE =
        BlockSet.builder("rough_sandstone").mineableWithPickaxe()
            .fullBlock().vanilla(Blocks.SANDSTONE).fullBlockModelProvider(block -> TexturedModel.CUBE.get(block).updateTextures(mappings -> {
                mappings.put(TextureSlot.ALL, TextureMapping.getBlockTexture(Blocks.SANDSTONE, "_bottom"));
                mappings.put(TextureSlot.WALL, TextureMapping.getBlockTexture(Blocks.SANDSTONE, "_bottom"));
            })).fullBlockItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY)
            .slab()
            .stairs()
            .stoneWall()
            /*.stoneFence().fenceFallback(Blocks.BIRCH_FENCE)*/
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.BIRCH_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.BIRCH_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithFullBlockAndSlabAndStairsAndWallAndButtonAndPressurePlate SANDSTONE_BRICKS =
        BlockSet.builder("sandstone_bricks").mineableWithPickaxe()
            .fullBlock().vanilla(Blocks.SANDSTONE).fullBlockItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY)
            .slab()
            .stairs()
            .stoneWall()
            /*.stoneFence().fenceFallback(Blocks.BIRCH_FENCE)*/
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.BIRCH_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.BIRCH_PRESSURE_PLATE)
            .build();

    // Soil - Soul

    public static final BlockSet.WithSlabAndStairs SOUL_SOIL =
        BlockSet.builder("soul_soil").mineableWithShovel().nonVolatileShapeTag(BlockTags.SUPPORTS_WITHER_ROSE).nonVolatileShapeTag(BlockTags.INFINIBURN_OVERWORLD)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.NETHERRACK)
            .nonVolatileShapeTag(BlockItemTags.SOUL_FIRE_BASE_BLOCKS).nonVolatileShapeTag(BlockTags.SOUL_SPEED_BLOCKS)
            .nonVolatileShapeTag(BlockTags.SUPPORTS_NETHER_SPROUTS).nonVolatileShapeTag(BlockTags.SUPPORTS_WARPED_FUNGUS).nonVolatileShapeTag(BlockTags.SUPPORTS_WARPED_ROOTS).nonVolatileShapeTag(BlockTags.SUPPORTS_WITHER_ROSE)
            .nonVolatileShapeTag(BlockTags.TRIGGERS_AMBIENT_DRIED_GHAST_BLOCK_SOUNDS)
            .slab().slabFallback(Blocks.DARK_OAK_SLAB)
            .stairs().stairsFallback(Blocks.DARK_OAK_STAIRS)
            .wall().wallFallback(Blocks.MUD_BRICK_WALL)
            .button().blockSetType(BlockSetType.POLISHED_BLACKSTONE).buttonFallback(Blocks.DARK_OAK_BUTTON)
            .pressurePlate().pressurePlateFallback(Blocks.DARK_OAK_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithFullBlockAndSlabAndStairsAndWall SOUL_SANDSTONE =
        BlockSet.builder("soul_sandstone").mineableWithPickaxe()
            .fullBlock().vanilla(Blocks.SOUL_SOIL).fullBlockModelProvider(block -> TexturedModel.CUBE_BOTTOM_TOP.get(block).updateTextures(mappings -> {
                mappings.put(TextureSlot.SIDE, TextureMapping.getBlockTexture(block));
                mappings.put(TextureSlot.TEXTURE, TextureMapping.getBlockTexture(block));
                mappings.put(TextureSlot.WALL, TextureMapping.getBlockTexture(block));
            })).fullBlockItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY)
            .nonVolatileShapeTag(BlockItemTags.SOUL_FIRE_BASE_BLOCKS).nonVolatileShapeTag(BlockTags.SOUL_SPEED_BLOCKS)
            .slab().slabFallback(Blocks.DARK_OAK_SLAB)
            .stairs().stairsFallback(Blocks.DARK_OAK_STAIRS)
            .stoneWall().wallFallback(Blocks.MUD_BRICK_WALL)
            /*.stoneFence().fenceFallback(Blocks.DARK_OAK_FENCE)*/
            // .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.DARK_OAK_BUTTON)
            // .stonePressurePlate().pressurePlateFallback(Blocks.DARK_OAK_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithFullBlockAndSlabAndStairs CUT_SOUL_SANDSTONE =
        BlockSet.builder("cut_soul_sandstone").mineableWithPickaxe()
            .fullBlock().vanilla(Blocks.SOUL_SOIL).fullBlockModelProvider(block -> TexturedModel.COLUMN.get(block).updateTextures(mappings -> {
                mappings.put(TextureSlot.END, TextureMapping.getBlockTexture(SOUL_SANDSTONE.fullBlockNMS(), "_top"));
                mappings.put(TextureSlot.SIDE, TextureMapping.getBlockTexture(block));
                mappings.put(TextureSlot.TEXTURE, TextureMapping.getBlockTexture(block));
                mappings.put(TextureSlot.WALL, TextureMapping.getBlockTexture(block));
            })).fullBlockItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY)
            .nonVolatileShapeTag(BlockItemTags.SOUL_FIRE_BASE_BLOCKS).nonVolatileShapeTag(BlockTags.SOUL_SPEED_BLOCKS)
            .slab().slabFallback(Blocks.DARK_OAK_SLAB)
            .stairs().stairsFallback(Blocks.DARK_OAK_STAIRS)
            // .stoneWall().wallFallback(Blocks.MUD_BRICK_WALL)
            /*.stoneFence().fenceFallback(Blocks.DARK_OAK_FENCE)*/
            // .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.DARK_OAK_BUTTON)
            // .stonePressurePlate().pressurePlateFallback(Blocks.DARK_OAK_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithFullBlockAndSlabAndStairsAndWallAndButtonAndPressurePlate SMOOTH_SOUL_SANDSTONE =
        BlockSet.builder("smooth_soul_sandstone").mineableWithPickaxe()
            .fullBlock().vanilla(Blocks.SOUL_SOIL).fullBlockModelProvider(block -> TexturedModel.CUBE.get(block).updateTextures(mappings -> {
                mappings.put(TextureSlot.ALL, TextureMapping.getBlockTexture(SOUL_SANDSTONE.fullBlockNMS(), "_top"));
                mappings.put(TextureSlot.WALL, TextureMapping.getBlockTexture(SOUL_SANDSTONE.fullBlockNMS(), "_top"));
            })).fullBlockItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY)
            .nonVolatileShapeTag(BlockItemTags.SOUL_FIRE_BASE_BLOCKS).nonVolatileShapeTag(BlockTags.SOUL_SPEED_BLOCKS)
            .slab().slabFallback(Blocks.DARK_OAK_SLAB)
            .stairs().stairsFallback(Blocks.DARK_OAK_STAIRS)
            .stoneWall().wallFallback(Blocks.MUD_BRICK_WALL)
            /*.stoneFence().fenceFallback(Blocks.DARK_OAK_FENCE)*/
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.DARK_OAK_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.DARK_OAK_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithFullBlockAndSlabAndStairsAndWallAndButtonAndPressurePlate ROUGH_SOUL_SANDSTONE =
        BlockSet.builder("rough_soul_sandstone").mineableWithPickaxe()
            .fullBlock().vanilla(Blocks.SOUL_SOIL).fullBlockModelProvider(block -> TexturedModel.CUBE.get(block).updateTextures(mappings -> {
                mappings.put(TextureSlot.ALL, TextureMapping.getBlockTexture(SOUL_SANDSTONE.fullBlockNMS(), "_bottom"));
                mappings.put(TextureSlot.WALL, TextureMapping.getBlockTexture(SOUL_SANDSTONE.fullBlockNMS(), "_bottom"));
            })).fullBlockItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY)
            .nonVolatileShapeTag(BlockItemTags.SOUL_FIRE_BASE_BLOCKS).nonVolatileShapeTag(BlockTags.SOUL_SPEED_BLOCKS)
            .slab().slabFallback(Blocks.DARK_OAK_SLAB)
            .stairs().stairsFallback(Blocks.DARK_OAK_STAIRS)
            .stoneWall().wallFallback(Blocks.MUD_BRICK_WALL)
            /*.stoneFence().fenceFallback(Blocks.DARK_OAK_FENCE)*/
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.DARK_OAK_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.DARK_OAK_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithFullBlockAndSlabAndStairsAndWallAndButtonAndPressurePlate SOUL_SANDSTONE_BRICKS =
        BlockSet.builder("soul_sandstone_bricks").mineableWithPickaxe()
            .fullBlock().vanilla(Blocks.SOUL_SOIL).fullBlockItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY)
            .nonVolatileShapeTag(BlockItemTags.SOUL_FIRE_BASE_BLOCKS).nonVolatileShapeTag(BlockTags.SOUL_SPEED_BLOCKS)
            .slab().slabFallback(Blocks.DARK_OAK_SLAB)
            .stairs().stairsFallback(Blocks.DARK_OAK_STAIRS)
            .stoneWall().wallFallback(Blocks.MUD_BRICK_WALL)
            /*.stoneFence().fenceFallback(Blocks.DARK_OAK_FENCE)*/
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.DARK_OAK_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.DARK_OAK_PRESSURE_PLATE)
            .build();

    public static final SuCraftBlockType CHISELED_SOUL_SANDSTONE = blockType("chiseled_soul_sandstone")
        .fullBlock(Blocks.SOUL_SOIL)
        .dataGenerateModel((factory, block) ->
            factory.addBlockCubeColumn(
                block,
                block.builtInRegistryHolder().key().identifier().withPrefix("block/"),
                SOUL_SANDSTONE.fullBlockType().identifier.withSuffix("_top").withPrefix("block/")
            )
        ).mineableWithPickaxe()
        .dataGenerateItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY)
        .dataGenerateTag(BlockItemTags.SOUL_FIRE_BASE_BLOCKS)
        .dataGenerateTag(BlockTags.SOUL_SPEED_BLOCKS);

    // Stone / Andesite

    private static BlockSet.WithFullBlockAndSlabAndStairs stonePillarSet(
        String fullBlockPath,
        Block vanilla,
        Block slabFallback,
        Block stairsFallback
    ) {
        return BlockSet.builder(fullBlockPath).mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlock().vanilla(vanilla).fullBlockItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY)
            .fullBlockBlockBuild(builder -> builder.factoryNMS(RotatedPillarBlock::new))
            .fullBlockConstructorForDataGeneration(RotatedPillarBlock::new)
            .fullBlockModelProvider(block -> TexturedModel.COLUMN.get(block).updateTextures(mappings -> {
                mappings.put(TextureSlot.END, TextureMapping.getBlockTexture(block, "_top"));
                mappings.put(TextureSlot.SIDE, TextureMapping.getBlockTexture(block));
            }))
            .fullBlockModelCustomGenerator(PlatformDependent.BlockModelGenerators::createColumnGenerator)
            .slab().slabFallback(slabFallback)
            .stairs().stairsFallback(stairsFallback)
            .build();
    }

    public static final BlockSet.WithButtonAndPressurePlate ANDESITE =
        BlockSet.builder("andesite").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.ANDESITE)
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.STONE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.STONE_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithWallAndButtonAndPressurePlate POLISHED_ANDESITE =
        BlockSet.builder("polished_andesite").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.POLISHED_ANDESITE)
            .stoneWall().wallFallback(Blocks.ANDESITE_WALL)
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.STONE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.STONE_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithFullBlockAndSlabAndStairsAndWallAndButtonAndPressurePlate ANDESITE_BRICKS =
        BlockSet.builder("andesite_bricks").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlock().vanilla(Blocks.POLISHED_ANDESITE).fullBlockItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY)
            .slab()
            .stairs()
            .stoneWall().wallFallback(Blocks.ANDESITE_WALL)
            /*.stoneFence().fenceFallback(Blocks.POPLAR_FENCE)*/
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.STONE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.STONE_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithFullBlockAndSlabAndStairsAndWallAndButtonAndPressurePlate ANDESITE_SMALL_BRICKS =
        BlockSet.builder("andesite_small_bricks").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlock().vanilla(Blocks.POLISHED_ANDESITE).fullBlockItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY)
            .slab()
            .stairs()
            .stoneWall().wallFallback(Blocks.ANDESITE_WALL)
            /*.stoneFence().fenceFallback(Blocks.POPLAR_FENCE)*/
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.STONE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.STONE_PRESSURE_PLATE)
            .build();

    public static final SuCraftBlockType CHISELED_ANDESITE_BRICKS = blockType("chiseled_andesite_bricks")
        .fullBlock(Blocks.POLISHED_ANDESITE)
        .mineableWithPickaxe()
        .dataGenerateTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
        .dataGenerateItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY);

    public static final BlockSet.WithFullBlockAndSlabAndStairs ANDESITE_PILLAR = stonePillarSet(
        "andesite_pillar",
        Blocks.POLISHED_ANDESITE,
        Blocks.POLISHED_ANDESITE_SLAB,
        Blocks.POLISHED_ANDESITE_STAIRS
    );

    // Stone - Basalt

    public static final BlockSet.WithSlabAndStairs BASALT =
        BlockSet.builder("basalt").mineableWithPickaxe()
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.BASALT)
            .fullBlockModelProvider(block -> TexturedModel.COLUMN.get(block).updateTextures(mappings -> {
                mappings.put(TextureSlot.END, TextureMapping.getBlockTexture(Blocks.BASALT, "_top"));
                mappings.put(TextureSlot.SIDE, TextureMapping.getBlockTexture(Blocks.BASALT, "_side"));
            }))
            .slab().slabFallback(Blocks.COBBLED_DEEPSLATE_SLAB)
            .stairs().stairsFallback(Blocks.COBBLED_DEEPSLATE_STAIRS)
            .build();

    public static final BlockSet.WithSlabAndStairs POLISHED_BASALT =
        BlockSet.builder("polished_basalt").mineableWithPickaxe()
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.POLISHED_BASALT)
            .fullBlockModelProvider(block -> TexturedModel.COLUMN.get(block).updateTextures(mappings -> {
                mappings.put(TextureSlot.END, TextureMapping.getBlockTexture(Blocks.POLISHED_BASALT, "_top"));
                mappings.put(TextureSlot.SIDE, TextureMapping.getBlockTexture(Blocks.POLISHED_BASALT, "_side"));
            }))
            .slab().slabFallback(Blocks.STONE_SLAB)
            .stairs().stairsFallback(Blocks.STONE_STAIRS)
            .build();

    public static final BlockSet.WithSlabAndStairsAndWallAndButtonAndPressurePlate SMOOTH_BASALT =
        BlockSet.builder("smooth_basalt").mineableWithPickaxe()
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.SMOOTH_BASALT)
            .slab().slabFallback(Blocks.BLACKSTONE_SLAB)
            .stairs().stairsFallback(Blocks.BLACKSTONE_STAIRS)
            .stoneWall().wallFallback(Blocks.BLACKSTONE_WALL)
            .stoneButton(BlockSetType.POLISHED_BLACKSTONE).buttonFallback(Blocks.POLISHED_BLACKSTONE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.POLISHED_BLACKSTONE_PRESSURE_PLATE)
            .build();

    // Stone / Blackstone

    public static final BlockSet.WithButtonAndPressurePlate BLACKSTONE =
        BlockSet.builder("blackstone").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.BLACKSTONE)
            .stoneButton(BlockSetType.POLISHED_BLACKSTONE).buttonFallback(Blocks.POLISHED_BLACKSTONE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.POLISHED_BLACKSTONE_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithButtonAndPressurePlate POLISHED_BLACKSTONE_BRICKS =
        BlockSet.builder("polished_blackstone_bricks").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.POLISHED_BLACKSTONE_BRICKS)
            .stoneButton(BlockSetType.POLISHED_BLACKSTONE).buttonFallback(Blocks.POLISHED_BLACKSTONE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.POLISHED_BLACKSTONE_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithButtonAndPressurePlate CRACKED_POLISHED_BLACKSTONE_BRICKS =
        BlockSet.builder("cracked_polished_blackstone_bricks").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS)
            .slab().slabFallback(Blocks.POLISHED_BLACKSTONE_BRICK_SLAB)
            .stairs().stairsFallback(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS)
            .stoneWall().wallFallback(Blocks.POLISHED_BLACKSTONE_BRICK_WALL)
            .stoneButton(BlockSetType.POLISHED_BLACKSTONE).buttonFallback(Blocks.POLISHED_BLACKSTONE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.POLISHED_BLACKSTONE_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithSlabAndStairsAndWallAndButtonAndPressurePlate GILDED_BLACKSTONE =
        BlockSet.builder("gilded_blackstone").mineableWithPickaxe().tag(BlockTags.GUARDED_BY_PIGLINS).itemTag(ItemTags.PIGLIN_LOVED)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.GILDED_BLACKSTONE)
            .slab().slabFallback(Blocks.BLACKSTONE_SLAB)
            .stairs().stairsFallback(Blocks.BLACKSTONE_STAIRS)
            .stoneWall().wallFallback(Blocks.BLACKSTONE_WALL)
            .stoneButton(BlockSetType.POLISHED_BLACKSTONE).buttonFallback(Blocks.POLISHED_BLACKSTONE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.POLISHED_BLACKSTONE_PRESSURE_PLATE)
            .build();

    // Stone / Calcite

    public static final BlockSet.WithSlabAndStairsAndWallAndButtonAndPressurePlate CALCITE =
        BlockSet.builder("calcite").mineableWithPickaxe()
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.CALCITE)
            /*.stoneFence().fenceFallback(Blocks.PALE_OAK_FENCE)*/
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.PALE_OAK_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.PALE_OAK_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithFullBlockAndSlabAndStairsAndWallAndButtonAndPressurePlate POLISHED_CALCITE =
        BlockSet.builder("polished_calcite").mineableWithPickaxe()
            .fullBlock().vanilla(Blocks.POLISHED_CALCITE).fullBlockItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY)
            .slab().slabFallback(Blocks.POLISHED_CALCITE_SLAB)
            .stairs().stairsFallback(Blocks.POLISHED_CALCITE_STAIRS)
            .stoneWall().wallFallback(Blocks.POLISHED_CALCITE_WALL)
            /*.stoneFence().fenceFallback(Blocks.PALE_OAK_FENCE)*/
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.PALE_OAK_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.PALE_OAK_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithFullBlockAndSlabAndStairsAndWallAndButtonAndPressurePlate CALCITE_BRICKS =
        BlockSet.builder("calcite_bricks").mineableWithPickaxe()
            .fullBlock().vanilla(Blocks.POLISHED_CALCITE_BRICKS).fullBlockItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY)
            .slab().slabFallback(Blocks.POLISHED_CALCITE_BRICK_SLAB)
            .stairs().stairsFallback(Blocks.POLISHED_CALCITE_BRICK_STAIRS)
            .stoneWall().wallFallback(Blocks.POLISHED_CALCITE_BRICK_WALL)
            /*.stoneFence().fenceFallback(Blocks.PALE_OAK_FENCE)*/
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.PALE_OAK_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.PALE_OAK_PRESSURE_PLATE)
            .build();

    public static final SuCraftBlockType CHISELED_CALCITE_BRICKS = blockType("chiseled_calcite_bricks")
        .fullBlock(Blocks.POLISHED_CALCITE_BRICKS)
        .mineableWithPickaxe()
        .dataGenerateItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY);

    public static final BlockSet.WithFullBlockAndSlabAndStairs CALCITE_PILLAR = stonePillarSet(
        "calcite_pillar",
        Blocks.CALCITE_PILLAR,
        Blocks.POLISHED_CALCITE_SLAB,
        Blocks.POLISHED_CALCITE_STAIRS
    );

    // Stone / Cinnabar

    public static final BlockSet.WithButtonAndPressurePlate CINNABAR =
        BlockSet.builder("cinnabar").mineableWithPickaxe()
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.CINNABAR)
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.MANGROVE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.MANGROVE_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithButtonAndPressurePlate POLISHED_CINNABAR =
        BlockSet.builder("polished_cinnabar").mineableWithPickaxe()
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.POLISHED_CINNABAR)
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.MANGROVE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.MANGROVE_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithButtonAndPressurePlate CINNABAR_BRICKS =
        BlockSet.builder("cinnabar_bricks").mineableWithPickaxe()
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.CINNABAR_BRICKS)
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.MANGROVE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.MANGROVE_PRESSURE_PLATE)
            .build();

    // Stone / Clay bricks

    public static final BlockSet.WithButtonAndPressurePlate BRICKS =
        BlockSet.builder("bricks").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.BRICKS)
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.MANGROVE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.MANGROVE_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithFullBlockAndSlabAndStairsAndWallAndButtonAndPressurePlate RECESSED_BRICKS =
        BlockSet.builder("recessed_bricks").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlock().vanilla(Blocks.BRICKS).fullBlockItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY)
            .slab()
            .stairs()
            .stoneWall()
            /*.stoneFence().fenceFallback(Blocks.MANGROVE_FENCE)*/
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.MANGROVE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.MANGROVE_PRESSURE_PLATE)
            .build();

    // Stone / Cobblestone

    public static final BlockSet.WithButtonAndPressurePlate COBBLESTONE =
        BlockSet.builder("cobblestone").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.COBBLESTONE)
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.STONE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.STONE_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithButtonAndPressurePlate MOSSY_COBBLESTONE =
        BlockSet.builder("mossy_cobblestone").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.MOSSY_COBBLESTONE)
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.STONE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.STONE_PRESSURE_PLATE)
            .build();

    // Stone / Concrete

    public static final Family.DyeColor<BlockSet.WithSlabAndStairs> CONCRETE_POWDER =
        new Family.DyeColor<>(dyeColor ->
            BlockSet.builder(dyeColor.getSerializedName() + "_concrete_powder").mineableWithShovel().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
                .fullBlockOnlyForDataGeneration().vanilla(Blocks.CONCRETE_POWDER.pick(dyeColor))
                .slab().slabFactoryConstructor(properties -> new ConcretePowderSlabBlock(Blocks.CONCRETE_SLAB.pick(dyeColor), properties)).slabFallback(Blocks.WOOL_SLAB.pick(dyeColor)).slabTag(SuCraftBlockItemTags.CONCRETE_POWDER_SLABS)
                .stairs().stairsFactoryConstructor((properties, baseState) -> new ConcretePowderStairBlock(baseState, Blocks.CONCRETE_STAIRS.pick(dyeColor), properties)).stairsFallback(Blocks.WOOL_STAIRS.pick(dyeColor)).stairsTag(SuCraftBlockItemTags.CONCRETE_POWDER_STAIRS)
                .build()
        );

    @SuppressWarnings("DuplicateBranchesInSwitch")
    private static Block wallFallbackForSmoothDyeColor(DyeColor dyeColor) {
        return switch (dyeColor) {
            case BLACK -> Blocks.BLACKSTONE_WALL;
            case BLUE -> Blocks.PRISMARINE_WALL;
            case BROWN -> Blocks.MUD_BRICK_WALL;
            case CYAN -> Blocks.PRISMARINE_WALL;
            case GRAY -> Blocks.POLISHED_TUFF_WALL;
            case GREEN -> Blocks.MOSSY_COBBLESTONE_WALL;
            case LIGHT_BLUE -> Blocks.PRISMARINE_WALL;
            case LIGHT_GRAY -> Blocks.ANDESITE_WALL;
            case LIME -> Blocks.MOSSY_COBBLESTONE_WALL;
            case MAGENTA -> Blocks.CINNABAR_WALL;
            case ORANGE -> Blocks.RED_SANDSTONE_WALL;
            case PINK -> Blocks.CINNABAR_WALL;
            case PURPLE -> Blocks.CINNABAR_WALL;
            case RED -> Blocks.POLISHED_CINNABAR_WALL;
            case WHITE -> Blocks.DIORITE_WALL;
            case YELLOW -> Blocks.POLISHED_SULFUR_WALL;
        };
    }

    @SuppressWarnings("DuplicateBranchesInSwitch")
    private static Block buttonFallbackForSmoothDyeColor(DyeColor dyeColor) {
        return switch (dyeColor) {
            case BLACK -> Blocks.POLISHED_BLACKSTONE_BUTTON;
            case BLUE -> Blocks.WARPED_BUTTON;
            case BROWN -> Blocks.SPRUCE_BUTTON;
            case CYAN -> Blocks.WARPED_BUTTON;
            case GRAY -> Blocks.STONE_BUTTON;
            case GREEN -> Blocks.WARPED_BUTTON;
            case LIGHT_BLUE -> Blocks.WARPED_BUTTON;
            case LIGHT_GRAY -> Blocks.STONE_BUTTON;
            case LIME -> Blocks.WARPED_BUTTON;
            case MAGENTA -> Blocks.CHERRY_BUTTON;
            case ORANGE -> Blocks.ACACIA_BUTTON;
            case PINK -> Blocks.CHERRY_BUTTON;
            case PURPLE -> Blocks.CRIMSON_BUTTON;
            case RED -> Blocks.MANGROVE_BUTTON;
            case WHITE -> Blocks.PALE_OAK_BUTTON;
            case YELLOW -> Blocks.BAMBOO_BUTTON;
        };
    }

    @SuppressWarnings("DuplicateBranchesInSwitch")
    private static Block pressurePlateFallbackForSmoothDyeColor(DyeColor dyeColor) {
        return switch (dyeColor) {
            case BLACK -> Blocks.POLISHED_BLACKSTONE_PRESSURE_PLATE;
            case BLUE -> Blocks.WARPED_PRESSURE_PLATE;
            case BROWN -> Blocks.SPRUCE_PRESSURE_PLATE;
            case CYAN -> Blocks.WARPED_PRESSURE_PLATE;
            case GRAY -> Blocks.STONE_PRESSURE_PLATE;
            case GREEN -> Blocks.WARPED_PRESSURE_PLATE;
            case LIGHT_BLUE -> Blocks.WARPED_PRESSURE_PLATE;
            case LIGHT_GRAY -> Blocks.STONE_PRESSURE_PLATE;
            case LIME -> Blocks.WARPED_PRESSURE_PLATE;
            case MAGENTA -> Blocks.CHERRY_PRESSURE_PLATE;
            case ORANGE -> Blocks.ACACIA_PRESSURE_PLATE;
            case PINK -> Blocks.CHERRY_PRESSURE_PLATE;
            case PURPLE -> Blocks.CRIMSON_PRESSURE_PLATE;
            case RED -> Blocks.MANGROVE_PRESSURE_PLATE;
            case WHITE -> Blocks.PALE_OAK_PRESSURE_PLATE;
            case YELLOW -> Blocks.BAMBOO_PRESSURE_PLATE;
        };
    }

    public static final Family.DyeColor<BlockSet.WithWallAndButtonAndPressurePlate> CONCRETE =
        new Family.DyeColor<>(dyeColor ->
            BlockSet.builder(dyeColor.getSerializedName() + "_concrete").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
                .fullBlockOnlyForDataGeneration().vanilla(Blocks.CONCRETE.pick(dyeColor))
                .stoneWall().wallFallback(wallFallbackForSmoothDyeColor(dyeColor)).wallTag(SuCraftBlockItemTags.CONCRETE_WALLS)
                .stoneButton().blockSetType(BlockSetType.STONE).buttonFallback(buttonFallbackForSmoothDyeColor(dyeColor)).buttonTag(SuCraftBlockItemTags.CONCRETE_BUTTONS)
                .stonePressurePlate().pressurePlateFallback(pressurePlateFallbackForSmoothDyeColor(dyeColor)).pressurePlateTag(SuCraftBlockItemTags.CONCRETE_PRESSURE_PLATES)
                .build()
        );

    // Stone / Deepslate

    public static final BlockSet.WithButtonAndPressurePlate COBBLED_DEEPSLATE =
        BlockSet.builder("cobbled_deepslate").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.COBBLED_DEEPSLATE)
            .stoneButton(BlockSetType.POLISHED_BLACKSTONE).buttonFallback(Blocks.POLISHED_BLACKSTONE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.POLISHED_BLACKSTONE_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithSlabAndStairsAndWallAndButtonAndPressurePlate DEEPSLATE =
        BlockSet.builder("deepslate").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.DEEPSLATE)
            .slab().slabFallback(Blocks.COBBLED_DEEPSLATE_SLAB)
            .stairs().stairsFallback(Blocks.COBBLED_DEEPSLATE_STAIRS)
            .stoneWall().wallFallback(Blocks.COBBLED_DEEPSLATE_WALL)
            /*.stoneFence().fenceFallback(Blocks.NETHER_BRICK_FENCE)*/
            .stoneButton(BlockSetType.POLISHED_BLACKSTONE).buttonFallback(Blocks.POLISHED_BLACKSTONE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.POLISHED_BLACKSTONE_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithButtonAndPressurePlate POLISHED_DEEPSLATE =
        BlockSet.builder("polished_deepslate").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.POLISHED_DEEPSLATE)
            .stoneButton(BlockSetType.POLISHED_BLACKSTONE).buttonFallback(Blocks.POLISHED_BLACKSTONE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.POLISHED_BLACKSTONE_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithButtonAndPressurePlate DEEPSLATE_BRICKS =
        BlockSet.builder("deepslate_bricks").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.DEEPSLATE_BRICKS)
            .stoneButton(BlockSetType.POLISHED_BLACKSTONE).buttonFallback(Blocks.POLISHED_BLACKSTONE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.POLISHED_BLACKSTONE_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithButtonAndPressurePlate DEEPSLATE_TILES =
        BlockSet.builder("deepslate_tiles").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.DEEPSLATE_TILES)
            .stoneButton(BlockSetType.POLISHED_BLACKSTONE).buttonFallback(Blocks.POLISHED_BLACKSTONE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.POLISHED_BLACKSTONE_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithButtonAndPressurePlate CRACKED_DEEPSLATE_BRICKS =
        BlockSet.builder("cracked_deepslate_bricks").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.CRACKED_DEEPSLATE_BRICKS)
            .slab().slabFallback(Blocks.DEEPSLATE_BRICK_SLAB)
            .stairs().stairsFallback(Blocks.DEEPSLATE_BRICK_STAIRS)
            .stoneWall().wallFallback(Blocks.DEEPSLATE_BRICK_WALL)
            .stoneButton(BlockSetType.POLISHED_BLACKSTONE).buttonFallback(Blocks.POLISHED_BLACKSTONE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.POLISHED_BLACKSTONE_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithButtonAndPressurePlate CRACKED_DEEPSLATE_TILES =
        BlockSet.builder("cracked_deepslate_tiles").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.CRACKED_DEEPSLATE_TILES)
            .slab().slabFallback(Blocks.DEEPSLATE_TILE_SLAB)
            .stairs().stairsFallback(Blocks.DEEPSLATE_TILE_STAIRS)
            .stoneWall().wallFallback(Blocks.DEEPSLATE_TILE_WALL)
            .stoneButton(BlockSetType.POLISHED_BLACKSTONE).buttonFallback(Blocks.POLISHED_BLACKSTONE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.POLISHED_BLACKSTONE_PRESSURE_PLATE)
            .build();

    public static final SuCraftBlockType WARDEN_CHISELED_DEEPSLATE = blockType("warden_chiseled_deepslate")
        .fullBlock(Blocks.CHISELED_DEEPSLATE)
        .mineableWithPickaxe()
        .dataGenerateTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
        .dataGenerateItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY);

    // Stone / Diorite

    public static final BlockSet.WithButtonAndPressurePlate DIORITE =
        BlockSet.builder("diorite").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.DIORITE)
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.PALE_OAK_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.PALE_OAK_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithWallAndButtonAndPressurePlate POLISHED_DIORITE =
        BlockSet.builder("polished_diorite").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.POLISHED_DIORITE)
            .stoneWall().wallFallback(Blocks.DIORITE_WALL)
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.PALE_OAK_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.PALE_OAK_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithFullBlockAndSlabAndStairsAndWallAndButtonAndPressurePlate DIORITE_BRICKS =
        BlockSet.builder("diorite_bricks").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlock().vanilla(Blocks.POLISHED_DIORITE).fullBlockItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY)
            .slab()
            .stairs()
            .stoneWall().wallFallback(Blocks.DIORITE_WALL)
            /*.stoneFence().fenceFallback(Blocks.PALE_OAK_FENCE)*/
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.PALE_OAK_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.PALE_OAK_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithFullBlockAndSlabAndStairsAndWallAndButtonAndPressurePlate DIORITE_SMALL_BRICKS =
        BlockSet.builder("diorite_small_bricks").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlock().vanilla(Blocks.POLISHED_DIORITE).fullBlockItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY)
            .slab()
            .stairs()
            .stoneWall().wallFallback(Blocks.DIORITE_WALL)
            /*.stoneFence().fenceFallback(Blocks.PALE_OAK_FENCE)*/
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.PALE_OAK_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.PALE_OAK_PRESSURE_PLATE)
            .build();

    public static final SuCraftBlockType CHISELED_DIORITE_BRICKS = blockType("chiseled_diorite_bricks")
        .fullBlock(Blocks.POLISHED_DIORITE)
        .mineableWithPickaxe()
        .dataGenerateTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
        .dataGenerateItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY);

    public static final BlockSet.WithFullBlockAndSlabAndStairs DIORITE_PILLAR = stonePillarSet(
        "diorite_pillar",
        Blocks.POLISHED_DIORITE,
        Blocks.POLISHED_DIORITE_SLAB,
        Blocks.POLISHED_DIORITE_STAIRS
    );

    // Stone / Dripstone

    public static final BlockSet.WithSlabAndStairsAndWallAndButtonAndPressurePlate DRIPSTONE =
        BlockSet.builder("dripstone").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.DRIPSTONE_BLOCK)
            .slab().slabFallback(Blocks.GRANITE_SLAB)
            .stairs().stairsFallback(Blocks.GRANITE_STAIRS)
            .stoneWall().wallFallback(Blocks.GRANITE_WALL)
            /*.stoneFence().fenceFallback(Blocks.JUNGLE_FENCE)*/
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.JUNGLE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.JUNGLE_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithFullBlockAndSlabAndStairsAndWallAndButtonAndPressurePlate POLISHED_DRIPSTONE =
        BlockSet.builder("polished_dripstone").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlock().vanilla(Blocks.DRIPSTONE_BLOCK).fullBlockItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY)
            .slab().slabFallback(Blocks.POLISHED_GRANITE_SLAB)
            .stairs().stairsFallback(Blocks.POLISHED_GRANITE_STAIRS)
            .stoneWall().wallFallback(Blocks.GRANITE_WALL)
            /*.stoneFence().fenceFallback(Blocks.JUNGLE_FENCE)*/
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.JUNGLE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.JUNGLE_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithFullBlockAndSlabAndStairsAndWallAndButtonAndPressurePlate DRIPSTONE_BRICKS =
        BlockSet.builder("dripstone_bricks").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlock().vanilla(Blocks.DRIPSTONE_BLOCK).fullBlockItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY)
            .slab().slabFallback(Blocks.POLISHED_GRANITE_SLAB)
            .stairs().stairsFallback(Blocks.POLISHED_GRANITE_STAIRS)
            .stoneWall().wallFallback(Blocks.GRANITE_WALL)
            /*.stoneFence().fenceFallback(Blocks.JUNGLE_FENCE)*/
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.JUNGLE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.JUNGLE_PRESSURE_PLATE)
            .build();

    public static final SuCraftBlockType CHISELED_DRIPSTONE_BRICKS = blockType("chiseled_dripstone_bricks")
        .fullBlock(Blocks.DRIPSTONE_BLOCK)
        .mineableWithPickaxe()
        .dataGenerateTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
        .dataGenerateItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY);

    public static final BlockSet.WithFullBlockAndSlabAndStairs DRIPSTONE_PILLAR = stonePillarSet(
        "dripstone_pillar",
        Blocks.DRIPSTONE_BLOCK,
        Blocks.POLISHED_GRANITE_SLAB,
        Blocks.POLISHED_GRANITE_STAIRS
    );

    // Stone / End stone

    public static final BlockSet.WithSlabAndStairsAndWallAndButtonAndPressurePlate END_STONE =
        BlockSet.builder("end_stone").mineableWithPickaxe().tag(BlockTags.DRAGON_IMMUNE)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.END_STONE)
            .nonVolatileShapeTag(BlockTags.SUPPORTS_CHORUS_FLOWER).nonVolatileShapeTag(BlockTags.SUPPORTS_CHORUS_PLANT)
            .slab().slabFallback(Blocks.END_STONE_BRICK_SLAB)
            .stairs().stairsFallback(Blocks.END_STONE_BRICK_STAIRS)
            .stoneWall().wallFallback(Blocks.END_STONE_BRICK_WALL)
            /*.stoneFence().fenceFallback(Blocks.BIRCH_FENCE)*/
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.BIRCH_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.BIRCH_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithButtonAndPressurePlate END_STONE_BRICKS =
        BlockSet.builder("end_stone_bricks").mineableWithPickaxe().tag(BlockTags.DRAGON_IMMUNE)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.END_STONE_BRICKS)
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.BIRCH_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.BIRCH_PRESSURE_PLATE)
            .build();

    public static final SuCraftBlockType CHISELED_END_STONE_BRICKS = blockType("chiseled_end_stone_bricks")
        .fullBlock(Blocks.END_STONE_BRICKS)
        .mineableWithPickaxe()
        .dataGenerateTag(BlockTags.DRAGON_IMMUNE)
        .dataGenerateItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY);

    public static final SuCraftBlockType DRACONIC_END_STONE = blockType("draconic_end_stone")
        .fullBlock(Blocks.END_STONE_BRICKS)
        .mineableWithPickaxe()
        .dataGenerateTag(BlockTags.DRAGON_IMMUNE)
        .dataGenerateItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY);

    // Stone / Granite

    public static final BlockSet.WithButtonAndPressurePlate GRANITE =
        BlockSet.builder("granite").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.GRANITE)
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.JUNGLE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.JUNGLE_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithWallAndButtonAndPressurePlate POLISHED_GRANITE =
        BlockSet.builder("polished_granite").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.POLISHED_GRANITE)
            .stoneWall().wallFallback(Blocks.GRANITE_WALL)
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.JUNGLE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.JUNGLE_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithFullBlockAndSlabAndStairsAndWallAndButtonAndPressurePlate GRANITE_BRICKS =
        BlockSet.builder("granite_bricks").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlock().vanilla(Blocks.POLISHED_GRANITE).fullBlockItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY)
            .slab()
            .stairs()
            .stoneWall()
            /*.stoneFence().fenceFallback(Blocks.JUNGLE_FENCE)*/
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.JUNGLE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.JUNGLE_PRESSURE_PLATE)
            .wallFallback(Blocks.GRANITE_WALL)
            .build();

    public static final BlockSet.WithFullBlockAndSlabAndStairsAndWallAndButtonAndPressurePlate GRANITE_SMALL_BRICKS =
        BlockSet.builder("granite_small_bricks").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlock().vanilla(Blocks.POLISHED_GRANITE).fullBlockItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY)
            .slab()
            .stairs()
            .stoneWall()
            /*.stoneFence().fenceFallback(Blocks.JUNGLE_FENCE)*/
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.JUNGLE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.JUNGLE_PRESSURE_PLATE)
            .wallFallback(Blocks.GRANITE_WALL)
            .build();

    public static final SuCraftBlockType CHISELED_GRANITE_BRICKS = blockType("chiseled_granite_bricks")
        .fullBlock(Blocks.POLISHED_GRANITE)
        .mineableWithPickaxe()
        .dataGenerateTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
        .dataGenerateItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY);

    public static final BlockSet.WithFullBlockAndSlabAndStairs GRANITE_PILLAR = stonePillarSet(
        "granite_pillar",
        Blocks.POLISHED_GRANITE,
        Blocks.POLISHED_GRANITE_SLAB,
        Blocks.POLISHED_GRANITE_STAIRS
    );

    // Stone / Nether bricks

    public static final BlockSet.WithButtonAndPressurePlate NETHER_BRICKS =
        BlockSet.builder("nether_bricks").mineableWithPickaxe()
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.NETHER_BRICKS)
            .stoneButton(BlockSetType.POLISHED_BLACKSTONE).buttonFallback(Blocks.MANGROVE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.MANGROVE_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithFenceAndButtonAndPressurePlate RED_NETHER_BRICKS =
        BlockSet.builder("red_nether_bricks").mineableWithPickaxe()
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.RED_NETHER_BRICKS)
            .stoneFence().fenceFallback(Blocks.MANGROVE_FENCE)
            .stoneButton(BlockSetType.POLISHED_BLACKSTONE).buttonFallback(Blocks.MANGROVE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.MANGROVE_PRESSURE_PLATE)
            .build();

    public static final SuCraftBlockType CHISELED_RED_NETHER_BRICKS = blockType("chiseled_red_nether_bricks")
        .fullBlock(Blocks.RED_NETHER_BRICKS)
        .mineableWithPickaxe()
        .dataGenerateItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY);

    // Stone / Obsidian

    public static final BlockSet.WithSlabAndStairsAndWallAndButtonAndPressurePlate CRYING_OBSIDIAN =
        BlockSet.builder("crying_obsidian").mineableWithPickaxe().nonVolatileShapeTag(BlockTags.DRAGON_IMMUNE)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.CRYING_OBSIDIAN)
            .slab().slabFallback(Blocks.BLACKSTONE_SLAB)
            .stairs().stairsFallback(Blocks.BLACKSTONE_STAIRS)
            .stoneWall().wallFallback(Blocks.BLACKSTONE_WALL)
            .stoneButton(SuCraftBlockSetTypes.OBSIDIAN).buttonFallback(Blocks.POLISHED_BLACKSTONE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.POLISHED_BLACKSTONE_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithSlabAndStairsAndWallAndButtonAndPressurePlate OBSIDIAN =
        BlockSet.builder("obsidian").mineableWithPickaxe().nonVolatileShapeTag(BlockTags.NETHER_PORTAL_FRAME).nonVolatileShapeTag(BlockTags.DRAGON_IMMUNE)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.OBSIDIAN)
            .slab().slabFallback(Blocks.BLACKSTONE_SLAB)
            .stairs().stairsFallback(Blocks.BLACKSTONE_STAIRS)
            .stoneWall().wallFallback(Blocks.BLACKSTONE_WALL)
            .stoneButton(SuCraftBlockSetTypes.OBSIDIAN).buttonFallback(Blocks.POLISHED_BLACKSTONE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.POLISHED_BLACKSTONE_PRESSURE_PLATE)
            .build();

    // Stone / Prismarine

    public static final BlockSet.WithButtonAndPressurePlate PRISMARINE =
        BlockSet.builder("prismarine").mineableWithPickaxe()
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.PRISMARINE)
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.WARPED_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.WARPED_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithWallAndButtonAndPressurePlate DARK_PRISMARINE =
        BlockSet.builder("dark_prismarine").mineableWithPickaxe()
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.DARK_PRISMARINE)
            .stoneWall().wallFallback(Blocks.PRISMARINE_WALL)
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.WARPED_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.WARPED_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithWallAndButtonAndPressurePlate PRISMARINE_BRICKS =
        BlockSet.builder("prismarine_bricks").mineableWithPickaxe()
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.PRISMARINE_BRICKS)
            .stoneWall().wallFallback(Blocks.PRISMARINE_WALL)
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.WARPED_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.WARPED_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithFullBlockAndSlabAndStairsAndWallAndButtonAndPressurePlate ENGRAVED_PRISMARINE_BRICKS =
        BlockSet.builder("engraved_prismarine_bricks").mineableWithPickaxe()
            .fullBlock().vanilla(Blocks.PRISMARINE_BRICKS).fullBlockTag(BlockTags.CONDUIT_EFFECT_BLOCK).fullBlockItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY)
            .slab()
            .stairs()
            .stoneWall().wallFallback(Blocks.PRISMARINE_WALL)
            /*.stoneFence().fenceFallback(Blocks.WARPED_FENCE)*/
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.WARPED_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.WARPED_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithFullBlockAndSlabAndStairsAndWallAndButtonAndPressurePlate PRISMARINE_DIAGONAL_TILES =
        BlockSet.builder("prismarine_diagonal_tiles").mineableWithPickaxe()
            .fullBlock().vanilla(Blocks.PRISMARINE_BRICKS).fullBlockTag(BlockTags.CONDUIT_EFFECT_BLOCK).fullBlockItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY)
            .slab()
            .stairs()
            .stoneWall().wallFallback(Blocks.PRISMARINE_WALL)
            /*.stoneFence().fenceFallback(Blocks.WARPED_FENCE)*/
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.WARPED_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.WARPED_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithFullBlockAndSlabAndStairsAndWallAndButtonAndPressurePlate PRISMARINE_SCALES =
        BlockSet.builder("prismarine_scales").mineableWithPickaxe()
            .fullBlock().vanilla(Blocks.PRISMARINE_BRICKS).fullBlockTag(BlockTags.CONDUIT_EFFECT_BLOCK).fullBlockItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY)
            .slab()
            .stairs()
            .stoneWall().wallFallback(Blocks.PRISMARINE_WALL)
            /*.stoneFence().fenceFallback(Blocks.WARPED_FENCE)*/
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.WARPED_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.WARPED_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithFullBlockAndSlabAndStairsAndWallAndButtonAndPressurePlate PRISMARINE_STONE_BRICKS =
        BlockSet.builder("prismarine_stone_bricks").mineableWithPickaxe()
            .fullBlock().vanilla(Blocks.PRISMARINE_BRICKS).fullBlockTag(BlockTags.CONDUIT_EFFECT_BLOCK).fullBlockItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY)
            .slab()
            .stairs()
            .stoneWall().wallFallback(Blocks.PRISMARINE_WALL)
            /*.stoneFence().fenceFallback(Blocks.WARPED_FENCE)*/
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.WARPED_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.WARPED_PRESSURE_PLATE)
            .build();

    public static final SuCraftBlockType CHISELED_PRISMARINE_BRICKS = blockType("chiseled_prismarine_bricks")
        .fullBlock(Blocks.PRISMARINE_BRICKS)
        .mineableWithPickaxe()
        .dataGenerateTag(BlockTags.CONDUIT_EFFECT_BLOCK)
        .dataGenerateItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY);

    public static final SuCraftBlockType ELDER_CHISELED_PRISMARINE_BRICKS = blockType("elder_chiseled_prismarine_bricks")
        .fullBlock(Blocks.PRISMARINE_BRICKS)
        .mineableWithPickaxe()
        .dataGenerateTag(BlockTags.CONDUIT_EFFECT_BLOCK)
        .dataGenerateItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY);

    // Stone / Purpur

    public static final BlockSet.WithWallAndButtonAndPressurePlate PURPUR_BLOCK =
        BlockSet.builder("purpur_block").mineableWithPickaxe()
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.PURPUR_BLOCK)
            .stoneWall().wallFallback(Blocks.NETHER_BRICK_WALL)
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.CRIMSON_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.CRIMSON_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithSlabAndStairs PURPUR_PILLAR =
        BlockSet.builder("purpur_pillar").mineableWithPickaxe()
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.PURPUR_PILLAR).fullBlockModelProvider(block -> TexturedModel.COLUMN.get(block).updateTextures(mappings -> {
                mappings.put(TextureSlot.BOTTOM, TextureMapping.getBlockTexture(Blocks.PURPUR_PILLAR, "_top"));
                mappings.put(TextureSlot.END, TextureMapping.getBlockTexture(Blocks.PURPUR_PILLAR, "_top"));
                mappings.put(TextureSlot.SIDE, TextureMapping.getBlockTexture(Blocks.PURPUR_PILLAR, "_side"));
                mappings.put(TextureSlot.TOP, TextureMapping.getBlockTexture(Blocks.PURPUR_PILLAR, "_top"));
            }))
            .slab().slabFallback(Blocks.PURPUR_SLAB)
            .stairs().stairsFallback(Blocks.PURPUR_STAIRS)
            // .stoneWall().wallFallback(Blocks.NETHER_BRICK_WALL)
            // .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.CRIMSON_BUTTON)
            // .stonePressurePlate().pressurePlateFallback(Blocks.CRIMSON_PRESSURE_PLATE)
            .build();

    public static final SuCraftBlockType SHULKER_CHISELED_PURPUR = blockType("shulker_chiseled_purpur")
        .fullBlock(Blocks.PURPUR_BLOCK)
        .mineableWithPickaxe()
        .dataGenerateItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY);

    public static final SuCraftBlockType ENDER_CHISELED_PURPUR = blockType("ender_chiseled_purpur")
        .fullBlock(Blocks.PURPUR_BLOCK)
        .mineableWithPickaxe()
        .dataGenerateItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY);

    // Stone / Quartz

    public static final BlockSet.WithWall QUARTZ_BLOCK =
        BlockSet.builder("quartz").mineableWithPickaxe()
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.QUARTZ_BLOCK).fullBlockModelProvider(block -> TexturedModel.COLUMN.get(block).updateTextures(mappings -> {
                // mappings.put(TextureSlot.END, TextureMapping.getBlockTexture(Blocks.QUARTZ_BLOCK, "_top"));
                // mappings.put(TextureSlot.SIDE, TextureMapping.getBlockTexture(Blocks.QUARTZ_BLOCK, "_side"));
                // mappings.put(TextureSlot.TEXTURE, TextureMapping.getBlockTexture(Blocks.QUARTZ_BLOCK, "_top"));
                mappings.put(TextureSlot.WALL, TextureMapping.getBlockTexture(Blocks.QUARTZ_BLOCK, "_side"));
            }))
            .stoneWall().wallFallback(Blocks.DIORITE_WALL)
            // .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.PALE_OAK_BUTTON)
            // .stonePressurePlate().pressurePlateFallback(Blocks.PALE_OAK_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithSlabAndStairsAndWallAndButtonAndPressurePlate QUARTZ_BRICKS =
        BlockSet.builder("quartz_bricks").mineableWithPickaxe()
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.QUARTZ_BRICKS)
            .slab().slabFallback(Blocks.QUARTZ_SLAB)
            .stairs().stairsFallback(Blocks.QUARTZ_STAIRS)
            .stoneWall().wallFallback(Blocks.DIORITE_WALL)
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.PALE_OAK_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.PALE_OAK_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithSlabAndStairs QUARTZ_PILLAR =
        BlockSet.builder("quartz_pillar").mineableWithPickaxe()
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.QUARTZ_PILLAR).fullBlockModelProvider(block -> TexturedModel.COLUMN.get(block).updateTextures(mappings -> {
                mappings.put(TextureSlot.BOTTOM, TextureMapping.getBlockTexture(Blocks.QUARTZ_PILLAR, "_top"));
                mappings.put(TextureSlot.END, TextureMapping.getBlockTexture(Blocks.QUARTZ_PILLAR, "_top"));
                mappings.put(TextureSlot.SIDE, TextureMapping.getBlockTexture(Blocks.QUARTZ_PILLAR, "_side"));
                mappings.put(TextureSlot.TOP, TextureMapping.getBlockTexture(Blocks.QUARTZ_PILLAR, "_top"));
            }))
            .slab().slabFallback(Blocks.QUARTZ_SLAB)
            .stairs().stairsFallback(Blocks.QUARTZ_STAIRS)
            // .stoneWall().wallFallback(Blocks.DIORITE_WALL)
            // .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.PALE_OAK_BUTTON)
            // .stonePressurePlate().pressurePlateFallback(Blocks.PALE_OAK_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithSlabAndStairsAndWall CHISELED_QUARTZ_BLOCK =
        BlockSet.builder("chiseled_quartz_block").mineableWithPickaxe()
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.CHISELED_QUARTZ_BLOCK)
            .slab().slabFallback(Blocks.QUARTZ_SLAB)
            .stairs().stairsFallback(Blocks.QUARTZ_STAIRS)
            .stoneWall().wallFallback(Blocks.DIORITE_WALL)
            // .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.PALE_OAK_BUTTON)
            // .stonePressurePlate().pressurePlateFallback(Blocks.PALE_OAK_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithWallAndButtonAndPressurePlate SMOOTH_QUARTZ =
        BlockSet.builder("smooth_quartz").mineableWithPickaxe()
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.SMOOTH_QUARTZ)
            .fullBlockModelProvider(block -> TexturedModel.CUBE.get(block).updateTextures(mappings -> {
                mappings.put(TextureSlot.ALL, TextureMapping.getBlockTexture(Blocks.QUARTZ_BLOCK, "_bottom"));
                mappings.put(TextureSlot.WALL, TextureMapping.getBlockTexture(Blocks.QUARTZ_BLOCK, "_bottom"));
            }))
            .stoneWall().wallFallback(Blocks.DIORITE_WALL)
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.PALE_OAK_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.PALE_OAK_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithFullBlockAndSlabAndStairsAndWallAndButtonAndPressurePlate QUARTZ_SPIRAL_MEANDER =
        BlockSet.builder("quartz_spiral_meander").mineableWithPickaxe()
            .fullBlock().vanilla(Blocks.CHISELED_QUARTZ_BLOCK).fullBlockModelProvider(block -> TexturedModel.CUBE.get(block).updateTextures(mappings -> {
                mappings.put(TextureSlot.ALL, TextureMapping.getBlockTexture(Blocks.CHISELED_QUARTZ_BLOCK, "_top"));
                mappings.put(TextureSlot.WALL, TextureMapping.getBlockTexture(Blocks.CHISELED_QUARTZ_BLOCK, "_top"));
            })).fullBlockItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY)
            .slab().slabFallback(Blocks.QUARTZ_SLAB)
            .stairs().stairsFallback(Blocks.QUARTZ_STAIRS)
            .stoneWall().wallFallback(Blocks.DIORITE_WALL)
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.PALE_OAK_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.PALE_OAK_PRESSURE_PLATE)
            .build();

    public static final SuCraftBlockType GHASTLY_CHISELED_QUARTZ_BLOCK = blockType("ghastly_chiseled_quartz_block")
        .fullBlock(Blocks.CHISELED_QUARTZ_BLOCK)
        .mineableWithPickaxe()
        .dataGenerateItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY);

    // Stone / Regular

    public static final BlockSet.WithWall STONE =
        BlockSet.builder("stone").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.STONE)
            .stoneWall().wallFallback(Blocks.ANDESITE_WALL)
            .build();

    public static final BlockSet.WithButtonAndPressurePlate STONE_BRICKS =
        BlockSet.builder("stone_bricks").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.STONE_BRICKS)
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.STONE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.STONE_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithSlabAndStairsAndWallAndButtonAndPressurePlate CRACKED_STONE_BRICKS =
        BlockSet.builder("cracked_stone_bricks").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.CRACKED_STONE_BRICKS)
            .slab().slabFallback(Blocks.STONE_BRICK_SLAB)
            .stairs().stairsFallback(Blocks.STONE_BRICK_STAIRS)
            .stoneWall().wallFallback(Blocks.STONE_BRICK_WALL)
            /*.stoneFence().fenceFallback(Blocks.POPLAR_FENCE)*/
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.STONE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.STONE_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithButtonAndPressurePlate MOSSY_STONE_BRICKS =
        BlockSet.builder("mossy_stone_bricks").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.MOSSY_STONE_BRICKS)
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.STONE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.STONE_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithSlabAndStairsAndWallAndButtonAndPressurePlate CHISELED_STONE_BRICKS =
        BlockSet.builder("chiseled_stone_bricks").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.CHISELED_STONE_BRICKS)
            .slab().slabFallback(Blocks.STONE_BRICK_SLAB)
            .stairs().stairsFallback(Blocks.STONE_BRICK_STAIRS)
            .stoneWall().wallFallback(Blocks.STONE_BRICK_WALL)
            /*.stoneFence().fenceFallback(Blocks.POPLAR_FENCE)*/
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.STONE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.STONE_PRESSURE_PLATE)
            .build();

    public static final SuCraftBlockType SCULPTED_STONE_BRICKS = blockType("sculpted_stone_bricks")
        .fullBlock(Blocks.CHISELED_STONE_BRICKS)
        .mineableWithPickaxe()
        .dataGenerateTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
        .dataGenerateItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY);

    private static SuCraftBlockType infested(
        String path,
        Block vanilla,
        Supplier<Block> hostBlock,
        Supplier<Block> hostBlockForDataGeneration
    ) {
        var type = blockType(path)
            .fullBlock(vanilla)
            .blockBuild(builder -> builder.factoryNMS(properties -> new InfestedBlock(hostBlock.get(), properties)));
        type.dataGenerateBlockLootTable(factory -> factory.add(provider -> provider.otherWhenSilkTouch(type.getNMS(), hostBlockForDataGeneration.get())));
        type.dataGenerateModel((factory, block) ->
            factory.addBlock(generators -> {
                Block host = hostBlockForDataGeneration.get();
                MultiVariant model = BlockModelGenerators.plainVariant(ModelLocationUtils.getModelLocation(host));
                generators.blockStateOutput.accept(MultiVariantGenerator.dispatch(block, model));
                generators.itemModelOutput.copy(host.asItem(), block.asItem());
            })
        );
        return type;
    }

    public static final BlockSet.WithFullBlockAndSlabAndStairsAndWallAndButtonAndPressurePlate DIRTY_STONE_BRICKS =
        BlockSet.builder("dirty_stone_bricks").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlock().vanilla(Blocks.STONE_BRICKS).fullBlockTag(BlockItemTags.STONE_BRICKS).fullBlockItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY)
            .slab()
            .stairs()
            .stoneWall()
            /*.stoneFence().fenceFallback(Blocks.POPLAR_FENCE)*/
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.STONE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.STONE_PRESSURE_PLATE)
            .build();

    public static final SuCraftBlockType INFESTED_DIRTY_STONE_BRICKS = infested(
        "infested_dirty_stone_bricks",
        Blocks.INFESTED_STONE_BRICKS,
        DIRTY_STONE_BRICKS::fullBlockNMS,
        DIRTY_STONE_BRICKS::fullBlockNMS
    ).mineableWithPickaxe()
        .dataGenerateTag(SuCraftBlockItemTags.INFESTED_STONE_BRICKS);

    public static final BlockSet.WithFullBlockAndSlabAndStairsAndWallAndButtonAndPressurePlate SNOWY_STONE_BRICKS =
        BlockSet.builder("snowy_stone_bricks").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlock().vanilla(Blocks.STONE_BRICKS).fullBlockTag(BlockItemTags.STONE_BRICKS).fullBlockItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY)
            .slab()
            .stairs()
            .stoneWall()
            /*.stoneFence().fenceFallback(Blocks.POPLAR_FENCE)*/
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.STONE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.STONE_PRESSURE_PLATE)
            .build();

    public static final SuCraftBlockType INFESTED_SNOWY_STONE_BRICKS = infested(
        "infested_snowy_stone_bricks",
        Blocks.INFESTED_STONE_BRICKS,
        SNOWY_STONE_BRICKS::fullBlockNMS,
        SNOWY_STONE_BRICKS::fullBlockNMS
    ).mineableWithPickaxe()
        .dataGenerateTag(SuCraftBlockItemTags.INFESTED_STONE_BRICKS);

    public static final BlockSet.WithFullBlockAndSlabAndStairsAndWallAndButtonAndPressurePlate MOSSY_CHISELED_STONE_BRICKS =
        BlockSet.builder("mossy_chiseled_stone_bricks").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlock().vanilla(Blocks.MOSSY_STONE_BRICKS).fallback(Blocks.CHISELED_STONE_BRICKS).fullBlockTag(BlockItemTags.STONE_BRICKS).fullBlockItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY)
            .slab().slabFallback(Blocks.MOSSY_STONE_BRICK_SLAB)
            .stairs().stairsFallback(Blocks.MOSSY_STONE_BRICK_STAIRS)
            .stoneWall().wallFallback(Blocks.MOSSY_STONE_BRICK_WALL)
            /*.stoneFence().fenceFallback(Blocks.POPLAR_FENCE)*/
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.STONE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.STONE_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithFullBlockAndSlabAndStairsAndWallAndButtonAndPressurePlate MOSSY_CRACKED_STONE_BRICKS =
        BlockSet.builder("mossy_cracked_stone_bricks").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlock().vanilla(Blocks.MOSSY_STONE_BRICKS).fullBlockTag(BlockItemTags.STONE_BRICKS).fullBlockItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY)
            .slab()
            .stairs()
            .stoneWall()
            /*.stoneFence().fenceFallback(Blocks.POPLAR_FENCE)*/
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.STONE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.STONE_PRESSURE_PLATE)
            .build();

    // Stone / Sulfur

    public static final BlockSet.WithButtonAndPressurePlate SULFUR =
        BlockSet.builder("sulfur").mineableWithPickaxe()
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.SULFUR)
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.BAMBOO_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.BAMBOO_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithButtonAndPressurePlate POLISHED_SULFUR =
        BlockSet.builder("polished_sulfur").mineableWithPickaxe()
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.POLISHED_SULFUR)
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.BAMBOO_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.BAMBOO_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithButtonAndPressurePlate SULFUR_BRICKS =
        BlockSet.builder("sulfur_bricks").mineableWithPickaxe()
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.SULFUR_BRICKS)
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.BAMBOO_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.BAMBOO_PRESSURE_PLATE)
            .build();

    // Stone / Terracotta

    public static final BlockSet.WithSlabAndStairsAndWallAndButtonAndPressurePlate TERRACOTTA =
        BlockSet.builder("terracotta").mineableWithPickaxe().nonVolatileShapeTag(BlockTags.AZALEA_GROWS_ON).nonVolatileShapeTag(BlockTags.SUPPORTS_DRY_VEGETATION).nonVolatileShapeTag(BlockTags.TRIGGERS_AMBIENT_DESERT_DRY_VEGETATION_BLOCK_SOUNDS).nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.TERRACOTTA)
            .slab().slabFallback(Blocks.SMOOTH_RED_SANDSTONE_SLAB).slabTag(SuCraftBlockItemTags.TERRACOTTA_SLABS)
            .stairs().stairsFallback(Blocks.SMOOTH_RED_SANDSTONE_STAIRS).stairsTag(SuCraftBlockItemTags.TERRACOTTA_STAIRS)
            .stoneWall().wallFallback(Blocks.RED_SANDSTONE_WALL).wallTag(SuCraftBlockItemTags.TERRACOTTA_WALLS)
            .stoneButton().buttonFallback(Blocks.JUNGLE_BUTTON).buttonTag(SuCraftBlockItemTags.TERRACOTTA_BUTTONS).blockSetType(BlockSetType.STONE)
            .stonePressurePlate().pressurePlateFallback(Blocks.JUNGLE_PRESSURE_PLATE).pressurePlateTag(SuCraftBlockItemTags.TERRACOTTA_PRESSURE_PLATES)
            .build();

    @SuppressWarnings("DuplicateBranchesInSwitch")
    public static final Family.DyeColor<BlockSet.WithSlabAndStairsAndWallAndButtonAndPressurePlate> DYED_TERRACOTTA =
        new Family.DyeColor<>(dyeColor ->
            BlockSet.builder(dyeColor.getSerializedName() + "_terracotta").mineableWithPickaxe().nonVolatileShapeTag(BlockTags.AZALEA_GROWS_ON).nonVolatileShapeTag(BlockTags.SUPPORTS_DRY_VEGETATION).nonVolatileShapeTag(BlockTags.TRIGGERS_AMBIENT_DESERT_DRY_VEGETATION_BLOCK_SOUNDS).nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
                .fullBlockOnlyForDataGeneration().vanilla(Blocks.DYED_TERRACOTTA.pick(dyeColor))
                .slab().slabFallback(switch (dyeColor) {
                    case BLACK -> Blocks.CONCRETE_SLAB.black();
                    case BLUE -> Blocks.CONCRETE_SLAB.blue();
                    case BROWN -> Blocks.CONCRETE_SLAB.brown();
                    case CYAN -> Blocks.POLISHED_TUFF_SLAB;
                    case GRAY -> Blocks.CONCRETE_SLAB.brown();
                    case GREEN -> Blocks.CONCRETE_SLAB.green();
                    case LIGHT_BLUE -> Blocks.CONCRETE_SLAB.lightBlue();
                    case LIGHT_GRAY -> Blocks.CONCRETE_SLAB.brown();
                    case LIME -> Blocks.CONCRETE_SLAB.lime();
                    case MAGENTA -> Blocks.CONCRETE_SLAB.pink();
                    case ORANGE -> Blocks.SMOOTH_RED_SANDSTONE_SLAB;
                    case PINK -> Blocks.SMOOTH_RED_SANDSTONE_SLAB;
                    case PURPLE -> Blocks.CONCRETE_SLAB.purple();
                    case RED -> Blocks.POLISHED_CINNABAR_SLAB;
                    case WHITE -> Blocks.SMOOTH_QUARTZ_SLAB;
                    case YELLOW -> Blocks.CONCRETE_SLAB.yellow();
                }).slabTag(SuCraftBlockItemTags.TERRACOTTA_SLABS)
                .stairs().stairsFallback(switch (dyeColor) {
                    case BLACK -> Blocks.CONCRETE_STAIRS.black();
                    case BLUE -> Blocks.CONCRETE_STAIRS.blue();
                    case BROWN -> Blocks.CONCRETE_STAIRS.brown();
                    case CYAN -> Blocks.POLISHED_TUFF_STAIRS;
                    case GRAY -> Blocks.CONCRETE_STAIRS.brown();
                    case GREEN -> Blocks.CONCRETE_STAIRS.green();
                    case LIGHT_BLUE -> Blocks.CONCRETE_STAIRS.lightBlue();
                    case LIGHT_GRAY -> Blocks.CONCRETE_STAIRS.brown();
                    case LIME -> Blocks.CONCRETE_STAIRS.lime();
                    case MAGENTA -> Blocks.CONCRETE_STAIRS.pink();
                    case ORANGE -> Blocks.SMOOTH_RED_SANDSTONE_STAIRS;
                    case PINK -> Blocks.SMOOTH_RED_SANDSTONE_STAIRS;
                    case PURPLE -> Blocks.CONCRETE_STAIRS.purple();
                    case RED -> Blocks.POLISHED_CINNABAR_STAIRS;
                    case WHITE -> Blocks.SMOOTH_QUARTZ_STAIRS;
                    case YELLOW -> Blocks.CONCRETE_STAIRS.yellow();
                }).stairsTag(SuCraftBlockItemTags.TERRACOTTA_STAIRS)
                .stoneWall().wallFallback(switch (dyeColor) {
                    case BLACK -> Blocks.NETHER_BRICK_WALL;
                    case BLUE -> Blocks.POLISHED_DEEPSLATE_WALL;
                    case BROWN -> Blocks.MUD_BRICK_WALL;
                    case CYAN -> Blocks.POLISHED_TUFF_WALL;
                    case GRAY -> Blocks.MUD_BRICK_WALL;
                    case GREEN -> Blocks.MOSSY_COBBLESTONE_WALL;
                    case LIGHT_BLUE -> Blocks.POLISHED_TUFF_WALL;
                    case LIGHT_GRAY -> Blocks.MUD_BRICK_WALL;
                    case LIME -> Blocks.MOSSY_COBBLESTONE_WALL;
                    case MAGENTA -> Blocks.CINNABAR_WALL;
                    case ORANGE -> Blocks.RED_SANDSTONE_WALL;
                    case PINK -> Blocks.POLISHED_CINNABAR_WALL;
                    case PURPLE -> Blocks.CINNABAR_WALL;
                    case RED -> Blocks.POLISHED_CINNABAR_WALL;
                    case WHITE -> Blocks.DIORITE_WALL;
                    case YELLOW -> Blocks.RED_SANDSTONE_WALL;
                }).wallTag(SuCraftBlockItemTags.TERRACOTTA_WALLS)
                .stoneButton().blockSetType(BlockSetType.STONE).buttonFallback(switch (dyeColor) {
                    case BLACK -> Blocks.DARK_OAK_BUTTON;
                    case BLUE -> Blocks.DARK_OAK_BUTTON;
                    case BROWN -> Blocks.SPRUCE_BUTTON;
                    case CYAN -> Blocks.STONE_BUTTON;
                    case GRAY -> Blocks.DARK_OAK_BUTTON;
                    case GREEN -> Blocks.WARPED_BUTTON;
                    case LIGHT_BLUE -> Blocks.POPLAR_BUTTON;
                    case LIGHT_GRAY -> Blocks.JUNGLE_BUTTON;
                    case LIME -> Blocks.BIRCH_BUTTON;
                    case MAGENTA -> Blocks.MANGROVE_BUTTON;
                    case ORANGE -> Blocks.ACACIA_BUTTON;
                    case PINK -> Blocks.JUNGLE_BUTTON;
                    case PURPLE -> Blocks.CRIMSON_BUTTON;
                    case RED -> Blocks.MANGROVE_BUTTON;
                    case WHITE -> Blocks.CHERRY_BUTTON;
                    case YELLOW -> Blocks.OAK_BUTTON;
                }).buttonTag(SuCraftBlockItemTags.TERRACOTTA_BUTTONS)
                .stonePressurePlate().pressurePlateFallback(switch (dyeColor) {
                    case BLACK -> Blocks.DARK_OAK_PRESSURE_PLATE;
                    case BLUE -> Blocks.DARK_OAK_PRESSURE_PLATE;
                    case BROWN -> Blocks.SPRUCE_PRESSURE_PLATE;
                    case CYAN -> Blocks.STONE_PRESSURE_PLATE;
                    case GRAY -> Blocks.DARK_OAK_PRESSURE_PLATE;
                    case GREEN -> Blocks.WARPED_PRESSURE_PLATE;
                    case LIGHT_BLUE -> Blocks.POPLAR_PRESSURE_PLATE;
                    case LIGHT_GRAY -> Blocks.JUNGLE_PRESSURE_PLATE;
                    case LIME -> Blocks.BIRCH_PRESSURE_PLATE;
                    case MAGENTA -> Blocks.MANGROVE_PRESSURE_PLATE;
                    case ORANGE -> Blocks.ACACIA_PRESSURE_PLATE;
                    case PINK -> Blocks.JUNGLE_PRESSURE_PLATE;
                    case PURPLE -> Blocks.CRIMSON_PRESSURE_PLATE;
                    case RED -> Blocks.MANGROVE_PRESSURE_PLATE;
                    case WHITE -> Blocks.CHERRY_PRESSURE_PLATE;
                    case YELLOW -> Blocks.OAK_PRESSURE_PLATE;
                }).pressurePlateTag(SuCraftBlockItemTags.TERRACOTTA_PRESSURE_PLATES)
                .build()
        );

    // Stone / Tuff

    public static final BlockSet.WithButtonAndPressurePlate TUFF =
        BlockSet.builder("tuff").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlockOnlyForDataGeneration().vanilla(Blocks.TUFF)
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.STONE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.STONE_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithFullBlockAndSlabAndStairsAndWallAndButtonAndPressurePlate STONE_POLISHED_TUFF =
        BlockSet.builder("polished_tuff").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlock().vanilla(Blocks.POLISHED_TUFF).fullBlockItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY)
            .slab()
            .stairs()
            .stoneWall()
            /*.stoneFence().fenceFallback(Blocks.POPLAR_FENCE)*/
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.STONE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.STONE_PRESSURE_PLATE)
            .build();

    public static final BlockSet.WithFullBlockAndSlabAndStairsAndWallAndButtonAndPressurePlate TUFF_STONE_BRICKS =
        BlockSet.builder("tuff_bricks").mineableWithPickaxe().nonVolatileShapeTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
            .fullBlock().vanilla(Blocks.TUFF_BRICKS).fullBlockItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY)
            .slab()
            .stairs()
            .stoneWall()
            /*.stoneFence().fenceFallback(Blocks.POPLAR_FENCE)*/
            .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.STONE_BUTTON)
            .stonePressurePlate().pressurePlateFallback(Blocks.STONE_PRESSURE_PLATE)
            .build();

    public static final SuCraftBlockType CHISELED_TUFF_STONE_BRICKS = blockType("chiseled_tuff_bricks")
        .fullBlock(Blocks.CHISELED_TUFF_BRICKS)
        .mineableWithPickaxe()
        .dataGenerateTag(SuCraftBlockTags.SUPPORTS_VEGETATION_MANUAL)
        .dataGenerateItemTag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY);

    public static final BlockSet.WithFullBlockAndSlabAndStairs TUFF_PILLAR = stonePillarSet(
        "tuff_pillar",
        Blocks.POLISHED_TUFF,
        Blocks.POLISHED_TUFF_SLAB,
        Blocks.POLISHED_TUFF_STAIRS
    );

    // public static final SuCraftBlockType BEVELED
    //
    // public static final BlockSet.WithButtonAndPressurePlate BEVELED_POLISHED_TUFF =
    //     BlockSet.builder("polished_tuff").mineableWithPickaxe()
    //         .shapeIdentifierSuffixFunction(suffix -> suffix + "_new")
    //         .vanilla(Blocks.POLISHED_TUFF)
    //         .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.STONE_BUTTON)
    //         .stonePressurePlate().pressurePlateFallback(Blocks.STONE_PRESSURE_PLATE)
    //         .build();
    //
    // public static final BlockSet.WithButtonAndPressurePlate TUFF_BEVELED_BRICKS =
    //     BlockSet.builder("tuff_bricks").mineableWithPickaxe()
    //         .shapeIdentifierSuffixFunction(suffix -> suffix + "_new")
    //         .vanilla(Blocks.TUFF_BRICKS)
    //         .stoneButton(BlockSetType.STONE).buttonFallback(Blocks.STONE_BUTTON)
    //         .stonePressurePlate().pressurePlateFallback(Blocks.STONE_PRESSURE_PLATE)
    //         .build();

    // Wood / Barrels

    private static SuCraftBlockType woodenBarrel(String path, Block planks) {
        return blockType(path).woodenBarrel(planks);
    }

    public static final SuCraftBlockType ACACIA_BARREL = woodenBarrel("acacia_barrel", Blocks.ACACIA_PLANKS);
    public static final SuCraftBlockType BAMBOO_BARREL = woodenBarrel("bamboo_barrel", Blocks.BAMBOO_PLANKS);
    public static final SuCraftBlockType BIRCH_BARREL = woodenBarrel("birch_barrel", Blocks.BIRCH_PLANKS);
    public static final SuCraftBlockType CHERRY_BARREL = woodenBarrel("cherry_barrel", Blocks.CHERRY_PLANKS);
    public static final SuCraftBlockType CRIMSON_BARREL = woodenBarrel("crimson_barrel", Blocks.CRIMSON_PLANKS);
    public static final SuCraftBlockType DARK_OAK_BARREL = woodenBarrel("dark_oak_barrel", Blocks.DARK_OAK_PLANKS);
    public static final SuCraftBlockType JUNGLE_BARREL = woodenBarrel("jungle_barrel", Blocks.JUNGLE_PLANKS);
    public static final SuCraftBlockType MANGROVE_BARREL = woodenBarrel("mangrove_barrel", Blocks.MANGROVE_PLANKS);
    public static final SuCraftBlockType OAK_BARREL = woodenBarrel("oak_barrel", Blocks.OAK_PLANKS);
    public static final SuCraftBlockType PALE_OAK_BARREL = woodenBarrel("pale_oak_barrel", Blocks.PALE_OAK_PLANKS);
    public static final SuCraftBlockType WARPED_BARREL = woodenBarrel("warped_barrel", Blocks.WARPED_PLANKS);

    // Wood / Trees / Azalea

    private static <V extends BlockSet> StrippableFamily<V> azaleaLogsOrWood(
        boolean isWood
    ) {
        return logsOrWood(
            isWood,
            false,
            "azalea",
            false,
            true,
            null,
            null,
            () -> isWood ? Blocks.OAK_WOOD : Blocks.OAK_LOG,
            () -> Blocks.BIRCH_SLAB,
            () -> Blocks.BIRCH_STAIRS,
            () -> Blocks.SANDSTONE_WALL,
            () -> Blocks.BIRCH_FENCE,
            () -> Blocks.BIRCH_FENCE_GATE,
            () -> Blocks.BIRCH_BUTTON,
            () -> Blocks.BIRCH_PRESSURE_PLATE,
            WoodType.BIRCH,
            null,
            MapColor.COLOR_LIGHT_GREEN,
            MapColor.COLOR_BROWN
        );
    }

    public static final StrippableFamily<BlockSet.WithFullBlockAndSlabAndStairs> AZALEA_LOG = azaleaLogsOrWood(false);

    public static final StrippableFamily<BlockSet.WithFullBlockAndSlabAndStairsAndWallAndButtonAndPressurePlate> AZALEA_WOOD = azaleaLogsOrWood(true);

    public static final BlockSet.WithFullBlockAndSlabAndStairsAndWallAndFenceAndFenceGateAndButtonAndPressurePlate AZALEA_PLANKS =
        BlockSet.builder("azalea_planks").mineableWithAxe()
            .fullBlock().vanilla(Blocks.BIRCH_PLANKS).fullBlockTag(BlockItemTags.PLANKS)
            .woodenSlab()
            .woodenStairs()
            .woodenWall().wallFallback(Blocks.SANDSTONE_WALL)
            .woodenFence()
            .woodenFenceGate()
            .woodenButton()
            .woodenPressurePlate()
            .build();

    public static final SuCraftBlockType AZALEA_DOOR = blockType("azalea_door")
        .woodenDoor(AZALEA_PLANKS::fullBlockNMS, () -> BlockSetType.DEFAULT_WOOD, Blocks.BIRCH_DOOR);

    public static final SuCraftBlockType AZALEA_TRAPDOOR = blockType("azalea_trapdoor")
        .woodenTrapdoor(AZALEA_PLANKS::fullBlockNMS, () -> BlockSetType.DEFAULT_WOOD, Blocks.BIRCH_TRAPDOOR);

    public static final BlockSet.WithFullBlockAndSlabAndStairs AZALEA_BOOKSHELF = bookshelf(
        "azalea_bookshelf",
        AZALEA_PLANKS::fullBlockNMS, Blocks.BIRCH_SLAB, Blocks.BIRCH_STAIRS, Blocks.SANDSTONE_WALL
    );

    public static final SuCraftBlockType AZALEA_LADDER = woodenLadder("azalea_ladder", AZALEA_PLANKS::fullBlockNMS);

    // Wood / Bookshelves

    private static BlockSet.WithFullBlockAndSlabAndStairs bookshelf(
        String fullBlockPath,
        Supplier<Block> fullBlockPlanks,
        Block slabFallback,
        Block stairsFallback,
        Block wallFallback
    ) {
        return bookshelf(fullBlockPath, fullBlockPlanks, slabFallback, stairsFallback, wallFallback, null);
    }

    private static BlockSet.DirectImpl bookshelf(
        String fullBlockPath,
        Supplier<Block> fullBlockPlanks,
        Block slabFallback,
        Block stairsFallback,
        Block wallFallback,
        @Nullable Block vanillaFullBlock
    ) {
        return BlockSet.builder(fullBlockPath).mineableWithAxe().tag(BlockTags.ENCHANTMENT_POWER_PROVIDER)
            .fullBlock(vanillaFullBlock != null).update(builder -> {
                if (vanillaFullBlock == null) {
                    builder.fullBlockFinalizer(SuCraftBlockType::flammableLikeBookshelf);
                }
            }).vanilla(Blocks.BOOKSHELF).fullBlockFinalizer(block -> block.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS))
            .slab().slabFinalizer(SuCraftBlockType::flammableLikeBookshelf).slabFallback(slabFallback).slabTag(SuCraftBlockItemTags.BOOKSHELF_SLABS).slabFinalizer(block -> block.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS))
            .stairs().stairsFinalizer(SuCraftBlockType::flammableLikeBookshelf).stairsFallback(stairsFallback).stairsTag(SuCraftBlockItemTags.BOOKSHELF_STAIRS).stairsFinalizer(block -> block.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS))
            /*.woodenWall().wallFallback(wallFallback)*/
            .fullBlockModelProvider(block -> TexturedModel.COLUMN.get(block).updateTextures(mappings -> {
                mappings.put(TextureSlot.END, TextureMapping.getBlockTexture(fullBlockPlanks.get()));
                mappings.put(TextureSlot.SIDE, TextureMapping.getBlockTexture(vanillaFullBlock != null ? vanillaFullBlock : block));
            }))
            .propertiesFinalizer(properties -> properties.mapColor(fullBlockPlanks.get().defaultMapColor()))
            .fullBlockFinalizer(type -> type.dataGenerateBlockLootTable(factory -> {
                if (vanillaFullBlock == null) {
                    factory.add(provider -> provider.add(type.getNMS(),
                        block -> provider.createSingleItemTableWithSilkTouch(block, Items.BOOK, ContextIntProviders.exactly(3))
                    ));
                }
            }))
            .slabFinalizer(type -> type.dataGenerateBlockLootTable(factory -> factory.add(provider -> provider.add(type.getNMS(),
                block -> LootTable.lootTable()
                    // Silk Touch: drop the block itself
                    .withPool(
                        LootPool.lootPool()
                            .when(provider.hasSilkTouch())
                            .setRolls(ContextIntProviders.exactly(1))
                            .add(LootItem.lootTableItem(block).apply(
                                SetItemCountFunction.setCount(ContextIntProviders.exactly(2)).when(
                                    MatchBlock.blockMatches(BuiltInRegistries.BLOCK, block,
                                        StatePropertiesPredicate.Builder.properties()
                                            .hasProperty(SlabBlock.TYPE, SlabType.DOUBLE)
                                    )
                                )
                            ))
                    )
                    // Otherwise: drop books
                    .withPool(
                        LootPool.lootPool()
                            .when(provider.doesNotHaveSilkTouch())
                            .setRolls(ContextIntProviders.exactly(1))
                            .add(LootItem.lootTableItem(Items.BOOK).apply(
                                SetItemCountFunction.setCount(ContextIntProviders.exactly(3)).when(
                                    MatchBlock.blockMatches(BuiltInRegistries.BLOCK, block,
                                        StatePropertiesPredicate.Builder.properties()
                                            .hasProperty(SlabBlock.TYPE, SlabType.DOUBLE)
                                    )
                                )
                            ))
                    )
            ))))
            .stairsFinalizer(type -> type.dataGenerateBlockLootTable(factory -> factory.add(provider -> provider.add(type.getNMS(),
                block -> provider.createSingleItemTableWithSilkTouch(block, Items.BOOK, ContextIntProviders.exactly(3))
            ))))
            /*.wallFinalizer(type -> type.dataGenerateBlockLootTable(factory -> factory.add(provider -> provider.add(type.getForDataGeneration(),
                block -> provider.createSingleItemTableWithSilkTouch(block, Items.BOOK, ContextIntProviders.exactly(3))
            ))))*/
            .build();
    }

    public static final BlockSet.WithFullBlockAndSlabAndStairs ACACIA_BOOKSHELF = bookshelf(
        "acacia_bookshelf",
        () -> Blocks.ACACIA_PLANKS, Blocks.ACACIA_SLAB, Blocks.ACACIA_STAIRS, Blocks.RED_SANDSTONE_WALL
    );

    public static final BlockSet.WithFullBlockAndSlabAndStairs BAMBOO_BOOKSHELF = bookshelf(
        "bamboo_bookshelf",
        () -> Blocks.BAMBOO_PLANKS, Blocks.BAMBOO_SLAB, Blocks.BAMBOO_STAIRS, Blocks.SULFUR_BRICK_WALL
    );

    public static final BlockSet.WithFullBlockAndSlabAndStairs BIRCH_BOOKSHELF = bookshelf(
        "birch_bookshelf",
        () -> Blocks.BIRCH_PLANKS, Blocks.BIRCH_SLAB, Blocks.BIRCH_STAIRS, Blocks.SANDSTONE_WALL
    );

    public static final BlockSet.WithFullBlockAndSlabAndStairs CHERRY_BOOKSHELF = bookshelf(
        "cherry_bookshelf",
        () -> Blocks.CHERRY_PLANKS, Blocks.CHERRY_SLAB, Blocks.CHERRY_STAIRS, Blocks.GRANITE_WALL
    );

    public static final BlockSet.WithFullBlockAndSlabAndStairs CRIMSON_BOOKSHELF = bookshelf(
        "crimson_bookshelf",
        () -> Blocks.CRIMSON_PLANKS, Blocks.CRIMSON_SLAB, Blocks.CRIMSON_STAIRS, Blocks.NETHER_BRICK_WALL
    );

    public static final BlockSet.WithFullBlockAndSlabAndStairs DARK_OAK_BOOKSHELF = bookshelf(
        "dark_oak_bookshelf",
        () -> Blocks.DARK_OAK_PLANKS, Blocks.DARK_OAK_SLAB, Blocks.DARK_OAK_STAIRS, Blocks.MUD_BRICK_WALL
    );

    public static final BlockSet.WithFullBlockAndSlabAndStairs JUNGLE_BOOKSHELF = bookshelf(
        "jungle_bookshelf",
        () -> Blocks.JUNGLE_PLANKS, Blocks.JUNGLE_SLAB, Blocks.JUNGLE_STAIRS, Blocks.GRANITE_WALL
    );

    public static final BlockSet.WithFullBlockAndSlabAndStairs MANGROVE_BOOKSHELF = bookshelf(
        "mangrove_bookshelf",
        () -> Blocks.MANGROVE_PLANKS, Blocks.MANGROVE_SLAB, Blocks.MANGROVE_STAIRS, Blocks.CINNABAR_BRICK_WALL
    );

    public static final BlockSet.WithSlabAndStairs OAK_BOOKSHELF = bookshelf(
        "oak_bookshelf",
        () -> Blocks.OAK_PLANKS, Blocks.OAK_SLAB, Blocks.OAK_STAIRS, Blocks.MUD_BRICK_WALL, Blocks.BOOKSHELF
    );

    public static final BlockSet.WithFullBlockAndSlabAndStairs SPRUCE_BOOKSHELF = bookshelf(
        "spruce_bookshelf",
        () -> Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_SLAB, Blocks.SPRUCE_STAIRS, Blocks.MUD_BRICK_WALL
    );

    public static final BlockSet.WithFullBlockAndSlabAndStairs WARPED_BOOKSHELF = bookshelf(
        "warped_bookshelf",
        () -> Blocks.WARPED_PLANKS, Blocks.WARPED_SLAB, Blocks.WARPED_STAIRS, Blocks.PRISMARINE_WALL
    );

    // Wood / Dyed planks

    public static final class DyedPlankFamily<V> extends Family.Boolean<V> {

        public DyedPlankFamily(Boolean2ObjectFunction<V> constructor) {
            super(constructor);
        }

        public V vibrant() {
            return this.get(false);
        }

        public V abraded() {
            return this.get(true);
        }

    }

    @SuppressWarnings("DuplicateBranchesInSwitch")
    public static final DyedPlankFamily<Family.DyeColor<BlockSet.WithFullBlockAndSlabAndStairsAndWallAndFenceAndFenceGateAndButtonAndPressurePlate>> DYED_PLANKS =
        new DyedPlankFamily<>(abraded ->
            new Family.DyeColor<>(dyeColor ->
                BlockSet.builder(dyeColor.getSerializedName() + (abraded ? "" : "_vibrant") + "_planks").mineableWithAxe()
                    .shapeIdentifierSuffixFunction(suffix -> "_plank" + suffix)
                    .fullBlock().fullBlockFinalizer(SuCraftBlockType::flammableLikePlanks).fullBlockFinalizer(type -> type.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS)).fallback(switch (dyeColor) {
                        case BLACK -> Blocks.DARK_OAK_PLANKS;
                        case BLUE -> Blocks.WARPED_PLANKS;
                        case BROWN -> Blocks.SPRUCE_PLANKS;
                        case CYAN -> Blocks.WARPED_PLANKS;
                        case GRAY -> Blocks.POPLAR_PLANKS;
                        case GREEN -> Blocks.WARPED_PLANKS;
                        case LIGHT_BLUE -> Blocks.WARPED_PLANKS;
                        case LIGHT_GRAY -> Blocks.POPLAR_PLANKS;
                        case LIME -> Blocks.WARPED_PLANKS;
                        case MAGENTA -> Blocks.CRIMSON_PLANKS;
                        case ORANGE -> Blocks.ACACIA_PLANKS;
                        case PINK -> Blocks.CHERRY_PLANKS;
                        case PURPLE -> Blocks.CRIMSON_PLANKS;
                        case RED -> Blocks.MANGROVE_PLANKS;
                        case WHITE -> Blocks.PALE_OAK_PLANKS;
                        case YELLOW -> Blocks.BAMBOO_PLANKS;
                        // default -> Blocks.WOOL.pick(dyeColor);
                    }).propertiesFrom(Blocks.OAK_PLANKS).fullBlockTag(BlockItemTags.PLANKS)
                    .woodenSlab().slabFinalizer(SuCraftBlockType::flammableLikePlanks)
                    .woodenStairs().stairsFinalizer(SuCraftBlockType::flammableLikePlanks)
                    .woodenWall().wallFinalizer(SuCraftBlockType::flammableLikePlanks).wallFallback(switch (dyeColor) {
                        case BLACK -> Blocks.POLISHED_BLACKSTONE_BRICK_WALL;
                        case BLUE -> Blocks.PRISMARINE_WALL;
                        case BROWN -> Blocks.MUD_BRICK_WALL;
                        case CYAN -> Blocks.PRISMARINE_WALL;
                        case GRAY -> Blocks.POLISHED_TUFF_WALL;
                        case GREEN -> Blocks.MOSSY_COBBLESTONE_WALL;
                        case LIGHT_BLUE -> Blocks.PRISMARINE_WALL;
                        case LIGHT_GRAY -> Blocks.ANDESITE_WALL;
                        case LIME -> Blocks.MOSSY_COBBLESTONE_WALL;
                        case MAGENTA -> Blocks.CINNABAR_WALL;
                        case ORANGE -> Blocks.RED_SANDSTONE_WALL;
                        case PINK -> Blocks.CINNABAR_WALL;
                        case PURPLE -> Blocks.CINNABAR_WALL;
                        case RED -> Blocks.CINNABAR_BRICK_WALL;
                        case WHITE -> Blocks.DIORITE_WALL;
                        case YELLOW -> Blocks.SULFUR_BRICK_WALL;
                    })
                    .woodenFence().fenceFinalizer(SuCraftBlockType::flammableLikePlanks)/*.fenceFallback(switch (dyeColor) {
                        case BLACK -> Blocks.DARK_OAK_FENCE;
                        case BLUE -> Blocks.WARPED_FENCE;
                        case BROWN -> Blocks.SPRUCE_FENCE;
                        case CYAN -> Blocks.WARPED_FENCE;
                        case GRAY -> Blocks.POPLAR_FENCE;
                        case GREEN -> Blocks.WARPED_FENCE;
                        case LIGHT_BLUE -> Blocks.WARPED_FENCE;
                        case LIGHT_GRAY -> Blocks.POPLAR_FENCE;
                        case LIME -> Blocks.WARPED_FENCE;
                        case MAGENTA -> Blocks.CRIMSON_FENCE;
                        case ORANGE -> Blocks.ACACIA_FENCE;
                        case PINK -> Blocks.CHERRY_FENCE;
                        case PURPLE -> Blocks.CRIMSON_FENCE;
                        case RED -> Blocks.MANGROVE_FENCE;
                        case WHITE -> Blocks.PALE_OAK_FENCE;
                        case YELLOW -> Blocks.BAMBOO_FENCE;
                    })*/
                    .woodenFenceGate().fenceGateFinalizer(SuCraftBlockType::flammableLikePlanks)/*.fenceGateFallback(switch (dyeColor) {
                        case BLACK -> Blocks.DARK_OAK_FENCE_GATE;
                        case BLUE -> Blocks.WARPED_FENCE_GATE;
                        case BROWN -> Blocks.SPRUCE_FENCE_GATE;
                        case CYAN -> Blocks.WARPED_FENCE_GATE;
                        case GRAY -> Blocks.POPLAR_FENCE_GATE;
                        case GREEN -> Blocks.WARPED_FENCE_GATE;
                        case LIGHT_BLUE -> Blocks.WARPED_FENCE_GATE;
                        case LIGHT_GRAY -> Blocks.POPLAR_FENCE_GATE;
                        case LIME -> Blocks.WARPED_FENCE_GATE;
                        case MAGENTA -> Blocks.CRIMSON_FENCE_GATE;
                        case ORANGE -> Blocks.ACACIA_FENCE_GATE;
                        case PINK -> Blocks.CHERRY_FENCE_GATE;
                        case PURPLE -> Blocks.CRIMSON_FENCE_GATE;
                        case RED -> Blocks.MANGROVE_FENCE_GATE;
                        case WHITE -> Blocks.PALE_OAK_FENCE_GATE;
                        case YELLOW -> Blocks.BAMBOO_FENCE_GATE;
                    })*/
                    .woodenButton()/*.buttonFallback(switch (dyeColor) {
                        case BLACK -> Blocks.DARK_OAK_BUTTON;
                        case BLUE -> Blocks.WARPED_BUTTON;
                        case BROWN -> Blocks.SPRUCE_BUTTON;
                        case CYAN -> Blocks.WARPED_BUTTON;
                        case GRAY -> Blocks.POPLAR_BUTTON;
                        case GREEN -> Blocks.WARPED_BUTTON;
                        case LIGHT_BLUE -> Blocks.WARPED_BUTTON;
                        case LIGHT_GRAY -> Blocks.POPLAR_BUTTON;
                        case LIME -> Blocks.WARPED_BUTTON;
                        case MAGENTA -> Blocks.CRIMSON_BUTTON;
                        case ORANGE -> Blocks.ACACIA_BUTTON;
                        case PINK -> Blocks.CHERRY_BUTTON;
                        case PURPLE -> Blocks.CRIMSON_BUTTON;
                        case RED -> Blocks.MANGROVE_BUTTON;
                        case WHITE -> Blocks.PALE_OAK_BUTTON;
                        case YELLOW -> Blocks.BAMBOO_BUTTON;
                    })*/
                    .woodenPressurePlate()/*.pressurePlateFallback(switch (dyeColor) {
                        case BLACK -> Blocks.DARK_OAK_PRESSURE_PLATE;
                        case BLUE -> Blocks.WARPED_PRESSURE_PLATE;
                        case BROWN -> Blocks.SPRUCE_PRESSURE_PLATE;
                        case CYAN -> Blocks.WARPED_PRESSURE_PLATE;
                        case GRAY -> Blocks.POPLAR_PRESSURE_PLATE;
                        case GREEN -> Blocks.WARPED_PRESSURE_PLATE;
                        case LIGHT_BLUE -> Blocks.WARPED_PRESSURE_PLATE;
                        case LIGHT_GRAY -> Blocks.POPLAR_PRESSURE_PLATE;
                        case LIME -> Blocks.WARPED_PRESSURE_PLATE;
                        case MAGENTA -> Blocks.CRIMSON_PRESSURE_PLATE;
                        case ORANGE -> Blocks.ACACIA_PRESSURE_PLATE;
                        case PINK -> Blocks.CHERRY_PRESSURE_PLATE;
                        case PURPLE -> Blocks.CRIMSON_PRESSURE_PLATE;
                        case RED -> Blocks.MANGROVE_PRESSURE_PLATE;
                        case WHITE -> Blocks.PALE_OAK_PRESSURE_PLATE;
                        case YELLOW -> Blocks.BAMBOO_PRESSURE_PLATE;
                    })*/
                    .build()
            )
        );

    // Wood / Ladders

    private static SuCraftBlockType woodenLadder(String path, Supplier<Block> planks) {
        return blockType(path).woodenLadder(planks);
    }

    public static final SuCraftBlockType ACACIA_LADDER = woodenLadder("acacia_ladder", () -> Blocks.ACACIA_PLANKS);
    public static final SuCraftBlockType BAMBOO_LADDER = woodenLadder("bamboo_ladder", () -> Blocks.BAMBOO_PLANKS);
    public static final SuCraftBlockType BIRCH_LADDER = woodenLadder("birch_ladder", () -> Blocks.BIRCH_PLANKS);
    public static final SuCraftBlockType CHERRY_LADDER = woodenLadder("cherry_ladder", () -> Blocks.CHERRY_PLANKS);
    public static final SuCraftBlockType CRIMSON_LADDER = woodenLadder("crimson_ladder", () -> Blocks.CRIMSON_PLANKS);
    public static final SuCraftBlockType DARK_OAK_LADDER = woodenLadder("dark_oak_ladder", () -> Blocks.DARK_OAK_PLANKS);
    public static final SuCraftBlockType JUNGLE_LADDER = woodenLadder("jungle_ladder", () -> Blocks.JUNGLE_PLANKS);
    public static final SuCraftBlockType MANGROVE_LADDER = woodenLadder("mangrove_ladder", () -> Blocks.MANGROVE_PLANKS);
    public static final SuCraftBlockType SPRUCE_LADDER = woodenLadder("spruce_ladder", () -> Blocks.SPRUCE_PLANKS);
    public static final SuCraftBlockType WARPED_LADDER = woodenLadder("warped_ladder", () -> Blocks.WARPED_PLANKS);

    // Wood / Trees / Frost

    private static <V extends BlockSet> StrippableFamily<V> frostLogsOrWood(
        boolean isWood
    ) {
        return logsOrWood(
            isWood,
            false,
            "frost",
            false,
            false,
            null,
            null,
            () -> isWood ? Blocks.PALE_OAK_WOOD : Blocks.PALE_OAK_LOG,
            () -> Blocks.PALE_OAK_SLAB,
            () -> Blocks.PALE_OAK_STAIRS,
            () -> Blocks.DIORITE_WALL,
            () -> Blocks.PALE_OAK_FENCE,
            () -> Blocks.PALE_OAK_FENCE_GATE,
            () -> Blocks.PALE_OAK_BUTTON,
            () -> Blocks.PALE_OAK_PRESSURE_PLATE,
            WoodType.PALE_OAK,
            null,
            MapColor.ICE,
            MapColor.SNOW
        );
    }

    public static final StrippableFamily<BlockSet.WithFullBlockAndSlabAndStairs> FROST_LOG = frostLogsOrWood(false);

    public static final StrippableFamily<BlockSet.WithFullBlockAndSlabAndStairsAndWallAndButtonAndPressurePlate> FROST_WOOD = frostLogsOrWood(true);

    public static final SuCraftBlockType FROST_SAPLING = blockType("frost_sapling")
        .sapling((treeGrower, properties) -> new SaplingBlock(treeGrower, properties) {

            public boolean mayPlaceOn(final BlockState state, final BlockGetter level, final BlockPos pos) {
                return super.mayPlaceOn(state, level, pos) || state.is(SuCraftBlockTags.SUPPORTS_FROST_VEGETATION);
            }

        }, () -> SuCraftTreeGrowers.FROST, Blocks.PALE_OAK_SAPLING, false);

    private static SuCraftBlockType untintedLeaves(
        String path,
        @Nullable Block propertiesFrom,
        Block fallback,
        @Nullable Float leafParticleChance,
        int leavesParticleColor,
        @Nullable Supplier<AmbientLeavesBlockSoundPlayer> ambientSoundPlayer,
        MapColor mapColor,
        @Nullable ResourceKey<BlockSoundSet> blockSoundSet,
        Supplier<Block> sapling
    ) {
        return blockType(path).untintedLeaves(
            propertiesFrom,
            fallback,
            leafParticleChance,
            ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, leavesParticleColor),
            ambientSoundPlayer,
            mapColor,
            blockSoundSet,
            sapling,
            null
        );
    }

    private static SuCraftBlockType tintedLeaves(
        String path,
        int tintColor,
        @Nullable Block propertiesFrom,
        Block fallback,
        @Nullable Float leafParticleChance,
        MapColor mapColor,
        @Nullable ResourceKey<BlockSoundSet> blockSoundSet,
        Supplier<Block> sapling
    ) {
        return blockType(path).tintedLeaves(
            tintColor,
            propertiesFrom,
            fallback,
            leafParticleChance,
            mapColor,
            blockSoundSet,
            sapling,
            null
        );
    }

    public static final SuCraftBlockType FROST_LEAVES = untintedLeaves(
        "frost_leaves",
        Blocks.SPRUCE_LEAVES,
        Blocks.PALE_OAK_LEAVES,
        null,
        0xffffff,
        () -> AmbientLeavesBlockSoundPlayer.of(Holder.direct(SoundEvents.DRY_GRASS), SuCraftBlockTags.REQUIRED_FOR_FROST_LEAF_AMBIENCE),
        MapColor.SNOW,
        BlockSoundSets.SNOW,
        FROST_SAPLING::getNMS
    );

    public static final BlockSet.WithFullBlockAndSlabAndStairsAndWallAndFenceAndFenceGateAndButtonAndPressurePlate FROST_PLANKS =
        BlockSet.builder("frost_planks").mineableWithAxe()
            .fullBlock().fallback(Blocks.PALE_OAK_PLANKS).propertiesFrom(Blocks.OAK_PLANKS).fullBlockTag(BlockItemTags.PLANKS)
            .woodenSlab(false)
            .woodenStairs(false)
            .woodenWall(false).wallFallback(Blocks.DIORITE_WALL)
            .woodenFence(false)
            .woodenFenceGate(false)
            .woodenButton(false)
            .woodenPressurePlate(false)
            .build();

    public static final SuCraftBlockType FROST_DOOR = blockType("frost_door")
        .woodenDoor(FROST_PLANKS::fullBlockNMS, () -> BlockSetType.DEFAULT_WOOD, Blocks.PALE_OAK_DOOR, false);

    public static final SuCraftBlockType FROST_TRAPDOOR = blockType("frost_trapdoor")
        .woodenTrapdoor(FROST_PLANKS::fullBlockNMS, () -> BlockSetType.DEFAULT_WOOD, Blocks.PALE_OAK_TRAPDOOR, false);

    // Wood / Trees / Maple

    private static <V extends BlockSet> StrippableFamily<V> mapleLogsOrWood(
        boolean isWood
    ) {
        return logsOrWood(
            isWood,
            false,
            "maple",
            false,
            true,
            null,
            null,
            () -> isWood ? Blocks.ACACIA_WOOD : Blocks.ACACIA_LOG,
            () -> Blocks.ACACIA_SLAB,
            () -> Blocks.ACACIA_STAIRS,
            () -> Blocks.RED_SANDSTONE_WALL,
            () -> Blocks.ACACIA_FENCE,
            () -> Blocks.ACACIA_FENCE_GATE,
            () -> Blocks.ACACIA_BUTTON,
            () -> Blocks.ACACIA_PRESSURE_PLATE,
            WoodType.ACACIA,
            null,
            MapColor.COLOR_ORANGE,
            MapColor.PODZOL
        );
    }

    public static final StrippableFamily<BlockSet.WithFullBlockAndSlabAndStairs> MAPLE_LOG = mapleLogsOrWood(false);

    public static final StrippableFamily<BlockSet.WithFullBlockAndSlabAndStairsAndWallAndButtonAndPressurePlate> MAPLE_WOOD = mapleLogsOrWood(true);

    public static final SuCraftBlockType YELLOW_MAPLE_SAPLING = blockType("yellow_maple_sapling")
        .sapling(null, () -> SuCraftTreeGrowers.YELLOW_MAPLE, Blocks.POPLAR_SAPLING, false);

    public static final SuCraftBlockType ORANGE_MAPLE_SAPLING = blockType("orange_maple_sapling")
        .sapling(null, () -> SuCraftTreeGrowers.ORANGE_MAPLE, Blocks.POPLAR_SAPLING, false);

    public static final SuCraftBlockType RED_MAPLE_SAPLING = blockType("red_maple_sapling")
        .sapling(null, () -> SuCraftTreeGrowers.RED_MAPLE, Blocks.POPLAR_SAPLING, false);

    public static final SuCraftBlockType YELLOW_MAPLE_LEAVES = untintedLeaves(
        "yellow_maple_leaves",
        Blocks.YELLOW_POPLAR_LEAVES,
        Blocks.YELLOW_POPLAR_LEAVES,
        null,
        0xb97e00,
        () -> AmbientLeavesBlockSoundPlayer.of(SoundEvents.POPLAR_LEAVES_AMBIENT, BlockTags.REQUIRED_FOR_POPLAR_LEAF_AMBIENCE),
        MapColor.TERRACOTTA_YELLOW,
        BlockSoundSets.POPLAR_LEAVES,
        YELLOW_MAPLE_SAPLING::getNMS
    );

    public static final SuCraftBlockType ORANGE_MAPLE_LEAVES = untintedLeaves(
        "orange_maple_leaves",
        Blocks.ORANGE_POPLAR_LEAVES,
        Blocks.ORANGE_POPLAR_LEAVES,
        null,
        0x9f4c21,
        () -> AmbientLeavesBlockSoundPlayer.of(SoundEvents.POPLAR_LEAVES_AMBIENT, BlockTags.REQUIRED_FOR_POPLAR_LEAF_AMBIENCE),
        MapColor.TERRACOTTA_ORANGE,
        BlockSoundSets.POPLAR_LEAVES,
        ORANGE_MAPLE_SAPLING::getNMS
    );

    public static final SuCraftBlockType RED_MAPLE_LEAVES = untintedLeaves(
        "red_maple_leaves",
        Blocks.RED_POPLAR_LEAVES,
        Blocks.RED_POPLAR_LEAVES,
        null,
        0x933a38,
        () -> AmbientLeavesBlockSoundPlayer.of(SoundEvents.POPLAR_LEAVES_AMBIENT, BlockTags.REQUIRED_FOR_POPLAR_LEAF_AMBIENCE),
        MapColor.COLOR_RED,
        BlockSoundSets.POPLAR_LEAVES,
        RED_MAPLE_SAPLING::getNMS
    );

    public static final BlockSet.WithFullBlockAndSlabAndStairsAndWallAndFenceAndFenceGateAndButtonAndPressurePlate MAPLE_PLANKS =
        BlockSet.builder("maple_planks").mineableWithAxe()
            .fullBlock().vanilla(Blocks.ACACIA_PLANKS).fullBlockTag(BlockItemTags.PLANKS)
            .woodenSlab()
            .woodenStairs()
            .woodenWall().wallFallback(Blocks.RED_SANDSTONE_WALL)
            .woodenFence()
            .woodenFenceGate()
            .woodenButton()
            .woodenPressurePlate()
            .build();

    public static final SuCraftBlockType MAPLE_DOOR = blockType("maple_door")
        .woodenDoor(MAPLE_PLANKS::fullBlockNMS, () -> BlockSetType.DEFAULT_WOOD, Blocks.ACACIA_DOOR);

    public static final SuCraftBlockType MAPLE_TRAPDOOR = blockType("maple_trapdoor")
        .woodenTrapdoor(MAPLE_PLANKS::fullBlockNMS, () -> BlockSetType.DEFAULT_WOOD, Blocks.ACACIA_TRAPDOOR);

    public static final BlockSet.WithFullBlockAndSlabAndStairs MAPLE_BOOKSHELF = bookshelf(
        "maple_bookshelf",
        MAPLE_PLANKS::fullBlockNMS, Blocks.ACACIA_SLAB, Blocks.ACACIA_STAIRS, Blocks.RED_SANDSTONE_WALL
    );

    // Wood / Trees / Swamp

    private static <V extends BlockSet> StrippableFamily<V> swampLogsOrWood(
        boolean isWood
    ) {
        return logsOrWood(
            isWood,
            false,
            "swamp",
            false,
            true,
            null,
            null,
            () -> isWood ? Blocks.OAK_WOOD : Blocks.OAK_LOG,
            () -> Blocks.POPLAR_SLAB,
            () -> Blocks.POPLAR_STAIRS,
            () -> Blocks.TUFF_WALL,
            () -> Blocks.POPLAR_FENCE,
            () -> Blocks.POPLAR_FENCE_GATE,
            () -> Blocks.POPLAR_BUTTON,
            () -> Blocks.POPLAR_PRESSURE_PLATE,
            WoodType.OAK,
            null,
            MapColor.COLOR_LIGHT_GREEN,
            MapColor.PODZOL
        );
    }

    public static final StrippableFamily<BlockSet.WithFullBlockAndSlabAndStairs> SWAMP_LOG = swampLogsOrWood(false);

    public static final StrippableFamily<BlockSet.WithFullBlockAndSlabAndStairsAndWallAndButtonAndPressurePlate> SWAMP_WOOD = swampLogsOrWood(true);

    public static final SuCraftBlockType SWAMP_SAPLING = blockType("swamp_sapling")
        .sapling(null, () -> SuCraftTreeGrowers.SWAMP, Blocks.OAK_SAPLING, true);

    public static final SuCraftBlockType SWAMP_LEAVES = tintedLeaves(
        "swamp_leaves",
        0x6a7039,
        null,
        Blocks.OAK_LEAVES,
        null,
        MapColor.PLANT,
        null,
        SWAMP_SAPLING::getNMS
    );

    public static final BlockSet.WithFullBlockAndSlabAndStairsAndWallAndFenceAndFenceGateAndButtonAndPressurePlate SWAMP_PLANKS =
        BlockSet.builder("swamp_planks").mineableWithAxe()
            .fullBlock().vanilla(Blocks.POPLAR_PLANKS).fullBlockTag(BlockItemTags.PLANKS)
            .woodenSlab()
            .woodenStairs()
            .woodenWall().wallFallback(Blocks.TUFF_WALL)
            .woodenFence()
            .woodenFenceGate()
            .woodenButton()
            .woodenPressurePlate()
            .build();

    public static final SuCraftBlockType SWAMP_DOOR = blockType("swamp_door")
        .woodenDoor(SWAMP_PLANKS::fullBlockNMS, () -> BlockSetType.DEFAULT_WOOD, Blocks.POPLAR_DOOR);

    public static final SuCraftBlockType SWAMP_TRAPDOOR = blockType("swamp_trapdoor")
        .woodenTrapdoor(SWAMP_PLANKS::fullBlockNMS, () -> BlockSetType.DEFAULT_WOOD, Blocks.POPLAR_TRAPDOOR);

    public static final BlockSet.WithFullBlockAndSlabAndStairs SWAMP_BOOKSHELF = bookshelf(
        "swamp_bookshelf",
        SWAMP_PLANKS::fullBlockNMS, Blocks.POPLAR_SLAB, Blocks.POPLAR_STAIRS, Blocks.TUFF_WALL
    );

    public static final SuCraftBlockType SWAMP_LADDER = woodenLadder("swamp_ladder", SWAMP_PLANKS::fullBlockNMS);

    // Wood / Vanilla logs

    public static final class StrippableFamily<V> extends Family.Boolean<V> {

        public StrippableFamily(Boolean2ObjectFunction<V> constructor) {
            super(constructor);
        }

        public V unstripped() {
            return this.get(false);
        }

        public V stripped() {
            return this.get(true);
        }

    }

    private static <V extends BlockSet> StrippableFamily<V> logsOrWood(
        boolean isWood,
        boolean fullBlockOnlyForDataGeneration,
        String name,
        boolean usesNetherNaming,
        @Nullable Boolean isFlammable,
        @Nullable Boolean isSnapsGoatHorn,
        @Nullable Boolean isOverworldNaturalLog,
        @Nullable Supplier<Block> fullBlockVanilla,
        @Nullable Supplier<Block> slabFallback,
        @Nullable Supplier<Block> stairsFallback,
        @Nullable Supplier<Block> wallFallback,
        @Nullable Supplier<Block> fenceFallback,
        @Nullable Supplier<Block> fenceGateFallback,
        @Nullable Supplier<Block> buttonFallback,
        @Nullable Supplier<Block> pressurePlateFallback,
        @Nullable WoodType woodType,
        @Nullable BlockSetType blockSetType,
        @Nullable MapColor logTopMapColor,
        @Nullable MapColor logSideMapColor
    ) {
        return new StrippableFamily<>(stripped -> {
            var fullBlockPath = (stripped ? "stripped_" : "") + name + (usesNetherNaming ? (isWood ? "_hyphae" : "_stem") : (isWood ? "_wood" : "_log"));
            var fullBlockIdentifier = fullBlockOnlyForDataGeneration ? Identifier.withDefaultNamespace(fullBlockPath) : Identifier.fromNamespaceAndPath("sucraft", fullBlockPath);
            var builder = BlockSet.builder(fullBlockPath).mineableWithAxe().nonVolatileShapeTag(BlockTags.PARROTS_SPAWNABLE_ON);
            var computedIsFlammable = isFlammable != null ? isFlammable : !usesNetherNaming;
            if (!computedIsFlammable) {
                builder.itemNonVolatileShapeTag(ItemTags.NON_FLAMMABLE_WOOD);
            }
            if (isSnapsGoatHorn != null ? isSnapsGoatHorn : (!isWood && !usesNetherNaming)) {
                builder.nonVolatileShapeTag(BlockTags.SNAPS_GOAT_HORN);
            }
            var vanilla = Objects.requireNonNull(fullBlockOnlyForDataGeneration ? BuiltInRegistries.BLOCK.getValue(fullBlockIdentifier) : Objects.requireNonNull(fullBlockVanilla).get());
            if (fullBlockOnlyForDataGeneration) {
                builder.fullBlockOnlyForDataGeneration();
            } else {
                builder.fullBlock().fullBlockBlockBuild(entryBuilder -> entryBuilder.factoryNMS(RotatedPillarBlock::new))
                    .fullBlockModelCustomGenerator(PlatformDependent.BlockModelGenerators::createColumnGenerator);
                if (isOverworldNaturalLog != null ? isOverworldNaturalLog : !usesNetherNaming) {
                    builder.fullBlockTag(BlockTags.OVERWORLD_NATURAL_LOGS);
                }
                if (computedIsFlammable) {
                    builder.fullBlockTag(BlockItemTags.LOGS_THAT_BURN);
                    builder.fullBlockFinalizer(block -> block.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
                }
                builder.fullBlockTag(BlockItemTags.LOGS);
            }
            builder.vanilla(vanilla).fullBlockConstructorForDataGeneration(RotatedPillarBlock::new);
            if (DataGenerationFlag.isDataGeneration) {
                if (isWood) {
                    if (fullBlockOnlyForDataGeneration) {
                        builder.fullBlockModelProviderFromCube(BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace((stripped ? "stripped_" : "") + name + (usesNetherNaming ? "_stem" : "_log"))));
                    } else {
                        builder.fullBlockModelProviderFromCube(TextureMapping.getBlockTexture(Identifier.fromNamespaceAndPath(fullBlockIdentifier.getNamespace(), fullBlockIdentifier.getPath().substring(0, fullBlockIdentifier.getPath().length() - (usesNetherNaming ? "_hyphae" : "_wood").length()) + (usesNetherNaming ? "_stem" : "_log")), ""));
                    }
                } else {
                    builder.fullBlockModelProvider(block -> TexturedModel.COLUMN.get(block).updateTextures(mappings -> {
                        mappings.put(TextureSlot.END, TextureMapping.getBlockTexture(fullBlockIdentifier, "_top"));
                        mappings.put(TextureSlot.SIDE, TextureMapping.getBlockTexture(fullBlockIdentifier, ""));
                    }));
                }
            }
            builder.woodenSlab(computedIsFlammable).slabFallback(slabFallback != null ? slabFallback.get() : BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(name + "_slab")))
                .woodenStairs(computedIsFlammable).stairsFallback(stairsFallback != null ? stairsFallback.get() : BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(name + "_stairs")));
            if (isWood) {
                builder.woodenWall(computedIsFlammable).wallFallback(wallFallback != null ? wallFallback.get() : getVanillaPlankWallFallback(Objects.requireNonNull(woodType)))
                    .woodenFence(computedIsFlammable).fenceFallback(fenceFallback != null ? fenceFallback.get() : BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(name + "_fence")))
                    .woodenFenceGate(Objects.requireNonNull(woodType), computedIsFlammable).fenceGateFallback(fenceGateFallback != null ? fenceGateFallback.get() : BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(name + "_fence_gate")))
                    .woodenButton(blockSetType != null ? blockSetType : SubtypeCodecs.BLOCK_SET_TYPE_CODEC.decode(JsonOps.INSTANCE, new JsonPrimitive(Objects.requireNonNull(woodType).name())).mapOrElse(Pair::getFirst, _ -> BlockSetType.DEFAULT_WOOD), computedIsFlammable).buttonFallback(buttonFallback != null ? buttonFallback.get() : BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(name + "_button")))
                    .woodenPressurePlate(computedIsFlammable).pressurePlateFallback(pressurePlateFallback != null ? pressurePlateFallback.get() : BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(name + "_pressure_plate")));
            }
            if (computedIsFlammable) {
                builder.slabFinalizer(SuCraftBlockType::flammableLikeLog)
                    .stairsFinalizer(SuCraftBlockType::flammableLikeLog);
                if (isWood) {
                    builder.wallFinalizer(SuCraftBlockType::flammableLikeLog)
                        .fenceFinalizer(SuCraftBlockType::flammableLikeLog)
                        .fenceGateFinalizer(SuCraftBlockType::flammableLikeLog);
                }
            }
            var computedPillarNonTopMapColor = fullBlockOnlyForDataGeneration ? vanilla.properties().mapColor.apply(vanilla.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X)) : stripped ? logTopMapColor : logSideMapColor;
            var computedOtherMapColor = fullBlockOnlyForDataGeneration ? vanilla.defaultMapColor() : (stripped || !isWood) ? logTopMapColor : logSideMapColor;
            builder.propertiesFinalizer(properties -> properties.mapColor(state -> {
                if (state.hasProperty(RotatedPillarBlock.AXIS)) {
                    if (state.getValue(RotatedPillarBlock.AXIS) != Direction.Axis.Y) {
                        return computedPillarNonTopMapColor;
                    }
                }
                return computedOtherMapColor;
            }));
            //noinspection unchecked
            return (V) builder.build();
        });
    }

    private static <V extends BlockSet> Family.WoodType.WithVanillaHasLogOrStem<StrippableFamily<V>> vanillaLogsOrWood(
        boolean isWood
    ) {
        return Family.WoodType.withVanillaHasLogOrStem(woodType -> logsOrWood(
            isWood,
            true,
            woodType.name(),
            BuiltInRegistries.BLOCK.getOptional(Identifier.withDefaultNamespace(woodType.name() + "_log")).map(it -> it == Blocks.AIR).orElse(true),
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            woodType,
            null,
            null,
            null
        ));
    }

    public static final Family.WoodType.WithVanillaHasLogOrStem<StrippableFamily<BlockSet.WithSlabAndStairs>> VANILLA_LOGS = vanillaLogsOrWood(false);

    public static final Family.WoodType.WithVanillaHasLogOrStem<StrippableFamily<BlockSet.WithSlabAndStairsAndWallAndFenceAndFenceGateAndButtonAndPressurePlate>> VANILLA_WOOD = vanillaLogsOrWood(true);

    // Wood / Vanilla plank walls

    @SuppressWarnings("DuplicateBranchesInSwitch")
    private static Block getVanillaPlankWallFallback(WoodType woodType) {
        return switch (woodType.name()) {
            case "acacia" -> Blocks.RED_SANDSTONE_WALL;
            case "bamboo" -> Blocks.SULFUR_BRICK_WALL;
            case "birch" -> Blocks.SANDSTONE_WALL;
            case "cherry" -> Blocks.BRICK_WALL;
            case "crimson" -> Blocks.RED_NETHER_BRICK_WALL;
            case "dark_oak" -> Blocks.NETHER_BRICK_WALL;
            case "jungle" -> Blocks.MUD_BRICK_WALL;
            case "mangrove" -> Blocks.CINNABAR_BRICK_WALL;
            case "oak" -> Blocks.MUD_BRICK_WALL;
            case "pale_oak" -> Blocks.DIORITE_WALL;
            case "poplar" -> Blocks.ANDESITE_WALL;
            case "spruce" -> Blocks.MUD_BRICK_WALL;
            case "warped" -> Blocks.PRISMARINE_WALL;
            default -> throw new IllegalArgumentException();
        };
    }

    public static final Family.WoodType<SuCraftBlockType> VANILLA_PLANK_WALLS =
        Family.WoodType.withVanilla(woodType ->
            blockType(woodType.name() + "_wall")
                .wall(BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(woodType.name() + "_fence")), getVanillaPlankWallFallback(woodType)).flammableLikePlanks()
                .dataGenerateModel((factory, block) ->
                    factory.addBlock(generators -> PlatformDependent.BlockModelGenerators.addWall(generators, block, Identifier.withDefaultNamespace("block/" + woodType.name() + "_planks")))
                )
                .cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS)
                .mineableWithAxe()
                .dataGenerateTag(SuCraftBlockItemTags.WOODEN_WALLS)
        );

    // Wool

    public static final Family.DyeColor<BlockSet.WithWallAndButtonAndPressurePlate> WOOL =
        new Family.DyeColor<>(dyeColor ->
            BlockSet.builder(dyeColor.getSerializedName() + "_wool").tag(BlockItemTags.DAMPENS_VIBRATIONS).tag(BlockTags.SHEARS_MAJOR_BREAKING_SPEED)
                .fullBlockOnlyForDataGeneration().vanilla(Blocks.WOOL.pick(dyeColor))
                .wall().wallFallback(wallFallbackForSmoothDyeColor(dyeColor)).wallTag(SuCraftBlockItemTags.WOOL_WALLS).wallFinalizer(block -> block.cookingFuel(ContextIntProviders.COOKING_TIME_WOOL))
                .button().blockSetType(BlockSetType.STONE).buttonFallback(buttonFallbackForSmoothDyeColor(dyeColor)).buttonTag(SuCraftBlockItemTags.WOOL_BUTTONS).buttonFinalizer(block -> block.cookingFuel(SuCraftContextIntProviders.COOKING_TIME_WOOL_ITEMS_EXTRA_SMALL))
                .pressurePlate().pressurePlateFallback(pressurePlateFallbackForSmoothDyeColor(dyeColor)).pressurePlateTag(SuCraftBlockItemTags.WOOL_PRESSURE_PLATES).pressurePlateFinalizer(block -> block.cookingFuel(ContextIntProviders.COOKING_TIME_WOOL))
                .build()
        );

    private static SuCraftBlockType ifInitializingElse(SuCraftBlockType ifInitializing, SuCraftBlockType otherwise) {
        return DataGenerationFlag.isDataGeneration || !PlatformDependent.SushiPlugin.hasEnablingStarted() ? ifInitializing : otherwise;
    }

    private static SuCraftBlockType blockType(String path) {
        return SuCraftBlockType.create(path);
    }

    private static SuCraftBlockType blockTypeWithoutItem(String path) {
        return SuCraftBlockType.createWithoutItem(path);
    }

    private static SuCraftBlockType blockTypeNotDefinedByCode(String path) {
        return SuCraftBlockType.createNotDefinedByCode(path);
    }

    private static SuCraftBlockType blockTypeNotDefinedByCode(String path, boolean itemDefinedByCode) {
        return SuCraftBlockType.createNotDefinedByCode(path, itemDefinedByCode);
    }

    private static BlockType[] values;
    private static Block[] valuesNMS;
    private static BlockSet[] blockSets;
    private static SuCraftBlockType[] types;

    public static BlockType[] values() {
        if (values == null) {
            values = Arrays.stream(types())
                .map(SuCraftBlockType::get).toArray(BlockType[]::new);
        }
        return values;
    }

    public static Block[] valuesNMS() {
        if (valuesNMS == null) {
            valuesNMS = Arrays.stream(types())
                .map(SuCraftBlockType::getNMS).toArray(Block[]::new);
        }
        return valuesNMS;
    }

    private static Stream<SuCraftBlockType> typesFromBlockSet(BlockSet blockSet) {
        return Arrays.stream(blockSet.types());
    }

    private static Stream<SuCraftBlockType> typesFromFamily(Family<?, ?> family) {
        return family.stream().flatMap(value -> {
            if (value instanceof SuCraftBlockType type) {
                return Stream.of(type);
            } else if (value instanceof BlockSet blockSet) {
                return typesFromBlockSet(blockSet);
            } else if (value instanceof Family<?, ?> nested) {
                return typesFromFamily(nested);
            }
            return Stream.empty();
        });
    }

    private static Stream<SuCraftBlockType> typesFromField(Field field) {
        if (!Modifier.isPublic(field.getModifiers()) || !Modifier.isStatic(field.getModifiers()) || !Modifier.isFinal(field.getModifiers())) {
            return Stream.empty();
        }
        if (SuCraftBlockType.class.isAssignableFrom(field.getType())) {
            field.trySetAccessible();
            try {
                return Stream.of((SuCraftBlockType) field.get(null));
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
        if (BlockSet.class.isAssignableFrom(field.getType())) {
            field.trySetAccessible();
            try {
                return typesFromBlockSet((BlockSet) field.get(null));
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
        if (Family.class.isAssignableFrom(field.getType())) {
            field.trySetAccessible();
            try {
                return typesFromFamily((Family<?, ?>) field.get(null));
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
        return Stream.empty();
    }

    public static SuCraftBlockType[] types() {
        if (types == null) {
            types = Arrays.stream(SuCraftBlocks.class.getDeclaredFields()).flatMap(SuCraftBlocks::typesFromField).toArray(SuCraftBlockType[]::new);
        }
        return types;
    }

}
