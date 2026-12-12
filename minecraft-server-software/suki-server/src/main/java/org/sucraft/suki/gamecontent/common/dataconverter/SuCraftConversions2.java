package org.sucraft.suki.gamecontent.common.dataconverter;

import ca.spottedleaf.dataconverter.minecraft.converters.blockname.ConverterAbstractBlockRename;
import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The conversions for {@link SuCraftConversionVersions#VERSION_2}.
 */
@org.jspecify.annotations.NullMarked
public final class SuCraftConversions2 {

    private SuCraftConversions2() {
        throw new UnsupportedOperationException();
    }

    public static final Map<String, String> RENAME = new HashMap<>();
    static {
        // Blocks where the SuCraft variant is replaced by a Minecraft variant
        var sameBlockPaths = new ArrayList<String>();
        var sameBlockSlabStairsBases = new ArrayList<String>();
        sameBlockSlabStairsBases.add("calcite");
        for (var base : sameBlockSlabStairsBases) {
            sameBlockPaths.add(base + "_slab");
            sameBlockPaths.add(base + "_stairs");
        }
        for (var block : sameBlockPaths) {
            RENAME.put("sucraft:" + block, "minecraft:" + block);
        }
    }

    public static void register() {
        ConverterAbstractBlockRename.register(SuCraftConversionVersions.VERSION_2, RENAME::get);
        ConverterAbstractItemRename.register(SuCraftConversionVersions.VERSION_2, RENAME::get);
    }

}
