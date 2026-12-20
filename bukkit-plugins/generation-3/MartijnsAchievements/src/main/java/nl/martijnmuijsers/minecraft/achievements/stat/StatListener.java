package nl.martijnmuijsers.minecraft.achievements.stat;

import org.bukkit.entity.Player;

public interface StatListener {
	
	public void statWasChanged(Stat stat, Player player);
	
}
