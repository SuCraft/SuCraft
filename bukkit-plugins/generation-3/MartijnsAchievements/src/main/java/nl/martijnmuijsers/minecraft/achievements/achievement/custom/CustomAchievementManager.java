package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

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

public class CustomAchievementManager {
	
	private static CustomAchievementManager instance;
	public static CustomAchievementManager instance() {
		if (instance == null) {
			instance = new CustomAchievementManager();
		}
		return instance;
	}
	
	public static Logger logger;
	
	private final Map<Class<? extends CustomAchievement>, CustomAchievement> customAchievements = new HashMap<>();
	
	@SuppressWarnings("unchecked")
	public <T extends CustomAchievement> T getCustomAchievement(Class<T> customAchievementClass) {
		return (T) customAchievements.get(customAchievementClass);
	}
	
	private CustomAchievementManager() {
		logger = new Logger(MartijnsAchievementsPlugin.instance(), "Custom achievements");
		logger.info(Logger.initializingText);
		try {
			for (ClassInfo classInfo : ClassPath.from(this.getClass().getClassLoader()).getTopLevelClassesRecursive(this.getClass().getPackageName())) {
				String classSimpleName = classInfo.getSimpleName();
				if (classSimpleName.endsWith("Achievement")) {
					try {
						Class<?> customAchievementClass = Class.forName(classInfo.getName());
						if (CustomAchievement.class.isAssignableFrom(customAchievementClass)) {
							if (!Modifier.isAbstract(customAchievementClass.getModifiers())) {
								try {
									Constructor<?> constructor = customAchievementClass.getConstructor();
									constructor.setAccessible(true);
									CustomAchievement customAchievement = (CustomAchievement) constructor.newInstance();
									customAchievements.put(customAchievement.getClass(), customAchievement);
								} catch (NoSuchMethodException | InvocationTargetException | IllegalAccessException | InstantiationException e) {
									logger.severe("Exception while instantiating custom achievement (for class '" + customAchievementClass.getName() + "'):");
									e.printStackTrace();
								}
							}
						}
					} catch (ClassNotFoundException e) {
						logger.severe("Exception while loading custom achievement class (for class name '" + classInfo.getName() + "'):");
						e.printStackTrace();
					}
				}
			}
		} catch (IOException e) {
			logger.severe("Exception while listing classes in custom achievement package '" + this.getClass().getPackageName() + "':");
			e.printStackTrace();
		}
	}
	
}
