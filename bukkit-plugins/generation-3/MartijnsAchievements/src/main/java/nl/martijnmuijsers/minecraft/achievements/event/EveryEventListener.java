package nl.martijnmuijsers.minecraft.achievements.event;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.event.EventException;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.plugin.EventExecutor;

import lombok.AccessLevel;
import lombok.Getter;
import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.util.minecraft.log.Logger;

public class EveryEventListener implements Listener {
	
	private static EveryEventListener instance;
	public static EveryEventListener instance() {
		if (instance == null) {
			instance = new EveryEventListener();
		}
		return instance;
	}
	
	public static Logger logger;
	
	@Getter(AccessLevel.PROTECTED)
	private Map<Class<?>, List<EventClassListener>> registeredListeners = new HashMap<>();
	
	private EveryEventListener() {
		logger = new Logger(MartijnsAchievementsPlugin.instance(), "Needed events");
		logger.info(Logger.initializingText);
	}
	
	public void registerListener(Class<?> eventClass, EventClassListener listener) {
		List<EventClassListener> registeredListenersForClass = registeredListeners.get(eventClass);
		if (registeredListenersForClass == null) {
			/*if (!EventUtils.checkIfEventClassHasHandlerList((Class<? extends Event>) eventClass)) {
				RetrievalParser.logger.warning("Some event class listener" + ((listener instanceof CountEventNode) ? (" (count event node for achievement " + ((CountEventNode) listener).getOwningAchievementString() + ")") : "") + " uses event '" + eventClass.getName() + "' but this event does not have its own handler list: may lead to this node being passed too many events (this shouldn't break achievements if the intended event has a strict enough additional condition that is check, but it may break the checks for whether or not a player must be present, so all too-few and too-many relevant player warnings for this event will be disabled!)");
			}*/
			registerWithBukkitToListenToEvents(eventClass);
			registeredListenersForClass = new ArrayList<>();
			registeredListeners.put(eventClass, registeredListenersForClass);
		}
		registeredListenersForClass.add(listener);
	}
	
	@SuppressWarnings("unchecked")
	private void registerWithBukkitToListenToEvents(Class<?> eventClass) {
		logger.info("Started listening to event '" + eventClass.getName() + "'...");
		if (!Event.class.isAssignableFrom(eventClass)) {
			throw new IllegalArgumentException("Tried to start listening to events of type '" + eventClass.getName() + "' which is not a subclass of " + Event.class.getName());
		}
		EventExecutor eventExecutor = new EventExecutor() {
			
			@Override
			public void execute(Listener listener, Event event) throws EventException {
				if (!eventClass.isInstance(event)) {
					return;
				}
				List<EventClassListener> registeredListenersForClass = getRegisteredListeners().get(eventClass);
				if (registeredListenersForClass != null) {
					for (EventClassListener registeredListener : registeredListenersForClass) {
						registeredListener.eventHappened(event);
					}
				}
			}
			
		};
		Bukkit.getPluginManager().registerEvent((Class<? extends Event>) eventClass, this, EventPriority.MONITOR, eventExecutor, MartijnsAchievementsPlugin.instance(), true);
	}
	
}
