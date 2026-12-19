package nl.martijnmuijsers.serializeintosql;

import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.LinkedList;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

import org.json.JSONObject;

import lombok.RequiredArgsConstructor;
import nl.martijnmuijsers.util.exception.ExceptionUtils;
import nl.martijnmuijsers.util.exception.OrException;
import nl.martijnmuijsers.util.exception.RunnableThrowsException;
import nl.martijnmuijsers.util.exception.SupplierThrowsException;

@RequiredArgsConstructor
public class Database {

	private static final String metaTableName = "serialize_into_sql_meta";
	private static final String metaTableKeyJSONKey = "meta_key";
	private static final String versionDatabaseKey = "version";
	private static final String versionJSONKey = "version";
	private static final int nonExistentVersion = 0;

	public final String name;
	public final String path;
	public final Consumer<String> infoLog;
	public final Consumer<String> warningLog;
	public final Consumer<Runnable> asynchronousTaskScheduler;

	private Connection connection = null;
	private Table<String, JSONObject, JSONObject, String, String> metaTable = null;
	private Integer version = null;

	/**
	 * Only access when Database instance lock is owned by the current thread
	 */
	private LinkedList<Runnable> databaseInteractionScheduledTasks = new LinkedList<>();
	/**
	 * Only access when Database instance lock is owned by the current thread
	 */
	private boolean isDatabaseInteractionScheduled = false;

	public Table<String, JSONObject, JSONObject, String, String> getMetaTable() throws IOException, SQLException {
		if (metaTable == null) {
			metaTable = TextKeyNonDeserializedJSONValueTable.throughLookupFunction(this, metaTableName, Function.identity(), metaJSON -> metaJSON.getString(metaTableKeyJSONKey), Function.identity());
			metaTable.createIfNotExists();
		}
		return metaTable;
	}

	public int getVersion() throws SQLException, IOException {
		if (version == null) {
			version = getMetaJSON(versionDatabaseKey).filter(versionJSON -> versionJSON.has(versionJSONKey)).map(versionJSON -> versionJSON.getInt(versionJSONKey)).orElse(nonExistentVersion);
		}
		return version;
	}

	private Optional<JSONObject> getMetaJSON(String databaseKey) throws SQLException, IOException {
		return getMetaTable().getRowValueByLookup(databaseKey);
	}

	public void saveVersion(@SuppressWarnings("hiding") int version, Consumer<? super Exception> exceptionConsumer) {
		saveVersion(version, exceptionConsumer, exceptionConsumer);
	}

	public void saveVersion(@SuppressWarnings("hiding") int version, Consumer<? super IOException> ioExceptionConsumer, Consumer<? super SQLException> sqlExceptionConsumer) {
		this.version = version;
		JSONObject versionJSON = new JSONObject();
		versionJSON.put(versionJSONKey, version);
		saveMetaJSON(versionJSON, versionDatabaseKey, ioExceptionConsumer, sqlExceptionConsumer);
	}

	private void saveMetaJSON(JSONObject json, String databaseKey, Consumer<? super IOException> ioExceptionConsumer, Consumer<? super SQLException> sqlExceptionConsumer) {
		// Deep cloning using intermediate string format
		JSONObject jsonClone = new JSONObject(json.toString());
		jsonClone.put(metaTableKeyJSONKey, databaseKey);
		ExceptionUtils.tryExceptIOAndSQL(() -> getMetaTable().saveRow(jsonClone, ioExceptionConsumer, sqlExceptionConsumer), ioExceptionConsumer, sqlExceptionConsumer);
	}

	public Connection connectIfNotConnected() throws IOException {
		return connect(false);
	}

	public Connection connect(boolean retryIfAlreadyConnected) throws IOException {
		if (connection == null || retryIfAlreadyConnected) {
			synchronized (this) {
				// Check again to make sure nothing changed since beginning to wait for the lock on this Database instance
				if (connection == null || retryIfAlreadyConnected) {
					infoLog.accept("Checking database '" + name + "' directories...");
					new File(path).getParentFile().mkdirs();
					infoLog.accept("Establishing connection to database '" + name + "'...");
					try {
						String url = "jdbc:sqlite:"+path;
						connection = DriverManager.getConnection(url);
						infoLog.accept("Connection to database '" + name + "' has been established");
					} catch (SQLException e) {
						warningLog.accept(e.getMessage());
					}
					if (connection == null) {
						warningLog.accept("Failed to establish connection to database '" + name + "'");
						throw new IOException("Failed to establish connection to database '" + name + "'");
					}
				}
			}
		}
		return connection;
	}

	/**
	 * This can be called to release the lock on the SQLite file
	 */
	public void disconnect() throws SQLException {
		connection.close();
		connection = null;
	}

	// Unnecessary with methods below
	/*public void runOnDatabaseInteractionThreadAndNotify(Runnable runnable, Object lock) {
		runOnDatabaseInteractionThread(() -> {
			runnable.run();
			synchronized (lock) {
				lock.notifyAll();
			}
		});
	}*/

	/*
	 * All calls to run on the database interaction thread are executed in order of being called
	 * Blocking calls will execute according to the same order, but the calling thread will block until the given task has been executed
	 */

	public void blockUntilAllScheduledInteractionsExecuted() {
		runOnDatabaseInteractionThreadBlocking(() -> {});
	}

	public <E extends Throwable> void runOnDatabaseInteractionThreadBlockingThrowsException(RunnableThrowsException<E> runnable) throws E {
		runOnDatabaseInteractionThreadBlockingReturnsValueThrowsException(() -> {
			runnable.run();
			return new Object();
		});
	}

	public void runOnDatabaseInteractionThreadBlocking(Runnable runnable) {
		runOnDatabaseInteractionThreadBlockingReturnsValue(() -> {
			runnable.run();
			return new Object();
		});
	}

	public <T, E extends Throwable> T runOnDatabaseInteractionThreadBlockingReturnsValueThrowsException(SupplierThrowsException<T, E> supplierThrowsException) throws E {
		OrException<T, E> orException = runOnDatabaseInteractionThreadBlockingReturnsValue(supplierThrowsException.getOrExceptionSupplier());
		orException.throwException();
		return orException.getValue().get();
	}

	public <T> T runOnDatabaseInteractionThreadBlockingReturnsValue(Supplier<T> supplier) {
		synchronized (this) {
			executeScheduledDatabaseInteractionsNow();
			return supplier.get();
		}
	}

	// Old version: doesn't work because Bukkit doesn't run any asynchronous tasks until the main thread has finished in a tick, so waiting for those asynchronous tasks to finish (for which they must first be started) in the main thread is pointless
	/*
	public <T> T runOnDatabaseInteractionThreadBlockingReturnsValue(Supplier<T> supplier) {
		class ResultWrapper {
			T result = null;
			boolean set = false;
		}
		ResultWrapper resultWrapper = new ResultWrapper();
		runOnDatabaseInteractionThread(() -> {
			T result = supplier.get();
			synchronized (resultWrapper) {
				resultWrapper.result = result;
				resultWrapper.set = true;
				resultWrapper.notifyAll();
			}
		});
		synchronized (resultWrapper) {
			while (!resultWrapper.set) {
				try {
					resultWrapper.wait();
				} catch (InterruptedException e) {}
			}
		}
		return resultWrapper.result;
	}
	*/

	public void runOnDatabaseInteractionThread(Runnable runnable) {
		synchronized (this) {
			databaseInteractionScheduledTasks.add(runnable);
			if (!isDatabaseInteractionScheduled) {
				asynchronousTaskScheduler.accept(this::executeScheduledDatabaseInteractionsLater);
				isDatabaseInteractionScheduled = true;
			}
		}
	}

	private void executeScheduledDatabaseInteractionsNow() {
		synchronized (this) {
			while (!databaseInteractionScheduledTasks.isEmpty()) {
				Runnable interactionTask = databaseInteractionScheduledTasks.pollFirst();
				if (interactionTask == null) {
					break;
				}
				interactionTask.run();
			}
		}
	}

	private void executeScheduledDatabaseInteractionsLater() {
		synchronized (this) {
			isDatabaseInteractionScheduled = false;
			executeScheduledDatabaseInteractionsNow();
		}
	}

}
