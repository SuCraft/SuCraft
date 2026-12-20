package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Map;

import com.google.common.reflect.ClassPath;
import com.google.common.reflect.ClassPath.ClassInfo;

import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.util.minecraft.log.Logger;

public class CustomEventManager {
	
	private static CustomEventManager instance;
	public static CustomEventManager instance() {
		if (instance == null) {
			instance = new CustomEventManager();
		}
		return instance;
	}
	
	public static Logger logger;
	
	private final Map<Class<? extends CustomEventGenerator<?>>, CustomEventGenerator<?>> generators = new HashMap<>();
	
	@SuppressWarnings("unchecked")
	public <T extends CustomEventGenerator<?>> T getGenerator(Class<T> generatorClass) {
		return (T) generators.get(generatorClass);
	}
	
	@SuppressWarnings("unchecked")
	private CustomEventManager() {
		logger = new Logger(MartijnsAchievementsPlugin.instance(), "Custom events");
		logger.info(Logger.initializingText);
		try {
			for (ClassInfo classInfo : ClassPath.from(this.getClass().getClassLoader()).getTopLevelClassesRecursive(this.getClass().getPackageName())) {
				String classSimpleName = classInfo.getSimpleName();
				if (classSimpleName.endsWith("Generator") || classSimpleName.endsWith("Adapter")) {
					try {
						Class<?> generatorClass = Class.forName(classInfo.getName());
						if (CustomEventGenerator.class.isAssignableFrom(generatorClass)) {
							if (!Modifier.isAbstract(generatorClass.getModifiers())) {
								try {
									Constructor<?> constructor = generatorClass.getConstructor();
									constructor.setAccessible(true);
									CustomEventGenerator<?> generator = (CustomEventGenerator<?>) constructor.newInstance();
									generators.put((Class<? extends CustomEventGenerator<?>>) generator.getClass(), generator);
								} catch (NoSuchMethodException | InvocationTargetException | IllegalAccessException | InstantiationException e) {
									logger.severe("Exception while instantiating custom event generator (for class '" + generatorClass.getName() + "'):");
									e.printStackTrace();
								}
							}
						}
					} catch (ClassNotFoundException e) {
						logger.severe("Exception while loading custom event generator class (for class name '" + classInfo.getName() + "'):");
						e.printStackTrace();
					}
				}
			}
		} catch (IOException e) {
			logger.severe("Exception while listing classes in custom event package '" + this.getClass().getPackageName() + "':");
			e.printStackTrace();
		}
	}
	
}
