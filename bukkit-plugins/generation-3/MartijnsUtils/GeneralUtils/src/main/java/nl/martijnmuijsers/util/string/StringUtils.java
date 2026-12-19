package nl.martijnmuijsers.util.string;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import lombok.experimental.Helper;
import lombok.experimental.UtilityClass;

@UtilityClass
public class StringUtils {
	
	/*public static void main(String[] args) {
		System.out.println(replaceKeepCase("Hi these are melons and I am a melon too", "melon", "lemon"));
		System.out.println(replaceKeepCase("Hi these are MeLONs and I am a melon too", "melon", "lemon"));
		System.out.println(replaceKeepCase("melon", "melon", "lemon"));
		System.out.println(replaceKeepCase("amelona", "melon", "lemon"));
		System.out.println(replaceKeepCase("amelon", "melon", "lemon"));
		System.out.println(replaceKeepCase("melona", "melon", "lemon"));
		System.out.println(replaceKeepCase("asdasdasda asda", "melon", "lemon"));
		System.out.println(replaceKeepCase("", "melon", "lemon"));
		System.out.println(replaceKeepCase("melonmelon", "melon", "lemon"));
		System.out.println(replaceKeepCase("melmelonmel", "melon", "lemon"));
	}*/
	
	/**
	 * original must have the same length as replacement (otherwise will just return the string as given)
	 */
	public String replaceKeepCase(String string, String original, String replacement) {
		if (original.length() != replacement.length()) {
			return string;
		}
		StringBuilder builder = new StringBuilder("");
		String lowerCaseString = string.toLowerCase();
		String lowerCaseOriginal = original.toLowerCase();
		String lowerCaseReplacement = replacement.toLowerCase();
		String upperCaseReplacement = replacement.toUpperCase();
		int startSearchIndex = 0;
		while (startSearchIndex < string.length()) {
			int index = lowerCaseString.indexOf(lowerCaseOriginal, startSearchIndex);
			if (index == -1) {
				break;
			}
			if (index > startSearchIndex) {
				builder.append(string.substring(startSearchIndex, index));
			}
			for (int i = 0; i < original.length(); i++) {
				if (Character.isUpperCase(string.charAt(index + i))) {
					builder.append(upperCaseReplacement.charAt(i));
				} else {
					builder.append(lowerCaseReplacement.charAt(i));
				}
			}
			startSearchIndex = index + original.length();
		}
		if (string.length() > startSearchIndex) {
			builder.append(string.substring(startSearchIndex));
		}
		return builder.toString();
	}
	
	/*public static void main(String[] args) {
		System.out.println(format(0.5, 4, true));
		System.out.println(format(0.5, 2, true));
		System.out.println(format(0.5494, 2, true));
		System.out.println(format(0.5496, 3, true));
		System.out.println(format(0.5492, 3, true));
		System.out.println(format(1.7, 3, true));
		System.out.println(format(-0.5, 3, true));
		System.out.println(format(-5.8, 3, true));
		System.out.println(format(4829, 3, true));
		System.out.println(format(4829, 3, false));
		System.out.println(format(4829, 3));
		System.out.println(format(23232, 3, true));
		System.out.println(format(23232, 3, false));
		System.out.println(format(23232, 3));
	}*/
	
	public String format(double value) {
		return format(value, 2);
	}
	
	public String format(double value, int maxFractionDigits) {
		return format(value, maxFractionDigits, true);//value >= 10000);
	}
	
	public String format(double value, int maxFractionDigits, boolean useGrouping) {
		DecimalFormat decimalFormat = new DecimalFormat();
		decimalFormat.setMaximumFractionDigits(maxFractionDigits);
		decimalFormat.setGroupingUsed(useGrouping);
		DecimalFormatSymbols symbols = (DecimalFormatSymbols) DecimalFormatSymbols.getInstance().clone();
		symbols.setDecimalSeparator('.');
		symbols.setGroupingSeparator(',');
		decimalFormat.setDecimalFormatSymbols(symbols);
		decimalFormat.setMinimumIntegerDigits(1);
		return decimalFormat.format(value);
	}
	
	public long countCapitalLetters(String string) {
		long count = 0;
		for (char c : string.toCharArray()) {
			if (Character.isUpperCase(c)) {
				count++;
			}
		}
		return count;
	}
	
	public String safeSubstring(String string, int start) {
		return safeSubstring(string, start, string.length());
	}
	
	public String safeSubstring(String string, int start, int end) {
		int safeEnd = end;
		if (safeEnd > string.length()) {
			safeEnd = string.length();
		}
		int safeStart = start;
		if (safeStart < 0) {
			safeStart = 0;
		}
		if (safeEnd <= safeStart) {
			return "";
		}
		return string.substring(safeStart, safeEnd);
	}
	
	public String concatenateSpaced(String[] strings) {
		return concatenateSpaced(strings, 0);
	}
	
	public String concatenateSpaced(String[] strings, int start) {
		return concatenateSpaced(strings, start, strings.length);
	}
	
	public String concatenateSpaced(String[] strings, int start, int end) {
		StringBuilder resultBuilder = new StringBuilder("");
		for (int i = start; i < end && i < strings.length; i++) {
			if (i != start) {
				resultBuilder.append(' ');
			}
			resultBuilder.append(strings[i]);
		}
		return resultBuilder.toString();
	}
	
	public List<String> prefixAll(String[] strings, String prefix) {
		return prefixAll(Arrays.asList(strings), prefix);
	}
	
	public List<String> prefixAll(Iterable<String> strings, String prefix) {
		return prefixAll(strings, prefix, string -> true);
	}
	
	public List<String> prefixAll(String[] strings, String prefix, Predicate<String> condition) {
		return prefixAll(Arrays.asList(strings), prefix, condition);
	}
	
	public List<String> prefixAll(Iterable<String> strings, String prefix, Predicate<String> condition) {
		List<String> prefixed = new ArrayList<>();
		for (String string : strings) {
			if (condition.test(string)) {
				prefixed.add(prefix + string);
			} else {
				prefixed.add(string);
			}
		}
		return prefixed;
	}
	
	public List<String> cutStringIntoParts(@NotNull String text, @Nullable String partPrefix, @Nullable String partSuffix, int maxPartLength) {
		@Helper
		class CreatePartFromInnerText {
			
			String createPartFromInnerText(String innerText) {
				StringBuilder partBuilder = new StringBuilder("");
				if (partPrefix != null) {
					partBuilder.append(partPrefix);
				}
				partBuilder.append(innerText);
				if (partSuffix != null) {
					partBuilder.append(partSuffix);
				}
				return partBuilder.toString();
			}
			
		}
		List<String> result = new ArrayList<>();
		int index = 0;
		String textLeft = text;
		while (true) {
			if (index == textLeft.length()) {
				result.add(createPartFromInnerText(textLeft));
				break;
			}
			int nextIndex = index+1;
			while (true) {
				if (nextIndex == textLeft.length() || textLeft.charAt(nextIndex) == ' ') {
					break;
				}
				nextIndex++;
			}
			if (nextIndex > maxPartLength) {
				result.add(createPartFromInnerText(textLeft.substring(0, index)));
				textLeft = textLeft.substring(index+1);
				index = 0;
			} else {
				index = nextIndex;
			}
		}
		return result;
	}
	
	public String[] concatenate(String[] a, String... b) {
		return concatenate(a, false, b);
	}
	
	public String[] concatenate(String[] a, boolean skipIfAlreadyEndsWithPer, String... b) {
		List<String> concatenated = new ArrayList<>(a.length+b.length);
		for (String string : a) {
			concatenated.add(string);
		}
		for (String string : b) {
			if (!skipIfAlreadyEndsWithPer || !concatenated.get(concatenated.size()-1).equals(string)) {
				concatenated.add(string);
			}
		}
		return concatenated.toArray(String[]::new);
		/*String[] concatenated = new String[a.length+b.length];
		int i = 0;
		for (int j = 0; j < a.length; j++) {
			concatenated[i] = a[j];
			i++;
		}
		for (int j = 0; j < b.length; j++) {
			concatenated[i] = b[j];
			i++;
		}
		return concatenated;*/
	}
	
	/**
	 * The max line length is as excluding the line prefix
	 * 
	 * This method will remove any repeated spaces from the string, as well as any leading or trailing spaces
	 */
	public List<String> splitIntoLines(String string, int maxLineLength, String linePrefix) {
		String whitespaceNormalizedString = string;
		while (true) {
			String newString = whitespaceNormalizedString.replace("  ", " ");
			if (newString.equals(whitespaceNormalizedString)) {
				break;
			}
			whitespaceNormalizedString = newString;
		}
		whitespaceNormalizedString = whitespaceNormalizedString.trim();
		List<String> lines = new ArrayList<>();
		String currentLine = "";
		int index = 0;
		while (true) {
			int nextSpaceIndex = whitespaceNormalizedString.indexOf(' ', index);
			if (nextSpaceIndex == -1) {
				nextSpaceIndex = whitespaceNormalizedString.length();
			}
			int newLineLength = nextSpaceIndex-index+currentLine.length();
			if (currentLine.length() > 0) {
				newLineLength++;
			}
			if (newLineLength > maxLineLength) {
				if (currentLine.length() == 0) {
					lines.add(whitespaceNormalizedString.substring(index, index+maxLineLength-1)+"-");
					index += maxLineLength-1;
				} else {
					lines.add(currentLine);
					currentLine = "";
				}
			} else {
				if (currentLine.length() > 0) {
					currentLine += " ";
				}
				currentLine += whitespaceNormalizedString.substring(index, nextSpaceIndex);
				if (nextSpaceIndex == whitespaceNormalizedString.length()) {
					lines.add(currentLine);
					break;
				}
				index = nextSpaceIndex+1;
			}
		}
		for (int i = 0; i < lines.size(); i++) {
			lines.set(i, linePrefix+lines.get(i));
		}
		return lines;
	}
	
}
