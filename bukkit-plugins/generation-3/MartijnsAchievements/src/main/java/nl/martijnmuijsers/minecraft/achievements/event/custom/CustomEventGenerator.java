package nl.martijnmuijsers.minecraft.achievements.event.custom;

import nl.martijnmuijsers.util.minecraft.log.Logger;

@SuppressWarnings("unused")
public abstract class CustomEventGenerator<T extends CustomEvent> {
	
	protected final Logger logger;
	
	protected CustomEventGenerator() {
		logger = new Logger(CustomEventManager.logger, getGeneratorName());
		logger.info(Logger.initializingText);
	}
	
	public abstract String getGeneratorName();
	
}
