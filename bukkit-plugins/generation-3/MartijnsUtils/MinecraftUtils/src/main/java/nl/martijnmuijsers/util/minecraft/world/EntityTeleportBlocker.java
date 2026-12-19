package nl.martijnmuijsers.util.minecraft.world;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

public interface EntityTeleportBlocker {
	
	public boolean shouldBeBlocked(Player player, Entity entity);
	
}
