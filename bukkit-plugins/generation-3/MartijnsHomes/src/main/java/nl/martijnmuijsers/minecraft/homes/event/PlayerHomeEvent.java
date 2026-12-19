package nl.martijnmuijsers.minecraft.homes.event;

import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerEvent;
import org.jetbrains.annotations.NotNull;

import nl.martijnmuijsers.minecraft.homes.home.HomeSlot;

/**
 * @deprecated To be replaced by the base class {@code org.sucraft.core.common.sucraft.delegate.home.PlayerHomeEvent}
 */
@Deprecated
public abstract class PlayerHomeEvent extends PlayerEvent {
	
	private final @NotNull HomeSlot homeSlot;
	
	public PlayerHomeEvent(@NotNull Player who, @NotNull HomeSlot homeSlot) {
		super(who);
		this.homeSlot = homeSlot;
	}
	
	public @NotNull HomeSlot getHome() {
		return homeSlot;
	}
	
	public boolean isOwnHome() {
		return homeSlot.getPlayerIdentifier().represents(player);
	}
	
}
