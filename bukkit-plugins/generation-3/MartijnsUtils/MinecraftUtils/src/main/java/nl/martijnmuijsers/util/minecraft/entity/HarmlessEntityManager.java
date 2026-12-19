package nl.martijnmuijsers.util.minecraft.entity;

import org.bukkit.entity.Entity;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;
import org.sucraft.modules.harmlessentities.EntityHarmlessExtensionKt;

import lombok.Getter;
import lombok.experimental.Accessors;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.plugin.dependent.BasePluginDependent;

public class HarmlessEntityManager extends BasePluginDependent implements Listener {
	
	@Getter@Accessors(fluent = true)
	private static boolean isInUse = false;
	
	private static HarmlessEntityManager instance = null;
	public static HarmlessEntityManager instance() {
		if (instance == null) {
			isInUse = true;
			instance = new HarmlessEntityManager();
		}
		return instance;
	}
	
	final Logger logger;
	
	private HarmlessEntityManager() {
		super();
		logger = new Logger(getBasePlugin(), "Utils / Harmless entities");
		logger.info(Logger.initializingText);
	}
	
	public void setHarmless(@NotNull Entity entity, boolean harmless) {
		EntityHarmlessExtensionKt.setHarmless(entity, harmless);
	}
	
}
