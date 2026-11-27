package spout.api.clientview.packetmapping.blockstate.registry;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Collection;

public interface BlockStateMappingRegistryEntryNMS {

    interface Builder {

        void everyAwarenessLevel();

        void setFromNMS(BlockState from);

        void setFromNMS(Collection<? extends BlockState> from);

        void setFromEveryStateOfNMS(Block from);

        void setToNMS(BlockState to);

    }

}
