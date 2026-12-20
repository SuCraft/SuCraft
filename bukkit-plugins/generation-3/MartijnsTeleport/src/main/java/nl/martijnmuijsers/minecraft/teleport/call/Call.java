package nl.martijnmuijsers.minecraft.teleport.call;

import lombok.Value;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.time.TimeUtils;

@Value
public class Call {
	
	final PlayerIdentifier from;
	final PlayerIdentifier to;
	/**
	 * In milliseconds (Unix epoch)
	 */
	final long time;
	
	public boolean hasExpired() {
		/*System.out.println("Current time: " + TimeUtils.getUnixEpochTime());
		System.out.println("Call time: " + time);
		System.out.println("Dif: " + (TimeUtils.getUnixEpochTime()-time));
		System.out.println("Expiration time: " + CallManager.callExpirationTimeInSeconds*1000L);
		System.out.println("Expired: " + (TimeUtils.getUnixEpochTime()-time > CallManager.callExpirationTimeInSeconds*1000L));*/
		return TimeUtils.getUnixEpochTime()-time > CallManager.callExpirationTimeInSeconds*1000L;
	}
	
}
