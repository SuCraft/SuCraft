package nl.martijnmuijsers.regularbackups;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import lombok.experimental.UtilityClass;
import nl.martijnmuijsers.regularbackups.BackupRegularity.IntervalBackAmount;
import nl.martijnmuijsers.util.collection.Pair;

@UtilityClass
public class RegularBackups {

	public boolean debug = false;

	private final DateFormat backupDateFormat = new SimpleDateFormat("yyyy-MM-dd-HH-mm-ss");

	public void makeBackupIfNecessary(String path, String backupFolderPath, BackupRegularity regularity, Consumer<String> newBackupFilePathConsumer, Consumer<IOException> exceptionConsumer) {

		new Thread(() -> {
			File file = new File(path);

			if (debug) {
				System.out.println("File path: " + path);
				System.out.println("Backup folder path: " + backupFolderPath);
			}

			if (file.exists()) {

				String filename = file.getName();
				int dotIndex = filename.lastIndexOf('.');
				String filenameWithoutExtension;
				String extensionWithDot;
				if (dotIndex == -1) {
					filenameWithoutExtension = filename;
					extensionWithDot = "";
				} else {
					if (dotIndex == 0) {
						filenameWithoutExtension = "";
						extensionWithDot = filename;
					} else {
						filenameWithoutExtension = filename.substring(0, dotIndex);
						extensionWithDot = filename.substring(dotIndex);
					}
				}

				if (debug) {
					System.out.println("Filename: " + filename);
					System.out.println("Filename without extension: " + filenameWithoutExtension);
					System.out.println("Extension with dot: " + extensionWithDot);
				}

				File backupFolder = new File(backupFolderPath);
				File[] backupFolderFiles = backupFolder.listFiles();

				if (debug) {
					System.out.println("Backup folder files: |" + backupFolderFiles.length + "| " + Arrays.stream(backupFolderFiles).map(File::getName).collect(Collectors.toList()));
				}

				Map<String, Calendar> existingDates = new HashMap<>();
				List<Pair<String, Calendar>> existingDateList = new ArrayList<>();
				Calendar latestBackupDate = null;
				for (File backupFolderFile : backupFolderFiles) {
					String backupFolderFileFilename = backupFolderFile.getName();
					if (backupFolderFileFilename.startsWith(filenameWithoutExtension) && backupFolderFileFilename.endsWith(extensionWithDot)) {
						if (backupFolderFileFilename.length() > filename.length()) {
							String backupDateString = backupFolderFileFilename.substring(filenameWithoutExtension.length(), backupFolderFileFilename.length()-extensionWithDot.length());
							try {
								Calendar date = Calendar.getInstance();
								date.setTime(backupDateFormat.parse(backupDateString));
								if (date != null) {
									existingDates.put(backupFolderFile.getPath(), date);
									existingDateList.add(new Pair<>(backupFolderFile.getPath(), date));
									if (latestBackupDate == null || date.compareTo(latestBackupDate) > 0) {
										latestBackupDate = date;
									}
								}
							} catch (ParseException | NumberFormatException e) {
								System.out.println("Exception while parsing backup date from backup folder file filename '" + backupFolderFileFilename + "' with backup date string '" + backupDateString + "':");
								e.printStackTrace();
							}
						}
					}
				}

				if (debug) {
					System.out.println("Existing date list: |" + existingDateList.size() + "| " + existingDateList);
				}

				Collections.sort(existingDateList, Pair.comparator(String::compareTo, (date1, date2) -> -date1.compareTo(date2), false));

				Map<String, Boolean> isBackupFileNecessary = new HashMap<>();
				for (Pair<String, Calendar> existingDateEntry : existingDateList) {
					isBackupFileNecessary.put(existingDateEntry.first(), false);
				}

				Calendar currentMoment = Calendar.getInstance();

				boolean currentlySatisfied = false;
				if (!existingDateList.isEmpty()) {
					currentlySatisfied = true;
					for (IntervalBackAmount intervalBackAmount : regularity.getIntervalBackAmounts()) {

						Calendar lastBackupMomentToSatisfy = (Calendar) currentMoment.clone();
						lastBackupMomentToSatisfy.add(Calendar.HOUR, -intervalBackAmount.getIntervalHours());
						if (existingDateList.get(0).second().before(lastBackupMomentToSatisfy)) {
							currentlySatisfied = false;
						}

						int startDateI = 0;
						forAmounts: for (int amountI = 0; amountI < intervalBackAmount.getBackAmount(); amountI++) {
							Calendar matchUpTo = (Calendar) currentMoment.clone();
							matchUpTo.add(Calendar.HOUR, -intervalBackAmount.getIntervalHours() * amountI);
							Calendar matchFrom = (Calendar) matchUpTo.clone();
							matchFrom.add(Calendar.HOUR, -intervalBackAmount.getIntervalHours());
							while (existingDateList.get(startDateI).second().after(matchUpTo)) {
								startDateI++;
								if (startDateI == existingDateList.size()) {
									break forAmounts;
								}
							}
							int endDateI = startDateI;
							while (endDateI < existingDateList.size() - 1 && existingDateList.get(endDateI + 1).second().after(matchFrom)) {
								endDateI++;
							}
							isBackupFileNecessary.put(existingDateList.get(endDateI).first(), true);

						}
					}
				}

				for (Entry<String, Boolean> entry : isBackupFileNecessary.entrySet()) {
					if (!entry.getValue()) {
						//TODO actually delete when verified to be working
						new File(entry.getKey()).renameTo(new File(entry.getKey()+"_tobedeleted"));
					}
				}

				if (!currentlySatisfied) {
					String newBackupFilePath = backupFolderPath+"/"+filenameWithoutExtension+backupDateFormat.format(new Date())+extensionWithDot;
					try {
						Files.copy(Path.of(file.getPath()), new FileOutputStream(newBackupFilePath));
						newBackupFilePathConsumer.accept(newBackupFilePath);
					} catch (IOException e) {
						exceptionConsumer.accept(e);
					}
					return;
				}
				newBackupFilePathConsumer.accept(null);

			}
		}).start();

	}

	public static void main(String[] args) {
		debug = true;
		makeBackupIfNecessary("C:\\Users\\Martijn\\Desktop\\backuptest\\database.db", "C:\\Users\\Martijn\\Desktop\\backuptest\\backups", BackupRegularity.RECOMMENDED, newBackupFilename -> System.out.println("Would create new backup file '" + newBackupFilename + "'"), exception -> {System.out.println("Threw exception:"); exception.printStackTrace();});
	}

}
