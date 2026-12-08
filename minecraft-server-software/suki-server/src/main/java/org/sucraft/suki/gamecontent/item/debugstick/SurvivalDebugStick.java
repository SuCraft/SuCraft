package org.sucraft.suki.gamecontent.item.debugstick;

import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.AttachedStemBlock;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.BannerBlock;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.ChorusPlantBlock;
import net.minecraft.world.level.block.CopperGolemStatueBlock;
import net.minecraft.world.level.block.DaylightDetectorBlock;
import net.minecraft.world.level.block.DetectorRailBlock;
import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.FlowerBedBlock;
import net.minecraft.world.level.block.GlazedTerracottaBlock;
import net.minecraft.world.level.block.GrindstoneBlock;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.HugeMushroomBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LeafLitterBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.LoomBlock;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.ObserverBlock;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.RailBlock;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.RodBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SnowyBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.StonecutterBlock;
import net.minecraft.world.level.block.TrappedChestBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.WallSkullBlock;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.SlabType;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;

public final class SurvivalDebugStick {

    private SurvivalDebugStick() {
        throw new UnsupportedOperationException();
    }

    public static <T extends Comparable<T>> Iterable<T> getPossibleValuesToCycleTo(BlockState state, Property<T> property) {
        if (property == SlabBlock.TYPE) {
            if (state.getValue(SlabBlock.TYPE) == SlabType.DOUBLE) {
                return List.of((T) SlabType.DOUBLE);
            } else {
                return List.of((T) SlabType.BOTTOM, (T) SlabType.TOP);
            }
        }
        return property.getPossibleValues();
    }

    private static IdentityHashMap<Class<?>, List<Property<?>>> cyclablePropertiesBy2Class = new IdentityHashMap<>();

    public static Collection<Property<?>> getCyclableProperties(BlockState state) {
        var block = state.getBlock();
        Class<?> blockClass = block.getClass();
        return cyclablePropertiesBy2Class.computeIfAbsent(blockClass, type -> {
            List<Property<?>> result = null;
            while (!type.equals(Block.class)) {
                var propertiesByClass = cyclablePropertiesByExactClass.get(type);
                if (propertiesByClass != null) {
                    if (result == null) {
                        result = propertiesByClass;
                    } else {
                        if (!(result instanceof ArrayList)) {
                            result = new ArrayList<>(result);
                        }
                        for (var newProperty : propertiesByClass) {
                            if (!result.contains(newProperty)) {
                                result.add(newProperty);
                            }
                        }
                    }
                }
                type = type.getSuperclass();
            }
            return result != null ? result : Collections.emptyList();
        });
    }

    private static IdentityHashMap<Class<?>, List<Property<?>>> cyclablePropertiesByExactClass = new IdentityHashMap<>();
    static {
        cyclablePropertiesByExactClass.put(AbstractFurnaceBlock.class, List.of(AbstractFurnaceBlock.FACING, AbstractFurnaceBlock.LIT));
        cyclablePropertiesByExactClass.put(AnvilBlock.class, List.of(AnvilBlock.FACING));
        cyclablePropertiesByExactClass.put(AttachedStemBlock.class, List.of(AttachedStemBlock.FACING));
        cyclablePropertiesByExactClass.put(BambooStalkBlock.class, List.of(BambooStalkBlock.AGE, BambooStalkBlock.LEAVES));
        cyclablePropertiesByExactClass.put(BannerBlock.class, List.of(BannerBlock.ROTATION));
        cyclablePropertiesByExactClass.put(BarrelBlock.class, List.of(BarrelBlock.FACING, BarrelBlock.OPEN));
        cyclablePropertiesByExactClass.put(BeehiveBlock.class, List.of(BeehiveBlock.FACING));
        cyclablePropertiesByExactClass.put(CampfireBlock.class, List.of(CampfireBlock.FACING));
        cyclablePropertiesByExactClass.put(CarvedPumpkinBlock.class, List.of(CarvedPumpkinBlock.FACING));
        cyclablePropertiesByExactClass.put(ChorusPlantBlock.class, List.of(ChorusPlantBlock.DOWN, ChorusPlantBlock.EAST, ChorusPlantBlock.NORTH, ChorusPlantBlock.SOUTH, ChorusPlantBlock.UP, ChorusPlantBlock.WEST));
        cyclablePropertiesByExactClass.put(CopperGolemStatueBlock.class, List.of(CopperGolemStatueBlock.FACING, CopperGolemStatueBlock.POSE));
        cyclablePropertiesByExactClass.put(DaylightDetectorBlock.class, List.of(DaylightDetectorBlock.INVERTED));
        cyclablePropertiesByExactClass.put(DetectorRailBlock.class, List.of(DetectorRailBlock.SHAPE));
        cyclablePropertiesByExactClass.put(DiodeBlock.class, List.of(DiodeBlock.FACING));
        cyclablePropertiesByExactClass.put(DispenserBlock.class, List.of(DispenserBlock.FACING));
        cyclablePropertiesByExactClass.put(EnderChestBlock.class, List.of(EnderChestBlock.FACING));
        cyclablePropertiesByExactClass.put(FenceBlock.class, List.of(FenceBlock.EAST, FenceBlock.NORTH, FenceBlock.SOUTH, FenceBlock.WEST));
        cyclablePropertiesByExactClass.put(FenceGateBlock.class, List.of(FenceGateBlock.FACING, FenceGateBlock.IN_WALL));
        cyclablePropertiesByExactClass.put(FlowerBedBlock.class, List.of(FlowerBedBlock.FACING));
        cyclablePropertiesByExactClass.put(GlazedTerracottaBlock.class, List.of(GlazedTerracottaBlock.FACING));
        cyclablePropertiesByExactClass.put(GrindstoneBlock.class, List.of(GrindstoneBlock.FACE, GrindstoneBlock.FACING));
        cyclablePropertiesByExactClass.put(HopperBlock.class, List.of(HopperBlock.FACING));
        cyclablePropertiesByExactClass.put(HugeMushroomBlock.class, List.of(HugeMushroomBlock.DOWN, HugeMushroomBlock.EAST, HugeMushroomBlock.NORTH, HugeMushroomBlock.SOUTH, HugeMushroomBlock.UP, HugeMushroomBlock.WEST));
        cyclablePropertiesByExactClass.put(IronBarsBlock.class, List.of(IronBarsBlock.EAST, IronBarsBlock.NORTH, IronBarsBlock.SOUTH, IronBarsBlock.WEST));
        cyclablePropertiesByExactClass.put(LeafLitterBlock.class, List.of(LeafLitterBlock.FACING));
        cyclablePropertiesByExactClass.put(LecternBlock.class, List.of(LecternBlock.FACING));
        cyclablePropertiesByExactClass.put(LoomBlock.class, List.of(LoomBlock.FACING));
        cyclablePropertiesByExactClass.put(NetherPortalBlock.class, List.of(NetherPortalBlock.AXIS));
        cyclablePropertiesByExactClass.put(NoteBlock.class, List.of(NoteBlock.INSTRUMENT, NoteBlock.NOTE));
        cyclablePropertiesByExactClass.put(ObserverBlock.class, List.of(ObserverBlock.FACING));
        cyclablePropertiesByExactClass.put(PistonBaseBlock.class, List.of(PistonBaseBlock.EXTENDED, PistonBaseBlock.FACING));
        cyclablePropertiesByExactClass.put(PoweredRailBlock.class, List.of(PoweredRailBlock.SHAPE));
        cyclablePropertiesByExactClass.put(RailBlock.class, List.of(RailBlock.SHAPE));
        cyclablePropertiesByExactClass.put(RedstoneLampBlock.class, List.of(RedstoneLampBlock.LIT));
        cyclablePropertiesByExactClass.put(RodBlock.class, List.of(RodBlock.FACING));
        cyclablePropertiesByExactClass.put(RotatedPillarBlock.class, List.of(RotatedPillarBlock.AXIS));
        cyclablePropertiesByExactClass.put(SkullBlock.class, List.of(SkullBlock.ROTATION));
        cyclablePropertiesByExactClass.put(SlabBlock.class, List.of(SlabBlock.TYPE));
        cyclablePropertiesByExactClass.put(SnowyBlock.class, List.of(SnowyBlock.SNOWY));
        cyclablePropertiesByExactClass.put(StairBlock.class, List.of(StairBlock.HALF, StairBlock.FACING, StairBlock.SHAPE));
        cyclablePropertiesByExactClass.put(StandingSignBlock.class, List.of(StandingSignBlock.ROTATION));
        cyclablePropertiesByExactClass.put(StonecutterBlock.class, List.of(StonecutterBlock.FACING));
        cyclablePropertiesByExactClass.put(TrappedChestBlock.class, List.of(TrappedChestBlock.FACING));
        cyclablePropertiesByExactClass.put(VineBlock.class, List.of(VineBlock.EAST, VineBlock.NORTH, VineBlock.SOUTH, VineBlock.WEST));
        cyclablePropertiesByExactClass.put(WallBlock.class, List.of(WallBlock.EAST, WallBlock.NORTH, WallBlock.SOUTH, WallBlock.WEST, WallBlock.UP));
        cyclablePropertiesByExactClass.put(WallSkullBlock.class, List.of(WallSkullBlock.FACING));
    }

}
