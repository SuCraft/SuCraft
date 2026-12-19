package nl.martijnmuijsers.minecraft.homes.home;

import org.json.JSONObject;

import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.world.LocationCoordinates;

public class UnsetHomeSlot extends HomeSlot {
	
	protected UnsetHomeSlot(PlayerIdentifier playerIdentifier, int number) {
		super(playerIdentifier, number);
	}
	
	@Override
	public boolean isSet() {
		return false;
	}
	
	@Override
	public void set(LocationCoordinates locationCoordinates) {
		HomesManager.instance().getHomesList(playerIdentifier).setUnsetSlot(number, locationCoordinates);
	}
	
	@Override
	public boolean canBeSetAccordingToDelayInterval() {
		return true;
	}
	
	static UnsetHomeSlot fromJSON(@SuppressWarnings("unused") JSONObject json, PlayerIdentifier playerIdentifier, int number) {
		return new UnsetHomeSlot(playerIdentifier, number);
	}
	
	@Override
	public String toString() {
		return number + " without set location";
	}
	
}
