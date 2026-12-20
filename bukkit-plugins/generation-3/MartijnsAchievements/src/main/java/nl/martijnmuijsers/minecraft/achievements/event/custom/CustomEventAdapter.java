package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.Optional;

import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.event.Listener;

import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.util.minecraft.log.Logger;

public abstract class CustomEventAdapter<O extends Event, A extends CustomEvent> extends CustomEventGenerator<A> implements Listener {
	
	protected CustomEventAdapter() {
		super();
		logger.info(Logger.registeringEventsText);
		MartijnsAchievementsPlugin.instance().registerEvents(this);
	}
	
	public abstract Class<A> getAdaptedEventType();
	
	@Override
	public String getGeneratorName() {
		return getAdaptedEventType().getSimpleName()+" adapter";
	}
	
	public void callAdapted(O event) {
		adapt(event).ifPresent(Bukkit.getPluginManager()::callEvent);
	}
	
	/**
	 * Override this to be able to use callAdapted
	 */
	public Optional<A> adapt(@SuppressWarnings("unused") O event) {
		return Optional.empty();
	}
	
}
