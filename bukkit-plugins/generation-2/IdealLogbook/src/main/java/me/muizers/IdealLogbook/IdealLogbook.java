package me.muizers.IdealLogbook;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.logging.Logger;

import org.bukkit.plugin.java.JavaPlugin;

public class IdealLogbook extends JavaPlugin {
	
	public IdealLogbook plugin = this;
	public final Logger logger = Logger.getLogger("Minecraft");
	
	ArrayList<String> logbook = new ArrayList<String>();
	
	@Override
	public void onEnable() {
		addStarToLogbook();
		log("IdealLogbook " + getDescription().getVersion() + " enabled!");
		log("Made by Muizers :)");
	}
	
	@Override
	public void onDisable() {
		saveLogbook();
		log("IdealLogbook " + getDescription().getVersion() + " disabled.");
		log("Made by Muizers :)");
	}
	
	public void log(String msg) {
		this.logger.info("IdealLogbook | " + msg);
	}
	
	public void logWarning(String msg) {
		this.logger.warning("IdealLogbook | " + msg);
	}
	
	// add string to the logbook
	public void addToLogbook(String msg) {
		String date_string = getCurrentDateString();
		logbook.add(date_string + " " + msg);
	}
	
	public void addStarToLogbook() {
		logbook.add("*");
	}
	
	// get a string of the date and time
	public String getCurrentDateString() {
		DateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
		Calendar cal = Calendar.getInstance();
		return dateFormat.format(cal.getTime());
	}
	
	// save the logbook
	public void saveLogbook() {
		try {
			FileWriter out = new FileWriter("logbook.txt", new File("logbook.txt").exists());
			for (int i_operate = 0; i_operate < logbook.size(); i_operate++) {
				out.write(logbook.get(i_operate)+System.getProperty("line.separator"));
			}
			out.close();
			logbook.clear();
		} catch (IOException e) {
			logWarning("IOException while saving logbook");
		}
	}
	
}
