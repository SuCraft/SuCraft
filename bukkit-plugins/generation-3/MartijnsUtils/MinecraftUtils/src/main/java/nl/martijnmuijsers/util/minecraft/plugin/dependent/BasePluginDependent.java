package nl.martijnmuijsers.util.minecraft.plugin.dependent;

import org.bukkit.Bukkit;
import org.jetbrains.annotations.Nullable;

import lombok.Getter;
import nl.martijnmuijsers.util.minecraft.plugin.TypicalPlugin;

public abstract class BasePluginDependent {
	
	@Getter
	private final TypicalPlugin basePlugin;
	
	protected BasePluginDependent() {
		/*
		KnownUsableBasePlugin[] usableBasePlugins = getUsableBasePlugins();
		TypicalPlugin foundBasePlugin = null;
		for (KnownUsableBasePlugin knownUsableBasePlugin : usableBasePlugins) {
			Plugin plugin = Bukkit.getPluginManager().getPlugin(knownUsableBasePlugin.getName());
			if (plugin instanceof TypicalPlugin) {
				foundBasePlugin = (TypicalPlugin) plugin;
				break;
			}
		}
		basePlugin = foundBasePlugin;*/
		TypicalPlugin foundPlugin = null;
		Exception exceptionWhileGettingPlugin = null;
		try {
			foundPlugin = getUtilsWrapperPlugin();
		} catch (Exception e) {
			exceptionWhileGettingPlugin = e;
		}
		basePlugin = foundPlugin;
		if (basePlugin == null) {
			String exceptionMessage = "Tried to instantiate " + getClass().getSimpleName() + " when no usable base plugin (" + /*Arrays.toString(usableBasePlugins)*/"MartijnsUtils" + ") was loaded" + (exceptionWhileGettingPlugin == null ? "" : ":");
			if (exceptionWhileGettingPlugin == null) {
				throw new IllegalStateException(exceptionMessage);
			}
			throw new IllegalStateException(exceptionMessage, exceptionWhileGettingPlugin);
		}
	}
	
	public static @Nullable TypicalPlugin getUtilsWrapperPlugin() throws Exception {
		return (TypicalPlugin) Bukkit.getPluginManager().getPlugin("MartijnsUtils");
	}
	
	/*protected abstract KnownUsableBasePlugin[] getUsableBasePlugins();*/
	
}
