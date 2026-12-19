package nl.martijnmuijsers.minecraft.homes.event;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import lombok.Getter;
import nl.martijnmuijsers.minecraft.homes.home.HomeSlot;
import nl.martijnmuijsers.minecraft.homes.home.SetHomeSlot;

public class PlayerNameHomeEvent extends PlayerHomeEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	@Getter
	public @NotNull String newName;
	
	public PlayerNameHomeEvent(@NotNull Player who, @NotNull HomeSlot homeSlot, @NotNull String newName) {
		super(who, homeSlot);
		this.newName = newName;
	}
	
	@Override
	public @NotNull SetHomeSlot getHome() {
		return (SetHomeSlot) super.getHome();
	}
	
	public @Nullable String getOldName() {
		return getHome().getName().orElse(null);
	}
	
}
