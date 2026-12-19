package nl.martijnmuijsers.util.minecraft.world;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.UUID;

import org.bukkit.event.player.PlayerInteractEvent;

import lombok.Getter;
import nl.martijnmuijsers.util.minecraft.block.BlockCoordinates;

/**
 * PlayerInteractEvent fires two separate times for HAND and OFF_HAND in many occassions, so if you want to do something if either the hand is HAND or OFF_HAND, but not twice, it is necessary to store the previous events somewhere to prevent repeats
 */
public class PlayerInteractPreventRepeatEvents {
	
	public PlayerInteractPreventRepeatEvents() {
		// Default: 50ms
		this(50000000);
	}
	
	public PlayerInteractPreventRepeatEvents(long maxCacheTime) {
		this.maxCacheTime = maxCacheTime;
	}
	
	@Getter
	private final long maxCacheTime;
	private LinkedList<PlayerInteractEventStored> cache = new LinkedList<>();
	
	public boolean addToCacheAndGetIfRepeat(PlayerInteractEvent event) {
		PlayerInteractEventStored storedVersion = new PlayerInteractEventStored(event);
		Iterator<PlayerInteractEventStored> iterator = cache.iterator();
		while (iterator.hasNext()) {
			PlayerInteractEventStored storedEvent = iterator.next();
			if (storedEvent.shouldRemoveFromCache(storedVersion)) {
				iterator.remove();
				continue;
			}
			if (storedEvent.isSameAs(storedVersion)) {
				return true;
			}
		}
		cache.add(storedVersion);
		return false;
	}
	
	private class PlayerInteractEventStored {
		
		// Currently only uses coordinates
		public PlayerInteractEventStored(PlayerInteractEvent event) {
			this.time = System.nanoTime();
			this.playerId = event.getPlayer().getUniqueId();
			this.coordinates = BlockCoordinates.getByBlock(event.getClickedBlock());
		}
		
		final long time;
		final UUID playerId;
		final BlockCoordinates coordinates;
		
		public boolean isSameAs(PlayerInteractEventStored other) {
			return other.playerId.equals(playerId) && other.coordinates.equals(coordinates);
		}
		
		public boolean shouldRemoveFromCache(PlayerInteractEventStored comparison) {
			return comparison.time-time > getMaxCacheTime();
		}
		
	}
	
}
