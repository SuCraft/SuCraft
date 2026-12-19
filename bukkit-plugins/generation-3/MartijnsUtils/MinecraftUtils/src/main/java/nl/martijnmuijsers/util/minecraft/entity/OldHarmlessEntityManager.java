package nl.martijnmuijsers.util.minecraft.entity;

import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.jetbrains.annotations.NotNull;

import lombok.Getter;
import lombok.experimental.Accessors;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.persistent_data.PersistentDataUtils;
import nl.martijnmuijsers.util.minecraft.plugin.dependent.BasePluginDependent;

/**
 * Replaced by {@link HarmlessEntityManager}, now defers to new code
 */
public class OldHarmlessEntityManager extends BasePluginDependent implements Listener {
	
	@Getter@Accessors(fluent = true)
	private static boolean isInUse = false;
	
	private static OldHarmlessEntityManager instance = null;
	public static OldHarmlessEntityManager instance() {
		if (instance == null) {
			isInUse = true;
			instance = new OldHarmlessEntityManager();
		}
		return instance;
	}
	
	final Logger logger;
	
	private OldHarmlessEntityManager() {
		super();
		logger = new Logger(getBasePlugin(), "Utils / Harmless entities");
		logger.info(Logger.initializingText);
		logger.info(Logger.registeringEventsText);
		Bukkit.getPluginManager().registerEvents(this, getBasePlugin());
	}
	
	@SuppressWarnings("deprecation")
	private final @NotNull NamespacedKey harmlessEntityNamespacedKey = new NamespacedKey("harmlessentities", "harmless");
	
	public boolean isHarmless(@NotNull Entity entity) {
		return PersistentDataUtils.getTag(entity, harmlessEntityNamespacedKey);
	}
	
	public void setHarmless(@NotNull Entity entity, boolean harmless) {
		if (harmless) {
			PersistentDataUtils.setTag(entity, harmlessEntityNamespacedKey);
		} else {
			PersistentDataUtils.remove(entity, harmlessEntityNamespacedKey);
		}
	}
	
	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
		if (isHarmless(event.getDamager())) {
			event.setCancelled(true);
		}
	}
	
}
