package nl.martijnmuijsers.util.reflection;

import java.util.HashSet;
import java.util.Set;

import lombok.experimental.UtilityClass;

@UtilityClass
public class ReflectionUtils {
	
	/**
	 * @return will return a singleton set if the simple name turns out to be a fully qualified name to a class
	 */
	public Set<Class<?>> getClassCandidatesForSimpleName(String simpleName, ClassLoader classLoaderForClassInitialization, Set<ClassLoader> classLoaders) {
		Set<Class<?>> candidates = new HashSet<>();
		try {
			Class<?> fullyQualified = Class.forName(simpleName, true, classLoaderForClassInitialization);
			if (fullyQualified != null) {
				candidates.add(fullyQualified);
				return candidates;
			}
		} catch (@SuppressWarnings("unused") Exception e) {}
		for (ClassLoader classLoader : classLoaders) {
			if (classLoader != null) {
				for (Package loadedPackage : classLoader.getDefinedPackages()) {
					try {
						Class<?> foundClass = Class.forName(loadedPackage.getName() + "." + simpleName, true, classLoaderForClassInitialization);
						candidates.add(foundClass);
					} catch (@SuppressWarnings("unused") Exception e) {}
				}
			}
		}
		return candidates;
	}
	
}
