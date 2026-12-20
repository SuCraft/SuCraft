package nl.martijnmuijsers.minecraft.achievements.main.runnable;

import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.PlayerDeathEvent;

import lombok.experimental.UtilityClass;

@UtilityClass
public class TryCheckEventClassHandlerList {
	
	public static void main(String[] args) {
		for (Class<?> eventClass : new Class<?>[] {EntityDeathEvent.class, PlayerDeathEvent.class}) {
			boolean hasHandlerList = false;
			try {
				eventClass.getDeclaredField("handlers");
				hasHandlerList = true;
			} catch (@SuppressWarnings("unused") NoSuchFieldException | SecurityException e) {}
			System.out.println(eventClass.getSimpleName() + " : " + hasHandlerList);
		}
	}
	
}
