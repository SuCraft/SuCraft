package nl.martijnmuijsers.util.exception;

@FunctionalInterface
public interface RunnableThrowsException<E extends Throwable> {
	
	public void run() throws E;
	
}
