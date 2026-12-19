package nl.martijnmuijsers.util.io;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;

import lombok.experimental.UtilityClass;

@UtilityClass
public class ConnectionUtils {
	
	public long getContentSize(String url) throws MalformedURLException, IOException {
		return getContentSize(new URL(url));
	}
	
	public long getContentSize(URL url) throws IOException {
		URLConnection conn = null;
		try {
			conn = url.openConnection();
			if (conn instanceof HttpURLConnection) {
				((HttpURLConnection) conn).setRequestMethod("HEAD");
			}
			conn.getInputStream();
			return conn.getContentLengthLong();
		} finally {
			if (conn instanceof HttpURLConnection) {
				((HttpURLConnection) conn).disconnect();
			}
		}
	}
	
}
