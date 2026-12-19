package nl.martijnmuijsers.util.minecraft.reflection;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

import lombok.experimental.UtilityClass;
import nl.martijnmuijsers.util.minecraft.plugin.TypicalPlugin;
import nl.martijnmuijsers.util.reflection.ReflectionUtils;

@UtilityClass
public class MinecraftReflectionUtils {
	
	private static final Class<?>[] commonClasses = {
			String.class,
			Long.class,
			Double.class,
			Boolean.class,
			Character.class,
			List.class,
			Set.class,
			Map.class,
			ArrayList.class,
			HashSet.class,
			HashMap.class,
			Optional.class,
			CharSequence.class
	};
	
	public Set<ClassLoader> getKnownClassLoaders() {
		Set<ClassLoader> knownClassLoaders = new HashSet<>();
		for (Class<?> commonClass : commonClasses) {
			knownClassLoaders.add(commonClass.getClassLoader());
		}
		knownClassLoaders.add(ClassLoader.getSystemClassLoader());
		knownClassLoaders.add(Bukkit.class.getClassLoader());
		for (Plugin plugin : Bukkit.getPluginManager().getPlugins()) {
			knownClassLoaders.add(plugin.getClass().getClassLoader());
		}
		return knownClassLoaders;
	}
	
	/**
	 * If the class name (this may also start with a subpackage path like '.player.SomeEvent') occurs in one of the shortcut packages (evaluated in order), that class is immediately returned as a singleton (regardless of ambiguity with other classes)
	 */
	public Set<Class<?>> getClassCandidatesForSimpleNameUsingKnownClassLoaders(String simpleName, TypicalPlugin plugin, String... shortcutPackages) {
		for (String shortcutPackage : shortcutPackages) {
			try {
				Class<?> inShortcutPackage = Class.forName(shortcutPackage+"."+simpleName, true, plugin.getPluginClassLoader());
				if (inShortcutPackage != null) {
					return Collections.singleton(inShortcutPackage);
				}
			} catch (@SuppressWarnings("unused") Exception e) {}
		}
		return ReflectionUtils.getClassCandidatesForSimpleName(simpleName, plugin.getPluginClassLoader(), getKnownClassLoaders());
	}
	
}
