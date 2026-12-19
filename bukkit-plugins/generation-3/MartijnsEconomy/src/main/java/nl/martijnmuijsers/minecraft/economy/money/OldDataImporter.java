package nl.martijnmuijsers.minecraft.economy.money;

import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;

import lombok.experimental.UtilityClass;
import nl.martijnmuijsers.util.io.FileUtils;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

@UtilityClass
public class OldDataImporter {
	
	// To make sure this reader is active, copy the folder and rename it as follows: (the folder will be deleted afterwards)
	private final String PLUGIN_FOLDER = "plugins/OpenEconomy_for_OldDataImporter";
	private final String SQLITE_FILE = PLUGIN_FOLDER+"/money.db";
	
	private final String moneyTable = "money";
	
	public boolean read(MoneyManager moneyManager) {
		Logger logger = new Logger(MoneyManager.logger, "Old data importer");
		File file = new File(SQLITE_FILE);
		if (!file.exists()) {
			logger.info(Logger.noOldDataToImportText);
			return false;
		}
		logger.info(Logger.importingOldDataText);
		String url = "jdbc:sqlite:"+SQLITE_FILE;
		try (Connection connection = DriverManager.getConnection(url)) {
			try (ResultSet result = connection.createStatement().executeQuery("SELECT * FROM " +moneyTable)) {
				while (result.next()) {
					try {
						PlayerIdentifier playerIdentifier = PlayerIdentifier.getByUUIDStringWithoutMandatoryException(result.getString(1), false).get();
						if (!moneyManager.money.containsKey(playerIdentifier)) {
							long money = MoneyManager.doubleMoneyToLongMoney(Double.parseDouble(result.getString(2)));
							moneyManager.money.put(playerIdentifier, money);
							moneyManager.saveToDatabase(playerIdentifier);
							logger.info("Imported money of " + playerIdentifier.getNameOrUUIDString(false) + ": " + moneyManager.getMoneyDouble(playerIdentifier));
						} else {
							logger.warning("Could not import money of " + playerIdentifier.getNameOrUUIDString(false) + " because they already have money in the new database");
						}
					} catch (Exception e) {
						e.printStackTrace();
					}
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		try {
			FileUtils.deleteDirectoryAndContents(new File(PLUGIN_FOLDER));
		} catch (IOException e) {
			e.printStackTrace();
		}
		return true;
	}
	
}
