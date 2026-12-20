package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.Optional;

import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

public class CustomPlayerOpenBookEventAdapter extends CustomEventAdapter<PlayerInteractEvent, CustomPlayerOpenBookEvent> {
	
	@Override
	public Class<CustomPlayerOpenBookEvent> getAdaptedEventType() {
		return CustomPlayerOpenBookEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR)
	public void onOriginal(PlayerInteractEvent event) {
		callAdapted(event);
	}
	
	@SuppressWarnings("deprecation")
	@Override
	public Optional<CustomPlayerOpenBookEvent> adapt(PlayerInteractEvent event) {
		Action action = event.getAction();
		if (action == Action.RIGHT_CLICK_AIR || (!event.isCancelled() && action == Action.RIGHT_CLICK_BLOCK)) {
			ItemStack itemStack = event.getItem();
			if (itemStack != null) {
				Material itemType = itemStack.getType();
				if (itemType == Material.WRITABLE_BOOK || itemType == Material.WRITTEN_BOOK) {
					return Optional.of(new CustomPlayerOpenBookEvent(event));
				}
			}
		}
		return Optional.empty();
	}
	
}
