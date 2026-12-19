package nl.martijnmuijsers.util.minecraft.string;

public class MalformedUUIDStringException extends Exception {
	
	private static final long serialVersionUID = 7311953326181519810L;
	
	public MalformedUUIDStringException(String uuidString, Throwable cause) {
		super("Could not parse UUID string '" + uuidString + "'", cause);
	}
	
}
