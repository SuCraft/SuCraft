package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.Optional;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.registry.keys.tags.ItemTypeTagKeys;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.type.Jukebox;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.sucraft.common.itemstack.material.MaterialCategoryExtensionsKt;

public class CustomPlayerPlayMusicDiscEventAdapter extends CustomEventAdapter<PlayerInteractEvent, CustomPlayerPlayMusicDiscEvent> {

	@Override
	public Class<CustomPlayerPlayMusicDiscEvent> getAdaptedEventType() {
		return CustomPlayerPlayMusicDiscEvent.class;
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(PlayerInteractEvent event) {
		callAdapted(event);
	}

	@Override
	public Optional<CustomPlayerPlayMusicDiscEvent> adapt(PlayerInteractEvent event) {
		if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
			Block clickedBlock = event.getClickedBlock();
			if (clickedBlock != null && clickedBlock.getType() == Material.JUKEBOX) {
				BlockData blockData = clickedBlock.getBlockData();
				if (blockData instanceof Jukebox) {
					if (!((Jukebox) blockData).hasRecord()) {
						ItemStack itemStack = event.getItem();
						if (itemStack != null && itemStack.getType().asItemType().hasDefaultData(DataComponentTypes.JUKEBOX_PLAYABLE)) {
							return Optional.of(new CustomPlayerPlayMusicDiscEvent(event));
						}
					}
				}
			}
		}
		return Optional.empty();
	}

}
