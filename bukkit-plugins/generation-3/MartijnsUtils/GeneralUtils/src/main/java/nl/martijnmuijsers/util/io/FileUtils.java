package nl.martijnmuijsers.util.io;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Comparator;

import lombok.experimental.UtilityClass;

@UtilityClass
public class FileUtils {
	
	public void deleteDirectoryAndContents(File file) throws IOException {
		Files.walk(file.toPath())
	      .sorted(Comparator.reverseOrder())
	      .map(Path::toFile)
	      .forEach(File::delete);
	}
	
	public String getSHA1HashChecksum(byte[] sha1hash) {
		StringBuilder checksumBuilder = new StringBuilder("");
		for (byte digit : sha1hash) {
			int value = digit;
			if (value < 0) {
				value += 256;
			}
	    	checksumBuilder.append(Integer.toString(value, 16));
		}
	    return checksumBuilder.toString().toUpperCase();
	}
	
	public byte[] getSHA1Hash(File file) throws IOException {
		try {
			MessageDigest md = MessageDigest.getInstance("SHA-1");
			try (FileInputStream inputStream = new FileInputStream(file)) {
			    md.update(inputStream.readAllBytes());
			    byte[] digest = md.digest();
			    return digest;
			}
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException("SHA-1 is not implemented in MessageDigest", e);
		}
	}
	
	public String readFileToString(File file, String charsetName) throws FileNotFoundException, IOException {
		try (FileInputStream stream = new FileInputStream(file)) {
			return new String(stream.readAllBytes(), charsetName);
		}
	}
	
	public String readFileToString(File file) throws FileNotFoundException, IOException {
		return readFileToString(file, "UTF-8");
	}
	
}
