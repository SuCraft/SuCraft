package nl.martijnmuijsers.util.minecraft.event;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.function.Consumer;
import java.util.logging.Level;

import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.event.EventException;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.AuthorNagException;
import org.bukkit.plugin.EventExecutor;
import org.bukkit.plugin.IllegalPluginAccessException;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredListener;
import org.jetbrains.annotations.NotNull;

import lombok.experimental.UtilityClass;

@UtilityClass
public class EventUtils {
	
	public boolean checkIfEventClassHasHandlerList(Class<? extends Event> eventClass) {
		try {
			eventClass.getDeclaredField("handlers");
			return true;
		} catch (@SuppressWarnings("unused") NoSuchFieldException | SecurityException e) {}
		return false;
	}
	
	/**
	 * Copied from SimplePluginManager
	 */
    private @NotNull Class<? extends Event> getRegistrationClass(@NotNull Class<? extends Event> clazz) {
        try {
            clazz.getDeclaredMethod("getHandlerList");
            return clazz;
        } catch (@SuppressWarnings("unused") NoSuchMethodException e) {
            if (clazz.getSuperclass() != null
                    && !clazz.getSuperclass().equals(Event.class)
                    && Event.class.isAssignableFrom(clazz.getSuperclass())) {
                return getRegistrationClass(clazz.getSuperclass().asSubclass(Event.class));
            }
			throw new IllegalPluginAccessException("Unable to find handler list for event " + clazz.getName() + ". Static getHandlerList method required!");
        }
    }
	
	/**
	 * Copied from SimplePluginManager
	 */
    public @NotNull HandlerList getEventListeners(@NotNull Class<? extends Event> type) {
        try {
            Method method = getRegistrationClass(type).getDeclaredMethod("getHandlerList");
            method.setAccessible(true);
            return (HandlerList) method.invoke(null);
        } catch (Exception e) {
            throw new IllegalPluginAccessException(e.toString());
        }
    }
    
    @SuppressWarnings("unchecked")
	public EnumMap<EventPriority, ArrayList<RegisteredListener>> getHandlerSlots(HandlerList handlerList) {
    	 try {
             Field field = handlerList.getClass().getDeclaredField("handlerslots");
             field.setAccessible(true);
             return (EnumMap<EventPriority, ArrayList<RegisteredListener>>) field.get(handlerList);
         } catch (Exception e) {
             throw new IllegalPluginAccessException(e.toString());
         }
    }
    
	public void unbake(HandlerList handlerList) {
    	 try {
             Field field = handlerList.getClass().getDeclaredField("handlers");
             field.setAccessible(true);
             field.set(handlerList, null);
         } catch (Exception e) {
             throw new IllegalPluginAccessException(e.toString());
         }
    }
	
	/**
	 * @param ignoreCancelled Will probably not have any effect unless other events register even EARLIER afterwards
	 */
	public <E extends Event> void registerEventAsFirst(@NotNull Plugin plugin, @NotNull Class<E> eventClass, @NotNull Listener listener, @NotNull Consumer<E> consumer, boolean ignoreCancelled) {
		@NotNull EventPriority priority = EventPriority.LOWEST;
		@NotNull EventExecutor executor = new EventExecutor() {
			
			@SuppressWarnings("unchecked")
			@Override
			public void execute(@SuppressWarnings("hiding") Listener listener, Event event) throws EventException {
				if (eventClass.isInstance(event)) {
					consumer.accept((E) event);
				}
			}
			
		};
		@NotNull RegisteredListener registeredListener = new RegisteredListener(listener, executor, priority, plugin, ignoreCancelled);
		@NotNull HandlerList handlerList = getEventListeners(eventClass);
		EnumMap<EventPriority, ArrayList<RegisteredListener>> handlerSlots = getHandlerSlots(handlerList);
		unbake(handlerList);
		handlerSlots.get(priority).add(0, registeredListener);
	}
	
	/**
	 * This code is copied verbatim from https://github.com/Bukkit/Bukkit/blob/master/src/main/java/org/bukkit/plugin/SimplePluginManager.java with last commit 37da49c on Feb 15, 2014
	 * The only modification is the removal of the !registration.getPlugin().isEnabled() check
	 */
	public void fireEventRegardlessOfIfPluginEnabled(Event event) {
		HandlerList handlers = event.getHandlers();
        RegisteredListener[] listeners = handlers.getRegisteredListeners();

        for (RegisteredListener registration : listeners) {
            try {
                registration.callEvent(event);
            } catch (AuthorNagException ex) {
                Plugin plugin = registration.getPlugin();

                if (plugin.isNaggable()) {
                    plugin.setNaggable(false);

                    Bukkit.getServer().getLogger().log(Level.SEVERE, String.format(
                            "Nag author(s): '%s' of '%s' about the following: %s",
                            plugin.getDescription().getAuthors(),
                            plugin.getDescription().getFullName(),
                            ex.getMessage()
                            ));
                }
            } catch (Throwable ex) {
                Bukkit.getServer().getLogger().log(Level.SEVERE, "Could not pass event " + event.getEventName() + " to " + registration.getPlugin().getDescription().getFullName(), ex);
            }
        }
	}
	
}
