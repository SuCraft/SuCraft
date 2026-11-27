package org.sucraft.sushi.gamecontent.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.LilyPadBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.sucraft.sushi.gamecontent.item.SuCraftItems;

public class LotusLilyPadBlock extends LilyPadBlock {

    public LotusLilyPadBlock(final Properties properties) {
        super(properties);
    }

    @Override
    protected ItemStack getCloneItemStack(final LevelReader level, final BlockPos pos, final BlockState state, final boolean includeData) {
        return new ItemStack(Items.LILY_PAD);
    }

    @Override
    public void performBonemeal(final ServerLevel level, final net.minecraft.util.RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource source) {
        super.performBonemeal(level, random, pos, state, source);
        popResource(level, pos, new ItemStack(SuCraftItems.LOTUS_PISTILS));
    }

}
