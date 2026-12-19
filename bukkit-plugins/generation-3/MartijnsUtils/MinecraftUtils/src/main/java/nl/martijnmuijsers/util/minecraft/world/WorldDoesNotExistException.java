package nl.martijnmuijsers.util.minecraft.world;

public class WorldDoesNotExistException extends Exception {
	
	private static final long serialVersionUID = 1198248283739970507L;
	
	public WorldDoesNotExistException(String worldName) {
		super("There is no world with name '" + worldName + "'");
	}
	
}
