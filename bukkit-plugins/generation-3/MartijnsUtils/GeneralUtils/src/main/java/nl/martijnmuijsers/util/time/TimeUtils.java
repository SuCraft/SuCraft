package nl.martijnmuijsers.util.time;

import java.util.Date;

import lombok.experimental.UtilityClass;

@UtilityClass
public class TimeUtils {
	
	public long getUnixEpochTime() {
		return new Date().getTime();
	}
	
}
