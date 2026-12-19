package nl.martijnmuijsers.util.io;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.HashMap;
import java.util.Map;

import com.sun.net.httpserver.HttpExchange;

import lombok.experimental.UtilityClass;

@UtilityClass
public class HTTPUtils {

	public void respondWithStream(HttpExchange exchange, InputStream stream) throws IOException {
		respondWithStream(exchange, 200, 404, stream);
	}
	
	public void respondWithStream(HttpExchange exchange, int successCode, int errorCode, InputStream stream) throws IOException {
		byte[] streamContents;
		try {
			streamContents = stream.readAllBytes();
		} catch (Exception e) {
			exchange.sendResponseHeaders(errorCode, 0);
			exchange.getResponseBody().write(new byte[0]);
			return;
		}
		exchange.sendResponseHeaders(successCode, streamContents.length);
		exchange.getResponseBody().write(streamContents);
	}
	
	
	public void respondWithFile(HttpExchange exchange, String filePath) throws IOException {
		respondWithFile(exchange, 200, 404, filePath);
	}
	
	public void respondWithFile(HttpExchange exchange, int successCode, int errorCode, String filePath) throws IOException {
		byte[] fileContents;
		try (InputStream fileInputStream = new FileInputStream(filePath)) {
			fileContents = fileInputStream.readAllBytes();
		} catch (Exception e) {
			exchange.sendResponseHeaders(errorCode, 0);
			exchange.getResponseBody().write(new byte[0]);
			return;
		}
		exchange.sendResponseHeaders(successCode, fileContents.length);
		exchange.getResponseBody().write(fileContents);
	}
	
	public void respondWithString(HttpExchange exchange, String response) throws IOException {
		respondWithString(exchange, 200, response);
	}
	
	public void respondWithString(HttpExchange exchange, int code, String response) throws IOException {
		exchange.sendResponseHeaders(code, response.length());
		try (OutputStream outputStream = exchange.getResponseBody()) {
			outputStream.write(response.getBytes());
		}
	}
	
	public Map<String, String> parseQueryString(String qs, boolean keysToLowerCase) {
		Map<String, String> result = new HashMap<>();
		if (qs == null) {
			return result;
		}
		
		int last = 0, next, l = qs.length();
		while (last < l) {
			next = qs.indexOf('&', last);
			if (next == -1) {
				next = l;
			}
			
			if (next > last) {
				int eqPos = qs.indexOf('=', last);
				try {
					if (eqPos < 0 || eqPos > next) {
						String key = URLDecoder.decode(qs.substring(last, next), "utf-8");
						if (keysToLowerCase) {
							key = key.toLowerCase();
						}
						result.put(key, "");
					} else {
						String key = URLDecoder.decode(qs.substring(last, eqPos), "utf-8");
						if (keysToLowerCase) {
							key = key.toLowerCase();
						}
						result.put(key, URLDecoder.decode(qs.substring(eqPos + 1, next), "utf-8"));
					}
				} catch (UnsupportedEncodingException e) {
					throw new RuntimeException(e); // will never happen, utf-8 support is mandatory for java
				}
			}
			last = next + 1;
		}
		return result;
	}
	
}
