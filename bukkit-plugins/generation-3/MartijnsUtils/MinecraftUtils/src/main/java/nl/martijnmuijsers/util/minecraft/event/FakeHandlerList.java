package nl.martijnmuijsers.util.minecraft.event;

import org.bukkit.event.HandlerList;
import org.bukkit.plugin.RegisteredListener;

public abstract class FakeHandlerList extends HandlerList {
	
	public FakeHandlerList() {}
	
	public abstract RegisteredListener[] getFakeRegisteredListeners();
	
	@Override
	public RegisteredListener[] getRegisteredListeners() {
		return getFakeRegisteredListeners();
	}
	
}
