package nl.martijnmuijsers.util.exception;

import java.io.IOException;
import java.sql.SQLException;
import java.util.function.Consumer;

import lombok.experimental.UtilityClass;

@UtilityClass
public class ExceptionUtils {
	
	@FunctionalInterface
	public interface RunnableThrowsSQLException {
		
		public void run() throws SQLException;
		
	}
	
	@FunctionalInterface
	public interface RunnableThrowsIOAndSQLException {
		
		public void run() throws IOException, SQLException;
		
	}
	
	public void tryExceptSQL(RunnableThrowsSQLException runnable, Consumer<? super SQLException> sqlExceptionConsumer) {
		try {
			runnable.run();
		} catch (SQLException e) {
			sqlExceptionConsumer.accept(e);
		}
	}
	
	public void tryExceptIOAndSQL(RunnableThrowsIOAndSQLException runnable, Consumer<? super IOException> ioExceptionConsumer, Consumer<? super SQLException> sqlExceptionConsumer) {
		try {
			runnable.run();
		} catch (IOException e) {
			ioExceptionConsumer.accept(e);
		} catch (SQLException e) {
			sqlExceptionConsumer.accept(e);
		}
	}
	
}
