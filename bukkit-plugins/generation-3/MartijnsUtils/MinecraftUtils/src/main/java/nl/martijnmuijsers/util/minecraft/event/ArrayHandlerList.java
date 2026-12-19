package nl.martijnmuijsers.util.minecraft.event;

import java.util.Arrays;
import java.util.Collection;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.bukkit.event.HandlerList;
import org.bukkit.plugin.RegisteredListener;

public class ArrayHandlerList extends FakeHandlerList {
	
	public ArrayHandlerList(HandlerList... handlerLists) {
		this(Arrays.stream(handlerLists).map(HandlerList::getRegisteredListeners));
	}
	
	public ArrayHandlerList(Collection<RegisteredListener[]> registeredListeners) {
		this(registeredListeners.stream());
	}
	
	public ArrayHandlerList(Stream<RegisteredListener[]> registeredListeners) {
		this(registeredListeners.flatMap(Arrays::stream).collect(Collectors.toList()).toArray(RegisteredListener[]::new));
	}
	
	public ArrayHandlerList(RegisteredListener[] registeredListeners) {
		super();
		this.registeredListeners = registeredListeners;
	}
	
	public RegisteredListener[] registeredListeners;
	
	@Override
	public RegisteredListener[] getFakeRegisteredListeners() {
		return registeredListeners;
	}
	
}
