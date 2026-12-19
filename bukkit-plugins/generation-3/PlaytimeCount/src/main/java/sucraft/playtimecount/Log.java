package sucraft.playtimecount;

import lombok.experimental.UtilityClass;

@UtilityClass
public class Log {
	
	public void info(String text) {
		PlaytimeCount.instance.getLogger().info(text);
	}
	
	public void warning(String text) {
		PlaytimeCount.instance.getLogger().warning(text);
	}
	
	public void severe(String text) {
		PlaytimeCount.instance.getLogger().severe(text);
	}
	
}
