package org.sucraft.sushi.datageneration.main;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.sucraft.sushi.datageneration.common.BlockLootTables;
import org.sucraft.sushi.datageneration.common.CollectedFactories;
import org.sucraft.sushi.datageneration.common.CommonBlockAdder;
import org.sucraft.sushi.datageneration.common.CommonItemAdder;
import org.sucraft.sushi.datageneration.common.Models;
import org.sucraft.sushi.datageneration.common.Recipes;
import org.sucraft.sushi.datageneration.common.Tags;
import org.sucraft.sushi.datageneration.creative.Barrier;
import org.sucraft.sushi.datageneration.creative.DebugStick;
import org.sucraft.sushi.datageneration.creative.Light;
import org.sucraft.sushi.datageneration.flora.Cattail;
import org.sucraft.sushi.datageneration.flora.Coral;
import org.sucraft.sushi.datageneration.flora.Flowers;
import org.sucraft.sushi.datageneration.glass.Glass;
import org.sucraft.sushi.datageneration.ice.Ice;
import org.sucraft.sushi.datageneration.inventory.EnderChest;
import org.sucraft.sushi.datageneration.mineral.Coal;
import org.sucraft.sushi.datageneration.mineral.Copper;
import org.sucraft.sushi.datageneration.mineral.Flint;
import org.sucraft.sushi.datageneration.mineral.Gunpowder;
import org.sucraft.sushi.datageneration.mineral.UnpackingStorageBlocks;
import org.sucraft.sushi.datageneration.mineral.iron.Minecarts;
import org.sucraft.sushi.datageneration.organic.Bone;
import org.sucraft.sushi.datageneration.organic.NetherWart;
import org.sucraft.sushi.datageneration.organic.Paper;
import org.sucraft.sushi.datageneration.organic.Thatch;
import org.sucraft.sushi.datageneration.organic.hide.Bundles;
import org.sucraft.sushi.datageneration.organic.shulker.ShulkerBoxes;
import org.sucraft.sushi.datageneration.organic.wax.Candles;
import org.sucraft.sushi.datageneration.redstone.Dispenser;
import org.sucraft.sushi.datageneration.redstone.Repeater;
import org.sucraft.sushi.datageneration.soil.CoarseDirt;
import org.sucraft.sushi.datageneration.soil.Dirt;
import org.sucraft.sushi.datageneration.soil.Gravel;
import org.sucraft.sushi.datageneration.soil.Peat;
import org.sucraft.sushi.datageneration.soil.Sand;
import org.sucraft.sushi.datageneration.soil.SoulSandstone;
import org.sucraft.sushi.datageneration.stone.StoneWalls;
import org.sucraft.sushi.datageneration.stone.VegetationOnStone;
import org.sucraft.sushi.datageneration.stone.claybrick.Bricks;
import org.sucraft.sushi.datageneration.stone.concrete.Concrete;
import org.sucraft.sushi.datageneration.stone.deepslate.Deepslate;
import org.sucraft.sushi.datageneration.stone.regular.DirtyStoneBricks;
import org.sucraft.sushi.datageneration.stone.regular.InfestedStoneBricks;
import org.sucraft.sushi.datageneration.stone.regular.MossyStoneBricks;
import org.sucraft.sushi.datageneration.stone.regular.SnowyStoneBricks;
import org.sucraft.sushi.datageneration.stone.terracotta.Terracotta;
import org.sucraft.sushi.datageneration.wood.Bookshelves;
import org.sucraft.sushi.datageneration.wood.Campfires;
import org.sucraft.sushi.datageneration.wood.Chests;
import org.sucraft.sushi.datageneration.wood.DyedPlanks;
import org.sucraft.sushi.datageneration.wood.Barrels;
import org.sucraft.sushi.datageneration.wood.Ladders;
import org.sucraft.sushi.datageneration.wool.Wool;

public class SushiDataGenerator implements DataGeneratorEntrypoint {

    public static final Logger LOGGER = LoggerFactory.getLogger("sushi");

    @Override
    public void onInitializeDataGenerator(FabricDataGenerator generator) {

        LOGGER.info("Initializing Sushi data generator...");
        var pack = generator.createPack();
        var factories = new CollectedFactories(
            new Models.CollectedFactory(),
            new BlockLootTables.CollectedFactory(),
            new Recipes.CollectedFactory(),
            new Tags.BlockCollectedFactory(),
            new Tags.ItemCollectedFactory()
        );

        CommonBlockAdder.add(factories);
        CommonItemAdder.add(factories);

        UnpackingStorageBlocks.add(factories);

        // Creative
        Barrier.add(factories);
        DebugStick.add(factories);
        Light.add(factories);

        // Flora
        Cattail.add(factories);
        Coral.add(factories);
        Flowers.add(factories);

        // Glass
        Glass.add(factories);

        // Ice
        Ice.add(factories);

        // Inventory
        EnderChest.add(factories);

        // Mineral / Coal
        Coal.add(factories);

        // Mineral / Copper
        Copper.add(factories);

        // Mineral / Flint
        Flint.add(factories);

        // Mineral / Gunpowder
        Gunpowder.add(factories);

        // Mineral / Iron
        Minecarts.add(factories);

        // Organic
        Bone.add(factories);
        Bundles.add(factories);
        Candles.add(factories);
        NetherWart.add(factories);
        Paper.add(factories);
        ShulkerBoxes.add(factories);
        Thatch.add(factories);

        // Redstone
        Dispenser.add(factories);
        Repeater.add(factories);

        // Soil / Dirt
        CoarseDirt.add(factories);
        Dirt.add(factories);
        Gravel.add(factories);
        Peat.add(factories);
        Sand.add(factories);

        // Soil / Soul
        SoulSandstone.add(factories);

        // Stone
        StoneWalls.add(factories);

        // Stone / Clay bricks
        Bricks.add(factories);

        // Stone / Concrete
        Concrete.add(factories);

        // Stone / Deepslate
        Deepslate.add(factories);

        // Stone / Regular
        DirtyStoneBricks.add(factories);
        InfestedStoneBricks.add(factories);
        MossyStoneBricks.add(factories);
        SnowyStoneBricks.add(factories);

        // Stone / Terracotta
        Terracotta.add(factories);

        // Stone / Vegetation
        VegetationOnStone.add(factories);

        // Wood
        Barrels.add(factories);
        Bookshelves.add(factories);
        Campfires.add(factories);
        Chests.add(factories);
        DyedPlanks.add(factories);
        Ladders.add(factories);

        // Wool
        Wool.add(factories);

        pack.addProvider(factories.models());
        pack.addProvider(factories.blockLootTables());
        pack.addProvider(factories.recipes());
        pack.addProvider(factories.blockTags());
        pack.addProvider(factories.itemTags());

    }

}
